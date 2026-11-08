plugins {
    alias(libs.plugins.madai.android.test)
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "com.example.madai.benchmarks"

    defaultConfig {
        // Macrobenchmark needs API 28+; profiles still benefit older devices via ProfileInstaller.
        minSdk = 28
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    targetProjectPath = ":app"

    // Emulator managed by Gradle, so profiles can be generated reproducibly (also on CI):
    // ./gradlew :app:generateBaselineProfile
    testOptions.managedDevices.localDevices {
        create("pixel6Api34") {
            device = "Pixel 6"
            apiLevel = 34
            systemImageSource = "aosp"
        }
    }
}

baselineProfile {
    managedDevices += "pixel6Api34"
    useConnectedDevices = false
}

dependencies {
    implementation(libs.androidx.benchmark.macro)
    implementation(libs.androidx.test.ext)
    implementation(libs.androidx.test.runner)
    implementation(libs.androidx.test.uiautomator)
}
