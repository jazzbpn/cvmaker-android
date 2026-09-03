#!/usr/bin/env python3
"""Turn raw emulator captures (1080x2340, test ad + nav bar at the bottom) into clean
phone screens for the frames: crop the ad/nav strip, keep the status bar.

    python3 scripts/aso/crop.py            # caps/e_<name>.png -> caps/clean/<name>.png
"""
from pathlib import Path
from PIL import Image

CAPS = Path(__file__).resolve().parent / "caps"
OUT = CAPS / "clean"
BOTTOM = 1960  # everything below this row is the banner ad / nav bar on the 2340-tall emulator

OUT.mkdir(exist_ok=True)
for src in sorted(CAPS.glob("e_*.png")):
    im = Image.open(src)
    w, h = im.size
    im = im.crop((0, 0, w, min(BOTTOM, h)))
    dst = OUT / (src.stem[2:] + ".png")
    im.save(dst)
    print(f"{src.name} -> clean/{dst.name} {im.size}")
