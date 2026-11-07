plugins {
    alias(libs.plugins.madai.android.library)
    alias(libs.plugins.madai.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.example.madai.core.network"
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    api(libs.kotlinx.datetime)
    implementation(projects.core.common)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.contentNegotiation)
    implementation(libs.ktor.client.logging)
    implementation(libs.ktor.serialization.kotlinxJson)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.timber)

    testImplementation(libs.ktor.client.mock)
    testImplementation(libs.kotlinx.coroutines.test)
}
