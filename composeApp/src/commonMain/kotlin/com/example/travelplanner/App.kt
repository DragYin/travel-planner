package com.example.travelplanner

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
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
import com.example.travelplanner.data.trip.ThemeMode
import com.example.travelplanner.data.trip.TripActivity
import com.example.travelplanner.data.trip.TripPlan
import com.example.travelplanner.data.trip.TripStore
import com.example.travelplanner.data.trip.TripSummary
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.core_app_brand
import com.example.travelplanner.resources.core_back
import com.example.travelplanner.resources.core_place_unavailable
import com.example.travelplanner.resources.core_preference_save_failed
import com.example.travelplanner.resources.core_retry
import com.example.travelplanner.resources.core_saved_places
import com.example.travelplanner.resources.core_saved_places_empty
import com.example.travelplanner.resources.core_splash_tagline
import com.example.travelplanner.resources.core_theme_save_failed
import com.example.travelplanner.resources.core_trip_load_failed
import com.example.travelplanner.resources.core_trip_save_failed
import com.example.travelplanner.resources.core_trip_unavailable
import com.example.travelplanner.resources.core_trips_load_failed
import com.example.travelplanner.resources.montserrat_bold
import com.example.travelplanner.resources.orbit_globe
import com.example.travelplanner.ui.screens.CompanionsScreen
import com.example.travelplanner.ui.screens.DemoProfileScreen
import com.example.travelplanner.ui.screens.DestinationGuideScreen
import com.example.travelplanner.ui.screens.DestinationWeatherScreen
import com.example.travelplanner.ui.screens.HomeScreen
import com.example.travelplanner.ui.screens.ItineraryScreen
import com.example.travelplanner.ui.screens.NewTripScreen
import com.example.travelplanner.ui.screens.PlaceDetailScreen
import com.example.travelplanner.ui.screens.SettingsScreen
import com.example.travelplanner.ui.screens.TripsScreen
import com.example.travelplanner.ui.theme.LocalDarkTheme
import com.example.travelplanner.ui.theme.TravelPlannerTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Serializable
private data object Splash : NavKey

@Serializable
private data object Home : NavKey

@Serializable
private data class PlaceDetail(val id: String) : NavKey

@Serializable
private data object SavedPlaces : NavKey

@Serializable
private data object Trips : NavKey

@Serializable
private data class NewTrip(val placeId: String) : NavKey

@Serializable
private data class DraftItinerary(val placeId: String, val startEpochDay: Long, val endEpochDay: Long) : NavKey

@Serializable
private data class SavedItinerary(val tripId: Long) : NavKey

@Serializable
private data object Settings : NavKey

@Serializable
private data object DemoProfile : NavKey

@Serializable
private data object TravelCompanions : NavKey

@Serializable
private data class PlaceGuide(val id: String) : NavKey

@Serializable
private data class PlaceWeather(val id: String) : NavKey

private val navigationConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(Splash::class, Splash.serializer())
            subclass(Home::class, Home.serializer())
            subclass(PlaceDetail::class, PlaceDetail.serializer())
            subclass(SavedPlaces::class, SavedPlaces.serializer())
            subclass(Trips::class, Trips.serializer())
            subclass(NewTrip::class, NewTrip.serializer())
            subclass(DraftItinerary::class, DraftItinerary.serializer())
            subclass(SavedItinerary::class, SavedItinerary.serializer())
            subclass(Settings::class, Settings.serializer())
            subclass(DemoProfile::class, DemoProfile.serializer())
            subclass(TravelCompanions::class, TravelCompanions.serializer())
            subclass(PlaceGuide::class, PlaceGuide.serializer())
            subclass(PlaceWeather::class, PlaceWeather.serializer())
        }
    }
}

@Composable
fun App(tripStore: TripStore, onThemeChanged: (ThemeMode, Boolean) -> Unit = { _, _ -> }) {
    val backStack = rememberNavBackStack(navigationConfiguration, Splash)
    var savedIds by rememberSaveable(
        stateSaver = listSaver<Set<String>, String>(
            save = { it.toList() },
            restore = { it.toSet() },
        ),
    ) { mutableStateOf(emptySet()) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val themeMode by tripStore.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
    val demoProfileActive by tripStore.demoProfileActive.collectAsState(initial = null)
    val selectedCompanions by tripStore.selectedCompanions.collectAsState(initial = null)
    var savingTheme by remember { mutableStateOf(false) }
    var savingItinerary by remember { mutableStateOf(false) }
    var savingDiscoveryPreference by remember { mutableStateOf(false) }
    val saveTripError = stringResource(Res.string.core_trip_save_failed)
    val saveThemeError = stringResource(Res.string.core_theme_save_failed)
    val savePreferenceError = stringResource(Res.string.core_preference_save_failed)

    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    LaunchedEffect(themeMode, darkTheme) { onThemeChanged(themeMode, darkTheme) }

    fun popScreen() {
        if (!savingItinerary && backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    fun openScreen(route: NavKey) {
        if (backStack.lastOrNull() != route) backStack.add(route)
    }

    fun setAppearance(mode: ThemeMode) {
        if (savingTheme || themeMode == mode) return
        savingTheme = true
        scope.launch {
            try {
                tripStore.setThemeMode(mode)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                snackbar.showSnackbar(saveThemeError, withDismissAction = true)
            } finally {
                savingTheme = false
            }
        }
    }

    fun saveDiscoveryPreference(save: suspend () -> Unit) {
        if (savingDiscoveryPreference) return
        savingDiscoveryPreference = true
        scope.launch {
            try {
                save()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                scope.launch { snackbar.showSnackbar(savePreferenceError, withDismissAction = true) }
            } finally {
                savingDiscoveryPreference = false
            }
        }
    }

    fun saveTrip(id: Long?, placeId: String, start: Long, end: Long, activities: List<TripActivity>) {
        if (savingItinerary) return
        val origin = backStack.lastOrNull()
        savingItinerary = true
        scope.launch {
            try {
                val savedId = tripStore.saveTrip(id, placeId, start, end, activities)
                if (backStack.lastOrNull() == origin) {
                    if (id == null) {
                        while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
                        backStack.add(Trips)
                        backStack.add(SavedItinerary(savedId))
                    } else {
                        backStack.removeAt(backStack.lastIndex)
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                scope.launch { snackbar.showSnackbar(saveTripError, withDismissAction = true) }
            } finally {
                savingItinerary = false
            }
        }
    }

    TravelPlannerTheme(darkTheme) {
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
                                onPlaceSelected = { openScreen(PlaceDetail(it)) },
                                onSavedPlaces = { openScreen(SavedPlaces) },
                                onTrips = { openScreen(Trips) },
                                onProfile = { openScreen(DemoProfile) },
                                onSettings = { openScreen(Settings) },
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
                                    onEnterPlan = { openScreen(NewTrip(place.id)) },
                                    onGuide = { openScreen(PlaceGuide(place.id)) },
                                    onWeather = { openScreen(PlaceWeather(place.id)) },
                                    onViewOther = {
                                        val currentIndex = PlaceCatalog.places.indexOf(place)
                                        val next = PlaceCatalog.places[(currentIndex + 1) % PlaceCatalog.places.size]
                                        backStack[backStack.lastIndex] = PlaceDetail(next.id)
                                    },
                                )
                            }
                        }
                        entry<PlaceGuide> { route ->
                            val place = PlaceCatalog.places.firstOrNull { it.id == route.id }
                            if (place == null) {
                                MissingPlaceScreen(onBack = ::popScreen)
                            } else {
                                DestinationGuideScreen(place, ::popScreen) { openScreen(NewTrip(place.id)) }
                            }
                        }
                        entry<PlaceWeather> { route ->
                            val place = PlaceCatalog.places.firstOrNull { it.id == route.id }
                            if (place == null) {
                                MissingPlaceScreen(onBack = ::popScreen)
                            } else {
                                DestinationWeatherScreen(place, ::popScreen)
                            }
                        }
                        entry<SavedPlaces> {
                            SavedPlacesScreen(
                                savedIds = savedIds,
                                onBack = ::popScreen,
                                onPlaceSelected = { openScreen(PlaceDetail(it)) },
                            )
                        }
                        entry<Trips> {
                            TripsDestination(tripStore, ::popScreen) { openScreen(SavedItinerary(it)) }
                        }
                        entry<NewTrip> { route ->
                            val place = PlaceCatalog.places.firstOrNull { it.id == route.placeId }
                            if (place == null) {
                                MissingPlaceScreen(onBack = ::popScreen)
                            } else {
                                NewTripScreen(place, ::popScreen) { start, end ->
                                    openScreen(DraftItinerary(place.id, start, end))
                                }
                            }
                        }
                        entry<DraftItinerary> { route ->
                            val place = PlaceCatalog.places.firstOrNull { it.id == route.placeId }
                            if (place == null) {
                                MissingPlaceScreen(onBack = ::popScreen)
                            } else {
                                ItineraryScreen(
                                    place = place,
                                    startEpochDay = route.startEpochDay,
                                    endEpochDay = route.endEpochDay,
                                    initialActivities = emptyList(),
                                    isExistingTrip = false,
                                    isSaving = savingItinerary,
                                    onBack = ::popScreen,
                                    onSave = { saveTrip(null, place.id, route.startEpochDay, route.endEpochDay, it) },
                                )
                            }
                        }
                        entry<SavedItinerary> { route ->
                            SavedItineraryDestination(
                                store = tripStore,
                                tripId = route.tripId,
                                isSaving = savingItinerary,
                                onBack = ::popScreen,
                                onSave = { trip, activities ->
                                    saveTrip(trip.id, trip.placeId, trip.startEpochDay, trip.endEpochDay, activities)
                                },
                            )
                        }
                        entry<Settings> {
                            SettingsScreen(
                                themeMode = themeMode,
                                enabled = !savingTheme,
                                onBack = ::popScreen,
                                onSelect = ::setAppearance,
                            )
                        }
                        entry<DemoProfile> {
                            val active = demoProfileActive
                            if (active == null) {
                                LoadingContent()
                            } else {
                                DemoProfileScreen(
                                    isDemoActive = active,
                                    saving = savingDiscoveryPreference,
                                    onToggleDemo = { enabled ->
                                        saveDiscoveryPreference { tripStore.setDemoProfileActive(enabled) }
                                    },
                                    onOpenCompanions = { openScreen(TravelCompanions) },
                                    onBack = ::popScreen,
                                )
                            }
                        }
                        entry<TravelCompanions> {
                            val companions = selectedCompanions
                            val active = demoProfileActive
                            if (companions == null || active == null) {
                                LoadingContent()
                            } else {
                                CompanionsScreen(
                                    selectedIds = companions,
                                    saving = savingDiscoveryPreference,
                                    isDemoActive = active,
                                    onToggle = { id ->
                                        saveDiscoveryPreference { tripStore.toggleCompanion(id) }
                                    },
                                    onViewProfile = ::popScreen,
                                    onHome = {
                                        while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
                                    },
                                    onSignOut = {
                                        saveDiscoveryPreference {
                                            tripStore.setDemoProfileActive(false)
                                            if (backStack.lastOrNull() == TravelCompanions) popScreen()
                                        }
                                    },
                                )
                            }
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

    val darkTheme = LocalDarkTheme.current
    val brand = stringResource(Res.string.core_app_brand)
    Box(
        modifier = Modifier.fillMaxSize().background(
            if (darkTheme) Brush.verticalGradient(
                0f to Color(0xFF241716),
                0.55f to Color(0xFF6C2411),
                1f to Color(0xFFAA440E),
            ) else Brush.verticalGradient(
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clearAndSetSemantics { contentDescription = brand },
            ) {
                Image(
                    painter = painterResource(Res.drawable.orbit_globe),
                    contentDescription = null,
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
                stringResource(Res.string.core_splash_tagline),
                color = Color(0xFFFFD6B9),
                fontSize = 22.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun MissingPlaceScreen(onBack: () -> Unit) {
    UnavailableContent(stringResource(Res.string.core_place_unavailable), onBack)
}

@Composable
private fun SavedPlacesScreen(savedIds: Set<String>, onBack: () -> Unit, onPlaceSelected: (String) -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(24.dp)) {
            TextButton(onClick = onBack) { Text(stringResource(Res.string.core_back)) }
            Spacer(Modifier.size(12.dp))
            Text(stringResource(Res.string.core_saved_places), style = MaterialTheme.typography.headlineMedium)
            if (savedIds.isEmpty()) {
                Text(stringResource(Res.string.core_saved_places_empty), modifier = Modifier.padding(top = 16.dp))
            }
            PlaceCatalog.places.filter { it.id in savedIds }.forEach { place ->
                TextButton(onClick = { onPlaceSelected(place.id) }) { Text(place.name) }
            }
        }
    }
}

private sealed interface DestinationLoad<out T> {
    data object Loading : DestinationLoad<Nothing>
    data object Failed : DestinationLoad<Nothing>
    data class Loaded<T>(val data: T) : DestinationLoad<T>
}

@Composable
private fun TripsDestination(store: TripStore, onBack: () -> Unit, onTripSelected: (Long) -> Unit) {
    var attempt by remember { mutableStateOf(0) }
    val state by produceState<DestinationLoad<List<TripSummary>>>(DestinationLoad.Loading, store, attempt) {
        value = DestinationLoad.Loading
        try {
            store.trips.collect { value = DestinationLoad.Loaded(it) }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            value = DestinationLoad.Failed
        }
    }
    when (val load = state) {
        DestinationLoad.Loading -> LoadingContent()
        DestinationLoad.Failed -> UnavailableContent(stringResource(Res.string.core_trips_load_failed), onBack) { attempt++ }
        is DestinationLoad.Loaded -> TripsScreen(load.data, onBack, onBack, onTripSelected)
    }
}

@Composable
private fun SavedItineraryDestination(
    store: TripStore,
    tripId: Long,
    isSaving: Boolean,
    onBack: () -> Unit,
    onSave: (TripSummary, List<TripActivity>) -> Unit,
) {
    var attempt by remember { mutableStateOf(0) }
    val state by produceState<DestinationLoad<TripPlan?>>(DestinationLoad.Loading, store, tripId, attempt) {
        value = DestinationLoad.Loading
        value = try {
            DestinationLoad.Loaded(store.loadTrip(tripId))
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            DestinationLoad.Failed
        }
    }
    when (val load = state) {
        DestinationLoad.Loading -> LoadingContent()
        DestinationLoad.Failed -> UnavailableContent(stringResource(Res.string.core_trip_load_failed), onBack) { attempt++ }
        is DestinationLoad.Loaded -> {
            val trip = load.data
            val place = trip?.let { value -> PlaceCatalog.places.firstOrNull { it.id == value.summary.placeId } }
            if (trip == null || place == null) {
                UnavailableContent(stringResource(Res.string.core_trip_unavailable), onBack)
            } else {
                ItineraryScreen(
                    place = place,
                    startEpochDay = trip.summary.startEpochDay,
                    endEpochDay = trip.summary.endEpochDay,
                    initialActivities = trip.activities,
                    isExistingTrip = true,
                    isSaving = isSaving,
                    onBack = onBack,
                    onSave = { onSave(trip.summary, it) },
                )
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
private fun UnavailableContent(message: String, onBack: () -> Unit, onRetry: (() -> Unit)? = null) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(message, style = MaterialTheme.typography.titleLarge)
        if (onRetry != null) Button(onClick = onRetry) { Text(stringResource(Res.string.core_retry)) }
        TextButton(onClick = onBack) { Text(stringResource(Res.string.core_back)) }
    }
}
