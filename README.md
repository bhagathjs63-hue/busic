# BUSIC

A music player for Android.

BUSIC is a modified fork of [Echo Music](https://github.com/EchoMusicApp/Echo-Music) by iad1tya and contributors,
licensed under the **GNU GPL v3** (see `LICENSE`). Per the license, this source (including all modifications)
must be made available to anyone you distribute the app to.

## What's different from upstream
- Renamed to BUSIC, new application id `com.busic.app`, new launcher icon
- All in-app update checking / downloading / changelog code removed
- Firebase (Analytics/Crashlytics) removed
- Upstream developer links, donation links and contributor fetching removed

## Build
Same as upstream: see `SETUP.md`. Debug build: `./gradlew assembleFossUniversalDebug`

## Change the icon
`python3 scripts/make_icons.py path/to/your_logo.png "#101018"`
