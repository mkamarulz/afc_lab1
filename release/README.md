# Release Files

This folder stores packaged APK builds and SHA-256 checksums for **PY Line Explorer** (teaching simulation — no official affiliation, no login).

- `py-line-explorer-debug.apk` — Latest debug APK built from the project (`py-line-explorer-debug.apk.sha256` for verification).
- `py-line-explorer-release.apk` — Signed release APK (populated automatically when running the CD release workflow on a branch with signing secrets configured).

## CI/CD Automation (Android CLI)

- **CI (`.github/workflows/android-ci.yml`)**: Runs on pushes/PRs to `main`/`master` to validate `app/src/main/assets/stations.json`, install the official Android CLI & SDK Platform 37, run unit/Robolectric tests and build `:app@debug` via `android build`, update `release/py-line-explorer-debug.apk` + `.sha256` (with `[skip ci]`), upload artifacts, and publish the `latest-debug` GitHub Release prerelease.
- **CD (`.github/workflows/android-release.yml`)**: Runs on `v*` tag pushes or manual `workflow_dispatch` to install Android CLI & SDK Platform 37, run tests, build signed `:app@release` / `:app:bundleRelease` using `KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` secrets (alias `upload`), generate `SHA256SUMS.txt`, update `release/py-line-explorer-release.apk` on branch runs, and publish a versioned GitHub Release marked as `latest`.
