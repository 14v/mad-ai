plugins {
    alias(libs.plugins.madai.android.library)
}

android {
    namespace = "com.example.madai.core.testing"
}

dependencies {
    api(projects.core.data)
    api(projects.core.model)
    api(libs.junit4)
    api(libs.kotlin.test)
    api(libs.kotlinx.coroutines.test)
    api(libs.turbine)
}
