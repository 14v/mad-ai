import com.android.build.api.dsl.LibraryExtension
import com.example.madai.buildlogic.libs
import com.example.madai.buildlogic.library
import com.example.madai.buildlogic.pluginId
import io.github.takahirom.roborazzi.RoborazziExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType

/**
 * Screenshot tests with Roborazzi on the JVM (Robolectric native graphics, no emulator).
 *
 * Every `@Preview` in the module's own package becomes a screenshot test automatically
 * (ComposablePreviewScanner), so previews double as visual regression tests.
 * Reference images live in `src/test/screenshots` and are committed.
 *
 * - `./gradlew recordRoborazziDebug`: (re)record reference images
 * - `./gradlew verifyRoborazziDebug`: fail on any visual difference (run on CI)
 */
class AndroidScreenshotConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        apply(plugin = libs.pluginId("roborazzi"))

        val android = extensions.getByType<LibraryExtension>()
        android.testOptions.unitTests.isIncludeAndroidResources = true
        tasks.withType<Test>().configureEach {
            // Renders with the real hardware pipeline, so shadows and elevation match a device.
            systemProperty("robolectric.pixelCopyRenderMode", "hardware")
        }

        extensions.configure<RoborazziExtension> {
            outputDir.set(layout.projectDirectory.dir("src/test/screenshots"))
            generateComposePreviewRobolectricTests {
                enable.set(true)
                // Only this module's previews; dependencies' previews are tested in their own module.
                packages.set(provider { listOf(checkNotNull(android.namespace)) })
                includePrivatePreviews.set(true)
                robolectricConfig.set(
                    mapOf("sdk" to "[36]", "qualifiers" to "RobolectricDeviceQualifiers.Pixel5"),
                )
            }
        }

        dependencies {
            add("testImplementation", libs.library("roborazzi"))
            add("testImplementation", libs.library("roborazzi-compose"))
            add("testImplementation", libs.library("roborazzi-previewScannerSupport"))
            add("testImplementation", libs.library("composablePreviewScanner-android"))
            add("testImplementation", libs.library("robolectric"))
            add("testImplementation", libs.library("junit4"))
            add("testImplementation", libs.library("androidx-compose-ui-test-junit4"))
            add("debugImplementation", libs.library("androidx-compose-ui-test-manifest"))
        }
    }
}
