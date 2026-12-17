<p align="center">
  <img src="jomakhoroch_bennar.png" alt="JomaKhoroch — জমাখরচ" width="100%">
</p>

<h1 align="center">জমাখরচ (JomaKhoroch)</h1>

<p align="center"><b>প্রতিদিনের হিসাব, হাতের মুঠোয়।</b></p>

<p align="center">
  A local-first personal finance manager, shop-due ledger, personal lending &amp; borrowing tracker,
  monthly budget planner, report exporter, and digital pocket diary — built natively for Android
  in Kotlin and Jetpack Compose (Material 3), Bangla-first.
</p>

<p align="center">
  <a href="https://github.com/emranmofficials/JomaKhoroch/actions/workflows/release.yml"><img src="https://github.com/emranmofficials/JomaKhoroch/actions/workflows/release.yml/badge.svg" alt="Build"></a>
  <a href="https://github.com/emranmofficials/JomaKhoroch/releases/latest"><img src="https://img.shields.io/github/v/release/emranmofficials/JomaKhoroch?label=release" alt="Latest release"></a>
  <img src="https://img.shields.io/badge/platform-Android%20API%2024%2B-brightgreen" alt="Platform">
  <img src="https://img.shields.io/badge/language-Kotlin-blueviolet" alt="Language">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="License"></a>
</p>

---

## 📥 Download

Get the latest build from **[GitHub Releases](https://github.com/emranmofficials/JomaKhoroch/releases/latest)**:

- `JomaKhoroch-vX.Y.Z-release.apk` — direct install on Android
- `JomaKhoroch-vX.Y.Z-release.aab` — for Google Play upload
- `JomaKhoroch-vX.Y.Z-debug.apk` — developer build

The app checks for new releases in the background (every 12 hours) and prompts you in-app when an update is available.

## ✨ Release Highlights (`v1.6.0` — Full UI Redesign)

- **Clean White Balance Card:** Dashboard hero rebuilt as a calm surface card with an animated count-up balance, 48dp show/hide toggle, and an income | expense | net row.
- **Budget Donut Card:** Monthly budget hero is now a white donut-ring card with percentage center, spent/limit line, status chip, and remaining amount — with TalkBack description.
- **Unified Transaction Summary:** Income, expense, and net share one card (tap a column to filter); day headers show the correct signed cash net instead of an always-green total.
- **Detail Sheet Hero:** Centered live amount hero in the transaction editor, plus a highlighted remaining-due surface with a one-tap **Pay now** shortcut for shop purchases.
- **Accessibility Sweep:** 48dp+ touch targets everywhere, TalkBack label fixes, chart summaries, checklist checkbox semantics, and correct filter-selected states.
- **Integer-Poisha Accounting Engine:** All money math in integer poisha (`Long`) with zero floating-point drift and airtight double-count prevention:
  - Shop credit expenses are recognized once at purchase; due payments reduce cash and payable without inflating expenses.
  - Lending/borrowing move cash and receivables/payables independently of income and expenses.
- **Security & Encrypted Backup:** Optional 4-digit PIN lock (salted PBKDF2-HMAC-SHA256), biometric unlock, and passphrase-encrypted AES-256-GCM `.jkbackup` export/restore with SHA-256 integrity verification. Optional Firebase sync when signed in; everything also works fully offline.
- **Bangla & English Localization:** Bangla-first UI with Bangla/English numeral toggle (`০১২৩` / `0123`) and System/Light/Dark Material 3 themes.

## 🧩 Modules

| Module | What it does |
| --- | --- |
| **Dashboard** | Balance card, month summary, quick actions, cashflow chart, budget warning |
| **Transactions** | Income/expense ledger with filters, scope picker, day grouping, audit history |
| **Shop Ledger** | Credit purchases (quick or itemized), partial settlements, full statements |
| **Loans** | Personal lending & borrowing with progress rings and due dates |
| **Budgets** | Overall + category monthly budgets with 80%/100% warnings |
| **Reports** | Daily/weekly/monthly/yearly reports with offline PDF & CSV export (SAF) |
| **Pocket Diary** | Notes, shopping checklists, tasks, contacts, photo attachments, reminders |
| **Notifications** | Budget alerts, due-date reminders, daily reminders, update alerts |
| **Security & Backup** | PIN lock, biometrics, encrypted `.jkbackup`, local snapshots |

## 🖼️ Branding

<p align="center">
  <img src="jomakhoroch_logo.png" alt="JomaKhoroch logo" width="31%">
  <img src="jomakhoroch_ic.png" alt="App icon" width="31%">
  <img src="jomakhoroch_bennar.png" alt="Banner" width="31%">
</p>

## 🛠️ Tech Stack & Architecture

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3 + custom Canvas charts (with accessibility summaries) + adaptive NavigationBar/NavigationRail
- **Architecture:** MVVM (`ViewModel` + `StateFlow`) + Repository Pattern + pure-Kotlin `AccountingEngine`
- **Local persistence:** Room SQLite + Preferences DataStore; optional Firebase Firestore sync when signed in
- **Security:** `PBKDF2WithHmacSHA256` PIN hashing + `AES/GCM/NoPadding` encrypted `.jkbackup` archives
- **Play-policy friendly:** zero-permission Photo Picker (`PickVisualMedia`) and Storage Access Framework (`CreateDocument`/`OpenDocument`); no broad storage permissions

## 🔨 Building & Testing Locally

Requires JDK 21.

```bash
# Unit tests (Accounting Engine & PIN Security)
gradle :app:testDebugUnitTest --tests "com.example.AccountingEngineTest" --tests "com.example.PinSecurityTest"

# Debug APK
gradle :app:assembleDebug

# Release APK / AAB (requires signing env vars — see below)
gradle :app:assembleRelease :app:bundleRelease
```

## 🚀 Official GitHub Release Automation

The workflow at `.github/workflows/release.yml` runs on pushes to `main` and on `v*` tags:

1. It verifies the build, compiles `release.apk`, `release.aab`, and `debug.apk`, and publishes/updates the GitHub Release matching `versionName` in `app/build.gradle.kts`.
2. **Repo Secrets** (Settings → Secrets and variables → Actions) for Play upload signing:
   - `SIGNING_KEYSTORE_BASE64` — Base64 upload keystore (`.jks`, alias `upload`)
   - `KEYSTORE_PASSWORD`, `KEY_PASSWORD` — keystore/key passwords  
   If unset, the workflow falls back to the repository signing keystore so releases still publish installable APKs.
3. Cut a new release by bumping `versionName`/`versionCode`, committing, then tagging: `git tag v1.6.1 && git push origin v1.6.1` — or run the workflow manually from the Actions tab.

## 📄 Policies & Docs

- [Privacy Policy](PRIVACY_POLICY.md)
- [Play Store Data Safety](PLAY_STORE_DATA_SAFETY.md)
- [Store Listing](STORE_LISTING.md)
- [Changelog](CHANGELOG.md)

## 📜 License

Licensed under the [MIT License](LICENSE).
