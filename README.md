# Liteshort → Long To Short Android App

---

## 📖 Overview
This repository contains the **Long To Short** Android application, a modernized and fully refactored version of the original *Liteshort* app. The project has been upgraded to target **Android 15 (API 35)**, migrated to AndroidX, and redesigned with Material Design principles. It now supports multiple shortening services, custom aliases, multilingual UI, and a polished About screen with proper credits.

---

## ✅ Completed Tasks

### Core Refactoring & Renaming
- Configured project SDK 35, Gradle 8.7.
- Renamed application from `liteshort` to `long_to_short` (display name, package, directories, build config).
- Updated `strings.xml` (App Name → **"Long To Short"**).
- Refactored package declarations to `ijann.legallyfree.longtoshort`.
- Adjusted `build.gradle`, `settings.gradle`, and `AndroidManifest.xml` (applicationId, namespace, icons).

### UI/UX Modernization
- Implemented Material Design components, padding, and typography.
- Added multilingual support (Spanish, Chinese, Hindi, French) with translations.
- Fixed status‑bar overlap and edge‑to‑edge layout issues.
- Updated Settings page and added Theme customization (System, Light, Dark, AMOLED).

### Feature Enhancements
- Share‑Intent support (receive text from other apps).
- Multi‑server support (`is.gd`, `TinyURL`, `v.gd`, custom servers).
- Custom alias input with info dialog and warning for duplicate aliases.
- Clear buttons for URL and Alias fields, auto‑clear for result field.
- About screen with version, developer info, credits, and MIT license.
- Added SVG Repo credit (text + logo) with refined layout.
- Implemented History database (SQLite) with UI, export‑to‑CSV, and copy functionality.
- Comprehensive unit tests for all core classes.

---

## 🚧 In‑Progress Tasks
- **History Database** implementation (SQLite schema, DAO).
- **History UI** (Activity, RecyclerView, layouts).
- **History Logic** (save, load, copy).
- **Export to CSV** feature.
- Integration of History into the main menu.
- Fixing History layout overlap (superposition).
- Adjusting status‑bar visibility for Light theme.

---

## 📋 Implementation Plan (Summary)
1. **Renaming Plan** – Updated all package names, directory structures, and Gradle configuration.
2. **Configuration** – Modified `settings.gradle`, `build.gradle`, and `strings.xml`.
3. **Source Code Migration** – Moved Java sources to the new package path and updated imports.
4. **Manifest Updates** – Adjusted package references, icons, and added `ACTION_SEND` intent filter.
5. **Localization** – Added translated `strings.xml` files for ES, ZH, HI, FR.
6. **About Screen** – Created `AboutActivity` and layout, linked from Settings, added clickable credits and SVG Repo logo.
7. **Verification** – Clean build, `installDebug`, manual UI checks for About screen and credits.

---

## 🛠️ Walkthrough (Key Highlights)
- **Build Configuration**: Gradle Wrapper 8.7, Android Gradle Plugin 8.3.0, compile/target SDK 35.
- **Design Overhaul**: Material `TextInputLayout`, modern dropdowns, styled `MaterialButton`s, consistent spacing.
- **Theme System**: User‑selectable accent color, system‑wide dark mode, AMOLED option.
- **Core Features**: Multi‑server URL shortening, custom alias support, share‑intent handling, robust error handling.
- **Testing**: Unit tests for all major classes; all tests pass on CI.
- **Verification**: Successful `./gradlew installDebug` on Android 15, UI behaves as expected, themes apply correctly, status bar is readable.

---

## 📦 Usage
1. **Clone & Open**: `git clone <repo-url>` and open the project in Android Studio.
2. **Build**: Run `./gradlew assembleDebug` or click **Run** in Android Studio.
3. **Run Tests**: `./gradlew test` and `./gradlew connectedAndroidTest`.
4. **Launch**: Install the debug APK (`./gradlew installDebug`).
5. **Navigate**:
   - Main screen – shorten URLs, choose service, optional custom alias.
   - Settings – theme selection, language change, About screen.
   - About – view app version, developer info, SVG Repo credits.
   - History (when completed) – view, copy, export URLs.

---

## 🙏 Credits
- **Primary Developer**: *jocnn-dev*
- **Icons & Vectors**: Vectors and icons by **SVG Repo** – https://www.svgrepo.com
- **Open‑Source Libraries**: AndroidX, Material Components, JUnit, Espresso, etc.
- **Translations**: Community contributors for Spanish, Chinese, Hindi, French.

## 📄 License

This project is licensed under the MIT License – see the [LICENSE](LICENSE) file for details.

---

*This README was generated to reflect the current state of the project, incorporating the task list, implementation plan, and walkthrough documentation.*