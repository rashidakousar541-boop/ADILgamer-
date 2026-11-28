# ADILgamer@#thir — Free Fire India Tournament App

A Jetpack Compose Android esports application for organizing and joining daily **Free Fire** Solo, Duo, and Squad tournaments across India, backed by **Firebase Authentication (Google Sign-In)** and **Cloud Firestore**.

## Features

- **Esports Arena Home (`HomeScreen`):** Displays the ADILgamer@#thir emblem, live custom rooms, daily free-entry Solo/Duo/Squad matches across India, real-time slot counters, recent Booyah winners, and top leaderboard standings.
- **Player Accounts & Registrations (`MyMatchesScreen`, `ProfileScreen`):** Google Sign-In via Jetpack Credential Manager (`GetSignInWithGoogleOption`), customizable player profile (In-Game Name, Free Fire UID, preferred mode, Indian state/region), atomic tournament registration/cancellation, and match history.
- **Protected Room ID & Password (`RoomCredentialsDialog`):** Room credentials are stored in a restricted subcollection (`/tournaments/{tournamentId}/room_credentials/access`) and unlocked only for registered players at the scheduled match time or when released by the admin.
- **All-India Leaderboard & Winners (`LeaderboardScreen`):** Filterable rankings by Solo, Duo, and Squad modes plus verified match results.
- **Admin Control Center (`AdminDashboardScreen`):** Owner-only dashboard (`ADILgamer@#`) enforced by Firestore security rules (`firestore.rules`) to create daily tournaments, toggle registration open/closed, switch match status (`UPCOMING`, `LIVE`, `COMPLETED`), publish/release Room IDs and Passwords, manage/check-in/remove registrations, and publish/update match winners and leaderboard standings.

## Project Structure

- `app/src/main/java/com/example/MainActivity.kt` — Navigation Compose host, auth gating, and global dialogs
- `app/src/main/java/com/example/auth/AuthHelpers.kt` — Credential Manager Google Sign-In & sign-out helpers
- `app/src/main/java/com/example/data/` — Firestore models (`FirestoreModels.kt`), error handler (`FirestoreErrorHandler.kt`), and repository (`TournamentRepository.kt`)
- `app/src/main/java/com/example/ui/` — Compose screens (`AuthScreen`, `HomeScreen`, `MyMatchesScreen`, `LeaderboardScreen`, `ProfileScreen`, `AdminDashboardScreen`, `AdminDialogs`, `Components`) and `TournamentViewModel`
- `app/src/main/java/com/example/ui/theme/` — Obsidian dark esports color scheme, typography (`Oxanium`, `Rajdhani`, `Inter`), and shapes
- `firestore.rules`, `firebase-blueprint.json`, `firestore.test.js` — Zero-trust Firestore security rules, schema blueprint, and emulator unit tests

## Prerequisites & Setup

1. **Android Studio** (Ladybug or newer) with JDK 11+ and Android SDK 36.
2. **Firebase Configuration:**
   - Replace or verify `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml` (`firestore_database_id`) for your Firebase project.
   - Register your debug/release signing certificate **SHA-1** and **SHA-256** fingerprints in **Firebase Console → Project Settings → Your Android App** so Google Sign-In works.
   - Deploy `firestore.rules` to your Firestore database (`firebase deploy --only firestore:rules`).

## Installation & Build Instructions

### Option A: Build inside Google AI Studio
- Preview the app directly in the **Streaming Android Emulator**.
- Use the **Settings / Export** menu to **Generate APK / AAB** or **Export as ZIP**.

### Option B: Build Locally from Exported ZIP
1. Extract the exported ZIP and open the root folder in **Android Studio**.
2. Sync Gradle and run on an Android device/emulator (API 24+), or build via terminal:
   ```bash
   gradle :app:assembleDebug
   ```
   The debug APK will be created at `app/build/outputs/apk/debug/app-debug.apk`.
3. To build a signed release bundle for **Google Play Store**:
   ```bash
   gradle :app:bundleRelease
   ```
   Upload `app/build/outputs/bundle/release/app-release.aab` to Google Play Console and register the Play App Signing SHA-1/SHA-256 fingerprints in Firebase Console.

## Testing Security Rules Locally

```bash
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```
