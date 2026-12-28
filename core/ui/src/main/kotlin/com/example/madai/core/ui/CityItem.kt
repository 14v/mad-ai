package com.example.madai.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.madai.core.designsystem.component.PreviewThemes
import com.example.madai.core.designsystem.theme.BreezeTheme
import com.example.madai.core.model.City

/** A row showing a city's flag, name and "region, country". */
@Composable
fun CityItem(
    city: City,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    ListItem(
        modifier = modifier.clickable(onClick = onClick),
        headlineContent = { Text(city.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = city.subtitle()?.let { subtitle ->
            { Text(subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        },
        leadingContent = {
            Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                Text(countryFlagEmoji(city.countryCode) ?: "🌍", style = MaterialTheme.typography.headlineSmall)
            }
        },
        trailingContent = trailingContent,
        colors = if (selected) {
            ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        } else {
            ListItemDefaults.colors()
        },
    )
}

private fun City.subtitle(): String? = listOfNotNull(region, country).distinct().joinToString(", ").ifEmpty { null }

@PreviewThemes
@Composable
private fun CityItemPreview() {
    BreezeTheme {
        Surface {
            CityItem(
                city = City(1, "Newcastle", "New South Wales", "Australia", "AU", -32.9, 151.8, "Australia/Sydney"),
                onClick = {},
                selected = true,
            )
        }
    }
}
