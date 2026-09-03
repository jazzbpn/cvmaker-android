#!/usr/bin/env python3
"""Tabulate the top-10 Play results (title, short description) for the head keywords.

Stdlib only. Writes a Markdown table to stdout and a JSON cache next to it.

    python3 scripts/aso_competitors.py [--gl US] [--hl en_US] > docs/aso/competitors.md
"""
import argparse
import html
import json
import re
import sys
import time
import urllib.parse
import urllib.request
from pathlib import Path

UA = ("Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 "
      "(KHTML, like Gecko) Chrome/120.0 Safari/537.36")
KEYWORDS = ["resume builder", "cv maker", "resume maker app", "cv builder"]
DELAY = 1.5
OUT_JSON = Path(__file__).resolve().parent.parent / "docs/aso/competitors.json"


def get(url):
    req = urllib.request.Request(url, headers={"User-Agent": UA})
    with urllib.request.urlopen(req, timeout=30) as r:
        return r.read().decode("utf-8", "ignore")


def search(kw, gl, hl):
    h = get(f"https://play.google.com/store/search?q={urllib.parse.quote_plus(kw)}&c=apps&hl={hl}&gl={gl}")
    ids = re.findall(r"/store/apps/details\?id=([A-Za-z0-9_.]+)", h)
    return list(dict.fromkeys(ids))


def details(pkg, gl, hl):
    h = get(f"https://play.google.com/store/apps/details?id={pkg}&hl={hl}&gl={gl}")

    def first(*pats):
        for p in pats:
            m = re.search(p, h, re.S)
            if m:
                return html.unescape(m.group(1)).strip()
        return ""

    title = first(r'<h1[^>]*>(?:<span[^>]*>)?([^<]+)', r'<title[^>]*>([^<]*?) - Apps on Google Play')
    short = first(r'<meta name="description"[^>]*content="([^"]*)"',
                  r'<meta content="([^"]*)" name="description"',
                  r'<meta property="og:description" content="([^"]*)"')
    installs = first(r'>([0-9.,]+[KM]?\+)<')
    rating = first(r'aria-label="Rated ([0-9.]+) stars', r'([0-9]\.[0-9])<i class="google-material-icons[^>]*>star')
    cats = [c for c in dict.fromkeys(re.findall(r'href="/store/apps/category/([A-Z_]+)"', h)) if c != "FAMILY"]
    ads = "ads" if "Contains ads" in h else "no ads"
    return dict(pkg=pkg, title=title, tlen=len(title), short=short, slen=len(short),
                installs=installs, rating=rating, cat=", ".join(cats), ads=ads)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--gl", default="US")
    ap.add_argument("--hl", default="en_US")
    a = ap.parse_args()
    cache = {}
    for kw in KEYWORDS:
        ids = search(kw, a.gl, a.hl)[:10]
        time.sleep(DELAY)
        print(f"\n## `{kw}` ({a.gl})\n")
        print("| # | Package | Title | Len | Short description | Len | Installs | Rating | Category | Ads |")
        print("|---|---|---|---|---|---|---|---|---|---|")
        for i, pkg in enumerate(ids, 1):
            if pkg not in cache:
                try:
                    cache[pkg] = details(pkg, a.gl, a.hl)
                except Exception as e:
                    cache[pkg] = dict(pkg=pkg, title=f"ERR {e}", tlen=0, short="", slen=0,
                                      installs="", rating="", cat="", ads="")
                time.sleep(DELAY)
            d = cache[pkg]
            print(f"| {i} | `{pkg}` | {d['title']} | {d['tlen']} | {d['short']} | {d['slen']} | "
                  f"{d['installs']} | {d['rating']} | {d['cat']} | {d['ads']} |")
        sys.stdout.flush()
    OUT_JSON.parent.mkdir(parents=True, exist_ok=True)
    OUT_JSON.write_text(json.dumps(cache, indent=1, ensure_ascii=False))


if __name__ == "__main__":
    main()
