# Ramadan 2027 (রমজান ২০২৭)

An offline-first, minimal Android calendar for **Ramadan 2027 (1448 AH)** in Bangladesh, aligned with **Islamic Foundation Bangladesh** schedules across all **64 districts** (Noakhali default).

- **Latest Version:** `1.7.1` (`versionCode 16`)
- **Developer:** **mirazKBR**
- **Region & Timezone:** Bangladesh (`BST · UTC+6`)
- **Data Reference:** [Islamic Foundation Bangladesh](https://islamicfoundation.gov.bd) (`1448 AH / 2027`, expected start Tue, 9 Feb 2027 — subject to moon sighting)
- **License / Cost:** 100% free & open-source tools

---

## Key Features

- **Single Active Live Countdown** — Counts down to **Iftar** from Fajr/Sehri end until Maghrib, and to **Sehri end** from Maghrib until Fajr. Automatically transitions across pre-Ramadan, Taraweeh night, Day 1–30, and Eid Mubarak.
- **All 64 Districts (GPS + Manual Search)** — Auto-detect your nearest district using least-privilege device location (`ACCESS_COARSE_LOCATION`), or search manually with 180ms debounce supporting English names, classic spellings (`Chittagong`, `Comilla`, `Barisal`, `Bogra`, etc.), and Bengali Unicode normalization.
- **Free Winter Weather (Offline-Cached)** — Shows essential temperature, feels-like, daily low/high, humidity, fog/condition icon, and rain chance (when relevant) using **Open-Meteo** (100% free, zero API key, cached locally in DataStore for offline use).
- **Status Bar & Lock Screen Alerts** — High-priority Sehri & Iftar reminders (`VISIBILITY_PUBLIC`) with a crisp monochrome crescent icon, sound, vibration, configurable lead times (`10/20/30m` Sehri, `5/10/15m` Iftar), first-launch permission prompt (Android 13+), in-app **Test Alert**, and automatic rescheduling after reboot, app updates, or time changes.
- **Authentic Islamic Foundation Standards** — Supports IFB 1448 AH precautions (`+3m` Fajr Azan, `+2m` Iftar) or exact astronomical times, Hanafi/Shafi Asr calculation, moon-sighting date shift (`±1 day`), and manual minute offset (`±10 min`).
- **Full 30-Day Calendar & Fasting Tracker** — Recycled smooth scrolling list grouped by Ashra (Rahmat, Maghfirat, Najat), detail bottom sheet (or two-pane view on tablets), Laylatul Qadr/Eid highlights, and fast completion tracking.
- **Du'as & Tasbih** — Authentic Sehri, Iftar, Ashra, and Laylatul Qadr supplications with Arabic typography (`Amiri`), copy confirmation, and swipeable compact Tasbih counter.
- **Bilingual & Adaptive UI** — Supports English, বাংলা, and EN·বাংলা with custom Light/Dark emerald Material 3 themes and phone/tablet layouts.

---

## Tech Stack

- **Kotlin** & **Jetpack Compose** (Material 3)
- **AndroidX DataStore Preferences** (local offline settings & tracker)
- **NOAA Solar Calculator** (pure Kotlin, zero external API or paid services)
- **AlarmManager & NotificationCompat** (Play-policy compliant, no `USE_EXACT_ALARM`)
- **Bundled Fonts:** Plus Jakarta Sans, Fraunces, Amiri
- **Testing:** JUnit & Robolectric

---

## Project Structure

```text
app/src/main/java/com/example/
├── core/
│   ├── config/        # AppVersionRegistry (version, developer, IFB metadata)
│   ├── data/          # DistrictRegistry (64 districts), IFB anchors, Calendar & Du'as
│   ├── preferences/   # UserPreferencesStore (DataStore)
│   ├── reminder/      # ReminderScheduler, notification channels & receivers
│   └── solar/         # SolarCalculator & CountdownEngine
├── ui/
│   ├── components/    # Reusable sheets, tiles, rows & badges
│   ├── screens/       # Today, Calendar, Du'a, Settings (+ SettingsComponents)
│   ├── style/         # AppStyles global design tokens
│   ├── theme/         # Emerald/alabaster Material 3 Light & Dark theme
│   ├── MainViewModel.kt
│   └── RamadanApp.kt
└── MainActivity.kt
```

---

## Local Build & Tests

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

---

## Automated GitHub Actions Releases

Pushing to `main` (or triggering manually from the **Actions** tab) runs `.github/workflows/android-release.yml`, which automatically:

1. Reads the base version from `app/build.gradle.kts`, increments `versionCode` monotonically, and creates a unique tag (`v<version>-b<run_number>`).
2. Injects the updated version into the compiled APK so **BuildConfig** and the in-app **Settings** badge match the release.
3. Runs unit tests (`:app:testDebugUnitTest`).
4. Builds the APK named `Ramadan-2027-<tag>-<type>.apk`.
5. Publishes it automatically as the **Latest Release** on GitHub.

### GitHub Actions Signing Secrets

Add these under **Settings → Secrets and variables → Actions** to publish signed release APKs (no code changes needed — the workflow automatically reads them):

- `RELEASE_KEYSTORE_BASE64` — Base64-encoded upload keystore (`.jks`, key alias: `upload`)
- `STORE_PASSWORD` — Keystore password
- `KEY_PASSWORD` — Key password

> **Note:** Private keystores (`*.jks`, `*.keystore`) are ignored in `.gitignore` and must never be committed to the repository. Without those secrets set, the workflow automatically falls back to building a debug-signed APK.

---

Developed by **mirazKBR** · Offline & free for Bangladesh Ramadan 2027.
