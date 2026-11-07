package com.example.madai.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.contains
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import androidx.window.core.layout.WindowSizeClass

/** Marks an entry as the list pane of a list-detail layout. */
data object ListPaneKey : NavMetadataKey<Boolean>

/** Marks an entry as the detail pane of a list-detail layout. */
data object DetailPaneKey : NavMetadataKey<Boolean>

private const val LIST_PANE_WEIGHT = 0.4f
private const val DETAIL_PANE_WEIGHT = 0.6f

/**
 * Shows a list entry and the detail entry on top of it side by side on wide windows.
 * On compact windows it returns `null`, so `NavDisplay` falls back to single-pane navigation.
 *
 * A small custom strategy, rather than the alpha `material3-adaptive-navigation3` artifact.
 */
class ListDetailSceneStrategy<T : Any>(val isWide: Boolean, private val detailPlaceholder: @Composable () -> Unit) :
    SceneStrategy<T> {

    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        if (!isWide) return null
        val last = entries.lastOrNull() ?: return null
        return when {
            ListPaneKey in last.metadata -> ListDetailScene(
                list = last,
                detail = null,
                previousEntries = entries.dropLast(1),
                placeholder = detailPlaceholder,
            )

            DetailPaneKey in last.metadata -> {
                val list = entries.getOrNull(entries.lastIndex - 1)?.takeIf { ListPaneKey in it.metadata }
                    ?: return null
                ListDetailScene(
                    list = list,
                    detail = last,
                    previousEntries = entries.dropLast(1),
                    placeholder = detailPlaceholder,
                )
            }

            else -> null
        }
    }
}

internal class ListDetailScene<T : Any>(
    val list: NavEntry<T>,
    val detail: NavEntry<T>?,
    override val previousEntries: List<NavEntry<T>>,
    private val placeholder: @Composable () -> Unit,
) : Scene<T> {
    // Same key while only the detail changes, so NavDisplay doesn't animate the whole scene.
    override val key: Any = "ListDetail" to list.contentKey
    override val entries: List<NavEntry<T>> = listOfNotNull(list, detail)

    override val content: @Composable () -> Unit = {
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.weight(LIST_PANE_WEIGHT)) { list.Content() }
            VerticalDivider(Modifier.fillMaxHeight())
            Box(Modifier.weight(DETAIL_PANE_WEIGHT)) {
                detail?.Content() ?: placeholder()
            }
        }
    }

    override fun equals(other: Any?): Boolean = other is ListDetailScene<*> &&
        list == other.list &&
        detail == other.detail &&
        previousEntries == other.previousEntries

    override fun hashCode(): Int = (list.hashCode() * 31 + detail.hashCode()) * 31 + previousEntries.hashCode()
}

/** Two panes from the "medium" width class (600dp: large phones in landscape, foldables, tablets). */
@Composable
fun <T : Any> rememberListDetailSceneStrategy(detailPlaceholder: @Composable () -> Unit): ListDetailSceneStrategy<T> {
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    val isWide = windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
    return remember(isWide) { ListDetailSceneStrategy(isWide, detailPlaceholder) }
}
