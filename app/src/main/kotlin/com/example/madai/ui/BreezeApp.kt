package com.example.madai.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.madai.feature.search.SearchRoute

/** Root composable. Navigation 3 replaces this single destination in the next step. */
@Composable
fun BreezeApp(modifier: Modifier = Modifier) {
    SearchRoute(
        onOpenCity = { /* Forecast screen arrives with navigation in the next step. */ },
        modifier = modifier,
    )
}
