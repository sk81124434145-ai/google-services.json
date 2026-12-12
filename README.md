# Predictor 5.0 (Android)

Futuristic JARVIS-inspired 3D Android application built with Kotlin, Jetpack Compose, Material 3, and Firebase (Cloud Firestore + Google Sign-In via Jetpack Credential Manager).

## Features
- **Holographic Branding & Welcome Screen**: Centered blue-black hooded skull emblem inside counter-rotating 3D neon-blue rings with `WELCOME TO PREDICTOR 5.0`, `KEY VERIFIED`, and `ACCESS GRANTED` status animations that auto-transition to the dashboard.
- **Enter Key & Get Key**: Backend-verified access key entry backed by Firestore, plus a direct Telegram Get Key link (`https://t.me/lAnimeshTrader`).
- **3D Game Dashboard**: Separate cards and dedicated interfaces for Jalwa Game, Big Mumbai, RAXI WIN, Tera L Game, DM Play, Yono Game, Dragon Tiger, and Bingo, each with 30-second, 1-minute, and 2-minute countdown timers, Big/Small display, clearly labeled Sample/Manual result logging, and persistent Firestore history.
- **Device Connect System**: Displays connected Android hardware model, network transport, blue (connected/supported) and red (disconnected/unsupported) status indicators, and runtime permission requests.
- **Secure Admin Panel**: Server-side verified administrator portal (via Firebase Auth + Firestore Security Rules — zero hardcoded credentials in the APK) for creating keys with expiry dates, manually expiring, revoking, reactivating, and filtering Active vs Expired/Revoked keys.

## Setup & APK Build Instructions
1. **Firebase Configuration**:
   - Ensure `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml` are present.
   - Firestore Security Rules live in `firestore.rules` and are validated via `firestore.test.js`.
2. **Build Debug APK**:
   ```bash
   ./gradlew :app:assembleDebug
   ```
   Output APK: `app/build/outputs/apk/debug/app-debug.apk`
3. **Build Release APK / AAB**:
   Configure your release signing environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) and run:
   ```bash
   ./gradlew :app:assembleRelease
   # or Android App Bundle:
   ./gradlew :app:bundleRelease
   ```
   In Google AI Studio, you can also export the ZIP or generate APKs/AABs directly from the project settings menu.
