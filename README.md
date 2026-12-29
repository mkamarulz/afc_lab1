# PY Line Explorer

> **Teaching Simulation Notice:** PY Line Explorer is an independent educational Android app illustrating Automatic Fare Collection (AFC) concepts using Malaysia's MRT Putrajaya Line corridor (Kwasa Damansara to Putrajaya Sentral) as a learning context. It is **not affiliated with or endorsed by** MRT Corp, Prasarana, or Rapid KL, contains **no official logos**, and requires **no login**.

## Features

1. **Interactive AFC Architecture Overview**
   - 4-layer schematic diagram connecting **Fare Media (FM)**, **Automatic Fare Gates (AG)**, **Ticket Vending Machines (TVM)**, **Station Computer (SC)**, and **Central System (CS)**.
   - Animated data packet flows distinguishing **transaction flows** (solid lines) from **policy/sync feeds** (dashed lines), with a play/pause toggle.
   - Scenario filters (**All Flows**, **Tap In**, **Tap Out**, **TVM / Top Up**, **Sync & Clearing**).
   - Tap any component node to inspect its role, responsibilities, hardware interfaces, offline resilience behavior, conceptual JSON payload, and connected flows.
   - Concise AFC glossary (AFC, SAM, Hotlist, Anti-Passback, Store-and-Forward, Clearing House).

2. **Line Order Station Directory**
   - Displays stations in line order from **Kwasa Damansara** to **Putrajaya Sentral**, loaded asynchronously from `app/src/main/assets/stations.json`.
   - Visual transit line spine showing termini, interchange nodes, and sample verification badges.

3. **Partial-Name Search with Empty State**
   - Real-time case-insensitive partial-name filtering.
   - Displays a dedicated **No station found** state with a reset action when no stations match the query.

4. **Station Detail & Tap-Through Simulator**
   - Shows station code, order position, interchange notes, conceptual station AFC layout, and a data verification notice.
   - Includes a simulated **Tap In / Tap Out** walkthrough for Stored-Value Card, Single-Journey Token, and Concession Pass media types.
   - Previous / Next station navigation buttons along line order.

## Verifying & Completing `assets/stations.json`

The bundled `app/src/main/assets/stations.json` file contains **clearly marked sample entries (`isSample: true`)**. Intermediate station names, codes, station types, and interchange links are placeholders and **must be verified and completed from an official source** (such as official MRT Corp or Rapid KL Putrajaya Line station publications) before using the dataset for real-world transit reference.

### JSON Schema

```json
{
  "datasetStatus": "VERIFIED",
  "teachingSimulation": true,
  "disclaimer": "Update this message once verified against an official source.",
  "sourceToVerifyAgainst": "Official MRT Corp / Rapid KL publication URL or title",
  "lastUpdated": "YYYY-MM-DD",
  "stations": [
    {
      "order": 1,
      "code": "PY01",
      "name": "Kwasa Damansara",
      "interchanges": ["Verified line code / name"],
      "isSample": false,
      "stationType": "Elevated / Underground / Terminus",
      "zoneHint": "Verified fare zone or label",
      "verificationNote": "Verified against official source on YYYY-MM-DD.",
      "afcTeachingSummary": "Short educational note describing AFC behavior at this stop."
    }
  ]
}
```

## Architecture

- **Language & UI:** Kotlin, Jetpack Compose, Material 3 (dynamic/adaptive layout with `NavigationBar` on phones, `NavigationRail` on wider displays, and split-pane List-Detail on expanded widths).
- **Pattern:** MVVM (`AfcOverviewViewModel`, `StationViewModel`) with `StateFlow` and `collectAsStateWithLifecycle`.
- **Data Layer:** `AssetStationRepository` parses `assets/stations.json` on `Dispatchers.IO` using Moshi codegen; `AfcArchitectureRepository` supplies the structured teaching diagram and glossary.
- **No Auth / No Backend:** Runs completely offline after install with zero network permissions required.

## GitHub Actions (CI / CD)

Two workflows are included under `.github/workflows/` using the official **Android CLI** (`android sdk install` and `android build`), and the packaged APK + checksum live in `release/`:

- **`android-ci.yml` (CI)** — runs on pushes/PRs to `main`/`master` and manual trigger (ignoring `release/**` and `**.md` pushes): validates `app/src/main/assets/stations.json` schema and order, installs Android CLI & SDK Platform 37, restores `debug.keystore` from `debug.keystore.base64` (with fallback generation), runs `:app:testDebugUnitTest` and `:app@debug` via Android CLI, saves `release/py-line-explorer-debug.apk` and its `.sha256` checksum (committing updates with `[skip ci]`), uploads workflow artifacts, and updates the **`latest-debug`** GitHub Release prerelease.
- **`android-release.yml` (CD)** — runs on `v*` tag pushes or manual `workflow_dispatch`: installs Android CLI & SDK Platform 37, runs unit/Robolectric tests, signs the release APK (`:app@release`, default), AAB (`:app:bundleRelease`), or both using `KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` in **GitHub Settings → Secrets and variables → Actions** (alias `upload`), generates SHA-256 checksums, updates `release/py-line-explorer-release.apk` on manual branch runs, and publishes a versioned GitHub Release marked as `latest`.
