package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelplanner.data.Place
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.icon_weather
import com.example.travelplanner.resources.montserrat_bold
import com.example.travelplanner.resources.weather_afternoon
import com.example.travelplanner.resources.weather_celsius
import com.example.travelplanner.resources.weather_clear
import com.example.travelplanner.resources.weather_cloudy
import com.example.travelplanner.resources.weather_evening
import com.example.travelplanner.resources.weather_example_day
import com.example.travelplanner.resources.weather_light_rain
import com.example.travelplanner.resources.weather_mist
import com.example.travelplanner.resources.weather_morning
import com.example.travelplanner.resources.weather_partly_cloudy
import com.example.travelplanner.resources.weather_sample_details
import com.example.travelplanner.resources.weather_sample_label
import com.example.travelplanner.resources.weather_title
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DestinationWeatherScreen(place: Place, onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val example = when (place.id) {
        "munnar" -> MunnarWeatherExample
        else -> RohtangWeatherExample
    }

    OrbitFeatureScreen(title = stringResource(Res.string.weather_title), onBack = onBack) {
        WeatherHero(place, example.summary)
        Text(
            text = stringResource(Res.string.weather_sample_details),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        Column(
            modifier = Modifier.fillMaxWidth().background(colors.surfaceContainerLow, RoundedCornerShape(22.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(Res.string.weather_example_day),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            example.periods.forEachIndexed { index, period ->
                if (index > 0) HorizontalDivider(color = colors.outlineVariant)
                WeatherPeriodRow(period)
            }
        }
    }
}

@Composable
private fun WeatherHero(place: Place, condition: StringResource) {
    val headingFont = FontFamily(Font(Res.font.montserrat_bold, FontWeight.Bold))
    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color(0xFF232738))) {
        Image(
            painter = painterResource(place.coverImage),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(listOf(Color(0xC3282C40), Color(0xE9171C2B))),
            ),
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(Res.string.weather_sample_label),
                modifier = Modifier.background(Color(0xFFFFE4D7), RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF561B04),
            )
            Text(
                text = place.name,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = headingFont,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = place.temperature,
                        fontSize = 36.sp,
                        lineHeight = 42.sp,
                        fontFamily = headingFont,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = stringResource(condition),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFF4E7E1),
                    )
                }
                Image(
                    painter = painterResource(Res.drawable.icon_weather),
                    contentDescription = null,
                    modifier = Modifier.size(42.dp),
                    colorFilter = ColorFilter.tint(Color(0xFFFFDDCD)),
                )
            }
        }
    }
}

@Composable
private fun WeatherPeriodRow(period: ExamplePeriod) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(period.label),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
            )
            Text(
                text = stringResource(period.condition),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
        Text(
            text = stringResource(Res.string.weather_celsius, period.celsius),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = tripAccent(),
        )
    }
}

private data class ExamplePeriod(val label: StringResource, val condition: StringResource, val celsius: Int)
private data class WeatherExample(val summary: StringResource, val periods: List<ExamplePeriod>)

private val RohtangWeatherExample = WeatherExample(
    summary = Res.string.weather_partly_cloudy,
    periods = listOf(
        ExamplePeriod(Res.string.weather_morning, Res.string.weather_clear, 8),
        ExamplePeriod(Res.string.weather_afternoon, Res.string.weather_partly_cloudy, 16),
        ExamplePeriod(Res.string.weather_evening, Res.string.weather_cloudy, 9),
    ),
)

private val MunnarWeatherExample = WeatherExample(
    summary = Res.string.weather_mist,
    periods = listOf(
        ExamplePeriod(Res.string.weather_morning, Res.string.weather_mist, 16),
        ExamplePeriod(Res.string.weather_afternoon, Res.string.weather_light_rain, 22),
        ExamplePeriod(Res.string.weather_evening, Res.string.weather_cloudy, 18),
    ),
)
