# Release Files

This folder stores packaged APK builds and SHA-256 checksums for **PY Line Explorer** (teaching simulation — no official affiliation, no login).

- `py-line-explorer-debug.apk` — Latest debug APK built from the project (`py-line-explorer-debug.apk.sha256` for verification).
- `py-line-explorer-release.apk` — Signed release APK (populated automatically when running the CD release workflow on a branch with signing secrets configured).

## CI/CD Automation

- **CI (`.github/workflows/android-ci.yml`)**: Runs on pushes/PRs to `main`/`master` to validate `app/src/main/assets/stations.json`, run unit/Robolectric tests, build the debug APK + checksum, update `release/py-line-explorer-debug.apk` (with `[skip ci]`), upload artifacts, and publish the `latest-debug` GitHub Release prerelease.
- **CD (`.github/workflows/android-release.yml`)**: Runs on `v*` tag pushes or manual `workflow_dispatch` to run tests, sign the release APK/AAB using `KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` secrets (alias `upload`), generate `SHA256SUMS.txt`, update `release/py-line-explorer-release.apk` on branch runs, and publish a versioned GitHub Release.
