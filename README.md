# Solstice

An Android weather app that helps people prepare for the next hours and days, with feels-like temperature up front. This repository is the independent rebuild of [the original Solstice](https://github.com/INFORMATION89/Solstice).

**Status:** in development. Slice 01 (offline forecast, search, preview and saved places) runs on fixed sample data and is in review as [PR #8](https://github.com/INFORMATION89/solstice-rebuild/pull/8) and [PR #9](https://github.com/INFORMATION89/solstice-rebuild/pull/9). No release exists, and `main` carries documentation only.

## What it does

- **Forecast:** place, current and feels-like temperature, condition, sun and moon path, local time, daily high and low, the next six hours and a short summary. A sample-data label stays visible.
- **Search:** find a place from the toolbar, with clear and no-results states.
- **Preview:** read a place's forecast before saving it, marked as Visiting.
- **Places:** a saved list that reopens a place and survives an app restart.
- **Offline:** no account, and no network or location permission. The catalog holds nine fixed places, and saved data lives on the device.

## Try it

Build the Slice 01 branches with JDK 21, Android SDK 37.1, Build Tools 36.0.0 and `ANDROID_HOME` or `local.properties`. With an emulator or phone connected:

```sh
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease
./gradlew :app:connectedDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Search **Paris** for two matches, preview one, go Back and clear the kept query. Search **Seoul** for sunset, then Add. Places keeps Tijuana as Home. Reopen a city, close the app and launch again. **Tokyo** shows night, **Ciudad de México** twilight, **São Paulo** a missing reading and **San Cristóbal** unavailable weather. English and Spanish follow the device's regional units and clock.

Debug builds use a debug signing key. Installing a build signed with a different key requires uninstalling the old one, which deletes its saved places.

## Platforms

Android 10 (API 29) and later, phone first.

## Documentation

| If you want to… | Read |
| --- | --- |
| Understand the product | [Product plan](docs/PLAN.md), which links each area: [Forecast](docs/FORECAST.md), [Outlook](docs/OUTLOOK.md), [Places](docs/PLACES.md), [Alerts](docs/ALERTS.md), [Look and motion](docs/LOOK_AND_FEEL.md) and more |
| See what is being built | [Slice 01](docs/SLICE_01.md) · [Roadmap](docs/ROADMAP.md) · [Handoff](docs/CONTINUE.md) |
| See releases and 1.0 | [Releases and 1.0](docs/RELEASE.md) |
| See the history | [Decision history](docs/PLAN.md#decision-history) · [Product development audit](docs/PRODUCT_DEVELOPMENT_AUDIT.md) |
| Change the code | [AGENTS.md](AGENTS.md) |

## Development

The [build](app/build.gradle.kts) pins AGP with built-in Kotlin, the Compose compiler and BOM (UI 1.13.0), Material 3, Activity, Core for regional preferences, Lifecycle 2.11.1 and Preferences DataStore 1.3.0. Preferences adds Okio and bundled protobuf, with notices inside the APK. Compose tooling stays debug-only, and JUnit 4 is test-only. The Gradle 9.7.0 wrapper JAR and distribution checksum are pinned against [upstream](https://gradle.org/release-checksums/). Run `./gradlew :app:dependencies --configuration releaseRuntimeClasspath` for resolved transitive versions.

Meridian is the planned weather engine. Until it is qualified for production, the app uses fixed sample data, so app work does not depend on it. Sync through PSC is optional and not planned for the first slices.

## License

Apache-2.0. See [LICENSE](LICENSE).
