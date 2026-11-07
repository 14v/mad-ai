plugins {
    alias(libs.plugins.madai.android.feature)
}

android {
    namespace = "com.example.madai.feature.forecast"
}

dependencies {
    implementation(libs.kotlinx.datetime)
    implementation(libs.timber)
}
