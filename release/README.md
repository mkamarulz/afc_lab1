# Release Files

This folder contains the packaged APK for **PY Line Explorer** (teaching simulation).

- `py-line-explorer-debug.apk` — Debug APK generated from the project's latest build (no official affiliation, no login).

GitHub Actions (`.github/workflows/android-ci.yml`) automatically validates `app/src/main/assets/stations.json`, rebuilds and refreshes `release/py-line-explorer-debug.apk` on pushes to `main`/`master`, and attaches it to the `latest-debug` GitHub Release.
For signed production APKs/AABs, run `.github/workflows/android-release.yml` or push a `v*` tag after configuring `KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` in repository secrets.
