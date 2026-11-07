package com.example.madai.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.madai.core.designsystem.theme.BreezeTheme

/** Centered progress indicator that fills the available space. */
@Composable
fun BreezeLoadingWheel(contentDescription: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@PreviewThemes
@Composable
private fun BreezeLoadingWheelPreview() {
    BreezeTheme { BreezeLoadingWheel(contentDescription = "Loading") }
}
