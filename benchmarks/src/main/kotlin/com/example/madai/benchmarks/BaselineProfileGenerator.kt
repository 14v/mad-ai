package com.example.madai.benchmarks

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates `app/src/release/generated/baselineProfiles/baseline-prof.txt`:
 * the classes and methods used on startup and in the main journeys are AOT-compiled at install
 * time, instead of being interpreted/JIT-compiled on first use.
 *
 * Run with `./gradlew :app:generateBaselineProfile` (uses a Gradle managed emulator).
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() = rule.collect(packageName = PACKAGE_NAME, includeInStartupProfile = true) {
        pressHome()
        startActivityAndWait()
        waitForCityList()

        // First launch: empty list → search → add a city → its forecast.
        addCity("Berlin")
        goBackToCityList()
        openSettingsAndBack()
    }
}
