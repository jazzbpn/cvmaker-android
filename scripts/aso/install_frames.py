#!/usr/bin/env python3
"""Copy rendered frames into the fastlane metadata tree, replacing the old phone set per locale.

    python3 scripts/aso/install_frames.py            # every locale under scripts/aso/frames/
    python3 scripts/aso/install_frames.py en-US ar   # a subset

For each locale: images/phoneScreenshots/ gets exactly the eight 1080x1920 frames (old files removed),
images/featureGraphic.png is replaced. Tablet folders are removed too: the new set is phone-only and
`fastlane graphics` syncs per image type, so a leftover tablet set would keep stale claims live.
Refuses to install a locale that does not have exactly eight frames.
"""
import shutil
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
FRAMES = ROOT / "scripts/aso/frames"
META = ROOT / "fastlane/metadata/android"
EXPECTED = 8

locales = sys.argv[1:] or sorted(p.name for p in FRAMES.iterdir() if p.is_dir())
problems = []
for loc in locales:
    src = FRAMES / loc
    frames = sorted(src.glob("0*.png"))
    feature = src / "featureGraphic.png"
    if len(frames) != EXPECTED or not feature.exists():
        problems.append(f"{loc}: {len(frames)} frames, feature={'yes' if feature.exists() else 'NO'}")
        continue
    for f in frames:
        if Image.open(f).size != (1080, 1920):
            problems.append(f"{loc}/{f.name}: {Image.open(f).size}")
    if Image.open(feature).size != (1024, 500):
        problems.append(f"{loc}/featureGraphic.png: {Image.open(feature).size}")
    if problems:
        continue
    dest = META / loc / "images"
    if not (META / loc).is_dir():
        problems.append(f"{loc}: no metadata folder")
        continue
    for stale in ("phoneScreenshots", "sevenInchScreenshots", "tenInchScreenshots"):
        shutil.rmtree(dest / stale, ignore_errors=True)
    (dest / "phoneScreenshots").mkdir(parents=True, exist_ok=True)
    for f in frames:
        shutil.copy2(f, dest / "phoneScreenshots" / f.name)
    shutil.copy2(feature, dest / "featureGraphic.png")
    print(f"{loc:7s} installed {len(frames)} frames + feature graphic")

if problems:
    sys.exit("NOT installed:\n  " + "\n  ".join(problems))
# final guard: every locale in metadata must now carry exactly eight phone frames
bad = [d.name for d in META.iterdir() if d.is_dir() and len(list((d / "images/phoneScreenshots").glob("*.png"))) != EXPECTED]
if bad:
    sys.exit(f"locales without exactly {EXPECTED} frames: {bad}")
print(f"ok: {len(locales)} locales, {EXPECTED} frames each")
