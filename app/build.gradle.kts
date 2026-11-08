plugins {
    alias(libs.plugins.madai.android.application)
    alias(libs.plugins.madai.android.application.compose)
    alias(libs.plugins.madai.hilt)
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "com.example.madai"

    defaultConfig {
        applicationId = "com.example.madai"
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Signed with the debug key so `assembleRelease` is installable locally.
            // Replace with a real signing config for distribution.
            signingConfig = signingConfigs.named("debug").get()
        }
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

baselineProfile {
    // Generated on demand (`./gradlew :app:generateBaselineProfile`) and committed,
    // so regular builds don't need a device.
    automaticGenerationDuringBuild = false
    dexLayoutOptimization = true
}

dependencies {
    baselineProfile(projects.benchmarks)

    implementation(projects.core.data)
    implementation(projects.core.designsystem)
    implementation(projects.core.ui)
    implementation(projects.feature.forecast)
    implementation(projects.feature.search)
    implementation(projects.feature.settings)
    implementation(projects.sync.work)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.hilt.work)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.androidx.work.ktx)
    implementation(libs.timber)

    testImplementation(projects.core.testing)
}
