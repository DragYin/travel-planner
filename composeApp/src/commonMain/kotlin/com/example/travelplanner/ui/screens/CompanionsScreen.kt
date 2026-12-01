package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelplanner.data.trip.LocalTravelerProfile
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.companion_archit
import com.example.travelplanner.resources.companion_dhruv
import com.example.travelplanner.resources.companion_parth
import com.example.travelplanner.resources.companion_rohan
import com.example.travelplanner.resources.companion_rudra
import com.example.travelplanner.resources.companions_blogger
import com.example.travelplanner.resources.companions_add
import com.example.travelplanner.resources.companions_archit_description
import com.example.travelplanner.resources.companions_creator
import com.example.travelplanner.resources.companions_description
import com.example.travelplanner.resources.companions_dhruv_description
import com.example.travelplanner.resources.companions_experiencer
import com.example.travelplanner.resources.companions_guide
import com.example.travelplanner.resources.companions_not_found
import com.example.travelplanner.resources.companions_parth_description
import com.example.travelplanner.resources.companions_profile_title
import com.example.travelplanner.resources.companions_remove
import com.example.travelplanner.resources.companions_rudra_description
import com.example.travelplanner.resources.companions_selected
import com.example.travelplanner.resources.companions_sign_out
import com.example.travelplanner.resources.companions_title
import com.example.travelplanner.resources.inter_regular
import com.example.travelplanner.resources.inter_semibold
import com.example.travelplanner.resources.montserrat_bold
import com.example.travelplanner.resources.places_nav_home
import com.example.travelplanner.resources.profile_edit
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private data class CompanionProfile(
    val id: String,
    val name: String,
    val role: StringResource,
    val portrait: DrawableResource,
    val description: StringResource,
)

internal const val DefaultTravelerName = "Rohan"
private val companions = listOf(
    CompanionProfile(
        id = "archit", name = "Archit", role = Res.string.companions_experiencer,
        portrait = Res.drawable.companion_archit, description = Res.string.companions_archit_description,
    ),
    CompanionProfile(
        id = "parth", name = "Parth", role = Res.string.companions_experiencer,
        portrait = Res.drawable.companion_parth, description = Res.string.companions_parth_description,
    ),
    CompanionProfile(
        id = "rudra", name = "Rudra", role = Res.string.companions_guide,
        portrait = Res.drawable.companion_rudra, description = Res.string.companions_rudra_description,
    ),
    CompanionProfile(
        id = "dhruv", name = "Dhruv", role = Res.string.companions_creator,
        portrait = Res.drawable.companion_dhruv, description = Res.string.companions_dhruv_description,
    ),
)

@Composable
internal fun CompanionsScreen(
    selectedIds: Set<String>,
    saving: Boolean,
    isDemoActive: Boolean,
    profile: LocalTravelerProfile?,
    onOpenCompanion: (String) -> Unit,
    onEditProfile: () -> Unit,
    onHome: () -> Unit,
    onSignOut: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val companionFont = FontFamily(
        Font(Res.font.inter_regular),
        Font(Res.font.inter_semibold, FontWeight.SemiBold),
    )
    val separator = colors.outlineVariant.copy(alpha = 0.55f)
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background), contentAlignment = Alignment.TopCenter) {
        val rowHeight = if (maxWidth < 360.dp || LocalDensity.current.fontScale > 1.3f) 92.dp else 109.dp
        Column(
            Modifier.widthIn(max = 520.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(start = 14.dp, end = 20.dp, top = 10.dp, bottom = 24.dp),
        ) {
            HomeShortcut(onHome, Modifier.align(Alignment.End).offset(x = 12.dp))
            Text(
                stringResource(Res.string.companions_title),
                modifier = Modifier.padding(start = 4.dp).semantics { heading() },
                color = colors.onSurface,
                fontFamily = FontFamily(Font(Res.font.montserrat_bold, FontWeight.Bold)),
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 32.sp,
            )
            TravelerProfileRow(profile, companionFont, rowHeight, enabled = !saving, onEditProfile = onEditProfile)
            HorizontalDivider(thickness = Dp.Hairline, color = separator)
            companions.forEach { companion ->
                CompanionRow(
                    profile = companion,
                    selected = companion.id in selectedIds,
                    enabled = !saving,
                    font = companionFont,
                    rowHeight = rowHeight,
                    onOpen = { onOpenCompanion(companion.id) },
                )
                HorizontalDivider(thickness = Dp.Hairline, color = separator)
            }
            if (isDemoActive) {
                SignOutAction(companionFont, enabled = !saving, onClick = onSignOut)
            } else {
                Text(
                    stringResource(Res.string.companions_description),
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 16.dp),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = companionFont,
                )
            }
        }
    }
}

@Composable
private fun TravelerProfileRow(
    profile: LocalTravelerProfile?,
    font: FontFamily,
    rowHeight: Dp,
    enabled: Boolean,
    onEditProfile: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stackAction = maxWidth < 315.dp || LocalDensity.current.fontScale > 1.3f
        Row(
            Modifier.fillMaxWidth().heightIn(min = rowHeight).padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Portrait(Res.drawable.companion_rohan)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ProfileDetails(
                    name = profile?.name ?: DefaultTravelerName,
                    role = profile?.role ?: stringResource(Res.string.companions_blogger),
                    font = font,
                )
                if (stackAction) {
                    EditProfileAction(font, enabled, onEditProfile)
                }
            }
            if (!stackAction) {
                EditProfileAction(font, enabled, onEditProfile)
            }
        }
    }
}

@Composable
private fun CompanionRow(
    profile: CompanionProfile,
    selected: Boolean,
    enabled: Boolean,
    font: FontFamily,
    rowHeight: Dp,
    onOpen: () -> Unit,
) {
    val selectedLabel = stringResource(Res.string.companions_selected)
    Row(
        Modifier.fillMaxWidth().heightIn(min = rowHeight)
            .clickable(enabled = enabled, role = Role.Button, onClick = onOpen)
            .semantics { if (selected) stateDescription = selectedLabel }
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Portrait(profile.portrait)
        ProfileDetails(profile.name, stringResource(profile.role), font, Modifier.weight(1f))
        if (selected) SelectedMark()
        ProfileChevron()
    }
}

@Composable
private fun Portrait(portrait: DrawableResource, modifier: Modifier = Modifier.size(48.dp)) {
    Image(
        painter = painterResource(portrait),
        contentDescription = null,
        modifier = modifier.clip(CircleShape),
        contentScale = ContentScale.Crop,
    )
}

@Composable
private fun ProfileDetails(name: String, role: String, font: FontFamily, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            name,
            color = colors.onSurface,
            fontFamily = font,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp,
        )
        Text(
            role,
            color = lerp(colors.onSurfaceVariant, colors.outline, 0.52f),
            fontFamily = font,
            fontSize = 16.sp,
            lineHeight = 22.sp,
        )
    }
}

@Composable
private fun EditProfileAction(font: FontFamily, enabled: Boolean, onClick: () -> Unit) {
    val pill = RoundedCornerShape(percent = 50)
    Box(
        Modifier.heightIn(min = 48.dp).clip(pill).clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            stringResource(Res.string.profile_edit),
            modifier = Modifier.background(tripAccent(), pill).padding(horizontal = 14.dp, vertical = 8.dp),
            color = tripOnAccent(),
            fontFamily = font,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun HomeShortcut(onHome: () -> Unit, modifier: Modifier = Modifier) {
    val tint = MaterialTheme.colorScheme.onSurfaceVariant
    val label = stringResource(Res.string.places_nav_home)
    Box(
        modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onHome)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(24.dp)) {
            val w = size.width
            val h = size.height
            val outline = Path().apply {
                moveTo(w * 0.11f, h * 0.42f)
                lineTo(w * 0.42f, h * 0.16f)
                cubicTo(w * 0.47f, h * 0.12f, w * 0.53f, h * 0.12f, w * 0.58f, h * 0.16f)
                lineTo(w * 0.89f, h * 0.42f)
                lineTo(w * 0.89f, h * 0.83f)
                cubicTo(w * 0.89f, h * 0.88f, w * 0.85f, h * 0.92f, w * 0.80f, h * 0.92f)
                lineTo(w * 0.20f, h * 0.92f)
                cubicTo(w * 0.15f, h * 0.92f, w * 0.11f, h * 0.88f, w * 0.11f, h * 0.83f)
                close()
                moveTo(w * 0.42f, h * 0.92f)
                lineTo(w * 0.42f, h * 0.69f)
                cubicTo(w * 0.42f, h * 0.61f, w * 0.58f, h * 0.61f, w * 0.58f, h * 0.69f)
                lineTo(w * 0.58f, h * 0.92f)
            }
            drawPath(outline, tint, style = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
private fun ProfileChevron() {
    val tint = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.38f, h * 0.24f)
            lineTo(w * 0.66f, h * 0.50f)
            lineTo(w * 0.38f, h * 0.76f)
        }
        drawPath(path, tint, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun SelectedMark() {
    val tint = MaterialTheme.colorScheme.primary
    Canvas(Modifier.size(16.dp)) {
        val check = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.52f)
            lineTo(size.width * 0.39f, size.height * 0.73f)
            lineTo(size.width * 0.82f, size.height * 0.29f)
        }
        drawPath(check, tint, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
internal fun CompanionDetailsScreen(
    companionId: String,
    selected: Boolean,
    saving: Boolean,
    onToggle: () -> Unit,
    onBack: () -> Unit,
) {
    val companion = companions.firstOrNull { it.id == companionId }
    val colors = MaterialTheme.colorScheme
    OrbitFeatureScreen(title = stringResource(Res.string.companions_profile_title), onBack = onBack, compactHeader = true) {
        if (companion == null) {
            Text(stringResource(Res.string.companions_not_found), color = colors.onSurfaceVariant)
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colors.surfaceContainerLow,
                shape = RoundedCornerShape(24.dp),
            ) {
                Column(
                    Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Portrait(companion.portrait, Modifier.size(64.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(companion.name, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                            Text(stringResource(companion.role), color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text(stringResource(companion.description), style = MaterialTheme.typography.bodyMedium)
                }
            }
            TripPrimaryButton(
                stringResource(if (selected) Res.string.companions_remove else Res.string.companions_add),
                enabled = !saving,
                onClick = onToggle,
            )
        }
    }
}

@Composable
internal fun CompanionAvatarStack(selectedIds: Set<String>, modifier: Modifier = Modifier) {
    val borderColor = MaterialTheme.colorScheme.surface
    Row(modifier, horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
        companions.filter { it.id in selectedIds }.forEach { companion ->
            Image(
                painterResource(companion.portrait),
                contentDescription = companion.name,
                modifier = Modifier.size(30.dp).clip(CircleShape).border(1.dp, borderColor, CircleShape),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Composable
private fun SignOutAction(font: FontFamily, enabled: Boolean, onClick: () -> Unit) {
    val tint = MaterialTheme.colorScheme.primary
    Row(
        Modifier.padding(top = 16.dp).heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp)).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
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
            stringResource(Res.string.companions_sign_out),
            color = tint,
            fontFamily = font,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
