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
TOP = 0        # keep the status-bar strip: icons are hidden on the emulator and the frame notch sits over it
TOP_OVERRIDE = {}
# activities that draw the toolbar under the status bar: pad a toolbar-coloured strip on top so the
# frame's notch does not sit over the title
PAD_TOP = {"editor", "signature", "letters_a", "languages", "letter_preview"}
PAD_PX = 110
# resume page region inside an export-screen capture (e_page*.png), used for the template collage (960x1354 ≈ A4)
PAGE_BOX = (60, 60, 1020, 1414)

OUT.mkdir(exist_ok=True)
for src in sorted(CAPS.glob("e_*.png")):
    im = Image.open(src)
    w, h = im.size
    top = TOP_OVERRIDE.get(src.stem[2:], TOP)
    out = im.crop((0, top, w, min(BOTTOM, h)))
    if src.stem[2:] in PAD_TOP:
        colour = im.getpixel((20, 150))
        padded = Image.new(out.mode, (w, out.height + PAD_PX), colour)
        padded.paste(out, (0, PAD_PX))
        out = padded
    dst = OUT / (src.stem[2:] + ".png")
    out.save(dst)
    print(f"{src.name} -> clean/{dst.name} {out.size}")
    if src.stem.startswith("e_page"):
        page = im.crop(PAGE_BOX)
        pdst = OUT / ("page_" + src.stem[2:] + ".png")
        page.save(pdst)
        print(f"{src.name} -> clean/{pdst.name} {page.size}")
