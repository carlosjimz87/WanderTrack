plugins {
    alias(libs.plugins.android.test)
    alias(libs.plugins.kotlin.android)
}

// Macrobenchmarks for the map opening path. They target the app's existing `devScreenshots`
// variant (local fixtures and bundled GeoJSON, no Firebase, no Google Maps key, no login).
// Method and results: docs/perf/map-baseline.md.
android {
    namespace = "com.carlosjimz87.wandertrack.benchmark"
    compileSdk = 36

    defaultConfig {
        // Macrobenchmark needs API 23+; startup/frame metrics need API 29+ on the device.
        minSdk = 23
        targetSdk = 36
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // devScreenshots is debuggable (it derives from debug). The error is suppressed on purpose
        // and the results document it; add EMULATOR on the command line when running on an AVD.
        testInstrumentationRunnerArguments["androidx.benchmark.suppressErrors"] = "DEBUGGABLE"
    }

    flavorDimensions += "env"
    productFlavors {
        create("dev") { dimension = "env" }
    }

    buildTypes {
        // Same name as the app build type, so `devScreenshots` here instruments app `devScreenshots`.
        create("screenshots") {
            isDebuggable = true
            signingConfig = signingConfigs.getByName("debug")
            // Library modules (e.g. :core:designsystem) have no `screenshots` build type.
            matchingFallbacks += "debug"
        }
    }

    targetProjectPath = ":app"
    experimentalProperties["android.experimental.self-instrumenting"] = true

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

androidComponents {
    // Only devScreenshots runs without real Firebase; the other combinations are not built.
    beforeVariants { variant ->
        variant.enable = variant.buildType == "screenshots" &&
            variant.productFlavors.contains("env" to "dev")
    }
}

dependencies {
    implementation(libs.androidx.junit)
    implementation(libs.androidx.uiautomator)
    implementation(libs.androidx.benchmark.macro.junit4)
}
