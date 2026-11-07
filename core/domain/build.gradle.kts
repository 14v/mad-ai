plugins {
    alias(libs.plugins.madai.android.library)
    alias(libs.plugins.madai.hilt)
}

android {
    namespace = "com.example.madai.core.domain"
}

dependencies {
    api(projects.core.data)
    api(projects.core.model)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(projects.core.testing)
}
