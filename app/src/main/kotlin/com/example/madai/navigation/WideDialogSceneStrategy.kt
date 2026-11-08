package com.example.madai.navigation

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope

/**
 * Shows entries marked with [DialogSceneStrategy.dialog] as dialogs, but only on wide windows.
 * On compact windows it returns `null`, so the same entry is a regular full-screen destination —
 * a full-screen dialog on a phone is just a worse screen.
 */
class WideDialogSceneStrategy<T : Any>(val isWide: Boolean) : SceneStrategy<T> {
    private val dialogStrategy = DialogSceneStrategy<T>()

    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? =
        if (isWide) with(dialogStrategy) { calculateScene(entries) } else null
}
