package com.example.madai.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeCompilerGradlePluginExtension

/**
 * Enables Compose for an Android module.
 *
 * Compose compiler metrics/reports can be generated with:
 * `./gradlew assembleRelease -PenableComposeCompilerReports=true`
 */
internal fun Project.configureAndroidCompose(commonExtension: CommonExtension) {
    commonExtension.buildFeatures.compose = true

    dependencies {
        val bom = libs.library("androidx-compose-bom")
        add("implementation", platform(bom))
        add("androidTestImplementation", platform(bom))
        add("implementation", libs.library("androidx-compose-ui-tooling-preview"))
        add("debugImplementation", libs.library("androidx-compose-ui-tooling"))
    }

    extensions.configure<ComposeCompilerGradlePluginExtension> {
        val reportsEnabled = providers.gradleProperty("enableComposeCompilerReports").map(String::toBoolean)
        val outputDir = layout.buildDirectory.dir("compose_compiler")
        metricsDestination.set(outputDir.zip(reportsEnabled) { dir, enabled -> dir.takeIf { enabled } })
        reportsDestination.set(outputDir.zip(reportsEnabled) { dir, enabled -> dir.takeIf { enabled } })
        stabilityConfigurationFiles.add(
            rootProject.layout.projectDirectory.file("compose_compiler_config.conf"),
        )
    }
}
