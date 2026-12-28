package com.example.madai.ui

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.metadata
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.example.madai.R
import com.example.madai.core.designsystem.component.BreezeMessage
import com.example.madai.core.designsystem.icon.BreezeIcons
import com.example.madai.feature.forecast.CityListNavKey
import com.example.madai.feature.forecast.ForecastNavKey
import com.example.madai.feature.forecast.citylist.CityListRoute
import com.example.madai.feature.forecast.detail.ForecastRoute
import com.example.madai.feature.search.SearchNavKey
import com.example.madai.feature.search.SearchRoute
import com.example.madai.feature.settings.SettingsNavKey
import com.example.madai.feature.settings.SettingsRoute
import com.example.madai.navigation.BreezeNavigator
import com.example.madai.navigation.DetailPaneKey
import com.example.madai.navigation.ListPaneKey
import com.example.madai.navigation.WideDialogSceneStrategy
import com.example.madai.navigation.rememberListDetailSceneStrategy

/**
 * Root composable: the navigation graph.
 *
 * The back stack starts as [city list, forecast of the last viewed city], so phones open straight
 * into the forecast and Back reveals the list, while wide windows show both side by side.
 * `rememberNavBackStack` persists it across configuration changes and process death.
 */
@Composable
fun BreezeApp(initialCityId: Long?, modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(
        *listOfNotNull(CityListNavKey, initialCityId?.let(::ForecastNavKey)).toTypedArray(),
    )
    val navigator = remember(backStack) { BreezeNavigator(backStack) }
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(detailPlaceholder = { DetailPlaceholder() })
    val isWide = listDetailStrategy.isWide
    val dialogStrategy = remember(isWide) { WideDialogSceneStrategy<NavKey>(isWide) }

    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        NavDisplay(
            backStack = backStack,
            onBack = navigator::goBack,
            entryDecorators = listOf(
                // Keeps rememberSaveable state per entry, then scopes ViewModels to each entry.
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            // Dialogs first: they overlay whatever scene the remaining entries form (e.g. list-detail).
            sceneStrategies = listOf(dialogStrategy, listDetailStrategy),
            transitionSpec = { slideForward() },
            popTransitionSpec = { slideBack() },
            predictivePopTransitionSpec = { slideBack() },
            entryProvider = entryProvider {
                entry<CityListNavKey>(metadata = metadata { put(ListPaneKey, true) }) {
                    CityListRoute(
                        onCityClick = navigator::openCity,
                        onManageCitiesClick = navigator::openSearch,
                        onSettingsClick = navigator::openSettings,
                    )
                }
                entry<ForecastNavKey>(metadata = metadata { put(DetailPaneKey, true) }) { key ->
                    ForecastRoute(
                        cityId = key.cityId,
                        // On wide windows the forecast always sits next to the list.
                        showBackButton = !isWide,
                        onBackClick = navigator::goBack,
                        onCityMissing = { navigator.closeCity(key.cityId) },
                    )
                }
                entry<SearchNavKey> {
                    SearchRoute(
                        onOpenCity = navigator::openCity,
                        onBackClick = navigator::goBack,
                    )
                }
                // Dialog on tablets/foldables (see WideDialogSceneStrategy), full screen on phones.
                entry<SettingsNavKey>(metadata = DialogSceneStrategy.dialog(DialogProperties())) {
                    SettingsRoute(showAsDialog = isWide, onDismiss = navigator::goBack)
                }
            },
        )
    }
}

// Screens slide over each other. The default crossfade shows both at once, which looks broken with
// the animated weather background.
private fun slideForward() = ContentTransform(
    targetContentEnter = slideInHorizontally(tween(NAV_TRANSITION_MILLIS)) { width -> width },
    initialContentExit = slideOutHorizontally(tween(NAV_TRANSITION_MILLIS)) { width -> -width / 4 },
)

private fun slideBack() = ContentTransform(
    targetContentEnter = slideInHorizontally(tween(NAV_TRANSITION_MILLIS)) { width -> -width / 4 },
    initialContentExit = slideOutHorizontally(tween(NAV_TRANSITION_MILLIS)) { width -> width },
)

private const val NAV_TRANSITION_MILLIS = 350

@Composable
private fun DetailPlaceholder() {
    BreezeMessage(icon = BreezeIcons.LocationCity, title = stringResource(R.string.select_city))
}
