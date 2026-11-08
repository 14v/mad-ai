plugins {
    alias(libs.plugins.madai.android.library.compose)
    alias(libs.plugins.madai.android.screenshot)
}

android {
    namespace = "com.example.madai.core.designsystem"
}

dependencies {
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.ui)
}
