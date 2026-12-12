# MADGAMES Android

Android app for https://www.madgames.fun/. It opens MADGAMES in a WebView, adds native back, home and reload controls, supports fullscreen games, and opens external links in the user's browser or the appropriate app. A network connection is required.

## Build

Use JDK 17, Android SDK platform 36 and Android Gradle Plugin 8.13.2. Open this `android-app` folder in Android Studio, or run:

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. For Google Play, create your own release signing key and build a signed Android App Bundle. Keep the signing key private. The package ID is `com.gamesmad96.madgames`; change it before publishing if you need another ID.

This project does not include the Google Mobile Ads SDK or AdMob ad units. The linked AdMob account currently has no approved app. Website AdSense ads remain subject to the site's AdSense approval.
