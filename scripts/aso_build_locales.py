#!/usr/bin/env python3
"""Generate the non-US English Play listings from the en-US source and validate every locale.

Play indexes each English locale separately, so every locale gets its own
30/80-char title and short description. en-US is the single source of truth for
the long description; the other English locales get a locale-specific opening
line and share the rest, so copy cannot drift between them. Non-English locales
are authored directly under metadata/android/<locale>/ and are only validated.

    python3 scripts/aso_build_locales.py
"""
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parent.parent / "fastlane/metadata/android"
SRC = ROOT / "en-US"
LIMITS = {"title.txt": 30, "short_description.txt": 80, "full_description.txt": 4000}

# Each English locale leads with a different exact-match phrase from the keyword
# cluster, so together they cover the whole "resume builder / cv maker" family.
# UK, South Africa and India say "CV"; the US, Canada and Australia say "resume".
LOCALES = {
    "en-GB": {
        "title": "CV Maker & CV Builder - Resume",
        "short": "Build a professional CV in minutes. PDF CV templates, cover letters, signature",
        "lead": "CV Maker & CV Builder turns your work history into a professional CV in minutes. Pick a template, fill in your details, and export a polished PDF you can send to any employer.",
    },
    "en-IN": {
        "title": "Resume Maker, CV & Biodata App",
        "short": "Resume maker with PDF templates, cover letters and biodata format for any job",
        "lead": "Resume Maker turns your work history into a professional resume, CV or biodata in minutes. Pick a template, fill in your details, and export a polished PDF you can send to any employer.",
    },
    "en-ZA": {
        "title": "CV Maker & Resume Builder App",
        "short": "Create a professional CV in minutes. PDF CV templates, cover letters, signature",
        "lead": "CV Maker & Resume Builder turns your work history into a professional CV in minutes. Pick a template, fill in your details, and export a polished PDF you can send to any employer.",
    },
    "en-AU": {
        "title": "Resume Builder & CV Maker: PDF",
        "short": "Make a professional resume fast. PDF resume templates, cover letters, signature",
        "lead": "Resume Builder & CV Maker turns your work history into a professional resume in minutes. Pick a template, fill in your details, and export a polished PDF you can send to any employer.",
    },
    "en-CA": {
        "title": "Resume Creator & CV Maker: PDF",
        "short": "Create a professional resume or CV in minutes. PDF templates and cover letters",
        "lead": "Resume Creator & CV Maker turns your work history into a professional resume in minutes. Pick a template, fill in your details, and export a polished PDF you can send to any employer.",
    },
}


def check(locale: str, name: str, text: str) -> None:
    n = len(text.rstrip("\n"))
    if n > LIMITS[name]:
        sys.exit(f"{locale}/{name}: {n} chars exceeds {LIMITS[name]}")
    print(f"  {locale:<7} {name:<22} {n:>4}/{LIMITS[name]}")


def main() -> None:
    src_full = (SRC / "full_description.txt").read_text()
    first_nl = src_full.index("\n")
    body_after_lead = src_full[first_nl:]
    for locale, spec in LOCALES.items():
        out = ROOT / locale
        out.mkdir(parents=True, exist_ok=True)
        full = spec["lead"] + body_after_lead
        files = {
            "title.txt": spec["title"],
            "short_description.txt": spec["short"],
            "full_description.txt": full,
        }
        for name, text in files.items():
            check(locale, name, text)
            (out / name).write_text(text)
    # Re-check the source and every hand-written locale.
    for d in sorted(ROOT.iterdir()):
        if not d.is_dir() or d.name in LOCALES:
            continue
        for name in LIMITS:
            f = d / name
            if f.exists():
                check(d.name, name, f.read_text())


if __name__ == "__main__":
    main()
