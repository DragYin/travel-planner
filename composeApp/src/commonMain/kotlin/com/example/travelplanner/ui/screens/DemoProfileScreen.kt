package com.example.travelplanner.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.trip.LocalTravelerProfile
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.companion_rohan
import com.example.travelplanner.resources.companions_blogger
import com.example.travelplanner.resources.core_settings
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.icon_profile
import com.example.travelplanner.resources.orbit_globe
import com.example.travelplanner.resources.profile_companions
import com.example.travelplanner.resources.profile_companions_description
import com.example.travelplanner.resources.profile_continue_guest
import com.example.travelplanner.resources.profile_demo_active
import com.example.travelplanner.resources.profile_demo_sign_in
import com.example.travelplanner.resources.profile_demo_sign_out
import com.example.travelplanner.resources.profile_guest
import com.example.travelplanner.resources.profile_guest_description
import com.example.travelplanner.resources.profile_settings_description
import com.example.travelplanner.resources.profile_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DemoProfileScreen(
    isDemoActive: Boolean,
    saving: Boolean,
    onToggleDemo: (Boolean) -> Unit,
    onOpenCompanions: () -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit,
    profile: LocalTravelerProfile? = null,
) {
    OrbitFeatureScreen(title = stringResource(Res.string.profile_title), onBack = onBack, compactHeader = true) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            if (isDemoActive) {
                DemoProfileSummary(profile)
            } else {
                GuestProfileActions(saving, onSignIn = { onToggleDemo(true) }, onBack = onBack)
            }
            val separator = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            Column(Modifier.fillMaxWidth()) {
                HorizontalDivider(thickness = Dp.Hairline, color = separator)
                ProfileLink(
                    stringResource(Res.string.profile_companions),
                    stringResource(Res.string.profile_companions_description),
                    onOpenCompanions,
                ) { tint ->
                    Image(
                        painterResource(Res.drawable.icon_profile),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        colorFilter = ColorFilter.tint(tint),
                    )
                }
                HorizontalDivider(thickness = Dp.Hairline, color = separator)
                ProfileLink(
                    stringResource(Res.string.core_settings),
                    stringResource(Res.string.profile_settings_description),
                    onOpenSettings,
                ) { tint -> SettingsGlyph(tint) }
                HorizontalDivider(thickness = Dp.Hairline, color = separator)
            }
            if (isDemoActive) {
                TextButton(
                    onClick = { onToggleDemo(false) },
                    enabled = !saving,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(Res.string.profile_demo_sign_out))
                }
            }
        }
    }
}

@Composable
private fun GuestProfileActions(saving: Boolean, onSignIn: () -> Unit, onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier.size(52.dp).background(colors.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(Res.drawable.orbit_globe),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.onPrimaryContainer),
                modifier = Modifier.size(30.dp),
            )
        }
        Text(
            stringResource(Res.string.profile_guest),
            color = tripAccent(),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(Res.string.profile_guest_description),
            modifier = Modifier.widthIn(max = 280.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TripPrimaryButton(
                stringResource(Res.string.profile_demo_sign_in),
                enabled = !saving,
                onClick = onSignIn,
                planningStep = true,
            )
            TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(Res.string.profile_continue_guest), textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun DemoProfileSummary(profile: LocalTravelerProfile?) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Image(
            painterResource(Res.drawable.companion_rohan),
            contentDescription = null,
            modifier = Modifier.size(48.dp).clip(CircleShape),
            contentScale = ContentScale.Crop,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                profile?.name ?: DefaultTravelerName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                profile?.role ?: stringResource(Res.string.companions_blogger),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Text(
                stringResource(Res.string.profile_demo_active),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ProfileLink(title: String, description: String, onClick: () -> Unit, icon: @Composable (Color) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(38.dp).background(colors.surfaceContainerHigh, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                icon(colors.onSurfaceVariant)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    description,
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
