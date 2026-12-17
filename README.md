# Solstice

Independent Android weather rebuild for evaluation. This first head opens a deterministic sample forecast for Tijuana. Search and saved locations follow in the dependent change. No live observations, accounts or network and location permissions. Keep the [draft experiment](https://github.com/INFORMATION89/solstice-rebuild/pull/1) separate.

Use JDK 21, Android SDK 37.1, Build Tools 36.0.0 and ANDROID_HOME or local.properties. With a dedicated emulator running, use

```sh
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease
./gradlew :app:connectedDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Android 10+ · io.github.information89.solstice.rebuild · debug signing only for evaluation. A different debug signing key requires uninstalling that build first, losing its saved places.

The [build](app/build.gradle.kts) pins AGP with built-in Kotlin, Compose compiler and BOM (UI 1.13.0), Material 3, Activity, Core for regional preferences and test libraries. Retained the feasibility build's compatible SDK and Gradle pair, settings and adapted CI. Verified Gradle 9.7.0 wrapper JAR and distribution checksum pin against [upstream](https://gradle.org/release-checksums/). Run `./gradlew :app:dependencies --configuration releaseRuntimeClasspath` for resolved transitive versions. Compose tooling stays debug-only. JUnit 4 is test-only.

Copyright 2026 Marco García · [Apache 2.0](LICENSE). See packaged [notices and asset revisions](app/src/main/assets/licenses/NOTICE.txt), [sky recipes](docs/SKY_PALETTES.md) and [scope](docs/SLICE_01.md).

OpenAI GPT-6 (Codex)
