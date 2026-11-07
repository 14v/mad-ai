import androidx.room.gradle.RoomExtension
import com.example.madai.buildlogic.libs
import com.example.madai.buildlogic.library
import com.example.madai.buildlogic.pluginId
import com.google.devtools.ksp.gradle.KspExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidRoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        apply(plugin = libs.pluginId("room"))
        apply(plugin = libs.pluginId("ksp"))

        extensions.configure<KspExtension> {
            arg("room.generateKotlin", "true")
        }
        extensions.configure<RoomExtension> {
            // Exported schemas are committed and used for migration tests.
            schemaDirectory("$projectDir/schemas")
        }
        dependencies {
            add("implementation", libs.library("androidx-room-runtime"))
            add("implementation", libs.library("androidx-room-ktx"))
            add("ksp", libs.library("androidx-room-compiler"))
            add("androidTestImplementation", libs.library("androidx-room-testing"))
        }
    }
}
