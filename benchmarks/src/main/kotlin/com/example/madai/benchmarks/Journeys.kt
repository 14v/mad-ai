package com.example.madai.benchmarks

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.textAsString
import androidx.test.uiautomator.uiAutomator

/** The release app (no `.debug` suffix): profiles and benchmarks must measure what users run. */
const val PACKAGE_NAME = "com.example.madai"

/*
 * User journeys shared by the baseline profile generator and the benchmarks.
 * Elements are found by their accessibility text, the same way TalkBack users find them,
 * so no test-only tags are needed in production code. The texts are the English strings.
 */

/** Waits for the first frame of real content: the city list's top bar. */
fun MacrobenchmarkScope.waitForCityList() = uiAutomator {
    onElement { contentDescription?.toString() == "Manage cities" }
}

/** Searches for [name] and adds the first result, which opens its forecast. Needs network. */
fun MacrobenchmarkScope.addCity(name: String) = uiAutomator {
    onElement { contentDescription?.toString() == "Manage cities" }.click()
    onElement { isEditable }.text = name
    onElement(timeoutMs = 15_000) { textAsString() == name && isClickable }.click()
    // The forecast's city name is a heading (search's own "Back" button would match too early).
    onElement(timeoutMs = 15_000) { textAsString() == name && isHeading }
}

fun MacrobenchmarkScope.openSettingsAndBack() = uiAutomator {
    onElement { contentDescription?.toString() == "Settings" }.click()
    onElement { textAsString() == "Units" }
    pressBack()
}

fun MacrobenchmarkScope.goBackToCityList() = uiAutomator {
    pressBack()
    onElement { contentDescription?.toString() == "Manage cities" }
}
