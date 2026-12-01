package com.example.travelplanner

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.example.travelplanner.data.PlaceCatalog
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.montserrat_bold
import com.example.travelplanner.resources.orbit_globe
import com.example.travelplanner.ui.screens.HomeScreen
import com.example.travelplanner.ui.screens.PlaceDetailScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

@Serializable
private data object Splash : NavKey

@Serializable
private data object Home : NavKey

@Serializable
private data class PlaceDetail(val id: String) : NavKey

@Serializable
private data object SavedPlaces : NavKey

private val navigationConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(Splash::class, Splash.serializer())
            subclass(Home::class, Home.serializer())
            subclass(PlaceDetail::class, PlaceDetail.serializer())
            subclass(SavedPlaces::class, SavedPlaces.serializer())
        }
    }
}

private val colors = lightColorScheme(
    primary = Color(0xFFAD3400),
    onPrimary = Color.White,
    background = Color.White,
    surface = Color.White,
    onBackground = Color(0xFF222222),
    onSurface = Color(0xFF222222),
)

@Composable
fun App() {
    val backStack = rememberNavBackStack(navigationConfiguration, Splash)
    var savedIds by rememberSaveable(
        stateSaver = listSaver<Set<String>, String>(
            save = { it.toList() },
            restore = { it.toSet() },
        ),
    ) { mutableStateOf(emptySet()) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun popScreen() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    fun showAvailability(message: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message, withDismissAction = true)
        }
    }

    MaterialTheme(colorScheme = colors) {
        Surface(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                NavDisplay(
                    modifier = Modifier.fillMaxSize(),
                    backStack = backStack,
                    onBack = ::popScreen,
                    entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
                    entryProvider = entryProvider {
                        entry<Splash> {
                            SplashScreen {
                                if (backStack.lastOrNull() == Splash) backStack[0] = Home
                            }
                        }
                        entry<Home> {
                            HomeScreen(
                                places = PlaceCatalog.places,
                                onPlaceSelected = { backStack.add(PlaceDetail(it)) },
                                onSavedPlaces = { backStack.add(SavedPlaces) },
                                onTrips = { showAvailability("Trip planning is coming in the next version.") },
                                onProfile = { showAvailability("Profiles are coming in a later version.") },
                            )
                        }
                        entry<PlaceDetail> { route ->
                            val place = PlaceCatalog.places.firstOrNull { it.id == route.id }
                            if (place == null) {
                                MissingPlaceScreen(onBack = ::popScreen)
                            } else {
                                PlaceDetailScreen(
                                    place = place,
                                    isSaved = place.id in savedIds,
                                    onBack = ::popScreen,
                                    onToggleSaved = {
                                        savedIds = if (place.id in savedIds) savedIds - place.id else savedIds + place.id
                                    },
                                    onEnterPlan = { showAvailability("Trip planning is coming in the next version.") },
                                    onViewOther = {
                                        val currentIndex = PlaceCatalog.places.indexOf(place)
                                        val next = PlaceCatalog.places[(currentIndex + 1) % PlaceCatalog.places.size]
                                        backStack[backStack.lastIndex] = PlaceDetail(next.id)
                                    },
                                )
                            }
                        }
                        entry<SavedPlaces> {
                            SavedPlacesScreen(
                                savedIds = savedIds,
                                onBack = ::popScreen,
                                onPlaceSelected = { backStack.add(PlaceDetail(it)) },
                            )
                        }
                    },
                )
                SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

@Composable
private fun SplashScreen(onReady: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(900)
        onReady()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                0f to Color(0xFFC00000),
                0.326f to Color(0xFFDE2F04),
                0.601f to Color(0xFFFC4B08),
                0.851f to Color(0xFFFF7D39),
                1f to Color(0xFFFFA360),
            ),
        ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 80.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(Res.drawable.orbit_globe),
                    contentDescription = "O",
                    modifier = Modifier.size(56.dp),
                )
                Text(
                    "rbit",
                    color = Color.White,
                    fontSize = 50.sp,
                    fontFamily = FontFamily(Font(Res.font.montserrat_bold, FontWeight.Bold)),
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                "Adventure Awaits, Let’s Orbit",
                color = Color(0xFFFFD6B9),
                fontSize = 22.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun MissingPlaceScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("This place is unavailable.", style = MaterialTheme.typography.titleLarge)
        Button(onClick = onBack) { Text("Go back") }
    }
}

@Composable
private fun SavedPlacesScreen(savedIds: Set<String>, onBack: () -> Unit, onPlaceSelected: (String) -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(24.dp)) {
            TextButton(onClick = onBack) { Text("Back") }
            Spacer(Modifier.size(12.dp))
            Text("Saved places", style = MaterialTheme.typography.headlineMedium)
            if (savedIds.isEmpty()) {
                Text("Save a place from its details to find it here.", modifier = Modifier.padding(top = 16.dp))
            }
            PlaceCatalog.places.filter { it.id in savedIds }.forEach { place ->
                TextButton(onClick = { onPlaceSelected(place.id) }) { Text(place.name) }
            }
        }
    }
}
