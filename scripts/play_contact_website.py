#!/usr/bin/env python3
"""Set the Play Console "Store listing contact details -> Website" field.

Uses the same service-account key as fastlane (fastlane/google-play-key.json)
and the Google Play Developer API (edits.details.patch). Standard library only;
RS256 signing is done with the system `openssl` binary.

Usage:
    python3 scripts/play_contact_website.py                 # apply
    python3 scripts/play_contact_website.py --dry-run       # show current details, change nothing
    python3 scripts/play_contact_website.py --url https://example.com
"""
import argparse
import base64
import json
import os
import subprocess
import sys
import tempfile
import time
import urllib.error
import urllib.parse
import urllib.request

PACKAGE = "com.mobotechnology.cvmaker"
DEFAULT_URL = "https://cv-maker-7077c.web.app"
SCOPE = "https://www.googleapis.com/auth/androidpublisher"
API = "https://androidpublisher.googleapis.com/androidpublisher/v3/applications/" + PACKAGE
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
KEY_FILE = os.path.join(ROOT, "fastlane", "google-play-key.json")


def b64url(data: bytes) -> str:
    return base64.urlsafe_b64encode(data).rstrip(b"=").decode()


def access_token(key: dict) -> str:
    now = int(time.time())
    header = b64url(json.dumps({"alg": "RS256", "typ": "JWT"}).encode())
    claims = b64url(json.dumps({
        "iss": key["client_email"],
        "scope": SCOPE,
        "aud": key["token_uri"],
        "iat": now,
        "exp": now + 600,
    }).encode())
    signing_input = f"{header}.{claims}".encode()
    with tempfile.NamedTemporaryFile("w", suffix=".pem", delete=False) as pem:
        pem.write(key["private_key"])
        pem_path = pem.name
    try:
        sig = subprocess.run(
            ["openssl", "dgst", "-sha256", "-sign", pem_path],
            input=signing_input, capture_output=True, check=True,
        ).stdout
    finally:
        os.unlink(pem_path)
    assertion = f"{header}.{claims}.{b64url(sig)}"
    body = urllib.parse.urlencode({
        "grant_type": "urn:ietf:params:oauth:grant-type:jwt-bearer",
        "assertion": assertion,
    }).encode()
    req = urllib.request.Request(key["token_uri"], data=body, method="POST")
    with urllib.request.urlopen(req) as resp:
        return json.load(resp)["access_token"]


def call(token: str, method: str, path: str, payload=None):
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(API + path, data=data, method=method)
    req.add_header("Authorization", f"Bearer {token}")
    if data is not None:
        req.add_header("Content-Type", "application/json")
    try:
        with urllib.request.urlopen(req) as resp:
            raw = resp.read()
            return json.loads(raw) if raw else {}
    except urllib.error.HTTPError as e:
        sys.exit(f"{method} {path} -> HTTP {e.code}: {e.read().decode()}")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--url", default=DEFAULT_URL)
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args()

    with open(KEY_FILE) as f:
        key = json.load(f)
    token = access_token(key)

    edit = call(token, "POST", "/edits", {})
    edit_id = edit["id"]
    print(f"edit opened: {edit_id}")

    before = call(token, "GET", f"/edits/{edit_id}/details")
    print("current details:")
    print(json.dumps(before, indent=2))

    if args.dry_run or before.get("contactWebsite") == args.url:
        call(token, "DELETE", f"/edits/{edit_id}")
        print("dry run or already set; edit discarded, nothing changed.")
        return

    after = call(token, "PATCH", f"/edits/{edit_id}/details", {"contactWebsite": args.url})
    print("patched details:")
    print(json.dumps(after, indent=2))

    call(token, "POST", f"/edits/{edit_id}:commit", {})
    print(f"committed. Website is now {after.get('contactWebsite')}")


if __name__ == "__main__":
    main()
