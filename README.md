<div align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/hk_app_icon.png" width="128" alt="Hysab Kytab app icon" />

  # Hysab Kytab

  **Every rupee counts — privately, local-first, and on your device.**

  [![Platform](https://img.shields.io/badge/platform-Android%204.4%2B-3DDC84)](#getting-started)
  [![Version](https://img.shields.io/badge/version-1.0.0-0D9488)](#getting-started)
  [![Network](https://img.shields.io/badge/network-update%20checks%20only-0F766E)](#privacy-first-by-design)
  [![Language](https://img.shields.io/badge/language-Java-ED8B00)](#built-with)
  [![License](https://img.shields.io/badge/license-GPL--3.0--or--later-blue)](LICENSE)

  A calm, private money manager for tracking everyday spending, planning budgets, and reaching savings goals.
</div>

---

## What is Hysab Kytab?

Hysab Kytab is a personal-finance app that helps you understand where your money goes and make a plan for what comes next. It is local-first: no sign-up, no cloud account, no ads, and no telemetry.

Your records live in a local database on your phone. You stay in control of your data, including when and how you back it up. The only network feature is the optional app-update checker, which reads public release information from GitHub.

> **About the original app**
>
> Hysab Kytab is an independent, clean, local-first offline rebuild based on the original [**Hysab Kytab – Track Expenses**](https://play.google.com/store/apps/details?id=com.jbs.hk.c) Android app (version 4.0.11). The original app combined expense tracking with online services and a local marketplace; those online services are no longer available, so this rebuild keeps the core money-management experience alive and fully usable offline. This project is not affiliated with or endorsed by the original publisher.

## Features

- **💰 Accounts and transactions**
  Track cash, bank accounts, savings, and more. Record income, expenses, and transfers with categories, notes, dates, and opening balances.

- **📊 Smart budgets**
  Set budgets by category and time period, then see how much you have spent and how much is left at a glance.

- **🎯 Savings goals**
  Create goals, add contributions, and watch your progress grow toward the things that matter.

- **📈 Charts and reports**
  Explore spending patterns with clear charts, category breakdowns, and filters for different time periods and accounts.

- **✈️ Travel mode**
  Keep your spending organised while travelling with multi-currency support.

- **🔔 Reminders**
  Add reminders for transactions so bills and regular payments do not slip by.

- **🔒 App lock**
  Protect your finances with an optional passcode and fingerprint/biometric unlock on supported devices.

- **📦 Local backup and export**
  Create a `.db` backup file and restore it later, or export your records to an Excel spreadsheet. Backups are files you own and choose to keep.

- **🎨 Personalisation**
  Choose your currency, decimal format, and enjoy the calm teal-and-green theme built around the new app icon.

- **⬇️ App updates**
  Use **About → Check for updates**, or enable **Automatic updates** to check GitHub Releases in the background and download a newer APK when one is available.

## Privacy first, by design

- **Update checks only** — internet access is used only to read public release information from GitHub and download an update APK. There is no cloud sync, analytics, advertising, or tracking.
- **No account or login** — open the app and start tracking.
- **Local storage** — records are kept in an on-device SQLite database.
- **Backups are voluntary** — nothing leaves your device unless you export or share a file yourself.
- **Update checks are controllable** — turn off Automatic updates at any time from the About screen.

Because data is stored locally, uninstalling the app or clearing its storage removes your records. Make a backup first if you want to keep them.

## Getting started

### Install

Hysab Kytab supports **Android 4.4 (API 19) and newer**.

You can install a prebuilt APK from the [Releases page](https://github.com/IamFaizanKhalid/HysabKytab/releases), or build the app yourself from source.

### Build from source

**Requirements:** JDK 17, Android SDK Platform 33, and Android Build Tools 34.0.0.

```bash
git clone https://github.com/IamFaizanKhalid/HysabKytab.git
cd HysabKytab

# Debug build
./gradlew :app:assembleDebug

# Release build
./gradlew :app:assembleRelease
```

The generated APK is written to:

- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release: `app/build/outputs/apk/release/app-release.apk`

#### Signing release builds

Release builds are signed using credentials from `keystore.properties` in the project root. This file is ignored by Git and must never be committed.

```properties
storeFile=/path/to/your-release-key.jks
storePassword=your-store-password
keyAlias=your-key-alias
keyPassword=your-key-password
```

If `keystore.properties` is missing, release builds fall back to debug signing so the project still builds for development.

## Built with

- **Language:** Java
- **Platform:** Android (minSdk 19, targetSdk 33)
- **Build:** Gradle 8.x with Android Gradle Plugin 8.7.3
- **Database:** SQLite with Sugar ORM
- **Serialization:** Gson
- **UI:** AndroidX, Material Components, MPAndroidChart

## Project layout

```text
hysabkytab/
├── app/
│   ├── src/main/java/com/iamfaizankhalid/hysabkytab/   # App source
│   ├── src/main/res/                                   # Layouts, themes, strings, icons
│   └── src/main/assets/                                # Seed data and database migrations
├── build.gradle.kts
└── settings.gradle.kts
```

## License

Hysab Kytab is free software: you can redistribute it and/or modify it under the terms of the **GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version**.

See [LICENSE](LICENSE) for the full license text.

## Contributing

Found a bug or have an idea to make Hysab Kytab better? Open an issue or pull request on [GitHub](https://github.com/IamFaizanKhalid/HysabKytab).

---

<div align="center">
  <sub>Hysab Kytab · Private, local-first money management for Android</sub>
</div>
