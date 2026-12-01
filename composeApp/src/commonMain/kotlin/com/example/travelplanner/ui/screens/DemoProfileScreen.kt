package com.example.travelplanner.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.companion_rohan
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.icon_profile
import com.example.travelplanner.resources.orbit_globe
import com.example.travelplanner.resources.profile_companions
import com.example.travelplanner.resources.profile_companions_description
import com.example.travelplanner.resources.profile_continue_guest
import com.example.travelplanner.resources.profile_demo_active
import com.example.travelplanner.resources.profile_demo_active_description
import com.example.travelplanner.resources.profile_demo_sign_in
import com.example.travelplanner.resources.profile_demo_sign_out
import com.example.travelplanner.resources.profile_guest
import com.example.travelplanner.resources.profile_guest_description
import com.example.travelplanner.resources.profile_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DemoProfileScreen(
    isDemoActive: Boolean,
    saving: Boolean,
    onToggleDemo: (Boolean) -> Unit,
    onOpenCompanions: () -> Unit,
    onBack: () -> Unit,
) {
    OrbitFeatureScreen(title = stringResource(Res.string.profile_title), onBack = onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            DemoProfileCard(isDemoActive)
            if (!isDemoActive) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TripPrimaryButton(
                        stringResource(Res.string.profile_demo_sign_in),
                        enabled = !saving,
                        onClick = { onToggleDemo(true) },
                    )
                    TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(stringResource(Res.string.profile_continue_guest), textAlign = TextAlign.Center)
                    }
                }
            }
            ProfileCompanionsLink(onOpenCompanions)
            if (isDemoActive) {
                OutlinedButton(
                    onClick = { onToggleDemo(false) },
                    enabled = !saving,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(stringResource(Res.string.profile_demo_sign_out), textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun DemoProfileCard(isDemoActive: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier.size(68.dp).background(colors.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(if (isDemoActive) Res.drawable.companion_rohan else Res.drawable.orbit_globe),
                    contentDescription = null,
                    colorFilter = if (isDemoActive) null else ColorFilter.tint(colors.onPrimaryContainer),
                    contentScale = ContentScale.Crop,
                    modifier = if (isDemoActive) Modifier.size(68.dp).clip(CircleShape) else Modifier.size(36.dp),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    stringResource(if (isDemoActive) Res.string.profile_demo_active else Res.string.profile_guest),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    stringResource(
                        if (isDemoActive) Res.string.profile_demo_active_description else Res.string.profile_guest_description,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ProfileCompanionsLink(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(42.dp).background(colors.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(Res.drawable.icon_profile),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(colors.onPrimaryContainer),
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    stringResource(Res.string.profile_companions),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    stringResource(Res.string.profile_companions_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Image(
                painter = painterResource(Res.drawable.icon_back),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.onSurfaceVariant),
                modifier = Modifier.size(14.dp).rotate(180f),
            )
        }
    }
}
