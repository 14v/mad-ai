plugins {
    alias(libs.plugins.madai.android.library)
    alias(libs.plugins.madai.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.example.madai.core.datastore"
}

dependencies {
    api(libs.androidx.dataStore)
    api(projects.core.model)
    implementation(projects.core.common)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
