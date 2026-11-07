package com.example.madai.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

private val JAVA_VERSION = JavaVersion.VERSION_17
private val JVM_TARGET = JvmTarget.JVM_17

/**
 * Shared Android configuration for application and library modules.
 * Kotlin compilation is provided by AGP 9 built-in Kotlin support (no `kotlin-android` plugin).
 */
internal fun Project.configureKotlinAndroid(commonExtension: CommonExtension) {
    with(commonExtension) {
        compileSdk = libs.version("androidCompileSdk").toInt()
        defaultConfig.minSdk = libs.version("androidMinSdk").toInt()
        compileOptions.sourceCompatibility = JAVA_VERSION
        compileOptions.targetCompatibility = JAVA_VERSION
        lint.abortOnError = true
        lint.checkDependencies = true
    }
    configureKotlinCompilation()

    tasks.withType<Test>().configureEach {
        // Robolectric's Android 16+ sandbox reflects into JDK internals.
        jvmArgs("--add-opens=java.base/jdk.internal.access=ALL-UNNAMED")
    }
}

internal fun Project.configureKotlinJvm() {
    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JAVA_VERSION
        targetCompatibility = JAVA_VERSION
    }
    configureKotlinCompilation()
}

private fun Project.configureKotlinCompilation() {
    tasks.withType<KotlinCompilationTask<*>>().configureEach {
        compilerOptions {
            if (this is org.jetbrains.kotlin.gradle.dsl.KotlinJvmCompilerOptions) {
                jvmTarget.set(JVM_TARGET)
            }
            val warningsAsErrors = providers.gradleProperty("warningsAsErrors").orNull.toBoolean()
            allWarningsAsErrors.set(warningsAsErrors)
        }
    }
}
