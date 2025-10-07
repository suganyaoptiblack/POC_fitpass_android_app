Here’s a comprehensive README for your Android repo:

📱 Android App – AppsFlyer Integration

This repository contains the Android app that integrates with AppsFlyer SDK for event tracking and sends analytics to Segment or other destinations.

📁 Project Structure
android-app/
├── app/                       # Main app module
├── build.gradle                # Project Gradle config
├── settings.gradle
├── gradle/                     # Gradle wrapper
├── gradlew
├── gradlew.bat
└── README.md

⚙️ Prerequisites

Android Studio Bumblebee or higher

Android SDK API 31+

Gradle 7.6+

Java 11+

AppsFlyer Dev Key

🏗️ Build Instructions
1️⃣ Open the project

Open Android Studio → File → Open → android-app/

2️⃣ Sync Gradle

File → Sync Project with Gradle Files

3️⃣ Build the app
./gradlew assembleDebug       # Build debug APK
./gradlew assembleRelease     # Build release APK

4️⃣ Install APK on device
adb install -r app/build/outputs/apk/debug/app-debug.apk

📌 AppsFlyer Integration

Add AppsFlyer dependency in app/build.gradle:

dependencies {
    implementation 'com.appsflyer:af-android-sdk:6.+'
}


Initialize AppsFlyer SDK in Application class:

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppsFlyerLib.getInstance().init("YOUR_DEV_KEY", null, this)
        AppsFlyerLib.getInstance().start(this)
    }
}


Add INTERNET permission in AndroidManifest.xml:

<uses-permission android:name="android.permission.INTERNET"/>

🔧 Event Tracking Example
val eventValues = HashMap<String, Any>()
eventValues["af_revenue"] = 100
eventValues["af_currency"] = "USD"

AppsFlyerLib.getInstance().logEvent(this, "af_purchase", eventValues)

🧪 Testing

Use Android Emulator or physical device.

Check logcat for AppsFlyer event logs.

Optionally, send events to your Lambda/Segment endpoint for end-to-end testing.

📚 References

AppsFlyer Android SDK

Segment Analytics

