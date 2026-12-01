package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelplanner.data.Place
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.detail_back_background
import com.example.travelplanner.resources.detail_bookmark_background
import com.example.travelplanner.resources.detail_location
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.icon_bookmark
import com.example.travelplanner.resources.icon_clock
import com.example.travelplanner.resources.icon_rating
import com.example.travelplanner.resources.icon_weather
import com.example.travelplanner.resources.inter_semibold
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

private val DetailInk = Color(0xFF1B1B1B)
private val DetailMuted = Color(0xFF626262)

@Composable
fun PlaceDetailScreen(
    place: Place,
    isSaved: Boolean,
    onBack: () -> Unit,
    onToggleSaved: () -> Unit,
    onEnterPlan: () -> Unit,
    onViewOther: () -> Unit,
) {
    var showDetails by rememberSaveable(place.id) { mutableStateOf(false) }
    val tabFont = FontFamily(Font(Res.font.inter_semibold, FontWeight.SemiBold))
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.White)) {
        val heroHeight = (maxHeight * 0.55f).coerceIn(230.dp, 434.dp)
        val isLandscape = maxWidth > maxHeight
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(start = 22.dp, end = 22.dp, top = if (isLandscape) 12.dp else 25.dp),
            ) {
                DestinationHero(place, isSaved, onBack, onToggleSaved, Modifier.fillMaxWidth().height(heroHeight))
                Spacer(Modifier.height(17.dp))
                Row(
                    Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DetailTab("Overview", !showDetails, tabFont) { showDetails = false }
                    DetailTab("Details", showDetails, tabFont) { showDetails = true }
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DestinationFact(Res.drawable.icon_clock, "Duration", place.duration, Modifier.weight(1.16f))
                    DestinationFact(Res.drawable.icon_weather, "Temperature", place.temperature, Modifier.weight(1f))
                    DestinationFact(Res.drawable.icon_rating, "Rating", place.rating, Modifier.weight(0.82f))
                }
                Text(
                    text = if (showDetails) place.details else place.overview,
                    color = DetailMuted,
                    fontSize = 17.sp,
                    lineHeight = 23.sp,
                    modifier = Modifier.padding(top = 22.dp, bottom = 18.dp),
                )
            }

            Row(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 15.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DetailAction("Enter the plan", primary = true, onClick = onEnterPlan, modifier = Modifier.weight(1f))
                DetailAction("View other", primary = false, onClick = onViewOther, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DestinationHero(
    place: Place,
    isSaved: Boolean,
    onBack: () -> Unit,
    onToggleSaved: () -> Unit,
    modifier: Modifier,
) {
    val shape = RoundedCornerShape(35.dp)
    val isRohtang = place.id == "rohtang-tunnel"
    val color1 = if (isRohtang) Color(0xFF314258) else Color(0xFF4C5D27)
    val color2 = if (isRohtang) Color(0xFF182D49) else Color(0xFF2C3D11)
    Box(modifier.shadow(5.dp, shape).clip(shape)) {
        Image(
            painter = painterResource(place.coverImage),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().graphicsLayer {
                if (isRohtang) {
                    scaleX = 1.97f
                    scaleY = 2f
                    transformOrigin = TransformOrigin(0.245f, 0.10f)
                }
            },
        )
        HeroAction(
            label = "Back",
            icon = Res.drawable.icon_back,
            background = Res.drawable.detail_back_background,
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
        )
        HeroAction(
            label = if (isSaved) "Remove from saved places" else "Save place",
            icon = Res.drawable.icon_bookmark,
            background = Res.drawable.detail_bookmark_background,
            onClick = onToggleSaved,
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
            tint = if (isSaved) ColorFilter.tint(Color(0xFFFFA360)) else null,
        )
        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 22.dp, end = 22.dp, bottom = 26.dp)
                .background(Brush.linearGradient(listOf(color1, color2)), RoundedCornerShape(16.dp))
                .padding(horizontal = 17.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = place.name,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 29.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Image(painterResource(Res.drawable.detail_location), null, Modifier.size(19.dp, 22.dp))
                    Text(place.location, color = Color(0xFFF1F1F1), fontSize = 17.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Price", color = Color(0xFFDDDDDD), fontSize = 15.sp)
                Text(place.price, color = Color(0xFFEEEEEE), fontSize = 24.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun HeroAction(
    label: String,
    icon: DrawableResource,
    background: DrawableResource,
    onClick: () -> Unit,
    modifier: Modifier,
    tint: ColorFilter? = null,
) {
    Box(
        modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Image(painterResource(background), null, Modifier.size(44.dp))
        Image(painterResource(icon), null, Modifier.size(if (icon == Res.drawable.icon_back) 13.dp else 24.dp), colorFilter = tint)
    }
}

@Composable
private fun DetailTab(label: String, active: Boolean, font: FontFamily, onClick: () -> Unit) {
    Box(
        Modifier.heightIn(min = 48.dp).selectable(active, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (active) DetailInk else DetailMuted,
            fontFamily = font,
            fontSize = if (active) 22.sp else 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun DestinationFact(icon: DrawableResource, label: String, value: String, modifier: Modifier) {
    Row(modifier.semantics(mergeDescendants = true) { contentDescription = label }, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(34.dp).background(Color(0xFFEDEDED), RoundedCornerShape(6.dp)), contentAlignment = Alignment.Center) {
            Image(painterResource(icon), null, Modifier.size(18.dp))
        }
        Spacer(Modifier.width(6.dp))
        Text(value, color = DetailMuted, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 2)
    }
}

@Composable
private fun DetailAction(label: String, primary: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier.heightIn(min = 54.dp).shadow(if (primary) 7.dp else 0.dp, shape).clip(shape)
            .background(if (primary) DetailInk else Color.White)
            .border(1.dp, DetailInk, shape).clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (primary) Color.White else DetailInk,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
    }
}
