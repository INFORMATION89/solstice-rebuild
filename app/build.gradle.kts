plugins {
    id("com.android.application") version "9.3.1"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
}

android {
    namespace = "io.github.information89.solstice"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }
    defaultConfig {
        applicationId = "io.github.information89.solstice.rebuild"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "0.1"
        testInstrumentationRunner = "io.github.information89.solstice.SampleRunner"
    }
    buildFeatures { compose = true }
}

dependencies {
    // Meridian and the libraries its release lists (libs/meridian/README.md).
    implementation(files("libs/meridian/meridian-engine-v0.1.0-alpha.2.aar"))
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.7.1")
    runtimeOnly("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
    runtimeOnly("io.ktor:ktor-client-core:3.6.1")
    runtimeOnly("io.ktor:ktor-client-android:3.6.1")
    implementation(files("libs/meridian/meridian-storage-sqlite-v0.1.0-alpha.2.aar"))
    runtimeOnly("app.cash.sqldelight:runtime:2.4.1")
    runtimeOnly("app.cash.sqldelight:android-driver:2.4.1")
    val bom = platform("androidx.compose:compose-bom:2026.11.01")
    implementation(bom)
    implementation("androidx.datastore:datastore-preferences:1.3.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
    implementation("androidx.core:core:1.19.0")
    androidTestImplementation(bom)
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3:1.5.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("dev.chrisbanes.haze:haze-blur-materials:2.2.0")
    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test:runner:1.7.0")
}
