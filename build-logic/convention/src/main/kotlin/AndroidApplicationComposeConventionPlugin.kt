import com.android.build.api.dsl.ApplicationExtension
import com.example.madai.buildlogic.configureAndroidCompose
import com.example.madai.buildlogic.libs
import com.example.madai.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.getByType

class AndroidApplicationComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        apply(plugin = libs.pluginId("android-application"))
        apply(plugin = libs.pluginId("compose"))
        configureAndroidCompose(extensions.getByType<ApplicationExtension>())
    }
}
