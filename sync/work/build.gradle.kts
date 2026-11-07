plugins {
    alias(libs.plugins.madai.android.library)
    alias(libs.plugins.madai.hilt)
}

android {
    namespace = "com.example.madai.sync.work"
}

dependencies {
    implementation(projects.core.data)
    implementation(libs.androidx.work.ktx)
    implementation(libs.androidx.hilt.work)
    implementation(libs.kotlinx.coroutines.core)
    ksp(libs.androidx.hilt.compiler)

    testImplementation(projects.core.testing)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.work.testing)
    testImplementation(libs.robolectric)
}
