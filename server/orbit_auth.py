"""Private Orbit identity service. Only credential verifiers live on this host."""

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
                        return 200, {"accountId": account_id, "username": username}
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
            return 200, {"accountId": account_id, "username": username, "recoveryCode": grouped}


class RateLimits:
    """Called on the reactor thread. Cap the number of tracked keys as well as attempts."""
    def __init__(self):
        self.attempts = []

    def accept(self, address, username, now):
        self.attempts = [item for item in self.attempts if item[0] > now - 60]
        if (len(self.attempts) >= 120 or
                sum(ip == address for _, ip, _ in self.attempts) >= 24 or
                sum(user == username for _, _, user in self.attempts) >= 10):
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

    class Request(server.Request):
        def gotLength(self, length):
            # Reject chunked/oversized requests before Twisted can spool secrets to a file.
            self.rejected = length is None or length > MAX_BODY
            super().gotLength(0 if self.rejected else length)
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
                return json.dumps(data).encode("utf-8")

            if request.rejected:
                return reply(INVALID)
            if request.path == b"/health" and request.method == b"GET":
                return reply((200, {"status": "ok"}))
            path = request.path.decode("ascii", errors="replace")
            if request.method != b"POST" or path not in POST_PATHS:
                return reply((404, {"error": "not_found"}))
            media_type = (request.getHeader("content-type") or "").split(";")[0].strip()
            if media_type.lower() != "application/json":
                return reply(INVALID)
            fields = parse_body(path, request.content.read(MAX_BODY + 1))
            if fields is None:
                return reply(INVALID)
            if self.active >= MAX_WORKERS or not limits.accept(request.getClientAddress().host, fields[0], time.monotonic()):
                return reply(BUSY)

            def complete(result):
                self.active -= 1
                if not request.finished and request.channel is not None:
                    request.write(reply(result))
                    request.finish()

            self.active += 1
            task = threads.deferToThread(accounts.execute, path, *fields)
            task.addCallbacks(complete, lambda _: complete((503, {"error": "unavailable"})))
            return server.NOT_DONE_YET

    site = Site(Api(), requestFactory=Request, timeout=15)
    site.displayTracebacks = False
    reactor.suggestThreadPoolSize(MAX_WORKERS)
    reactor.listenSSL(PORT, site, context, interface=host, backlog=32)
    reactor.run()


if __name__ == "__main__":
    serve()
