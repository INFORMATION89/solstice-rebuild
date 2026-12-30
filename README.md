# Solstice

An Android weather app that helps people prepare for the next hours and days, with feels-like temperature up front. This repository is the independent rebuild of [the original Solstice](https://github.com/INFORMATION89/Solstice).

**Status:** in development, with no release. The test build shows sample weather, not a real forecast. `main` holds the plans and designs, and the code is in review as [PR #16](https://github.com/INFORMATION89/solstice-rebuild/pull/16).

## What it does

The test build has:

- **Forecast:** feels-like as the big number, then the condition, high and low, the actual temperature, the sun or moon path with its times, advice on what to take and the next six hours on a glass card.
- **Skies:** 17 still backgrounds that follow the time of day and the weather at that place.
- **Search:** find a city, read its forecast, then add it or go back.
- **Places:** a saved list that survives closing the app.
- **No connection needed:** no account, internet access or location permission. Nine sample places are built in, and your list stays on the phone.

Designed but not built: live weather, the rain card, Outlook, alerts, settings, the new toolbar and the sky's movement. The [design pages](docs/DESIGN.md) have a picture of each, and [Releases and 1.0](docs/RELEASE.md) says what the first release needs.

## Try it

You need JDK 21, Android SDK 37.1, Build Tools 36.0.0 and a phone or emulator. Set `ANDROID_HOME` or add a `local.properties` file.

```sh
git clone https://github.com/INFORMATION89/solstice-rebuild.git
cd solstice-rebuild
git switch codex/forecast-hierarchy
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Search for **Paris** to see two cities share a name, **Tokyo** for night or **São Paulo** for a place with no feels-like value.

If Android refuses the install because the signature differs, uninstall the old build first. That deletes its saved places.

## Platforms

Android 10 (API 29) and later, designed for phones first. The app is in English and Spanish.

## Documentation

| If you want to… | Read |
| --- | --- |
| Use the app | [Help](wiki/Home.md) |
| Understand the product | [Product plan](docs/PLAN.md), which links each area |
| See how each screen should look | [Design](docs/DESIGN.md) |
| See what comes next | [Handoff](docs/CONTINUE.md) · [Roadmap](docs/ROADMAP.md) · [Releases and 1.0](docs/RELEASE.md) |
| Change the code | [AGENTS.md](AGENTS.md) |

## Development

Kotlin, Jetpack Compose and Material 3, in one app module. Run the checks on the code branch:

```sh
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleRelease
./gradlew :app:connectedDebugAndroidTest
```

The second line needs a phone or emulator. Read [AGENTS.md](AGENTS.md) before you change anything.

Meridian, a separate weather engine, will supply the live weather once its Android package is ready. Until then the app uses its sample data.

## License

Apache-2.0. See [LICENSE](LICENSE).
