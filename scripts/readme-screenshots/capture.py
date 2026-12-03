#!/usr/bin/env python3
"""Captures README screenshots of Deepr on a running emulator.

Run by .github/workflows/readme-screenshots.yml after the debug APK is
installed. Seeds a few links through the silent-save share target, then
walks through the main screens and saves PNGs to the output folder.
"""
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PKG = os.environ.get("DEEPR_PACKAGE", "com.yogeshpaliyal.deepr.debug")
OUT = sys.argv[1] if len(sys.argv) > 1 else "docs/screenshots"
DEBUG = os.path.join(OUT, ".debug")
EXPECTED = {"grid", "settings", "home", "add-menu", "add-link", "home-dark"}
CAPTURED = set()
os.makedirs(OUT, exist_ok=True)
os.makedirs(DEBUG, exist_ok=True)

LINKS = [
    ("https://github.com/yogeshpaliyal/Deepr", "Deepr on GitHub"),
    ("https://m3.material.io/", "Material Design 3"),
    ("https://developer.android.com/develop/ui/compose", "Jetpack Compose"),
    ("https://en.wikipedia.org/wiki/Deep_linking", "Deep linking"),
    ("https://kotlinlang.org/docs/coroutines-overview.html", "Kotlin coroutines"),
    ("https://github.com/yogeshpaliyal/Deepr/releases", "Deepr releases"),
    ("https://github.com/material-components/material-components-android", "Material Components"),
]


def adb(*args, check=False):
    r = subprocess.run(["adb", *args], capture_output=True, text=True)
    if check and r.returncode != 0:
        raise RuntimeError(r.stderr)
    return r.stdout


def sh(cmd):
    return adb("shell", cmd)


def dump(name=None):
    for _ in range(5):
        # Remove the old dump so a failed dump can't return the previous screen.
        sh("rm -f /sdcard/ui.xml")
        sh("uiautomator dump /sdcard/ui.xml")
        xml = sh("cat /sdcard/ui.xml")
        if "<hierarchy" in xml:
            if name:
                with open(os.path.join(DEBUG, f"{name}.xml"), "w") as f:
                    f.write(xml)
            return ET.fromstring(xml[xml.index("<?xml") if "<?xml" in xml else xml.index("<hierarchy"):])
        time.sleep(1)
    return None


def find(text=None, desc=None, contains=False):
    root = dump()
    if root is None:
        return None
    for node in root.iter("node"):
        t, d = node.get("text", ""), node.get("content-desc", "")
        ok = False
        if text is not None:
            ok = (text.lower() in t.lower()) if contains else t == text
        if not ok and desc is not None:
            ok = (desc.lower() in d.lower()) if contains else d == desc
        if ok:
            m = re.findall(r"\d+", node.get("bounds", ""))
            if len(m) == 4:
                x1, y1, x2, y2 = map(int, m)
                return ((x1 + x2) // 2, (y1 + y2) // 2)
    return None


def tap(text=None, desc=None, contains=False, wait=2.0, required=False):
    dismiss_popups()
    for _ in range(4):
        pos = find(text, desc, contains)
        if pos:
            sh(f"input tap {pos[0]} {pos[1]}")
            time.sleep(wait)
            print(f"tapped {text or desc} at {pos}")
            return True
        time.sleep(1)
    print(f"!! not found: text={text} desc={desc}")
    if required:
        raise RuntimeError(f"not found: {text or desc}")
    return False


def shot(name):
    dismiss_popups()
    demo_mode()
    time.sleep(1.5)
    dump(name)
    r = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True)
    if r.returncode != 0 or not r.stdout.startswith(b"\x89PNG\r\n\x1a\n"):
        raise RuntimeError(f"screencap failed for {name}: {r.stderr.decode(errors='replace')}")
    with open(os.path.join(OUT, f"{name}.png"), "wb") as f:
        f.write(r.stdout)
    CAPTURED.add(name)
    print(f"saved {name}.png")


def dismiss_popups():
    root = dump()
    if root is None:
        return
    labels = ("Wait", "Allow", "OK", "Got it", "Not now", "Later", "Skip", "Dismiss")
    for node in root.iter("node"):
        if node.get("text", "") in labels:
            x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds", "")))
            sh(f"input tap {(x1 + x2) // 2} {(y1 + y2) // 2}")
            print(f"dismissed popup: {node.get('text')}")
            time.sleep(1)
            return


def launch():
    sh(f"am force-stop {PKG}")
    sh(f"am start -n {PKG}/com.yogeshpaliyal.deepr.MainActivity")
    time.sleep(6)
    dismiss_popups()


def demo_mode():
    sh("settings put global sysui_demo_allowed 1")
    b = "am broadcast -a com.android.systemui.demo -e command"
    sh(f"{b} enter")
    sh(f"{b} clock -e hhmm 1200")
    sh(f"{b} battery -e level 100 -e plugged false")
    sh(f"{b} network -e wifi show -e level 4 -e mobile show -e datatype none -e level 4")
    sh(f"{b} notifications -e visible false")


def main():
    # Hide "isn't responding" dialogs from the emulator's launcher.
    sh("settings put global hide_error_dialogs 1")
    for k in ("window_animation_scale", "transition_animation_scale", "animator_duration_scale"):
        sh(f"settings put global {k} 0")
    sh(f"pm grant {PKG} android.permission.POST_NOTIFICATIONS")
    sh("cmd uimode night no")
    demo_mode()

    # First launch so the app sets up its database and default profile.
    launch()
    # Turn on link previews so the list shows each page's image.
    tap(text="Settings", required=True)
    tap(text="Show link previews", required=True)
    sh(f"am force-stop {PKG}")

    for url, title in LINKS:
        sh(
            "am start -a android.intent.action.SEND -t text/plain "
            f"--es android.intent.extra.TEXT '{url}' --es android.intent.extra.TITLE '{title}' "
            f"-n {PKG}/com.yogeshpaliyal.deepr.SilentSaveActivity"
        )
        time.sleep(4)

    # Open the app without stopping it, and wait until every sample link is saved.
    sh(f"am start -n {PKG}/com.yogeshpaliyal.deepr.MainActivity")
    # Saving fetches each page's title and image, so wait until the count stops changing.
    deadline, last, stable_since = time.time() + 120, -1, time.time()
    while True:
        root = dump()
        count = 0
        for node in root.iter("node") if root is not None else []:
            m = re.fullmatch(r"All \((\d+)\)", node.get("text", ""))
            if m:
                count = int(m.group(1))
        if count != last:
            last, stable_since = count, time.time()
        if count == len(LINKS) or time.time() - stable_since > 30 or time.time() > deadline:
            break
        time.sleep(3)
    print(f"saved {count} of {len(LINKS)} sample links")
    if count < len(LINKS) - 1:
        texts = [n.get("text") for n in root.iter("node") if n.get("text")] if root is not None else []
        raise RuntimeError(f"only {count} of {len(LINKS)} sample links saved; screen shows {texts}")

    launch()
    time.sleep(4)
    # Mark a couple of links as favourites.
    tap(desc="Add to favourites", wait=1)
    tap(desc="Add to favourites", wait=1)

    # Grid with link previews.
    tap(desc="Layout", required=True)
    tap(text="Grid", required=True)
    shot("grid")

    # Settings, then turn previews off for the list screenshots.
    tap(text="Settings", required=True)
    shot("settings")
    tap(text="Show link previews", required=True)
    launch()
    tap(desc="Layout", required=True)
    tap(text="List", required=True)
    launch()
    shot("home")

    tap(desc="Add link", required=True)
    shot("add-menu")
    tap(text="Enter link", required=True)
    shot("add-link")
    launch()

    sh("cmd uimode night yes")
    time.sleep(2)
    launch()
    time.sleep(3)
    shot("home-dark")
    sh("cmd uimode night no")

    missing = EXPECTED - CAPTURED
    if missing:
        raise RuntimeError(f"screenshots not captured: {sorted(missing)}")


if __name__ == "__main__":
    main()
