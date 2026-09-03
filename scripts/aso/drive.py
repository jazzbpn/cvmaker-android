#!/usr/bin/env python3
"""Tiny adb driver for capturing the app on the emulator.

    python3 scripts/aso/drive.py tap 278 650 | text "Alan Walker" | key BACK | wait 2 \
                                 | shot e_home | dump [n] | top | scroll 540 1600 540 600
Several commands may be chained in one call: drive.py tap 278 650 wait 3 dump
"""
import re
import subprocess
import sys
from pathlib import Path

ADB = str(Path.home() / "Library/Android/sdk/platform-tools/adb")
SERIAL = "emulator-5554"
CAPS = Path(__file__).resolve().parent / "caps"


def adb(*args, out=False):
    cmd = [ADB, "-s", SERIAL, *args]
    if out:
        return subprocess.run(cmd, capture_output=True).stdout
    subprocess.run(cmd, check=False, capture_output=True)


def dump(limit=45):
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    x = adb("shell", "cat", "/sdcard/ui.xml", out=True).decode("utf-8", "ignore")
    n = 0
    for m in re.finditer(r'<node[^>]*?text="([^"]*)"[^>]*?resource-id="([^"]*)"[^>]*?class="([^"]*)"'
                         r'[^>]*?content-desc="([^"]*)"[^>]*?bounds="([^"]*)"', x):
        t, r, c, d, b = m.groups()
        if t.strip() or d.strip() or "Button" in c or "EditText" in c or "CheckBox" in c or "Switch" in c:
            print(f'{b:24s} {c.split(".")[-1]:14s} {r.split("/")[-1][:26]:26s} {t[:44]} {("[" + d + "]") if d else ""}')
            n += 1
            if n >= limit:
                break
    top()


def top():
    a = adb("shell", "dumpsys", "activity", "activities", out=True).decode("utf-8", "ignore")
    m = re.search(r"topResumedActivity=ActivityRecord\{\S+ u0 (\S+)", a)
    print("TOP:", m.group(1) if m else "?")


def main(argv):
    i = 0
    while i < len(argv):
        c = argv[i]
        if c == "tap":
            adb("shell", "input", "tap", argv[i + 1], argv[i + 2]); i += 3
        elif c == "text":
            adb("shell", "input", "text", argv[i + 1].replace(" ", "%s")); i += 2
        elif c == "key":
            adb("shell", "input", "keyevent", argv[i + 1]); i += 2
        elif c == "wait":
            import time; time.sleep(float(argv[i + 1])); i += 2
        elif c == "shot":
            CAPS.mkdir(exist_ok=True)
            (CAPS / f"{argv[i + 1]}.png").write_bytes(adb("exec-out", "screencap", "-p", out=True))
            print("shot", argv[i + 1]); i += 2
        elif c == "dump":
            lim = int(argv[i + 1]) if i + 1 < len(argv) and argv[i + 1].isdigit() else 45
            dump(lim); i += 2 if i + 1 < len(argv) and argv[i + 1].isdigit() else 1
        elif c == "top":
            top(); i += 1
        elif c == "scroll":
            adb("shell", "input", "swipe", argv[i + 1], argv[i + 2], argv[i + 3], argv[i + 4], "400"); i += 5
        else:
            sys.exit(f"unknown command {c}")


if __name__ == "__main__":
    main(sys.argv[1:])
