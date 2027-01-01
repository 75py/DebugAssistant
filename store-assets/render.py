#!/usr/bin/env python3
"""Draws the screenshots for Google Play into metadata/<language>/images/phoneScreenshots/. See README.md."""
import os
import pathlib

from playwright.sync_api import sync_playwright

ROOT = pathlib.Path(__file__).resolve().parent
# Where the ring goes: left, top, width and height, in pixels of the capture
PROXY_TILE = (39, 202, 236, 175)
ADB_TILE = (295, 202, 235, 175)
# Headline, frame, capture in screens/<language>/, ring
PICTURES = {
    "ja-JP": [
        ("USBデバッグの\nオン・オフ", "card", "tiles", ADB_TILE),
        ("プロキシの\nオン・オフ", "card", "tiles", PROXY_TILE),
        ("プロキシの\nホストとポート", "phone", "app", None),
    ],
    "en-US": [
        ("USB debugging\non and off", "card", "tiles", ADB_TILE),
        ("Proxy\non and off", "card", "tiles", PROXY_TILE),
        ("Proxy host\nand port", "phone", "app", None),
    ],
}


def main():
    with sync_playwright() as playwright:
        # CHROMIUM: a browser that is already there, instead of the one from "playwright install"
        browser = playwright.chromium.launch(executable_path=os.environ.get("CHROMIUM"))
        page = browser.new_page(viewport={"width": 1080, "height": 1920})
        for language, pictures in PICTURES.items():
            output = ROOT.parent / "metadata" / language / "images/phoneScreenshots"
            output.mkdir(parents=True, exist_ok=True)
            for number, (title, kind, screen, ring) in enumerate(pictures, 1):
                page.goto((ROOT / "template.html").as_uri())
                page.evaluate("show", {
                    "lang": language, "title": title, "kind": kind, "ring": ring,
                    "source": (ROOT / "screens" / language / f"{screen}.png").as_uri(),
                })
                page.screenshot(path=output / f"{number}.png")
        browser.close()


main()
