#!/usr/bin/env python3
"""Report where the app ranks on Google Play for the target keyword cluster.

Scrapes the public search page per country and locates our package in the
result order. Stdlib only. Polite 1.5s gap between requests.

    python3 scripts/aso_rank_check.py                 # all keywords, all locales
    python3 scripts/aso_rank_check.py --locale US     # one country
    python3 scripts/aso_rank_check.py --log           # also append docs/aso/rank_history.jsonl
"""
from __future__ import annotations

import argparse
import json
import re
import sys
import time
import urllib.parse
import urllib.request
from datetime import date
from pathlib import Path

PACKAGE = "com.mobotechnology.cvmaker"
UA = ("Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 "
      "(KHTML, like Gecko) Chrome/120.0 Safari/537.36")
DELAY_S = 1.5
NOT_FOUND = 999  # deeper than Play renders

# gl (country) -> hl (language). Each is a separate Play index.
LOCALES = {
    "US": "en_US", "GB": "en_GB", "IN": "en_IN",
    "ZA": "en_ZA", "AU": "en_AU", "CA": "en_CA",
}

KEYWORDS = [
    # tier 1 — head terms
    "resume builder", "cv maker", "resume maker", "cv builder", "resume app",
    # tier 2 — app-intent variants
    "resume builder app", "cv maker app", "resume maker app", "cv builder app",
    "make resume", "create resume", "resume creator", "cv creator", "curriculum vitae",
    # tier 3 — modifiers and adjacent intent
    "free resume builder", "free cv maker", "resume template", "cover letter",
    "biodata maker", "resume pdf",
]


def fetch_rank(keyword: str, gl: str, hl: str) -> tuple[int, list[str]]:
    q = urllib.parse.quote_plus(keyword)
    url = f"https://play.google.com/store/search?q={q}&c=apps&hl={hl}&gl={gl}"
    req = urllib.request.Request(url, headers={"User-Agent": UA})
    with urllib.request.urlopen(req, timeout=30) as r:
        html = r.read().decode("utf-8", "ignore")
    ids = re.findall(r"/store/apps/details\?id=([A-Za-z0-9_.]+)", html)
    ordered = list(dict.fromkeys(ids))
    rank = ordered.index(PACKAGE) + 1 if PACKAGE in ordered else NOT_FOUND
    return rank, ordered[:3]


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--locale", choices=LOCALES, help="single country code")
    ap.add_argument("--log", action="store_true", help="append to docs/aso/rank_history.jsonl")
    args = ap.parse_args()

    locales = {args.locale: LOCALES[args.locale]} if args.locale else LOCALES
    today = date.today().isoformat()
    rows: list[dict] = []

    head = f"{'keyword':<32}" + "".join(f"{gl:>6}" for gl in locales)
    print(head); print("-" * len(head))
    for kw in KEYWORDS:
        line = f"{kw:<32}"
        for gl, hl in locales.items():
            try:
                rank, top3 = fetch_rank(kw, gl, hl)
            except Exception as e:  # network blip: keep going, mark it
                rank, top3 = -1, []
                print(f"  ! {kw} [{gl}]: {e}", file=sys.stderr)
            cell = "err" if rank == -1 else ("-" if rank == NOT_FOUND else str(rank))
            line += f"{cell:>6}"
            rows.append({"date": today, "keyword": kw, "gl": gl, "rank": rank, "top3": top3})
            time.sleep(DELAY_S)
        print(line, flush=True)

    found = [r for r in rows if 0 < r["rank"] < NOT_FOUND]
    print(f"\nranked in {len(found)}/{len(rows)} keyword×locale cells; "
          f"best = {min((r['rank'] for r in found), default='none')}")

    if args.log:
        out = Path(__file__).resolve().parent.parent / "docs/aso/rank_history.jsonl"
        out.parent.mkdir(parents=True, exist_ok=True)
        with out.open("a") as f:
            for r in rows:
                f.write(json.dumps(r) + "\n")
        print(f"appended {len(rows)} rows -> {out.relative_to(out.parents[2])}")


if __name__ == "__main__":
    main()
