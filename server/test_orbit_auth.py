import json
import os
import tempfile
import unittest
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

from orbit_auth import Accounts, DENIED, RateLimits, bind_address, parse_body


def payload(username, password, **extras):
    return json.dumps(dict(username=username, password=password, **extras)).encode()


class AccountTests(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.path = Path(directory.name) / "accounts.db"
        self.store = Accounts(self.path)
        self.password = "dạo chơi phố cổ"

    def perform(self, path, name, password, **params):
        fields = parse_body(path, payload(name, password, **params))
        self.assertIsNotNone(fields)
        return self.store.execute(path, *fields)

    def register(self, username="Orbit_42"):
        status, data = self.perform("/register", username, self.password)
        self.assertEqual(status, 200)
        self.assertRegex(data["accountId"], r"^[a-f0-9]{32}$")
        self.assertRegex(data["recoveryCode"], r"^([A-F0-9]{8}-){3}[A-F0-9]{8}$")
        return data

    def test_login_and_restart(self):
        data = self.register()
        self.assertEqual(data["username"], "orbit_42")
        self.assertEqual(self.perform("/register", "orbit_42", "another password")[0], 409)
        self.store = Accounts(self.path)
        self.assertEqual(self.perform("/login", "orbit_42", self.password + "x"), DENIED)
        self.assertEqual(self.perform("/login", "unknown", self.password), DENIED)
        status, login = self.perform("/login", "orbit_42", self.password)
        self.assertEqual(status, 200)
        self.assertEqual(login, {"accountId": data["accountId"], "username": "orbit_42"})
        raw = self.path.read_bytes()
        self.assertNotIn(self.password.encode(), raw)
        self.assertNotIn(data["recoveryCode"].replace("-", "").encode(), raw)
        if os.name == "posix":
            self.assertEqual(self.path.stat().st_mode & 0o077, 0)

    def test_recovery_is_private_rotating_and_single_use(self):
        first, second = self.register("first"), self.register("second")
        self.assertNotEqual(first["accountId"], second["accountId"])
        code = first["recoveryCode"].lower().replace("-", "")
        new = "a new password"
        self.assertEqual(self.perform("/recover", "second", new, recoveryCode=code), DENIED)
        status, updated = self.perform("/recover", "first", new, recoveryCode=code)
        self.assertEqual(status, 200)
        self.assertEqual(first["accountId"], updated["accountId"])
        self.assertNotEqual(first["recoveryCode"], updated["recoveryCode"])
        self.assertEqual(self.perform("/recover", "first", self.password, recoveryCode=code), DENIED)
        self.assertEqual(self.perform("/login", "first", self.password), DENIED)
        self.assertEqual(self.perform("/login", "first", new)[0], 200)
        self.assertEqual(self.perform("/login", "second", self.password)[0], 200)

    def test_concurrent_registration_and_reset(self):
        def compete(path, **extras):
            def run(password):
                return self.perform(path, "race", password, **extras)
            with ThreadPoolExecutor(max_workers=2) as pool:
                return list(pool.map(run, ["password123", "password456"]))

        registered = compete("/register")
        self.assertCountEqual([status for status, _ in registered], [200, 409])
        original = next(data for status, data in registered if status == 200)
        reset = compete("/recover", recoveryCode=original["recoveryCode"])
        self.assertCountEqual([status for status, _ in reset], [200, 401])
        winning_password = "password123" if reset[0][0] == 200 else "password456"
        self.assertEqual(self.perform("/login", "race", winning_password)[0], 200)


class RequestTests(unittest.TestCase):
    def test_disallow_other_interfaces(self):
        self.assertEqual(bind_address("100.80.0.1"), "100.80.0.1")
        for value in ("", "0.0.0.0", "127.0.0.1", "10.0.0.1", "::", "example.org"):
            with self.assertRaises(ValueError):
                bind_address(value)

    def test_validate_before_password_work(self):
        for body in (b"[]", b"null", b"{}", b"\xff", b" " * 4100,
                     payload("xx", "very long password"), payload("abc", "a" * 129),
                     payload("a_b", 1234), payload("abc", "short"),
                     payload("abc", "a" * 10 + "\ud800"), payload("a@b", "a" * 15),
                     payload("abcd", "a" * 12, recoveryCode="extra")):
            self.assertIsNone(parse_body("/login", body))
        self.assertIsNone(parse_body("/recover", payload("valid", "a" * 12)))
        self.assertIsNotNone(parse_body("/login", payload("valid", "a" * 10)))
        self.assertIsNotNone(parse_body("/login", payload("valid", "😊" * 128)))

    def test_throttle_by_account_ip_and_time(self):
        limits = RateLimits()
        for i in range(10):
            self.assertTrue(limits.accept(str(i), "one", 10))
        self.assertFalse(limits.accept("other", "one", 11))
        for i in range(24):
            self.assertTrue(limits.accept("fixed", str(i), 12))
        self.assertFalse(limits.accept("fixed", "new", 13))
        self.assertTrue(limits.accept("fixed", "one", 73))


if __name__ == "__main__":
    unittest.main()
