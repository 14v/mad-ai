package com.example.madai.buildlogic

import com.diffplug.gradle.spotless.SpotlessExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

/** Formatting & static checks: ktlint (android_studio style) + Compose rules. */
internal fun Project.configureSpotless() {
    apply(plugin = libs.pluginId("spotless"))
    extensions.configure<SpotlessExtension> {
        val ktlintVersion = libs.version("ktlint")
        kotlin {
            target("src/**/*.kt")
            targetExclude("**/build/**")
            ktlint(ktlintVersion).customRuleSets(
                listOf("io.nlopez.compose.rules:ktlint:${libs.version("composeRules")}"),
            )
        }
        kotlinGradle {
            target("*.kts")
            ktlint(ktlintVersion)
        }
    }
}
