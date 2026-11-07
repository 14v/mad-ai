import com.example.madai.buildlogic.configureKotlinJvm
import com.example.madai.buildlogic.configureSpotless
import com.example.madai.buildlogic.libs
import com.example.madai.buildlogic.library
import com.example.madai.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.dependencies

/** Pure Kotlin/JVM module (no Android dependencies) — fast to build and test. */
class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        apply(plugin = libs.pluginId("kotlin-jvm"))
        configureKotlinJvm()
        dependencies {
            add("testImplementation", libs.library("kotlin-test"))
            add("testImplementation", libs.library("junit4"))
        }
        configureSpotless()
    }
}
