package com.example.madai.navigation

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.metadata
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategyScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class ListDetailSceneStrategyTest {
    private val list = NavEntry("list", metadata = metadata { put(ListPaneKey, true) }) {}
    private val detailA = NavEntry("detailA", metadata = metadata { put(DetailPaneKey, true) }) {}
    private val detailB = NavEntry("detailB", metadata = metadata { put(DetailPaneKey, true) }) {}
    private val other = NavEntry("other") {}

    private fun calculate(isWide: Boolean, vararg entries: NavEntry<String>): Scene<String>? =
        with(ListDetailSceneStrategy<String>(isWide, detailPlaceholder = {})) {
            SceneStrategyScope<String>().calculateScene(entries.toList())
        }

    @Test
    fun `compact windows fall back to single pane`() {
        assertNull(calculate(isWide = false, list, detailA))
    }

    @Test
    fun `wide window shows list and detail side by side`() {
        val scene = assertIs<ListDetailScene<String>>(calculate(isWide = true, list, detailA))

        assertEquals(listOf(list, detailA), scene.entries)
        assertEquals(listOf(list), scene.previousEntries)
    }

    @Test
    fun `wide window shows a placeholder when only the list is on the stack`() {
        val scene = assertIs<ListDetailScene<String>>(calculate(isWide = true, list))

        assertNull(scene.detail)
    }

    @Test
    fun `changing the detail keeps the scene key so the list pane is not re-animated`() {
        val first = calculate(isWide = true, list, detailA)!!
        val second = calculate(isWide = true, list, detailB)!!

        assertEquals(first.key, second.key)
    }

    @Test
    fun `entries without pane metadata are left to other strategies`() {
        assertNull(calculate(isWide = true, list, other))
        assertNull(calculate(isWide = true, detailA))
    }
}
