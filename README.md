# Sharp Remote — BD-HP20

A standalone Android remote for the Sharp BD-HP20 Blu-ray player, built for a
phone with an IR blaster (tested on Oppo Find X8 Pro).

- App name: **Sharp Remote**
- Package: `com.sanu.bdhp20remote`
- Layout matches the original GA630PA remote (manual p.13): TV CONTROL,
  D-pad, A–D, AUDIO / ZOOM, playback on the flip cover, numbers under the
  cover.
- IR codes: REC80, 37 kHz, verified working on the player. The cleaned code
  file is `bd-hp20-ga630pa-clean.json` (also importable into IR Blaster Remote).
- The BD-HP20 has no volume control — volume is on the TV, so there is no
  volume button. The old generic file's VOL+ / VOL- were actually ZOOM+ /
  ZOOM-.

## Build

No Gradle / Android Studio needed. Minimal Java build with `aapt2` / `d8`:

```sh
./build.sh
```

Requires Android SDK 34 (`platforms;android-34`, `build-tools;34.0.0`) and
JDK 21. Output: `~/workspace/BD-HP20-Remote.apk` (signed, targetSdk 34).

Install on the phone, point the top edge at the player, tap POWER first.

## Icon

The launcher icon PNGs live in `res/mipmap-*/ic_launcher.png` after a local
build. In this repo they are stored as base64 text in `icons/` and decoded
by `build.sh`, because the GitHub upload used here cannot push binary files.
