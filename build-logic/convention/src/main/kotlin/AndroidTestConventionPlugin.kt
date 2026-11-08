import com.android.build.api.dsl.TestExtension
import com.example.madai.buildlogic.configureKotlinAndroid
import com.example.madai.buildlogic.configureSpotless
import com.example.madai.buildlogic.libs
import com.example.madai.buildlogic.pluginId
import com.example.madai.buildlogic.version
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

/** A standalone instrumented test module (`com.android.test`), e.g. macrobenchmarks. */
class AndroidTestConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        apply(plugin = libs.pluginId("android-test"))

        extensions.configure<TestExtension> {
            configureKotlinAndroid(this)
            defaultConfig.targetSdk = libs.version("androidTargetSdk").toInt()
        }
        configureSpotless()
    }
}
