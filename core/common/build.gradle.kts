plugins {
    alias(libs.plugins.madai.jvm.library)
    alias(libs.plugins.madai.hilt)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}
