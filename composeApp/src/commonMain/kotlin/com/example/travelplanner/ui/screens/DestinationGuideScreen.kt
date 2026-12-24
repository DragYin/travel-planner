package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.Place
import com.example.travelplanner.data.planning.visitInsights
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.core_back
import com.example.travelplanner.resources.guide_arrival
import com.example.travelplanner.resources.places_sample_rating
import com.example.travelplanner.resources.places_photo_credit
import com.example.travelplanner.resources.guide_munnar_arrival
import com.example.travelplanner.resources.guide_munnar_packing
import com.example.travelplanner.resources.guide_munnar_stops
import com.example.travelplanner.resources.guide_packing
import com.example.travelplanner.resources.guide_plan_trip
import com.example.travelplanner.resources.guide_rohtang_arrival
import com.example.travelplanner.resources.guide_rohtang_packing
import com.example.travelplanner.resources.guide_rohtang_stops
import com.example.travelplanner.resources.guide_stops
import com.example.travelplanner.resources.guide_tips
import com.example.travelplanner.resources.guide_title
import com.example.travelplanner.resources.guide_forward
import com.example.travelplanner.resources.guide_hotel
import com.example.travelplanner.resources.guide_plane
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.icon_location
import com.example.travelplanner.resources.icon_rating
import com.example.travelplanner.resources.icon_schedule
import com.example.travelplanner.resources.icon_weather
import com.example.travelplanner.resources.journey_guide_about
import com.example.travelplanner.resources.journey_guide_cochin
import com.example.travelplanner.resources.journey_guide_flights
import com.example.travelplanner.resources.journey_guide_hotels
import com.example.travelplanner.resources.journey_guide_kullu
import com.example.travelplanner.resources.journey_guide_manali_stays
import com.example.travelplanner.resources.journey_guide_munnar_stays
import com.example.travelplanner.resources.journey_guide_open_failed
import com.example.travelplanner.resources.journey_guide_prices_at_provider
import com.example.travelplanner.resources.journey_guide_travel_costs
import com.example.travelplanner.ui.theme.LocalDarkTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DestinationGuideScreen(place: Place, onBack: () -> Unit, onVisit: () -> Unit, onPlan: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val tips = when (place.id) {
        "rohtang-tunnel" -> RohtangGuideTips
        "munnar" -> MunnarGuideTips
        else -> emptyList()
    }

    Box(Modifier.fillMaxSize().background(colors.background), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 620.dp).fillMaxSize()) {
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy((-20).dp),
            ) {
                GuideHero(place, onBack)
                Column(
                    Modifier.fillMaxWidth().background(colors.background, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                        .padding(horizontal = 22.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    GuideAbout(place)
                    guideProviders(place.id).takeIf { it.isNotEmpty() }?.let { GuideProviders(it) }
                    visitInsights(place.id, todayAtDestination(place.timeZone))?.let {
                        VisitBestSeason(it, showDateMatch = false)
                        VisitConditionsLink(epochDay = null, onClick = onVisit)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            stringResource(Res.string.guide_tips),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() },
                        )
                        if (tips.isEmpty()) {
                            Text(stringResource(place.details), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        }
                        tips.forEachIndexed { index, tip ->
                            if (index > 0) HorizontalDivider(color = colors.outlineVariant)
                            GuideTipRow(tip)
                        }
                    }
                    place.photoCredit?.let { credit ->
                        Text(
                            stringResource(Res.string.places_photo_credit, credit.author, credit.license),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
            Box(Modifier.fillMaxWidth().background(colors.background).padding(horizontal = 20.dp, vertical = 12.dp)) {
                TripPrimaryButton(label = stringResource(Res.string.guide_plan_trip), enabled = true, onClick = onPlan)
            }
        }
    }
}

@Composable
private fun GuideHero(place: Place, onBack: () -> Unit) {
    val back = stringResource(Res.string.core_back)
    Box(Modifier.fillMaxWidth().heightIn(min = 218.dp, max = 350.dp).aspectRatio(1.2f)) {
        Image(
            painterResource(place.coverImage), contentDescription = null,
            modifier = Modifier.matchParentSize(), contentScale = ContentScale.Crop,
        )
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(listOf(Color(0x360D1521), Color.Transparent, Color(0xD5141923))),
            ),
        )
        Box(
            Modifier.align(Alignment.TopStart).padding(20.dp).size(48.dp).clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.44f))
                .clickable(role = Role.Button, onClick = onBack).semantics { contentDescription = back },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(Res.drawable.icon_back), contentDescription = null,
                modifier = Modifier.size(14.dp), colorFilter = ColorFilter.tint(Color.White),
            )
        }
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(start = 26.dp, end = 24.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(stringResource(Res.string.guide_title), style = MaterialTheme.typography.labelLarge, color = Color(0xFFFFE4D7))
            Text(
                place.name, style = MaterialTheme.typography.headlineSmall, color = Color.White,
                modifier = Modifier.semantics { heading() },
            )
        }
    }
}

@Composable
private fun GuideAbout(place: Place) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            stringResource(Res.string.journey_guide_about, place.name),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(place.overview),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Image(
                painterResource(Res.drawable.icon_rating), contentDescription = null,
                modifier = Modifier.size(15.dp), colorFilter = ColorFilter.tint(Color(0xFFF2A303)),
            )
            Text(
                stringResource(Res.string.places_sample_rating, place.rating),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private data class GuideProvider(
    val title: StringResource,
    val provider: StringResource,
    val icon: DrawableResource,
    val url: String,
)

private fun guideProviders(placeId: String): List<GuideProvider> = when (placeId) {
    "munnar" -> listOf(
        GuideProvider(
            Res.string.journey_guide_flights, Res.string.journey_guide_cochin,
            Res.drawable.guide_plane, "https://www.cial.aero/Flights/Departures",
        ),
        GuideProvider(
            Res.string.journey_guide_hotels, Res.string.journey_guide_munnar_stays,
            Res.drawable.guide_hotel, "https://www.keralatourism.org/where-to-stay/munnar/202",
        ),
    )
    "rohtang-tunnel" -> listOf(
        GuideProvider(
            Res.string.journey_guide_flights, Res.string.journey_guide_kullu,
            Res.drawable.guide_plane, "https://www.aai.aero/en/airports/flights-schedule/kullu-manali",
        ),
        GuideProvider(
            Res.string.journey_guide_hotels, Res.string.journey_guide_manali_stays,
            Res.drawable.guide_hotel, "https://hptdchotelbooking.hp.gov.in/PublicPages/PubHome.aspx",
        ),
    )
    else -> emptyList()
}

@Composable
private fun GuideProviders(providers: List<GuideProvider>) {
    val colors = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
    val uriHandler = LocalUriHandler.current
    var openFailed by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(Res.string.journey_guide_travel_costs),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(Res.string.journey_guide_prices_at_provider),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
        providers.forEachIndexed { index, link ->
            if (index > 0) HorizontalDivider(color = colors.outlineVariant)
            val flight = link.icon == Res.drawable.guide_plane
            val badgeColor = if (flight) {
                if (dark) Color(0xFF3D262E) else Color(0xFFFDEEEF)
            } else if (dark) Color(0xFF203044) else Color(0xFFEDF5FF)
            Row(
                Modifier.fillMaxWidth().heightIn(min = 64.dp).clip(RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button) {
                        openFailed = try {
                            uriHandler.openUri(link.url)
                            false
                        } catch (_: IllegalArgumentException) {
                            true
                        }
                    }
                    .padding(horizontal = 2.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(Modifier.size(46.dp).background(badgeColor, CircleShape), contentAlignment = Alignment.Center) {
                    Image(painterResource(link.icon), contentDescription = null, modifier = Modifier.size(if (flight) 30.dp else 20.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(stringResource(link.title), style = MaterialTheme.typography.titleSmall)
                    Text(
                        stringResource(link.provider),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Image(
                    painterResource(Res.drawable.guide_forward), contentDescription = null,
                    modifier = Modifier.size(18.dp).rotate(-90f),
                    colorFilter = ColorFilter.tint(colors.onSurfaceVariant),
                )
            }
        }
        if (openFailed) {
            Text(
                stringResource(Res.string.journey_guide_open_failed),
                style = MaterialTheme.typography.bodySmall,
                color = colors.error,
            )
        }
    }
}

@Composable
private fun GuideTipRow(tip: GuideTip) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier.size(42.dp).background(colors.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(tip.icon),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                colorFilter = ColorFilter.tint(colors.onPrimaryContainer),
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(tip.title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
            )
            Text(
                text = stringResource(tip.body),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

private data class GuideTip(val icon: DrawableResource, val title: StringResource, val body: StringResource)

private val RohtangGuideTips = listOf(
    GuideTip(Res.drawable.icon_location, Res.string.guide_arrival, Res.string.guide_rohtang_arrival),
    GuideTip(Res.drawable.icon_weather, Res.string.guide_packing, Res.string.guide_rohtang_packing),
    GuideTip(Res.drawable.icon_schedule, Res.string.guide_stops, Res.string.guide_rohtang_stops),
)

private val MunnarGuideTips = listOf(
    GuideTip(Res.drawable.icon_location, Res.string.guide_arrival, Res.string.guide_munnar_arrival),
    GuideTip(Res.drawable.icon_weather, Res.string.guide_packing, Res.string.guide_munnar_packing),
    GuideTip(Res.drawable.icon_schedule, Res.string.guide_stops, Res.string.guide_munnar_stops),
)
