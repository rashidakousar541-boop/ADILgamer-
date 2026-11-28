# ADILgamer@#thir — Free Fire India Tournament App

A Jetpack Compose Android esports application for organizing and joining daily **Free Fire** Solo, Duo, and Squad tournaments across India, backed by **Firebase Authentication (Google Sign-In)** and **Cloud Firestore**.

Repository target: `https://github.com/rashidakousar541-boop/ADILgamer-`

## Features

- **Esports Arena Home (`HomeScreen`):** Displays the ADILgamer@#thir emblem, live custom rooms, daily Free & Token-ticket Solo/Duo/Squad matches across India, Audience Passes, real-time slot counters, recent Booyah winners, and top leaderboard standings.
- **Top-Up-In Center (`TopUpCenterScreen`):** Real **Indian Rupee (₹ INR)** UPI token top-up flow. Players choose INR-to-Token packs or a custom ₹ amount, pay via UPI (`upi://pay` deep link or Copy UPI ID), and submit their 12-digit UTR / Reference ID for Admin verification, plus view their request status and immutable wallet ledger.
- **Match Tickets, Audience Tickets & Map Code/Password (`RoomCredentialsDialog`):** Players and audience members pay Arena Tokens (or enter free lobbies when ticket cost is 0). Room Map Code (Room ID) & Password are stored in `/tournaments/{tournamentId}/room_credentials/access` and unlocked for verified ticket holders once the match starts or when released by the admin. Cancelling an upcoming registration refunds paid tokens atomically.
- **Admin Control Center (`AdminDashboardScreen`):** Owner-only dashboard (`ADILgamer@#`) enforced by Firestore security rules (`firestore.rules`) to:
  - Create daily tournaments with custom Player Ticket & Audience Ticket token pricing, edit ticket/prize settings, toggle registration, switch match status (`UPCOMING`, `LIVE`, `COMPLETED`), and release Map Code & Password.
  - Configure Top-Up-In UPI ID, merchant name, INR-to-Token packs, min/max INR limits, instructions, and enable/pause toggle.
  - Approve/reject INR Top-Up-In UTR requests (atomically crediting player wallets) and manually credit/deduct player tokens.
  - Manage/check-in/remove registrations and publish/update match winners & All-India Leaderboard standings.

## Project Structure

- `app/src/main/java/com/example/MainActivity.kt` — Navigation Compose host, Google Sign-In gating, wallet header, and global dialogs
- `app/src/main/java/com/example/auth/AuthHelpers.kt` — Credential Manager Google Sign-In & sign-out helpers
- `app/src/main/java/com/example/data/` — Firestore models (`FirestoreModels.kt`), error handler (`FirestoreErrorHandler.kt`), and repository (`TournamentRepository.kt`)
- `app/src/main/java/com/example/ui/` — Compose screens (`AuthScreen`, `HomeScreen`, `MyMatchesScreen`, `TopUpCenterScreen`, `LeaderboardScreen`, `ProfileScreen`, `AdminDashboardScreen`, `AdminDialogs`, `Components`) and `TournamentViewModel`
- `app/src/main/java/com/example/ui/theme/` — Obsidian dark esports color scheme, typography (`Oxanium`, `Rajdhani`, `Inter`), and shapes
- `firestore.rules`, `firebase-blueprint.json`, `firestore.test.js` — Zero-trust Firestore security rules, schema blueprint, and emulator unit tests

## Prerequisites & Setup

1. **Android Studio** (Ladybug or newer) with JDK 11+ and Android SDK 36.
2. **Firebase Configuration:**
   - Verify `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml` (`firestore_database_id`) match your Firebase project.
   - Register your debug/release signing certificate **SHA-1** and **SHA-256** fingerprints in **Firebase Console → Project Settings → Your Android App** so Google Sign-In works.
   - Deploy `firestore.rules` to your Firestore database (`firebase deploy --only firestore:rules`).

## Installation & Build Instructions

### Option A: Build inside Google AI Studio & Push to GitHub
- Preview the app directly in the **Streaming Android Emulator**.
- Use the **Settings / Export** menu to **Push to GitHub** (`rashidakousar541-boop/ADILgamer-`), **Export as ZIP**, or **Generate APK / AAB**.

### Option B: Build Locally from Exported ZIP / GitHub Clone
1. Clone or extract the repository and open the root folder in **Android Studio**.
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
