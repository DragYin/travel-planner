package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.trip.LocalTravelerProfile
import com.example.travelplanner.data.trip.SyncStatus
import com.example.travelplanner.resources.sync_now
import com.example.travelplanner.resources.sync_working
import com.example.travelplanner.resources.sync_current
import com.example.travelplanner.resources.sync_offline
import com.example.travelplanner.resources.sync_error
import com.example.travelplanner.resources.sync_size
import com.example.travelplanner.resources.sync_conflict
import com.example.travelplanner.resources.sync_expired
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.account_reissue
import com.example.travelplanner.resources.account_reissue_description
import com.example.travelplanner.resources.core_settings
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.icon_profile
import com.example.travelplanner.resources.profile_account_description
import com.example.travelplanner.resources.profile_companions
import com.example.travelplanner.resources.profile_companions_description
import com.example.travelplanner.resources.profile_guest_description
import com.example.travelplanner.resources.profile_settings_description
import com.example.travelplanner.resources.profile_sign_in
import com.example.travelplanner.resources.profile_sign_out
import com.example.travelplanner.resources.profile_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProfileScreen(
    username: String?,
    profile: LocalTravelerProfile?,
    syncStatus: SyncStatus,
    onSync: () -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onReissue: () -> Unit,
    onEdit: () -> Unit,
    onOpenCompanions: () -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit,
) {
    OrbitFeatureScreen(title = stringResource(Res.string.profile_title), onBack = onBack, compactHeader = true) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TravelerProfileRow(profile, username, travelerFont(), 76.dp, enabled = true, onEditProfile = onEdit)
            Text(
                text = if (username == null) {
                    stringResource(Res.string.profile_guest_description)
                } else {
                    stringResource(Res.string.profile_account_description, username)
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            if (username == null) {
                TripPrimaryButton(
                    stringResource(Res.string.profile_sign_in),
                    enabled = true,
                    onClick = onSignIn,
                    compact = true,
                )
            }
            val separator = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            Column(Modifier.fillMaxWidth()) {
                HorizontalDivider(thickness = Dp.Hairline, color = separator)
                if (username != null) {
                    val message = when (syncStatus) {
                        SyncStatus.Working -> Res.string.sync_working
                        SyncStatus.Current -> Res.string.sync_current
                        SyncStatus.Offline -> Res.string.sync_offline
                        SyncStatus.Expired -> Res.string.sync_expired
                        SyncStatus.Conflict -> Res.string.sync_conflict
                        SyncStatus.TooLarge -> Res.string.sync_size
                        SyncStatus.Retry -> Res.string.sync_error
                    }
                    ProfileLink(
                        stringResource(Res.string.sync_now),
                        stringResource(message),
                        onSync,
                        enabled = syncStatus != SyncStatus.Working,
                    ) { SyncGlyph(MaterialTheme.colorScheme.primary) }
                    HorizontalDivider(thickness = Dp.Hairline, color = separator)
                }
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
                if (username != null) {
                    ProfileLink(
                        stringResource(Res.string.account_reissue),
                        stringResource(Res.string.account_reissue_description),
                        onReissue,
                    ) { tint -> RecoveryKeyGlyph(tint) }
                    HorizontalDivider(thickness = Dp.Hairline, color = separator)
                }
            }
            if (username != null) SignOutAction(onSignOut)
        }
    }
}

@Composable
private fun ProfileLink(
    title: String,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    icon: @Composable (Color) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        enabled = enabled,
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

@Composable
private fun SyncGlyph(tint: Color) {
    Canvas(Modifier.size(21.dp)) {
        val u = size.width / 24f
        val stroke = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(3 * u, 10 * u)
            cubicTo(5 * u, 2 * u, 16 * u, u, 21 * u, 9 * u)
            moveTo(21 * u, 4 * u)
            lineTo(21 * u, 9 * u)
            lineTo(16 * u, 9 * u)
            moveTo(21 * u, 14 * u)
            cubicTo(19 * u, 22 * u, 8 * u, 23 * u, 3 * u, 15 * u)
            moveTo(3 * u, 20 * u)
            lineTo(3 * u, 15 * u)
            lineTo(8 * u, 15 * u)
        }
        drawPath(path, tint, style = stroke)
    }
}

@Composable
private fun RecoveryKeyGlyph(tint: Color) {
    Canvas(Modifier.size(22.dp)) {
        val unit = size.minDimension / 22f
        val line = 1.8.dp.toPx()
        drawCircle(tint, 4.5f * unit, Offset(7f, 7f) * unit, style = Stroke(line))
        drawLine(tint, Offset(10.2f, 10.2f) * unit, Offset(19f, 19f) * unit, line, StrokeCap.Round)
        drawLine(tint, Offset(15f, 15f) * unit, Offset(17.5f, 12.5f) * unit, line, StrokeCap.Round)
        drawLine(tint, Offset(18f, 18f) * unit, Offset(20.5f, 15.5f) * unit, line, StrokeCap.Round)
    }
}

@Composable
private fun SignOutAction(onClick: () -> Unit) {
    val tint = MaterialTheme.colorScheme.primary
    Row(
        Modifier.heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.size(22.dp)) {
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(w * 0.55f, h * 0.27f)
                lineTo(w * 0.55f, h * 0.17f)
                lineTo(w * 0.13f, h * 0.17f)
                lineTo(w * 0.13f, h * 0.83f)
                lineTo(w * 0.55f, h * 0.83f)
                lineTo(w * 0.55f, h * 0.73f)
                moveTo(w * 0.39f, h * 0.50f)
                lineTo(w * 0.88f, h * 0.50f)
                moveTo(w * 0.69f, h * 0.32f)
                lineTo(w * 0.88f, h * 0.50f)
                lineTo(w * 0.69f, h * 0.68f)
            }
            drawPath(path, tint, style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        Text(
            stringResource(Res.string.profile_sign_out),
            color = tint,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
