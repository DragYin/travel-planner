package com.example.travelplanner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.core_loading
import com.example.travelplanner.resources.core_retry
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun OrbitLoadingContent() {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(Res.string.core_loading)
    Box(Modifier.fillMaxSize().background(colors.background), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(64.dp).background(colors.surfaceContainerLow, CircleShape)
                .border(1.dp, colors.outlineVariant, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(30.dp).semantics { contentDescription = label },
                strokeWidth = 3.dp,
                color = colors.primary,
                trackColor = colors.primaryContainer,
            )
        }
    }
}

@Composable
internal fun OrbitUnavailableContent(title: String, onBack: () -> Unit, onRetry: (() -> Unit)? = null) {
    OrbitFeatureScreen(title = title, onBack = onBack) {
        if (onRetry != null) {
            TripPrimaryButton(stringResource(Res.string.core_retry), enabled = true, onClick = onRetry)
        }
    }
}
