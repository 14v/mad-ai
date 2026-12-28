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

// Taken by ReadmeScreenshotTest. Copied, not moved: verifyRoborazziDebug compares with the originals.
tasks.register<Copy>("updateReadmeScreenshots") {
    group = "documentation"
    description = "Records the README screenshots and copies them to the root readme folder."
    dependsOn("recordRoborazziDebug")
    from(layout.projectDirectory.dir("src/test/screenshots/readme"))
    into(layout.settingsDirectory.dir("readme"))
}
