plugins {
    alias(libs.plugins.madai.android.library.compose)
    alias(libs.plugins.madai.android.screenshot)
}

android {
    namespace = "com.example.madai.core.ui"
}

dependencies {
    api(projects.core.designsystem)
    api(projects.core.model)
}
