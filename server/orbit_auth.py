"""Private Orbit accounts and authenticated itinerary sync."""

import hashlib
import hmac
import ipaddress
import json
import os
import re
import secrets
import sqlite3
import stat
import time
import uuid
from contextlib import closing
from pathlib import Path

TAILNET = ipaddress.IPv4Network("100.64.0.0/10")
PORT = 18443
MAX_BODY = 4096
MAX_WORKERS = 4
POST_PATHS = ("/register", "/login", "/recover", "/reissue")
INVALID = (400, {"error": "invalid_request"})
DENIED = (401, {"error": "invalid_credentials"})
BUSY = (429, {"error": "try_later"})


def bind_address(value):
    address = ipaddress.IPv4Address(value)
    if address not in TAILNET:
        raise ValueError("ORBIT_BIND must be the server's Tailscale IPv4 address")
    return str(address)


def parse_body(path, body):
    if path not in POST_PATHS or len(body) > MAX_BODY:
        return None
    try:
        data = json.loads(body.decode("utf-8"))
        required = {"username", "password"}
        if path == "/recover":
            required.add("recoveryCode")
        if not isinstance(data, dict) or data.keys() != required:
            return None
        if not all(isinstance(v, str) for v in data.values()):
            return None
        username = data["username"].strip()
        if not re.fullmatch(r"[a-zA-Z0-9_]{3,30}", username):
            return None
        password = data["password"]
        if not 10 <= len(password) <= 128:
            return None
        return username.lower(), password.encode("utf-8"), data.get("recoveryCode", "")
    except (ValueError, RecursionError):
        return None


def derive(password, salt):
    return hashlib.scrypt(password, salt=salt, n=32768, r=8, p=3, maxmem=64 << 20, dklen=32)


def code_digest(code):
    return hashlib.sha256(code.encode("ascii")).digest()


def new_code():
    return secrets.token_hex(16).upper()


def new_credentials(password):
    salt = secrets.token_bytes(16)
    return salt, derive(password, salt), new_code()


SYNC_PATHS = ("/sync", "/logout")
MAX_SYNC_BODY = 2 * 1024 * 1024
SESSION_SECONDS = 30 * 24 * 60 * 60
# Keep the retired India codes valid for trips and bookmarks stored by earlier releases.
CATALOG = {"da-lat", "hoi-an", "phu-quoc", "munnar", "rohtang-tunnel"}
STALE = (409, {"error": "revision_conflict"})


def valid_id(value):
    return isinstance(value, str) and re.fullmatch(r"[a-f0-9]{32}", value) is not None


def valid_place(value):
    if not isinstance(value, str):
        return False
    if value in CATALOG:
        return True
    parts = value.split(":", 2)
    if len(parts) != 3 or parts[0] != "local":
        return False
    zone, title = parts[1:]
    # Android owns the time zone database. Allow IANA names and encoded fixed offsets.
    return (len(zone) <= 96 and re.fullmatch(r"[A-Za-z0-9_+.-]+(?:/[A-Za-z0-9_+.-]+)*|"
                                            r"(?:UTC|GMT|UT)?[+-]\d\d%3A[0-5]\d(?:%3A[0-5]\d)?", zone)
            and title and title == title.strip() and len(title.encode("utf-16-le")) <= 160
            and not re.search(r"[\x00-\x1f\x7f-\x9f]", title))


def valid_trip(trip):
    if not isinstance(trip, dict) or trip.keys() != {"id", "placeId", "startEpochDay", "endEpochDay", "activities"}:
        return False
    start, end = trip["startEpochDay"], trip["endEpochDay"]
    if not (valid_id(trip["id"]) and valid_place(trip["placeId"]) and isinstance(trip["activities"], list)
            and type(start) is int and type(end) is int and -719162 <= start <= end <= 2932896):
        return False
    seen = set()
    for stop in trip["activities"]:
        if not isinstance(stop, dict) or stop.keys() != {"id", "epochDay", "minuteOfDay", "title"}:
            return False
        key, title = stop["id"], stop["title"]
        day, minute = stop["epochDay"], stop["minuteOfDay"]
        if not (isinstance(key, str) and key.strip() and len(key) <= 128 and key not in seen
                and isinstance(title, str) and title.strip() and type(day) is int and start <= day <= end
                and type(minute) is int and 0 <= minute < 1440):
            return False
        seen.add(key)
    return True


def valid_snapshot(data):
    if data.keys() != {"revision", "trips", "savedPlaces", "deviceId", "mutationId"}:
        return False
    saved, trips = data["savedPlaces"], data["trips"]
    return (type(data["revision"]) is int and 0 <= data["revision"] < 2**63 - 1
            and valid_id(data["deviceId"]) and valid_id(data["mutationId"])
            and isinstance(saved, list) and all(isinstance(p, str) and p in CATALOG for p in saved)
            and len(set(saved)) == len(saved)
            and isinstance(trips, list) and all(valid_trip(trip) for trip in trips)
            and len({trip["id"] for trip in trips}) == len(trips))


def bearer_digest(header):
    match = re.fullmatch(r"(?i:Bearer) ([a-f0-9]{64})", header or "")
    return code_digest(match[1]) if match else None


def issue_session(db, account_id, verifier):
    token = secrets.token_hex(32)
    now = int(time.time())
    db.execute("DELETE FROM sessions WHERE expires_at <= ?", (now,))
    # A concurrent password reset may have completed during the password check.
    created = db.execute(
        "INSERT INTO sessions (digest, account_id, expires_at) "
        "SELECT ?, account_id, ? FROM accounts WHERE account_id=? AND verifier=?",
        (code_digest(token), now + SESSION_SECONDS, account_id, verifier),
    )
    return token if created.rowcount == 1 else None


class Accounts:
    def __init__(self, path):
        self.path = Path(path)
        if not self.path.is_absolute():
            raise ValueError("ORBIT_DB must be an absolute path")
        self.path.parent.mkdir(mode=0o700, parents=True, exist_ok=True)
        self._check_private(self.path.parent.lstat(), stat.S_ISDIR)
        fd = os.open(self.path, os.O_CREAT | os.O_RDWR | getattr(os, "O_NOFOLLOW", 0), 0o600)
        try:
            self._check_private(os.fstat(fd), stat.S_ISREG)
        finally:
            os.close(fd)
        with closing(sqlite3.connect(self.path)) as db, db:
            db.execute("""
                CREATE TABLE IF NOT EXISTS accounts (
                    username TEXT PRIMARY KEY NOT NULL,
                    account_id TEXT UNIQUE NOT NULL,
                    salt BLOB NOT NULL,
                    verifier BLOB NOT NULL,
                    recovery BLOB NOT NULL
                )
            """)
            db.execute("""
                CREATE TABLE IF NOT EXISTS sessions (
                    digest BLOB PRIMARY KEY NOT NULL,
                    account_id TEXT NOT NULL,
                    expires_at INTEGER NOT NULL
                )
            """)
            db.execute("""
                CREATE TABLE IF NOT EXISTS snapshots (
                    account_id TEXT PRIMARY KEY NOT NULL,
                    revision INTEGER NOT NULL,
                    document TEXT NOT NULL
                )
            """)
            db.execute("""
                CREATE TABLE IF NOT EXISTS receipts (
                    account_id TEXT NOT NULL,
                    device_id TEXT NOT NULL,
                    mutation_id TEXT NOT NULL,
                    revision INTEGER NOT NULL,
                    document_digest BLOB NOT NULL,
                    PRIMARY KEY (account_id, device_id)
                )
            """)

    @staticmethod
    def _check_private(info, expected_type):
        if not expected_type(info.st_mode):
            raise ValueError("Invalid database path")
        if os.name == "posix" and (info.st_uid != os.getuid() or info.st_mode & 0o077):
            raise PermissionError("Use a private database directory (0700) and file (0600)")

    def execute(self, path, username, password, recovery):
        with closing(sqlite3.connect(self.path)) as db, db:
            if path == "/register":
                account_id = uuid.uuid4().hex
                salt, verifier, code = new_credentials(password)
                created = db.execute(
                    "INSERT INTO accounts (username, account_id, salt, verifier, recovery) "
                    "VALUES (?, ?, ?, ?, ?) ON CONFLICT(username) DO NOTHING",
                    (username, account_id, salt, verifier, code_digest(code)),
                )
                if created.rowcount != 1:
                    return 409, {"error": "username_taken"}
            else:
                row = db.execute(
                    "SELECT account_id, salt, verifier, recovery FROM accounts WHERE username=?",
                    (username,),
                ).fetchone()
                if path in ("/login", "/reissue"):
                    verifier = derive(password, row[1] if row else bytes(16))
                    if not row or not hmac.compare_digest(verifier, row[2]):
                        return DENIED
                    account_id = row[0]
                    if path == "/login":
                        token = issue_session(db, account_id, verifier)
                        if token is None:
                            return DENIED
                        return 200, {"accountId": account_id, "username": username, "token": token}
                    code = new_code()
                    changed = db.execute(
                        "UPDATE accounts SET recovery=? WHERE username=? AND verifier=? AND recovery=?",
                        (code_digest(code), username, verifier, row[3]),
                    )
                elif path == "/recover":
                    raw = recovery.strip().replace("-", "")
                    if not re.fullmatch(r"[0-9A-Fa-f]{32}", raw):
                        return DENIED
                    old = code_digest(raw.upper())
                    if not row or not hmac.compare_digest(old, row[3]):
                        return DENIED
                    account_id = row[0]
                    salt, verifier, code = new_credentials(password)
                    changed = db.execute(
                        "UPDATE accounts SET salt=?, verifier=?, recovery=? WHERE username=? AND recovery=?",
                        (salt, verifier, code_digest(code), username, old),
                    )
                else:
                    return INVALID
                # Only one concurrent request may rotate a given recovery code.
                if changed.rowcount != 1:
                    return DENIED
            grouped = "-".join(code[i:i + 8] for i in range(0, 32, 8))
            result = {"accountId": account_id, "username": username, "recoveryCode": grouped}
            if path != "/reissue":
                if path == "/recover":
                    db.execute("DELETE FROM sessions WHERE account_id=?", (account_id,))
                result["token"] = issue_session(db, account_id, verifier)
                if result["token"] is None:
                    raise RuntimeError("Session issuance failed")
            return 200, result

    def authorized(self, path, authorization, body):
        digest = bearer_digest(authorization)
        if not digest:
            return DENIED
        if path not in SYNC_PATHS or len(body) > (MAX_SYNC_BODY if path == "/sync" else MAX_BODY):
            return INVALID
        try:
            data = json.loads(body.decode("utf-8"))
            if not isinstance(data, dict) or (data and (path != "/sync" or not valid_snapshot(data))):
                return INVALID
            if data:
                document = json.dumps({"trips": data["trips"], "savedPlaces": data["savedPlaces"]},
                                      ensure_ascii=False, separators=(",", ":"), sort_keys=True)
                document_digest = hashlib.sha256(document.encode("utf-8")).digest()
        except (ValueError, RecursionError):
            return INVALID

        with closing(sqlite3.connect(self.path)) as db, db:
            # Serialize mutations with logout and reset. Authorize and compare revisions
            # inside the same transaction, including when replaying a lost response.
            db.execute("BEGIN IMMEDIATE" if data or path == "/logout" else "BEGIN")
            user = db.execute("SELECT account_id FROM sessions WHERE digest=? AND expires_at>?",
                              (digest, int(time.time()))).fetchone()
            if not user:
                return DENIED
            account_id = user[0]
            if path == "/logout":
                db.execute("DELETE FROM sessions WHERE digest=?", (digest,))
                return 200, {}
            if not data:
                row = db.execute("SELECT revision, document FROM snapshots WHERE account_id=?", user).fetchone()
                if not row:
                    return 200, {"revision": 0, "trips": [], "savedPlaces": []}
                return 200, {"revision": row[0], **json.loads(row[1])}

            revision = data["revision"] + 1
            receipt = db.execute(
                "SELECT mutation_id, revision, document_digest FROM receipts WHERE account_id=? AND device_id=?",
                (account_id, data["deviceId"]),
            ).fetchone()
            if receipt and receipt[0] == data["mutationId"]:
                if receipt[1] != revision or receipt[2] != document_digest:
                    return STALE
                return 200, {"revision": revision}
            current = db.execute("SELECT revision FROM snapshots WHERE account_id=?", user).fetchone()
            if data["revision"] != (current[0] if current else 0):
                return STALE
            db.execute(
                "INSERT INTO snapshots (account_id, revision, document) VALUES (?, ?, ?) "
                "ON CONFLICT(account_id) DO UPDATE SET revision=excluded.revision, document=excluded.document",
                (account_id, revision, document),
            )
            db.execute(
                "INSERT OR REPLACE INTO receipts (account_id, device_id, mutation_id, revision, document_digest) "
                "VALUES (?, ?, ?, ?, ?)",
                (account_id, data["deviceId"], data["mutationId"], revision, document_digest),
            )
            return 200, {"revision": revision}


class RateLimits:
    """Called on the reactor thread. Cap the number of tracked keys as well as attempts."""
    def __init__(self, total=120, by_address=24, by_user=10):
        self.total, self.by_address, self.by_user = total, by_address, by_user
        self.attempts = []

    def accept(self, address, username, now):
        self.attempts = [item for item in self.attempts if item[0] > now - 60]
        if (len(self.attempts) >= self.total or
                sum(ip == address for _, ip, _ in self.attempts) >= self.by_address or
                sum(user == username for _, _, user in self.attempts) >= self.by_user):
            return False
        self.attempts.append((now, address, username))
        return True


def serve():
    from OpenSSL import SSL
    from twisted.internet import reactor, ssl, threads
    from twisted.web import resource, server

    os.umask(0o077)
    host = bind_address(os.environ["ORBIT_BIND"])
    context = ssl.DefaultOpenSSLContextFactory(
        os.environ["ORBIT_KEY"], os.environ["ORBIT_CERT"], sslmethod=SSL.TLS_SERVER_METHOD,
    )
    tls = context.getContext()
    tls.set_min_proto_version(SSL.TLS1_2_VERSION)
    tls.use_certificate_chain_file(os.environ["ORBIT_CERT"])
    tls.check_privatekey()
    accounts = Accounts(os.environ["ORBIT_DB"])
    limits = RateLimits()
    sync_limits = RateLimits(total=480, by_address=120, by_user=120)

    class Request(server.Request):
        def gotLength(self, length):
            # The HTTP channel enforces the wire length. Keep permitted bodies in
            # memory and enforce the smaller per-route limit once the path is known.
            self.rejected = length is None or length > MAX_SYNC_BODY
            super().gotLength(0)
            if self.rejected:
                self.transport.abortConnection()

        def handleContentChunk(self, data):
            if not self.rejected:
                super().handleContentChunk(data)

    class Site(server.Site):
        def log(self, request):
            pass  # Disable request logs, including paths and source addresses.

        def buildProtocol(self, addr):
            if ipaddress.ip_address(addr.host) in TAILNET:
                return super().buildProtocol(addr)
            return None

    class Api(resource.Resource):
        isLeaf = True
        active = 0

        def render(self, request):
            request.setHeader(b"content-type", b"application/json")
            request.setHeader(b"cache-control", b"no-store")

            def reply(result):
                status, data = result
                request.setResponseCode(status)
                if status == 429:
                    request.setHeader(b"retry-after", b"60")
                return json.dumps(data, ensure_ascii=False, separators=(",", ":")).encode("utf-8")

            if request.rejected:
                return reply(INVALID)
            if request.path == b"/health" and request.method == b"GET":
                return reply((200, {"status": "ok"}))
            path = request.path.decode("ascii", errors="replace")
            if request.method != b"POST" or path not in POST_PATHS + SYNC_PATHS:
                return reply((404, {"error": "not_found"}))
            media_type = (request.getHeader("content-type") or "").split(";")[0].strip()
            if media_type.lower() != "application/json":
                return reply(INVALID)
            if self.active >= MAX_WORKERS:
                return reply(BUSY)
            address = request.getClientAddress().host
            now = time.monotonic()
            if path in SYNC_PATHS:
                auth = request.getHeader("authorization")
                digest = bearer_digest(auth)
                if not digest:
                    return reply(DENIED)
                if not sync_limits.accept(address, digest, now):
                    return reply(BUSY)
                size = MAX_SYNC_BODY if path == "/sync" else MAX_BODY
                handler, fields = accounts.authorized, (auth, request.content.read(size + 1))
            else:
                fields = parse_body(path, request.content.read(MAX_BODY + 1))
                if fields is None:
                    return reply(INVALID)
                if not limits.accept(address, fields[0], now):
                    return reply(BUSY)
                handler = accounts.execute

            def complete(result):
                self.active -= 1
                if not request.finished and request.channel is not None:
                    request.write(reply(result))
                    request.finish()

            self.active += 1
            task = threads.deferToThread(handler, path, *fields)
            task.addCallbacks(complete, lambda _: complete((503, {"error": "unavailable"})))
            return server.NOT_DONE_YET

    site = Site(Api(), requestFactory=Request, timeout=15)
    site.displayTracebacks = False
    reactor.suggestThreadPoolSize(MAX_WORKERS)
    reactor.listenSSL(PORT, site, context, interface=host, backlog=32)
    reactor.run()


if __name__ == "__main__":
    serve()
