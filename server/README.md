# Orbit accounts and trip sync

This service runs on the private Tailscale network. It keeps password verifiers, single-use recovery code digests and session digests. Each account can store one current snapshot of its trips, activities and saved catalog places. Guest data and phone preferences stay on the device.

## Run privately

Use a dedicated account with Python 3.14, Twisted Web and PyOpenSSL. Provision a PEM certificate chain valid for the Android client endpoint and a matching private key. Keep the key and database outside the repository. The SQLite file contains readable travel details. Restrict the database directory to its owner (0700), keep the file private (0600) and protect backups accordingly. Limit access to intended devices in the tailnet policy.

```sh
umask 077
export ORBIT_BIND="$(tailscale ip -4)"
export ORBIT_CERT="$HOME/.config/orbit/chain.pem"
export ORBIT_KEY="$HOME/.config/orbit/server.key"
export ORBIT_DB="$HOME/.local/share/orbit/accounts.db"
python3 server/orbit_auth.py
```

The service listens on TCP 18443 at the configured Tailscale IPv4 address. Verify the certificate from the client network and check `GET /health` for HTTP 200. Test registration and sync against an isolated database before serving live users.

Before upgrading from the original account service, take a consistent private backup of the existing SQLite file. Use the same `ORBIT_DB` path. Startup creates the sessions, snapshots and receipts tables alongside existing accounts. Accounts retain their IDs, passwords and recovery codes. Older Android clients can still authenticate. Their local trips first reach the server when an updated client syncs that profile.

The server accepts the Vietnam catalog codes `da-lat`, `hoi-an`, and `phu-quoc`. Previously saved trips and bookmarks using `munnar` or `rohtang-tunnel` remain valid. Update Orbit on each device before syncing trips or bookmarks for Vietnam. An older version that does not recognize those codes cannot apply a snapshot containing them.

Run `python3 -B -m unittest discover -s server -v` from the checkout. Tests use temporary databases and require only the Python standard library.

## Sessions and recovery

Send fixed-length UTF-8 JSON requests over HTTPS. The limit is 4 KiB per request except for `/sync`, which allows 2 MiB. Usernames contain 3–30 ASCII letters, digits or underscores and are case-insensitive. Passwords contain 10–128 Unicode characters.

| Route | JSON input | Successful response |
| --- | --- | --- |
| POST /register | username, password | accountId, username, recoveryCode, token |
| POST /login | username, password | accountId, username, token |
| POST /reissue | username, password (current) | accountId, username, recoveryCode |
| POST /recover | username, recoveryCode, password (new) | accountId, username, recoveryCode, token |
| POST /logout | `{}` with bearer token | `{}` |
| POST /sync | `{}` with bearer token | revision, trips, savedPlaces |
| POST /sync | Full snapshot with bearer token | revision |
| GET /health | None | status = ok |

Send the session token only in the `Authorization: Bearer <token>` header. A session expires after 30 days. The server derives the account from the token digest. Never put credentials, codes or travel data in URLs or logs. A successful logout revokes the presented session. Password reset revokes all earlier sessions for that account and returns a new token.

Store the recovery code privately when shown. If you lose it and still know your password, use `/reissue` to replace it. Reissuing leaves existing sessions intact. Reissuing a code or resetting the password immediately invalidates the old code. After a lost response, try signing in before requesting a replacement. Losing both the password and recovery code prevents account recovery.

## Sync protocol

1. Pull with `POST /sync` and `{}`. New accounts start at revision 0 with two empty arrays.
2. Reconcile the returned snapshot with local changes. Persist the outgoing mutation before sending it. Send the complete resulting snapshot with the revision just read. A trip or saved place missing from an accepted replacement is removed.
3. On HTTP 200, record the returned revision and the exact snapshot sent. Preserve any local edits made during the request.
4. If the response is lost, retry the identical mutation before sending a new one from that device. Each account retains the latest receipt per device. A retry of that write returns its original revision, even if another device has since changed the data. Pull again to catch up.
5. On HTTP 409, pull the current data and reconcile again before submitting a new mutation. Keep unsynced edits on the phone while offline.

Example replacement for a new account

```json
{
  "revision": 0,
  "deviceId": "11111111111111111111111111111111",
  "mutationId": "22222222222222222222222222222222",
  "trips": [{
    "id": "33333333333333333333333333333333",
    "placeId": "local:Asia/Ho_Chi_Minh:Đà Lạt",
    "startEpochDay": 21000,
    "endEpochDay": 21002,
    "activities": [{
      "id": "tea-garden",
      "title": "Visit the tea garden",
      "epochDay": 21001,
      "minuteOfDay": 540
    }]
  }],
  "savedPlaces": ["munnar"]
}
```

Use 32 lowercase hexadecimal characters for each unique trip ID, device ID and mutation ID. Activity IDs are unique within a trip and contain 1–128 characters. Dates use epoch days within years 1–9999. Activity dates must fall within the inclusive trip dates and minutes range from 0 to 1439. Catalog place IDs are `munnar` and `rohtang-tunnel`. Custom trips use `local:<zone>:<name>` with colons in the zone escaped as `%3A`. The name may contain up to 80 UTF-16 code units. Only catalog IDs belong in `savedPlaces`.

## Errors

Invalid requests return 400 and invalid or expired credentials return 401. Duplicate registrations and stale revisions return 409. HTTP 429 asks the client to wait one minute. Sync and logout share limits of 120 requests per minute per IP and session and 480 per minute across the process. Authentication has separate limits. After an HTTP 503 or a connection loss, preserve pending mutations and retry with backoff.
