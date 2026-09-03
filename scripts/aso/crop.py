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
TOP = 136      # status bar (this build paints it white-on-white on Android 15)
TOP_OVERRIDE = {"editor": 0, "signature": 0}  # these activities draw the toolbar under the status bar

OUT.mkdir(exist_ok=True)
for src in sorted(CAPS.glob("e_*.png")):
    im = Image.open(src)
    w, h = im.size
    top = TOP_OVERRIDE.get(src.stem[2:], TOP)
    im = im.crop((0, top, w, min(BOTTOM, h)))
    dst = OUT / (src.stem[2:] + ".png")
    im.save(dst)
    print(f"{src.name} -> clean/{dst.name} {im.size}")
