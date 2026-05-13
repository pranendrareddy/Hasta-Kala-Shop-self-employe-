# HastaKalaShop

HastaKalaShop is an Android application built for artisans to manage their inventory, track sales, and visualize their business performance.

## Prerequisites

Before you begin, ensure you have the following installed:
- [Android Studio](https://developer.android.com/studio) (Latest version recommended)
- Java Development Kit (JDK) 17 or higher
- An Android device or emulator running API level 24 or higher

## Getting Started

1. **Clone or Open the Project**
   - Open Android Studio.
   - Select **Open** and navigate to the `HastaKalaShop` directory on your local machine.
   - Wait for Gradle to finish syncing the project.

## Firebase Setup (CRITICAL)

This app relies on Firebase for Authentication and Database (Firestore). **You must configure Firebase before running the app**, otherwise you will encounter "Connection reset" or "API key not valid" errors.

1. **Create a Firebase Project:**
   - Go to the [Firebase Console](https://console.firebase.google.com/).
   - Click **Add project** and create a new project (e.g., "HastaKalaShop").

2. **Enable Services:**
   - **Authentication:** In the left sidebar, go to Build > Authentication. Click "Get Started", go to the "Sign-in method" tab, and enable **Email/Password**.
   - **Firestore Database:** Go to Build > Firestore Database. Click "Create database" and start in **Test Mode** (or configure your security rules appropriately).

3. **Add Android App to Firebase:**
   - On the Project Overview page, click the Android icon to add a new app.
   - Enter the Android package name: `com.hastakalashop`.
   - Click **Register app**.

4. **Download Configuration File:**
   - Click **Download google-services.json**.
   - **IMPORTANT:** Place this `google-services.json` file inside the `app/` directory of your Android project (`HastaKalaShop/app/google-services.json`).
   - *Note: Do not use dummy values or old API keys, as they will cause the app to crash or show network errors during login.*

## Running the Application

1. Connect your Android device via USB (with USB Debugging enabled) or start an Android Emulator from the Device Manager in Android Studio.
2. In the toolbar at the top of Android Studio, select the `app` configuration.
3. Click the green **Run** button (Shift + F10) or type `./gradlew assembleDebug` in the terminal to build the APK.
4. The app will launch on your selected device/emulator.

## Troubleshooting

- **"API key not valid" Error:** This means the `google-services.json` file you are using contains an invalid or expired API Key. To fix this, go to your Firebase Console, download a fresh `google-services.json` file, and replace the one in the `app/` folder. Rebuild the app afterwards.
- **"Connection reset" Error:** This typically happens if the `google-services.json` contains dummy values (like `hastakalashop-dummy`), or if your Android Emulator has lost its internet connection. Try turning the emulator's Wi-Fi off and on, or Cold Boot the emulator.
