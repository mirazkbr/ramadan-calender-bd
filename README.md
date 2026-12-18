# Ramadan 2027 (Bangladesh)

Offline-first Android calendar for Ramadan 2027 (1448 AH) aligned with Islamic Foundation Bangladesh timings across all 64 districts (Noakhali default).

- **Current Version:** `1.4.2` (`versionCode 8`)
- **Stack:** Kotlin, Jetpack Compose, Material 3, DataStore, NOAA offline solar calculations (100% free & open-source)

## Automated GitHub Releases

Every push to `main` (or manual run from the **Actions** tab) triggers `.github/workflows/android-release.yml`, which:

1. Automatically generates a unique tag (`v<version>-b<run_number>`) and monotonically increases `versionCode` and `versionName` inside the compiled APK and in-app UI.
2. Runs unit tests (`:app:testDebugUnitTest`).
3. Builds the APK (`Ramadan-2027-<tag>-<type>.apk`).
4. Auto-publishes the APK as the **Latest Release** on GitHub.

### Optional Signed Release Secrets

Without extra secrets, the workflow builds an installable debug-signed APK automatically. To publish a production-signed release APK, add these repository secrets under **Settings → Secrets and variables → Actions**:

- `RELEASE_KEYSTORE_BASE64` — Base64-encoded upload keystore (`.jks`)
- `STORE_PASSWORD` — Keystore password
- `KEY_PASSWORD` — Key password (key alias: `upload`)
