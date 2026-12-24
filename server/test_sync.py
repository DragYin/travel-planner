import json
import sqlite3
import tempfile
import unittest
from concurrent.futures import ThreadPoolExecutor
from contextlib import closing
from pathlib import Path
from threading import Barrier
from unittest.mock import patch

from orbit_auth import Accounts, DENIED, INVALID, derive


def snapshot(revision=0, device="d", mutation="a"):
    trip = dict(id="b" * 32, placeId="local:Asia/Ho_Chi_Minh:Đà Lạt", startEpochDay=20000,
                endEpochDay=20003, activities=[
                    dict(id="suggestion-tea", title="Uống trà 🍵", epochDay=20002, minuteOfDay=570)
                ])
    return dict(revision=revision, trips=[trip], savedPlaces=["munnar", "rohtang-tunnel"],
                deviceId=device * 32, mutationId=mutation * 32)


EMPTY = (200, dict(revision=0, trips=[], savedPlaces=[]))


class SyncTests(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.path = Path(directory.name) / "accounts.db"
        self.store = Accounts(self.path)
        self.password = b"another password"
        self.account = self.store.execute("/register", "alice", self.password, "")[1]
        self.token = self.account["token"]

    def sync(self, body=None, token=None, path="/sync"):
        if token is None:
            token = self.token
        content = json.dumps(body if body is not None else {}, ensure_ascii=False).encode()
        return self.store.authorized(path, f"Bearer {token}", content)

    def test_existing_accounts_only_database_upgrades_in_place(self):
        # Recreate the 1.0 schema using only this test's temporary account.
        with closing(sqlite3.connect(self.path)) as db, db:
            db.execute("DROP TABLE sessions")
            db.execute("DROP TABLE snapshots")
            db.execute("DROP TABLE receipts")
        self.store = Accounts(self.path)
        status, login = self.store.execute("/login", "alice", self.password, "")
        self.assertEqual(status, 200)
        self.assertEqual(login["accountId"], self.account["accountId"])
        self.assertEqual(self.sync(token=login["token"]), EMPTY)
        self.assertEqual(self.sync(snapshot(), login["token"]), (200, {"revision": 1}))
        status, reset = self.store.execute("/recover", "alice", b"changed password", self.account["recoveryCode"])
        self.assertEqual(status, 200)
        self.assertEqual(self.sync(token=login["token"]), DENIED)
        self.assertEqual(self.sync(token=reset["token"])[1]["trips"], snapshot()["trips"])

    def test_catalog_upgrade_preserves_existing_trips_bookmarks_and_receipts(self):
        legacy_ids = ["munnar", "rohtang-tunnel"]
        new_ids = ["da-lat", "hoi-an", "phu-quoc"]
        original = snapshot()
        custom_trip = original["trips"][0]
        original["trips"].extend(
            dict(custom_trip, id=digit * 32, placeId=place)
            for digit, place in zip("cd", legacy_ids)
        )
        with patch("orbit_auth.CATALOG", set(legacy_ids)):
            self.assertEqual(self.sync(original), (200, {"revision": 1}))

        # Reopen the existing database with the new catalog, as on a server restart.
        self.store = Accounts(self.path)
        status, second_device = self.store.execute("/login", "alice", self.password, "")
        self.assertEqual(status, 200)
        token = second_device["token"]
        self.assertEqual(second_device["accountId"], self.account["accountId"])
        self.assertEqual(self.sync(token=token), (200, dict(
            revision=1, trips=original["trips"], savedPlaces=legacy_ids,
        )))
        new_trips = [
            dict(custom_trip, id=digit * 32, placeId=place)
            for digit, place in zip("ef1", new_ids)
        ]
        mixed_trips = original["trips"] + new_trips
        combined = dict(snapshot(revision=1, device="e"), trips=mixed_trips, savedPlaces=legacy_ids + new_ids)
        self.assertEqual(self.sync(combined, token), (200, {"revision": 2}))
        self.assertEqual(self.sync(original), (200, {"revision": 1}))
        self.assertEqual(self.sync(), (200, dict(
            revision=2, trips=mixed_trips, savedPlaces=legacy_ids + new_ids,
        )))

        # Removing a bookmark only removes that bookmark, including for a retired destination.
        edited = dict(combined, revision=2, mutationId="b" * 32, savedPlaces=["rohtang-tunnel"] + new_ids)
        self.assertEqual(self.sync(edited, token), (200, {"revision": 3}))
        self.assertEqual(self.sync(edited, token), (200, {"revision": 3}))
        self.assertEqual(self.sync(), (200, dict(
            revision=3, trips=mixed_trips, savedPlaces=edited["savedPlaces"],
        )))

    def test_only_authorization_header_selects_an_account(self):
        other = self.store.execute("/register", "bob", self.password, "")[1]
        for auth in (None, "", self.token, "Basic " + self.token, "Bearer " + self.account["accountId"],
                     "Bearer " + self.token + "X", "Bearer " + "0" * 64):
            self.assertEqual(self.store.authorized("/sync", auth, b"{}"), DENIED)
        self.assertEqual(self.sync(dict(token=self.token), token="invalid"), DENIED)
        self.assertEqual(self.sync(dict(accountId=self.account["accountId"]), other["token"]), INVALID)
        record = snapshot()
        self.assertEqual(self.sync(record), (200, {"revision": 1}))
        self.assertEqual(self.sync(token=other["token"]), EMPTY)
        # Identical device and mutation IDs on another account must not share a receipt.
        self.assertEqual(self.sync(dict(record, trips=[]), other["token"]), (200, {"revision": 1}))
        self.assertEqual(self.sync()[1]["trips"], record["trips"])
        self.assertEqual(self.sync(token=other["token"])[1]["trips"], [])

    def test_reissue_logout_recovery_and_expiry(self):
        other = self.store.execute("/login", "alice", self.password, "")[1]["token"]
        replacement = self.store.execute("/reissue", "alice", self.password, "")[1]
        self.assertNotIn("token", replacement)
        self.assertEqual(self.sync(), EMPTY)
        self.assertEqual(self.sync(path="/logout"), (200, {}))
        self.assertEqual(self.sync(), DENIED)
        self.assertEqual(self.sync(snapshot(), other), (200, {"revision": 1}))
        status, reset = self.store.execute("/recover", "alice", b"a new password", replacement["recoveryCode"])
        self.assertEqual(status, 200)
        self.assertEqual(self.sync(token=other), DENIED)
        self.assertEqual(self.sync(token=reset["token"])[1]["trips"], snapshot()["trips"])
        with patch("orbit_auth.time.time", return_value=10**10):
            self.assertEqual(self.sync(token=reset["token"]), DENIED)

    def test_old_login_cannot_issue_a_session_after_password_reset(self):
        # Complete the reset between the login's read and session insertion.
        def reset_before_return(password, salt):
            with patch("orbit_auth.derive", derive):
                status, _ = self.store.execute("/recover", "alice", b"a new password", self.account["recoveryCode"])
                self.assertEqual(status, 200)
            return derive(password, salt)

        with patch("orbit_auth.derive", reset_before_return):
            self.assertEqual(self.store.execute("/login", "alice", self.password, ""), DENIED)

    def test_stale_write_and_lost_ack_after_restart(self):
        first = snapshot()
        self.assertEqual(self.sync(first), (200, {"revision": 1}))
        self.assertEqual(self.sync(snapshot(device="e"))[0], 409)
        second = dict(snapshot(revision=1, device="e"), trips=[], savedPlaces=[])
        self.assertEqual(self.sync(second), (200, {"revision": 2}))
        self.store = Accounts(self.path)
        self.assertEqual(self.sync(first), (200, {"revision": 1}))
        self.assertEqual(self.sync(dict(first, savedPlaces=[]))[0], 409)
        self.assertEqual(self.sync(), (200, {"revision": 2, "trips": [], "savedPlaces": []}))

    def test_concurrent_writers_and_duplicate_retries(self):
        barrier = Barrier(2, timeout=10)

        def write(body):
            barrier.wait()
            return self.sync(body)

        with ThreadPoolExecutor(max_workers=2) as pool:
            result = list(pool.map(write, [snapshot(), dict(snapshot(device="f"), trips=[])]))
            self.assertCountEqual([r[0] for r in result], [200, 409])
            next_push = snapshot(revision=1, mutation="b")
            retries = list(pool.map(write, [next_push, next_push]))
            self.assertEqual(retries, [(200, {"revision": 2})] * 2)
        self.assertEqual(self.sync()[1]["revision"], 2)

    def test_input_shape_limits_and_no_partial_writes(self):
        data = snapshot()
        trip = data["trips"][0]
        activity = trip["activities"][0]
        invalid = [
            [], {"revision": 1}, dict(data, revision=True), dict(data, revision=-1),
            dict(data, trips=[trip, trip]), dict(data, savedPlaces=["munnar", "munnar"]),
            dict(data, savedPlaces=["unknown"]), dict(data, savedPlaces=[{}]), dict(data, accountId="x"),
            dict(data, deviceId="not-an-id"), dict(data, mutationId=None),
        ]
        invalid_trips = [
            dict(trip, id="1"), dict(trip, placeId="local::"), dict(trip, placeId="n/a"),
            dict(trip, placeId="local:UTC:" + "🍵" * 41), dict(trip, placeId="local:UTC:Hello\nWorld"),
            dict(trip, startEpochDay=20005), dict(trip, startEpochDay=-999999999),
            dict(trip, activities=[activity, activity]), dict(trip, activities=[], extra="unexpected"),
        ]
        for field, value in (("epochDay", 19999), ("minuteOfDay", 1440), ("minuteOfDay", False),
                             ("id", []), ("title", " "), ("title", None)):
            invalid_trips.append(dict(trip, activities=[dict(activity, **{field: value})]))
        for bad in invalid + [dict(data, trips=[x]) for x in invalid_trips]:
            with self.subTest(bad=bad):
                self.assertEqual(self.sync(bad), INVALID)
        for body in (b"null", b"\xff", b"{", b" " * (2 * 1024 * 1024) + b"{}"):
            self.assertEqual(self.store.authorized("/sync", "Bearer " + self.token, body), INVALID)
        self.assertEqual(self.sync(data, path="/logout"), INVALID)
        self.assertEqual(self.sync(), EMPTY)
        large = dict(activity, title="a" * 160000)
        data["trips"].append(dict(trip, id="c" * 32, placeId="munnar", activities=[large]))
        data["trips"].append(dict(trip, id="a" * 32, placeId="local:+05%3A30:Visit: friends"))
        self.assertEqual(self.sync(data), (200, {"revision": 1}))
        self.assertEqual(self.sync()[1]["trips"], data["trips"])


if __name__ == "__main__":
    unittest.main()
