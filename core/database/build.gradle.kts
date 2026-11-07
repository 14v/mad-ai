plugins {
    alias(libs.plugins.madai.android.library)
    alias(libs.plugins.madai.android.room)
    alias(libs.plugins.madai.hilt)
}

android {
    namespace = "com.example.madai.core.database"
    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    api(projects.core.model)
    implementation(libs.kotlinx.datetime)

    testImplementation(libs.androidx.test.core)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.turbine)
}
