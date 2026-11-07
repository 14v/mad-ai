import com.example.madai.buildlogic.libs
import com.example.madai.buildlogic.library
import com.example.madai.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.dependencies

/** Hilt via KSP. Pure JVM modules get `hilt-core` only, Android modules get the full Gradle plugin. */
class HiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        apply(plugin = libs.pluginId("ksp"))
        dependencies {
            add("ksp", libs.library("hilt-compiler"))
        }

        pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
            dependencies { add("implementation", libs.library("hilt-core")) }
        }
        listOf("com.android.application", "com.android.library").forEach { androidPlugin ->
            pluginManager.withPlugin(androidPlugin) {
                apply(plugin = libs.pluginId("hilt"))
                dependencies { add("implementation", libs.library("hilt-android")) }
            }
        }
    }
}
