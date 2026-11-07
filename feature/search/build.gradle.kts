plugins {
    alias(libs.plugins.madai.android.feature)
}

android {
    namespace = "com.example.madai.feature.search"
}

dependencies {
    implementation(projects.core.domain)
    implementation(libs.timber)
}
