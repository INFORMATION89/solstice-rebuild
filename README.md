# Solstice Rebuild

Solstice Preview is the first independent Android slice of Solstice. Tap **Search**, enter a sample city or country, and select a result to preview its forecast. **Back to search** preserves the query, and **Close** returns to the starting forecast. Forecasts are bundled examples, so this build works offline.

## Run the preview

Use JDK 21 and Android SDK Platform 37.1. Install the `solstice-preview-apk` artifact from a successful Android workflow, or run `./gradlew :app:assembleDebug` (Windows: `gradlew.bat :app:assembleDebug`). The APK is in `app/build/outputs/apk/debug/`. The app supports Android 10 and newer and installs separately as **Solstice Preview**.

Run `./gradlew :app:testDebugUnitTest :app:lintDebug` for local checks and `./gradlew :app:connectedDebugAndroidTest` for the search journey on a connected emulator or device.

The [original Solstice](https://github.com/INFORMATION89/Solstice) is the interaction reference.
