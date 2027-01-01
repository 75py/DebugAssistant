#!/usr/bin/env python3
"""Turns ADB off and on with the app and with the tile, on a running emulator.

Turning ADB off cuts the connection that the tests in acceptance/ run over. So this test taps the
screen through the emulator's own console and checks that the device really leaves and comes back.
"""
import os
import pathlib
import re
import shutil
import socket
import subprocess
import sys
import tempfile
import time
import xml.etree.ElementTree as ET

APP = "com.nagopy.android.debugassistant"
NAME = "appAndTileTurnAdbOffAndOn"
DEVICE = "emulator-5554"
ADB = os.path.join(os.environ["ANDROID_HOME"], "platform-tools", "adb")
root = pathlib.Path(__file__).resolve().parent.parent
output = root / "acceptance/build/outputs/adb-switch"
shots = 0


def adb(*args):
    run = subprocess.run([ADB, "-s", DEVICE, *args], capture_output=True, text=True, timeout=60)
    if run.returncode:
        raise AssertionError(f"adb {' '.join(args)}: {run.stdout}{run.stderr}")
    return run.stdout


def wait(what, condition, seconds=60):
    end = time.time() + seconds
    while time.time() < end:
        if condition():
            return
        time.sleep(1)
    raise AssertionError(f"Did not happen in {seconds} s: {what}")


def screenshot(step):
    global shots
    shots += 1
    time.sleep(2)
    with tempfile.TemporaryDirectory() as folder:
        adb("emu", "screenrecord", "screenshot", folder)
        wait("screenshot", lambda: list(pathlib.Path(folder).glob("*.png")), 10)
        time.sleep(1)
        source = next(pathlib.Path(folder).glob("*.png"))
        if not source.stat().st_size:
            raise AssertionError(f"Empty screenshot: {step}")
        shutil.copy(source, output / f"{NAME}-{shots:02d}-{step}.png")


def fix_status_bar():
    """The same status bar each time, so that the screenshots of two runs can be compared."""
    for demo in (
        "enter",
        "clock -e hhmm 1200",
        "network -e wifi show -e level 4 -e fully true -e mobile hide",
        "battery -e level 100 -e plugged false",
        "notifications -e visible false",
    ):
        adb("shell", f"am broadcast -a com.android.systemui.demo -e command {demo}")


def find(what, matches):
    """The middle of the first thing on the screen that matches."""
    found, seen = [], set()

    def look():
        # The dump writes no file while the screen is still moving. Then try again.
        xml = adb("shell", "f=/data/local/tmp/screen.xml; rm -f $f; uiautomator dump $f > /dev/null 2>&1; cat $f 2> /dev/null; true")
        for node in ET.fromstring(xml).iter("node") if xml.strip() else ():
            seen.add((node.get("text"), node.get("content-desc")))
            if matches(node):
                print(f"{what}: {node.attrib}")
                left, top, right, bottom = map(int, re.findall(r"\d+", node.get("bounds")))
                found.append(((left + right) // 2, (top + bottom) // 2))
        return found

    try:
        wait(f"{what} on the screen", look, 30)
    except AssertionError as e:
        raise AssertionError(f"{e}. Seen: {sorted(seen)}")
    return found[0]


def tap(point):
    # One connection for both events: two "adb emu" calls are slow enough to become a long press.
    token = (pathlib.Path.home() / ".emulator_console_auth_token").read_text().strip()
    x, y = point
    with socket.create_connection(("localhost", int(DEVICE.split("-")[1])), timeout=10) as console:
        console.sendall(f"auth {token}\n".encode())
        time.sleep(1)
        console.sendall(f"event mouse {x} {y} 0 1\nevent mouse {x} {y} 0 0\nquit\n".encode())
        while console.recv(4096):
            pass


def state():
    """"device" when connected, "" when ADB does not list the emulator."""
    run = subprocess.run([ADB, "devices"], capture_output=True, text=True, timeout=60)
    # A failing adb command says nothing about the device.
    if run.returncode or "List of devices attached" not in run.stdout:
        raise AssertionError(f"adb devices: {run.stdout}{run.stderr}")
    listed = dict(line.split("\t", 1) for line in run.stdout.splitlines() if "\t" in line)
    return listed.get(DEVICE, "").strip()


def connected():
    return state() == "device"


def disconnected():
    now = state()
    # "unauthorized" and the like are connection problems. They do not show that ADB is off.
    if now not in ("device", "offline", ""):
        raise AssertionError(f"ADB is neither on nor off: {now}")
    return now != "device"


def stays_disconnected():
    for _ in range(5):
        if not disconnected():
            return False
        time.sleep(1)
    return True


def turn_off_and_on(point, name):
    if not connected() or adb("shell", "settings get global adb_enabled").strip() != "1":
        raise AssertionError(f"ADB was not on before the {name} was used")
    fix_status_bar()  # Now, because ADB is off for the first screenshot.
    tap(point)
    wait(f"ADB turned off by the {name}", stays_disconnected)
    screenshot(f"{name}-off")
    if not disconnected():
        raise AssertionError(f"ADB came back before the {name} turned it on")
    tap(point)
    wait(f"ADB turned on by the {name}", connected)
    wait("adb_enabled = 1", lambda: adb("shell", "settings get global adb_enabled").strip() == "1")
    screenshot(f"{name}-on")


def unfold():
    """The console taps and takes screenshots in the coordinates of the inner display."""
    adb("emu", "unfold")
    # The other display stays in the list, but off.
    size = re.compile(r"DisplayDeviceInfo\{.*? (\d+ x \d+),.*?, state (\w+)")
    wait("inner display", lambda: ("2076 x 2152", "ON") in size.findall(adb("shell", "dumpsys display")))
    adb("shell", "input keyevent KEYCODE_WAKEUP; wm dismiss-keyguard")
    time.sleep(3)


def close_tip():
    """On a large screen, Android 17 explains desktop windows when the first app opens. The first tap only closes that."""
    def shown():
        # Part of the system's own window, so only the input system lists it by name.
        return "Desktop Windowing Education" in adb("shell", "dumpsys input")
    try:
        wait("tip of Android", shown, 20)
    except AssertionError:
        names = re.findall(r"name=('.*?'|\S+)", adb("shell", "dumpsys input"))
        print(f"Android shows no tip. Windows: {sorted(set(names))}")
        return
    tap((1500, 1800))  # Nothing of the app is here.
    wait("tip of Android closed", lambda: not shown(), 20)


def test():
    unfold()
    apk = next((root / "app/build/outputs/apk/acceptance").glob("*.apk"))
    adb("install", "-r", str(apk))
    adb("shell", f"pm grant {APP} android.permission.WRITE_SECURE_SETTINGS")
    adb("shell", f"monkey -p {APP} -c android.intent.category.LAUNCHER 1")
    close_tip()
    turn_off_and_on(find("switch", lambda node: node.get("text") == "Adb"), "app")
    adb("shell", f"cmd statusbar add-tile {APP}/{APP}.ui.tile.AdbTileService")
    adb("shell", "cmd statusbar expand-settings")
    time.sleep(3)
    # On Android 17 the tile is an icon without text, and the part with the description is not the clickable one.
    tile = find("tile", lambda node: node.get("package") == "com.android.systemui" and "Adb" in node.get("content-desc", ""))
    turn_off_and_on(tile, "tile")


shutil.rmtree(output, ignore_errors=True)
output.mkdir(parents=True)
start, problem = time.time(), None
try:
    test()
except Exception as e:  # Every problem goes into the report.
    problem = f"{type(e).__name__}: {e}"
    try:
        screenshot("failed")
    except Exception as second:
        print(f"No screenshot: {second}")
suite = ET.Element("testsuite")
case = ET.SubElement(suite, "testcase", name=NAME, time=f"{time.time() - start:.1f}")
if problem:
    ET.SubElement(case, "failure").text = problem
ET.ElementTree(suite).write(output / "TEST-adb-switch.xml")
sys.exit(problem)
