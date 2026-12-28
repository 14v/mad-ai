plugins {
    alias(libs.plugins.madai.android.feature)
}

android {
    namespace = "com.example.madai.feature.forecast"
}

dependencies {
    implementation(projects.core.domain)
    implementation(libs.kotlinx.datetime)
    implementation(libs.timber)
}
