package com.example.madai.navigation

import androidx.compose.ui.window.DialogProperties
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.scene.OverlayScene
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategyScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class WideDialogSceneStrategyTest {
    private val screen = NavEntry("screen") {}
    private val dialog = NavEntry("dialog", metadata = DialogSceneStrategy.dialog(DialogProperties())) {}

    private fun calculate(isWide: Boolean, vararg entries: NavEntry<String>): Scene<String>? =
        with(WideDialogSceneStrategy<String>(isWide)) {
            SceneStrategyScope<String>().calculateScene(entries.toList())
        }

    @Test
    fun `compact windows show dialog entries full screen`() {
        assertNull(calculate(isWide = false, screen, dialog))
    }

    @Test
    fun `wide windows show dialog entries over the previous scene`() {
        val scene = assertIs<OverlayScene<String>>(calculate(isWide = true, screen, dialog))

        assertEquals(listOf(screen), scene.previousEntries)
    }

    @Test
    fun `entries without dialog metadata are left to other strategies`() {
        assertNull(calculate(isWide = true, screen))
    }
}
