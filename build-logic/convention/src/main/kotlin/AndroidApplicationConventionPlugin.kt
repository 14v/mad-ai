import com.android.build.api.dsl.ApplicationExtension
import com.example.madai.buildlogic.configureKotlinAndroid
import com.example.madai.buildlogic.configureSpotless
import com.example.madai.buildlogic.libs
import com.example.madai.buildlogic.pluginId
import com.example.madai.buildlogic.version
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        apply(plugin = libs.pluginId("android-application"))

        extensions.configure<ApplicationExtension> {
            configureKotlinAndroid(this)
            defaultConfig.targetSdk = libs.version("androidTargetSdk").toInt()
            testOptions.animationsDisabled = true
        }
        configureSpotless()
    }
}
