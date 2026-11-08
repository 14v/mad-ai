package com.example.madai.feature.settings

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.madai.core.designsystem.component.BreezeLoadingWheel
import com.example.madai.core.designsystem.component.PreviewThemes
import com.example.madai.core.designsystem.icon.BreezeIcons
import com.example.madai.core.designsystem.theme.BreezeTheme
import com.example.madai.core.designsystem.theme.supportsDynamicTheming
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.ThemeConfig
import com.example.madai.core.model.WindSpeedUnit

private const val OPEN_METEO_URL = "https://open-meteo.com"

/**
 * @param showAsDialog `true` on wide windows, where settings float over the list-detail layout;
 * `false` on phones, where they are a regular full-screen destination.
 */
@Composable
fun SettingsRoute(
    showAsDialog: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val appVersion = remember(context) { context.appVersionName() }
    SettingsScreen(
        uiState = uiState,
        showAsDialog = showAsDialog,
        appVersion = appVersion,
        supportsDynamicColor = supportsDynamicTheming(),
        onTemperatureUnitChange = viewModel::setTemperatureUnit,
        onWindSpeedUnitChange = viewModel::setWindSpeedUnit,
        onThemeConfigChange = viewModel::setThemeConfig,
        onDynamicColorChange = viewModel::setDynamicColor,
        onDismiss = onDismiss,
        modifier = modifier,
    )
}

@Composable
internal fun SettingsScreen(
    uiState: SettingsUiState,
    showAsDialog: Boolean,
    appVersion: String,
    supportsDynamicColor: Boolean,
    onTemperatureUnitChange: (TemperatureUnit) -> Unit,
    onWindSpeedUnitChange: (WindSpeedUnit) -> Unit,
    onThemeConfigChange: (ThemeConfig) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val content: @Composable (Modifier) -> Unit = { contentModifier ->
        when (uiState) {
            SettingsUiState.Loading -> BreezeLoadingWheel(
                contentDescription = stringResource(R.string.feature_settings_loading),
                modifier = contentModifier,
            )

            is SettingsUiState.Success -> SettingsContent(
                settings = uiState,
                appVersion = appVersion,
                supportsDynamicColor = supportsDynamicColor,
                onTemperatureUnitChange = onTemperatureUnitChange,
                onWindSpeedUnitChange = onWindSpeedUnitChange,
                onThemeConfigChange = onThemeConfigChange,
                onDynamicColorChange = onDynamicColorChange,
                modifier = contentModifier,
            )
        }
    }
    if (showAsDialog) {
        SettingsDialogLayout(onDismiss = onDismiss, modifier = modifier, content = content)
    } else {
        SettingsFullScreenLayout(onDismiss = onDismiss, modifier = modifier, content = content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsFullScreenLayout(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.feature_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(painterResource(BreezeIcons.ArrowBack), stringResource(R.string.feature_settings_back))
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            content(
                Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
            )
        }
    }
}

/** Material 3 dialog anatomy: headline, scrollable body, actions. The dialog window comes from Navigation 3. */
@Composable
private fun SettingsDialogLayout(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(Modifier.padding(top = 24.dp, bottom = 8.dp)) {
            Text(
                text = stringResource(R.string.feature_settings_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            // `fill = false`: the dialog wraps short content but scrolls when the window is short.
            content(
                Modifier
                    .weight(1f, fill = false)
                    .padding(top = 8.dp),
            )
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(end = 16.dp),
            ) {
                Text(stringResource(R.string.feature_settings_done))
            }
        }
    }
}

@Composable
private fun SettingsContent(
    settings: SettingsUiState.Success,
    appVersion: String,
    supportsDynamicColor: Boolean,
    onTemperatureUnitChange: (TemperatureUnit) -> Unit,
    onWindSpeedUnitChange: (WindSpeedUnit) -> Unit,
    onThemeConfigChange: (ThemeConfig) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
    ) {
        SectionHeader(R.string.feature_settings_units)
        ChoiceSetting(
            title = R.string.feature_settings_temperature,
            options = TemperatureUnit.entries,
            selected = settings.temperatureUnit,
            label = TemperatureUnit::labelRes,
            onSelect = onTemperatureUnitChange,
        )
        ChoiceSetting(
            title = R.string.feature_settings_wind_speed,
            options = WindSpeedUnit.entries,
            selected = settings.windSpeedUnit,
            label = WindSpeedUnit::labelRes,
            onSelect = onWindSpeedUnitChange,
        )

        SectionHeader(R.string.feature_settings_appearance)
        ChoiceSetting(
            title = R.string.feature_settings_theme,
            options = ThemeConfig.entries,
            selected = settings.themeConfig,
            label = ThemeConfig::labelRes,
            onSelect = onThemeConfigChange,
        )
        // Wallpaper colors exist only on Android 12+; older devices always use the brand palette.
        if (supportsDynamicColor) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.feature_settings_dynamic_color)) },
                supportingContent = { Text(stringResource(R.string.feature_settings_dynamic_color_body)) },
                // The Switch is decorative: the whole row toggles, so the touch target is large
                // and TalkBack reads the row as one switch.
                trailingContent = { Switch(checked = settings.useDynamicColor, onCheckedChange = null) },
                colors = transparentListItemColors(),
                modifier = Modifier.toggleable(
                    value = settings.useDynamicColor,
                    role = Role.Switch,
                    onValueChange = onDynamicColorChange,
                ),
            )
        }

        SectionHeader(R.string.feature_settings_about)
        ListItem(
            headlineContent = { Text(stringResource(R.string.feature_settings_version)) },
            supportingContent = { Text(appVersion) },
            colors = transparentListItemColors(),
        )
        // Open-Meteo's CC BY 4.0 licence requires attribution.
        ListItem(
            headlineContent = { Text(stringResource(R.string.feature_settings_data_source)) },
            supportingContent = { Text(stringResource(R.string.feature_settings_data_source_body)) },
            colors = transparentListItemColors(),
            modifier = Modifier.clickable(role = Role.Button) { uriHandler.openUri(OPEN_METEO_URL) },
        )
    }
}

@Composable
private fun SectionHeader(@StringRes title: Int) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
    )
}

/** A labelled single-choice row of segmented buttons, for 2–3 short options. */
@Composable
private fun <T> ChoiceSetting(
    @StringRes title: Int,
    options: List<T>,
    selected: T,
    label: (T) -> Int,
    onSelect: (T) -> Unit,
) {
    Column(
        // 16dp matches ListItem, so every row shares one left edge.
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(title), style = MaterialTheme.typography.bodyLarge)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    shape = SegmentedButtonDefaults.itemShape(index, options.size),
                    label = { Text(stringResource(label(option))) },
                )
            }
        }
    }
}

@Composable
private fun transparentListItemColors() = ListItemDefaults.colors(containerColor = Color.Transparent)

@StringRes
private fun TemperatureUnit.labelRes(): Int = when (this) {
    TemperatureUnit.CELSIUS -> R.string.feature_settings_celsius
    TemperatureUnit.FAHRENHEIT -> R.string.feature_settings_fahrenheit
}

@StringRes
private fun WindSpeedUnit.labelRes(): Int = when (this) {
    WindSpeedUnit.KMH -> R.string.feature_settings_kmh
    WindSpeedUnit.MS -> R.string.feature_settings_ms
    WindSpeedUnit.MPH -> R.string.feature_settings_mph
}

@StringRes
private fun ThemeConfig.labelRes(): Int = when (this) {
    ThemeConfig.FOLLOW_SYSTEM -> R.string.feature_settings_theme_system
    ThemeConfig.LIGHT -> R.string.feature_settings_theme_light
    ThemeConfig.DARK -> R.string.feature_settings_theme_dark
}

private fun Context.appVersionName(): String {
    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
    } else {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(packageName, 0)
    }
    return info.versionName.orEmpty()
}

private val previewState = SettingsUiState.Success(
    temperatureUnit = TemperatureUnit.CELSIUS,
    windSpeedUnit = WindSpeedUnit.KMH,
    themeConfig = ThemeConfig.FOLLOW_SYSTEM,
    useDynamicColor = true,
)

@PreviewThemes
@Composable
private fun PreviewSettingsScreen() {
    BreezeTheme {
        SettingsScreen(
            uiState = previewState,
            showAsDialog = false,
            appVersion = "0.1.0",
            supportsDynamicColor = true,
            onTemperatureUnitChange = {},
            onWindSpeedUnitChange = {},
            onThemeConfigChange = {},
            onDynamicColorChange = {},
            onDismiss = {},
        )
    }
}

@PreviewThemes
@Composable
private fun PreviewSettingsDialog() {
    BreezeTheme {
        SettingsScreen(
            uiState = previewState,
            showAsDialog = true,
            appVersion = "0.1.0",
            supportsDynamicColor = true,
            onTemperatureUnitChange = {},
            onWindSpeedUnitChange = {},
            onThemeConfigChange = {},
            onDynamicColorChange = {},
            onDismiss = {},
        )
    }
}
