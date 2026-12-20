# Orbit accounts

This service verifies a username, password and single-use recovery code. The client keeps itineraries and preferences on the phone. The service stores no trips, returns no bearer tokens and provides no remote data access. Account IDs identify local profiles and must never authorize an API call.

## Run privately

Use a dedicated account with Python 3.14, Twisted Web and PyOpenSSL. Provision an existing PEM certificate chain valid for the client's endpoint and a matching private key. Keep the key and database outside the repository. Restrict the database directory to its owner (0700), protect its backups and set file permissions to 0600. The server only binds to the chosen Tailscale IPv4 address on TCP 18443. Limit access to intended devices in the tailnet policy.

```sh
umask 077
export ORBIT_BIND="$(tailscale ip -4)"
export ORBIT_CERT="$HOME/.config/orbit/chain.pem"
export ORBIT_KEY="$HOME/.config/orbit/server.key"
export ORBIT_DB="$HOME/.local/share/orbit/accounts.db"
python3 server/orbit_auth.py
```

Run `python3 -B -m unittest discover -s server -v` from the checkout to exercise account logic using temporary databases. Verify HTTPS separately with the client trust chain and `GET /health` before using a new deployment.

## Client contract

Send fixed-length JSON requests up to 4 KiB over HTTPS. Choose a username of 3–30 ASCII letters, digits or underscores and a password of 10–128 Unicode characters. Usernames are case-insensitive.

| Route | JSON input | Successful response |
| --- | --- | --- |
| POST /register | username, password | accountId, username, recoveryCode |
| POST /login | username, password | accountId, username |
| POST /recover | username, recoveryCode, password (new) | accountId, username, recoveryCode (new) |
| GET /health | None | status = ok |

Store the one-time recovery code privately when shown. Resetting a password immediately replaces the code. If a request loses its response after a write, try signing in before repeating it. The service cannot retrieve the original code or recover an account without the code.

Invalid requests return 400, incorrect credentials or codes 401, duplicate registrations 409 and throttling 429. Wait one minute after throttling. Check service health after a 503. Rate limits are per process and reset on restart.
