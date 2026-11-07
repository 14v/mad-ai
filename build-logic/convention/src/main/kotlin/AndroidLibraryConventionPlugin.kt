import com.android.build.api.dsl.LibraryExtension
import com.example.madai.buildlogic.configureKotlinAndroid
import com.example.madai.buildlogic.configureSpotless
import com.example.madai.buildlogic.libs
import com.example.madai.buildlogic.library
import com.example.madai.buildlogic.pluginId
import com.example.madai.buildlogic.version
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        apply(plugin = libs.pluginId("android-library"))

        extensions.configure<LibraryExtension> {
            configureKotlinAndroid(this)
            defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            testOptions.targetSdk = libs.version("androidTargetSdk").toInt()
            testOptions.animationsDisabled = true
            lint.targetSdk = libs.version("androidTargetSdk").toInt()
            // ":core:designsystem" -> "core_designsystem_" to avoid resource clashes between modules.
            resourcePrefix = path.split("""\W""".toRegex()).drop(1).distinct()
                .joinToString(separator = "_").lowercase() + "_"
        }
        dependencies {
            add("testImplementation", libs.library("kotlin-test"))
            add("testImplementation", libs.library("junit4"))
            add("androidTestImplementation", libs.library("kotlin-test"))
            add("androidTestImplementation", libs.library("androidx-test-runner"))
        }
        configureSpotless()
    }
}
