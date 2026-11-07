import com.android.build.api.dsl.LibraryExtension
import com.example.madai.buildlogic.libs
import com.example.madai.buildlogic.library
import com.example.madai.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** A feature module: Compose UI + Hilt + ViewModel + Navigation 3, depending on core modules only. */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        apply(plugin = "madai.android.library.compose")
        apply(plugin = "madai.hilt")
        // Navigation keys are @Serializable so the back stack survives process death.
        apply(plugin = libs.pluginId("kotlin-serialization"))

        extensions.configure<LibraryExtension> {
            // Robolectric needs merged resources to render Compose UI tests on the JVM.
            testOptions.unitTests.isIncludeAndroidResources = true
        }

        dependencies {
            add("implementation", project(":core:ui"))
            add("implementation", project(":core:designsystem"))
            add("implementation", project(":core:data"))

            add("implementation", libs.library("androidx-hilt-lifecycle-viewmodel-compose"))
            add("implementation", libs.library("androidx-lifecycle-runtime-compose"))
            add("implementation", libs.library("androidx-lifecycle-viewmodel-compose"))
            add("implementation", libs.library("androidx-navigation3-runtime"))
            add("implementation", libs.library("kotlinx-serialization-core"))

            add("testImplementation", project(":core:testing"))
            add("testImplementation", libs.library("androidx-compose-ui-test-junit4"))
            add("testImplementation", libs.library("robolectric"))
            add("debugImplementation", libs.library("androidx-compose-ui-test-manifest"))
        }
    }
}
