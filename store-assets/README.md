# Screenshots for Google Play

`metadata/<language>/images/phoneScreenshots/` holds the finished pictures, 1080 x 1920. To draw them again:

```
python3 store-assets/render.py
```

- `screens/<language>/` holds captures of the real app on an Android 17 emulator (1080 x 2424), in Japanese and English.
  After a change to the screens, replace them with new captures, with the status bar in demo mode.
- `render.py` holds the headlines and says which capture goes where. It needs Python Playwright with Chromium
  (`pip install playwright && playwright install chromium`, or `CHROMIUM=<path>`) and the font Noto Sans CJK.
- `template.html` holds the look, so new pictures keep it.

- `app.png`: the screen of the app.
- `tiles.png`: the Quick Settings tiles, USB debugging on and proxy off. Android 17 shows them without their names, so
  `render.py` draws a ring around the one that the headline is about.
