package com.example.travelplanner

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.travelplanner.data.trip.AccountSync
import com.example.travelplanner.data.trip.SyncReply
import com.example.travelplanner.data.trip.SyncStatus
import com.example.travelplanner.data.trip.TripDestination
import com.example.travelplanner.data.account.AccountAction
import com.example.travelplanner.data.account.AccountIdentity
import com.example.travelplanner.data.account.AccountResult
import com.example.travelplanner.data.PlaceCatalog
import com.example.travelplanner.data.planning.JourneyStop
import com.example.travelplanner.data.planning.TravelPreferences
import com.example.travelplanner.data.planning.journeyStops
import com.example.travelplanner.data.planning.journeyTemplates
import com.example.travelplanner.data.planning.recommendPlaces
import com.example.travelplanner.data.planning.selectedJourneyStops
import com.example.travelplanner.data.trip.ThemeMode
import com.example.travelplanner.data.trip.TripActivity
import com.example.travelplanner.data.trip.TripPlan
import com.example.travelplanner.data.trip.TripStore
import com.example.travelplanner.data.trip.TripSummary
import com.example.travelplanner.data.weather.ForecastSource
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.core_app_brand
import com.example.travelplanner.resources.core_place_unavailable
import com.example.travelplanner.resources.core_preference_save_failed
import com.example.travelplanner.resources.core_splash_tagline
import com.example.travelplanner.resources.core_theme_save_failed
import com.example.travelplanner.resources.core_trip_delete_failed
import com.example.travelplanner.resources.core_trip_load_failed
import com.example.travelplanner.resources.core_trip_save_failed
import com.example.travelplanner.resources.core_trip_unavailable
import com.example.travelplanner.resources.core_trips_load_failed
import com.example.travelplanner.resources.journey_email_app_unavailable
import com.example.travelplanner.resources.journey_email_saved_no_app
import com.example.travelplanner.resources.montserrat_bold
import com.example.travelplanner.resources.orbit_globe
import com.example.travelplanner.resources.sync_conflict
import com.example.travelplanner.resources.sync_expired
import com.example.travelplanner.resources.trip_saved
import com.example.travelplanner.resources.trip_saved_view
import com.example.travelplanner.ui.layout.OrbitWindowHinge
import com.example.travelplanner.ui.layout.OrbitWindowPane
import com.example.travelplanner.ui.screens.CustomDestinationScreen
import com.example.travelplanner.ui.screens.ChangeDatesScreen
import com.example.travelplanner.ui.screens.CompanionAvatarStack
import com.example.travelplanner.ui.screens.CompanionDetailsScreen
import com.example.travelplanner.ui.screens.CompanionsScreen
import com.example.travelplanner.ui.screens.AccountScreen
import com.example.travelplanner.ui.screens.ProfileScreen
import com.example.travelplanner.ui.screens.DestinationGuideScreen
import com.example.travelplanner.ui.screens.DestinationWeatherScreen
import com.example.travelplanner.ui.screens.HomeScreen
import com.example.travelplanner.ui.screens.OrbitSnackbar
import com.example.travelplanner.ui.screens.ItineraryEmailDraft
import com.example.travelplanner.ui.screens.ItineraryScreen
import com.example.travelplanner.ui.screens.JourneyNavigationBar
import com.example.travelplanner.ui.screens.JourneyPlanScreen
import com.example.travelplanner.ui.screens.JourneyTemplateScreen
import com.example.travelplanner.ui.screens.NewTripScreen
import com.example.travelplanner.ui.screens.OrbitLoadingContent
import com.example.travelplanner.ui.screens.OrbitUnavailableContent
import com.example.travelplanner.ui.screens.PlaceDetailScreen
import com.example.travelplanner.ui.screens.RecommendationsScreen
import com.example.travelplanner.ui.screens.SavedPlacesScreen
import com.example.travelplanner.ui.screens.SettingsScreen
import com.example.travelplanner.ui.screens.TravelerProfileEditorScreen
import com.example.travelplanner.ui.screens.TripsScreen
import com.example.travelplanner.ui.screens.VisitConditionsScreen
import com.example.travelplanner.ui.screens.itineraryEmail
import com.example.travelplanner.ui.theme.LocalDarkTheme
import com.example.travelplanner.ui.theme.TravelPlannerTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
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
private data object Recommendations : NavKey

@Serializable
private data class PlaceDetail(val id: String) : NavKey

@Serializable
private data object SavedPlaces : NavKey

@Serializable
private data object Trips : NavKey

@Serializable
private data object CustomDestination : NavKey

@Serializable
private data class PlaceJourney(val id: String) : NavKey

@Serializable
private data class JourneyTemplate(val placeId: String) : NavKey

@Serializable
private data class NewTrip(val placeId: String, val templateId: String? = null) : NavKey

@Serializable
private data class DraftItinerary(
    val placeId: String,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val templateId: String? = null,
    val extraStopIds: List<String> = emptyList(),
    val sendEmail: Boolean = false,
) : NavKey

@Serializable
private data class SavedJourney(val tripId: Long) : NavKey

@Serializable
private data class SavedItinerary(val tripId: Long) : NavKey

@Serializable
private data class ChangeDates(val tripId: Long) : NavKey

@Serializable
private data object Settings : NavKey

@Serializable
private data object Profile : NavKey

@Serializable
private data object AccountAccess : NavKey

@Serializable
private data object TravelCompanions : NavKey

@Serializable
private data object TravelerProfileEditor : NavKey

@Serializable
private data class CompanionDetails(val id: String) : NavKey

@Serializable
private data class PlaceGuide(val id: String) : NavKey

@Serializable
private data class PlaceWeather(val id: String, val epochDay: Long? = null) : NavKey

@Serializable
private data class PlaceVisit(val id: String, val epochDay: Long? = null) : NavKey

private val navigationConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(Splash::class, Splash.serializer())
            subclass(Home::class, Home.serializer())
            subclass(Recommendations::class, Recommendations.serializer())
            subclass(PlaceDetail::class, PlaceDetail.serializer())
            subclass(SavedPlaces::class, SavedPlaces.serializer())
            subclass(Trips::class, Trips.serializer())
            subclass(CustomDestination::class, CustomDestination.serializer())
            subclass(PlaceJourney::class, PlaceJourney.serializer())
            subclass(JourneyTemplate::class, JourneyTemplate.serializer())
            subclass(NewTrip::class, NewTrip.serializer())
            subclass(DraftItinerary::class, DraftItinerary.serializer())
            subclass(SavedJourney::class, SavedJourney.serializer())
            subclass(SavedItinerary::class, SavedItinerary.serializer())
            subclass(ChangeDates::class, ChangeDates.serializer())
            subclass(Settings::class, Settings.serializer())
            subclass(Profile::class, Profile.serializer())
            subclass(AccountAccess::class, AccountAccess.serializer())
            subclass(TravelCompanions::class, TravelCompanions.serializer())
            subclass(TravelerProfileEditor::class, TravelerProfileEditor.serializer())
            subclass(CompanionDetails::class, CompanionDetails.serializer())
            subclass(PlaceGuide::class, PlaceGuide.serializer())
            subclass(PlaceWeather::class, PlaceWeather.serializer())
            subclass(PlaceVisit::class, PlaceVisit.serializer())
        }
    }
}

private fun JourneyStop.toTripActivity(startEpochDay: Long, title: String) =
    TripActivity("suggestion-$id", startEpochDay + dayIndex, minuteOfDay, title)

private data class SavedTripNotice(val tripId: Long, val message: String)

@Composable
fun App(
    tripStore: TripStore,
    forecastSource: ForecastSource,
    account: AccountIdentity?,
    accountBusy: Boolean,
    syncActive: Boolean,
    syncRequest: suspend (String) -> SyncReply,
    onSessionExpired: () -> Unit,
    sessionExpired: Boolean,
    authenticate: suspend (AccountAction, String, String, String?) -> AccountResult,
    onAccountChanged: (AccountIdentity?) -> Unit,
    onCopyRecoveryCode: (String) -> Unit,
    recoveryToShow: AccountResult.Success?,
    onRecoveryPending: (AccountResult.Success?) -> Unit,
    windowHinge: OrbitWindowHinge? = null,
    onThemeChanged: (ThemeMode, Boolean) -> Unit = { _, _ -> },
    onComposeItineraryEmail: (String, String) -> Boolean = { _, _ -> false },
) {
    val backStack = rememberNavBackStack(navigationConfiguration, Splash)
    val snackbar = remember(tripStore) { SnackbarHostState() }
    var savedTripNotice by remember(tripStore) { mutableStateOf<SavedTripNotice?>(null) }
    val scope = rememberCoroutineScope()
    val themeMode by tripStore.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
    val travelerProfile by tripStore.travelerProfile.collectAsState(initial = null)
    val selectedCompanions by tripStore.selectedCompanions.collectAsState(initial = null)
    val savedIds by tripStore.savedPlaceIds.collectAsState(initial = null)
    val travelPreferences by tripStore.travelPreferences.collectAsState(initial = null)
    var savingTheme by remember { mutableStateOf(false) }
    var savingItinerary by remember { mutableStateOf(false) }
    var savingDiscoveryPreference by remember { mutableStateOf(false) }
    var savingPlaceIds by remember { mutableStateOf(emptySet<String>()) }
    var requestEditorBack by remember { mutableStateOf(false) }
    val deleteTripError = stringResource(Res.string.core_trip_delete_failed)
    val saveTripError = stringResource(Res.string.core_trip_save_failed)
    val tripSaved = stringResource(Res.string.trip_saved)
    val viewTrip = stringResource(Res.string.trip_saved_view)
    val saveThemeError = stringResource(Res.string.core_theme_save_failed)
    val savePreferenceError = stringResource(Res.string.core_preference_save_failed)
    val emailUnavailable = stringResource(Res.string.journey_email_app_unavailable)
    val savedEmailUnavailable = stringResource(Res.string.journey_email_saved_no_app)

    val syncRequests = remember(tripStore) { Channel<Unit>(Channel.CONFLATED) }
    var syncStatus by remember(tripStore) { mutableStateOf(SyncStatus.Working) }
    val conflictNotice = stringResource(Res.string.sync_conflict)
    val expiredNotice = stringResource(Res.string.sync_expired)
    LaunchedEffect(sessionExpired, account) {
        if (sessionExpired && account == null) snackbar.showSnackbar(expiredNotice, withDismissAction = true)
    }
    // Never replace a trip while the editor is displaying an unsaved draft.
    val editing = backStack.any { it is SavedItinerary || it is ChangeDates }
    LaunchedEffect(tripStore, syncActive, editing) {
        if (!syncActive || account == null || editing) return@LaunchedEffect
        val sync = AccountSync(
            tripStore::readSyncState, tripStore::writeSyncState, tripStore::reconcileSync, syncRequest,
        )
        launch { tripStore.syncChanges.collect { syncRequests.trySend(Unit) } }
        while (true) {
            val delayMs = if (syncStatus == SyncStatus.Offline) 12_000L else 45_000L
            val requested = withTimeoutOrNull(delayMs) { syncRequests.receive() }
            if (requested != null) syncStatus = SyncStatus.Working
            syncStatus = try {
                withContext(Dispatchers.Default) { sync.sync() }
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Exception) {
                // Preserve the last checkpoint on malformed responses or interrupted storage.
                SyncStatus.Retry
            }
            when (syncStatus) {
                SyncStatus.Expired -> {
                    onSessionExpired()
                    return@LaunchedEffect
                }
                SyncStatus.Conflict -> scope.launch { snackbar.showSnackbar(conflictNotice, withDismissAction = true) }
                else -> Unit
            }
        }
    }

    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    LaunchedEffect(themeMode, darkTheme) { onThemeChanged(themeMode, darkTheme) }

    fun popScreen() {
        if (!savingItinerary && backStack.size > 1) {
            requestEditorBack = false
            backStack.removeAt(backStack.lastIndex)
        }
    }

    fun openScreen(route: NavKey) {
        if (!savingItinerary && backStack.lastOrNull() != route) backStack.add(route)
    }

    fun openTopLevel(route: NavKey) {
        if (savingItinerary) return
        while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        openScreen(route)
    }

    val onHome = backStack.lastOrNull() == Home
    LaunchedEffect(savedTripNotice, onHome, tripStore) {
        val notice = savedTripNotice ?: return@LaunchedEffect
        if (onHome) {
            val result = snackbar.showSnackbar(
                message = notice.message,
                actionLabel = viewTrip,
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed && backStack.lastOrNull() == Home) {
                openScreen(Trips)
                openScreen(SavedJourney(notice.tripId))
            }
        }
        savedTripNotice = null
    }

    val journeyNavigation: @Composable () -> Unit = {
        JourneyNavigationBar(
            onHome = { openTopLevel(Home) },
            onTrips = { openTopLevel(Trips) },
            onSavedPlaces = { openTopLevel(SavedPlaces) },
            onProfile = { openTopLevel(Profile) },
        )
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

    fun toggleSavedPlace(placeId: String) {
        if (savedIds == null || placeId in savingPlaceIds) return
        savingPlaceIds += placeId
        scope.launch {
            try {
                tripStore.toggleSavedPlace(placeId)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                scope.launch { snackbar.showSnackbar(savePreferenceError, withDismissAction = true) }
            } finally {
                savingPlaceIds -= placeId
            }
        }
    }

    fun composeEmail(draft: ItineraryEmailDraft) {
        if (!onComposeItineraryEmail(draft.subject, draft.body)) {
            scope.launch { snackbar.showSnackbar(emailUnavailable, withDismissAction = true) }
        }
    }

    fun deleteTrip(origin: SavedJourney) {
        if (savingItinerary || backStack.lastOrNull() != origin) return
        savingItinerary = true
        scope.launch {
            try {
                tripStore.deleteTrip(origin.tripId)
                if (backStack.lastOrNull() == origin) backStack.removeAt(backStack.lastIndex)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                scope.launch { snackbar.showSnackbar(deleteTripError, withDismissAction = true) }
            } finally {
                savingItinerary = false
            }
        }
    }

    fun saveTrip(
        origin: NavKey,
        id: Long?,
        placeId: String,
        start: Long,
        end: Long,
        activities: List<TripActivity>,
        email: ItineraryEmailDraft? = null,
    ) {
        if (savingItinerary || backStack.lastOrNull() != origin) return
        savingItinerary = true
        scope.launch {
            val savedId = try {
                tripStore.saveTrip(id, placeId, start, end, activities)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                scope.launch { snackbar.showSnackbar(saveTripError, withDismissAction = true) }
                return@launch
            } finally {
                savingItinerary = false
            }
            if (backStack.lastOrNull() != origin) return@launch
            if (id != null) {
                popScreen()
                return@launch
            }
            openTopLevel(Home)
            val message = if (email != null && !onComposeItineraryEmail(email.subject, email.body)) {
                savedEmailUnavailable
            } else {
                tripSaved
            }
            savedTripNotice = SavedTripNotice(savedId, message)
        }
    }

    TravelPlannerTheme(darkTheme) {
        Surface(Modifier.fillMaxSize()) {
            OrbitWindowPane(windowHinge, Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                NavDisplay(
                    modifier = Modifier.fillMaxSize(),
                    backStack = backStack,
                    onBack = {
                        if (!savingItinerary) {
                            when (backStack.lastOrNull()) {
                                is DraftItinerary, is SavedItinerary -> requestEditorBack = true
                                else -> popScreen()
                            }
                        }
                    },
                    entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
                    entryProvider = entryProvider {
                        entry<Splash> {
                            SplashScreen {
                                if (backStack.lastOrNull() == Splash) backStack[0] = Home
                            }
                        }
                        entry<Home> {
                            HomeScreen(
                                travelerName = travelerProfile?.name ?: account?.username,
                                savedIds = savedIds.orEmpty(),
                                places = PlaceCatalog.places,
                                onPlaceSelected = { openScreen(PlaceDetail(it)) },
                                onSavedPlaces = { openScreen(SavedPlaces) },
                                onTrips = { openScreen(Trips) },
                                onProfile = { openScreen(Profile) },
                                onRecommendations = { openScreen(Recommendations) },
                            )
                        }
                        entry<Recommendations> {
                            val preferences = travelPreferences
                            val currentSavedIds = savedIds
                            if (preferences == null || currentSavedIds == null) {
                                OrbitLoadingContent()
                            } else {
                                val recommended = remember(preferences, currentSavedIds) {
                                    recommendPlaces(PlaceCatalog.places, preferences, currentSavedIds)
                                }
                                RecommendationsScreen(
                                    recommendations = recommended,
                                    selectedStyle = preferences.style,
                                    enabled = !savingDiscoveryPreference,
                                    onSelectTravelStyle = { style ->
                                        saveDiscoveryPreference { tripStore.setTravelStyle(style) }
                                    },
                                    onPlaceSelected = { openScreen(PlaceDetail(it)) },
                                    onSettings = { openScreen(Settings) },
                                    onBack = ::popScreen,
                                )
                            }
                        }
                        entry<PlaceDetail> { route ->
                            val place = PlaceCatalog.places.firstOrNull { it.id == route.id }
                            if (place == null) {
                                MissingPlaceScreen(onBack = ::popScreen)
                            } else {
                                PlaceDetailScreen(
                                    place = place,
                                    isSaved = savedIds?.contains(place.id) == true,
                                    feedback = travelPreferences?.feedback?.get(place.id),
                                    feedbackEnabled = travelPreferences != null && !savingDiscoveryPreference,
                                    onPlaceFeedback = { feedback ->
                                        if (travelPreferences != null) {
                                            saveDiscoveryPreference { tripStore.setPlaceFeedback(place.id, feedback) }
                                        }
                                    },
                                    onBack = ::popScreen,
                                    onToggleSaved = { toggleSavedPlace(place.id) },
                                    onEnterPlan = { openScreen(PlaceJourney(place.id)) },
                                    onGuide = { openScreen(PlaceGuide(place.id)) },
                                    onWeather = { openScreen(PlaceWeather(place.id)) },
                                    onViewOther = {
                                        val currentIndex = PlaceCatalog.places.indexOf(place)
                                        val next = PlaceCatalog.places[(currentIndex + 1) % PlaceCatalog.places.size]
                                        backStack[backStack.lastIndex] = PlaceDetail(next.id)
                                    },
                                    bookmarkEnabled = savedIds != null && place.id !in savingPlaceIds,
                                )
                            }
                        }
                        entry<PlaceGuide> { route ->
                            val place = PlaceCatalog.places.firstOrNull { it.id == route.id }
                            if (place == null) {
                                MissingPlaceScreen(onBack = ::popScreen)
                            } else {
                                DestinationGuideScreen(
                                    place = place,
                                    onBack = ::popScreen,
                                    onVisit = { openScreen(PlaceVisit(place.id)) },
                                    onPlan = { openScreen(NewTrip(place.id)) },
                                )
                            }
                        }
                        entry<PlaceWeather> { route ->
                            val place = PlaceCatalog.places.firstOrNull { it.id == route.id }
                            if (place == null) {
                                MissingPlaceScreen(onBack = ::popScreen)
                            } else {
                                DestinationWeatherScreen(place, forecastSource, route.epochDay, ::popScreen)
                            }
                        }
                        entry<PlaceVisit> { route ->
                            val place = PlaceCatalog.places.firstOrNull { it.id == route.id }
                            if (place == null) {
                                MissingPlaceScreen(onBack = ::popScreen)
                            } else {
                                VisitConditionsScreen(place, route.epochDay, ::popScreen) { day ->
                                    openScreen(PlaceWeather(place.id, day))
                                }
                            }
                        }
                        entry<SavedPlaces> {
                            val currentSavedIds = savedIds
                            if (currentSavedIds == null) {
                                OrbitLoadingContent()
                            } else {
                                SavedPlacesScreen(
                                    places = PlaceCatalog.places.filter { it.id in currentSavedIds },
                                    onBack = ::popScreen,
                                    onPlaceSelected = { openScreen(PlaceDetail(it)) },
                                )
                            }
                        }
                        entry<Trips> {
                            TripsDestination(
                                tripStore, ::popScreen,
                                onCreate = { openScreen(CustomDestination) },
                                onTripSelected = { openScreen(SavedJourney(it)) },
                            )
                        }
                        entry<CustomDestination> {
                            CustomDestinationScreen(onBack = ::popScreen) { destination ->
                                openScreen(NewTrip(destination.id))
                            }
                        }
                        entry<PlaceJourney> { route ->
                            val place = PlaceCatalog.places.firstOrNull { it.id == route.id }
                            if (place == null) {
                                MissingPlaceScreen(onBack = ::popScreen)
                            } else {
                                JourneyPlanScreen(
                                    place = TripDestination.from(place),
                                    onBack = ::popScreen,
                                    onChooseTemplate = { openScreen(JourneyTemplate(place.id)) },
                                    onPlan = { openScreen(NewTrip(place.id)) },
                                    onWeather = { openScreen(PlaceWeather(place.id, it)) },
                                    navigation = journeyNavigation,
                                    companions = { CompanionAvatarStack(selectedCompanions.orEmpty()) },
                                )
                            }
                        }
                        entry<JourneyTemplate> { route ->
                            val place = PlaceCatalog.places.firstOrNull { it.id == route.placeId }
                            if (place == null) {
                                MissingPlaceScreen(onBack = ::popScreen)
                            } else {
                                JourneyTemplateScreen(place, ::popScreen, journeyNavigation) { templateId ->
                                    openScreen(NewTrip(place.id, templateId))
                                }
                            }
                        }
                        entry<NewTrip> { route ->
                            val place = TripDestination.resolve(route.placeId)
                            if (place == null) {
                                MissingPlaceScreen(onBack = ::popScreen)
                            } else {
                                val suggestedStops = remember(place.id) { journeyStops(place.id) }
                                val template = remember(route) {
                                    journeyTemplates(place.id).firstOrNull { it.id == route.templateId }
                                }
                                val stopTitles = if (template == null) emptyMap() else suggestedStops.associate {
                                    it.id to stringResource(it.title)
                                }
                                NewTripScreen(
                                    place = place,
                                    templateName = template?.let { stringResource(it.label) },
                                    isSaving = savingItinerary,
                                    onBack = ::popScreen,
                                    onVisit = { openScreen(PlaceVisit(place.id, it)) },
                                    suggestedStops = suggestedStops,
                                    onNext = confirm@ { start, end, extraStops, buildEmail ->
                                        if (savingItinerary || backStack.lastOrNull() != route) return@confirm
                                        if (template == null) {
                                            openScreen(
                                                DraftItinerary(
                                                    place.id, start, end, extraStopIds = extraStops,
                                                    sendEmail = buildEmail != null,
                                                ),
                                            )
                                        } else {
                                            val activities = selectedJourneyStops(
                                                place.id, template.id, extraStops, end - start + 1,
                                            ).map { it.toTripActivity(start, stopTitles.getValue(it.id)) }
                                            saveTrip(
                                                route, null, place.id, start, end, activities,
                                                email = buildEmail?.invoke(activities),
                                            )
                                        }
                                    },
                                )
                            }
                        }
                        entry<DraftItinerary> { route ->
                            val place = TripDestination.resolve(route.placeId)
                            if (place == null) {
                                MissingPlaceScreen(onBack = ::popScreen)
                            } else {
                                val stops = remember(route) {
                                    selectedJourneyStops(
                                        place.id,
                                        route.templateId,
                                        route.extraStopIds,
                                        route.endEpochDay - route.startEpochDay + 1,
                                    )
                                }
                                val initialActivities = stops.map { stop ->
                                    stop.toTripActivity(route.startEpochDay, stringResource(stop.title))
                                }
                                val buildEmail = if (route.sendEmail) {
                                    itineraryEmail(place.name, route.startEpochDay, route.endEpochDay)
                                } else null
                                ItineraryScreen(
                                    place = place,
                                    startEpochDay = route.startEpochDay,
                                    endEpochDay = route.endEpochDay,
                                    initialActivities = initialActivities,
                                    isExistingTrip = false,
                                    requestBack = requestEditorBack,
                                    onBackHandled = { requestEditorBack = false },
                                    isSaving = savingItinerary,
                                    onBack = ::popScreen,
                                    onVisit = { openScreen(PlaceVisit(place.id, it)) },
                                    onSave = { activities ->
                                        saveTrip(
                                            route, null, place.id, route.startEpochDay, route.endEpochDay, activities,
                                            email = buildEmail?.invoke(activities),
                                        )
                                    },
                                )
                            }
                        }
                        entry<SavedJourney> { route ->
                            StoredTripDestination(tripStore, route.tripId, ::popScreen) { place, trip ->
                                val buildEmail = itineraryEmail(place.name, trip.summary.startEpochDay, trip.summary.endEpochDay)
                                JourneyPlanScreen(
                                    place = place,
                                    trip = trip,
                                    onBack = ::popScreen,
                                    onChooseTemplate = { openScreen(JourneyTemplate(place.id)) },
                                    onPlan = { openScreen(NewTrip(place.id)) },
                                    onEdit = { openScreen(SavedItinerary(route.tripId)) },
                                    onChangeDates = { openScreen(ChangeDates(route.tripId)) },
                                    onDelete = { deleteTrip(route) },
                                    isSaving = savingItinerary,
                                    onEmail = { composeEmail(buildEmail(trip.activities)) },
                                    onWeather = { openScreen(PlaceWeather(place.id, it)) },
                                    navigation = journeyNavigation,
                                    companions = { CompanionAvatarStack(selectedCompanions.orEmpty()) },
                                )
                            }
                        }
                        entry<ChangeDates> { route ->
                            StoredTripDestination(tripStore, route.tripId, ::popScreen) { place, trip ->
                                ChangeDatesScreen(
                                    place = place,
                                    trip = trip,
                                    isSaving = savingItinerary,
                                    onBack = ::popScreen,
                                    onSave = { start, end, activities ->
                                        saveTrip(route, route.tripId, place.id, start, end, activities)
                                    },
                                )
                            }
                        }
                        entry<SavedItinerary> { route ->
                            StoredTripDestination(tripStore, route.tripId, ::popScreen) { place, trip ->
                                ItineraryScreen(
                                    place = place,
                                    startEpochDay = trip.summary.startEpochDay,
                                    endEpochDay = trip.summary.endEpochDay,
                                    initialActivities = trip.activities,
                                    isExistingTrip = true,
                                    requestBack = requestEditorBack,
                                    onBackHandled = { requestEditorBack = false },
                                    isSaving = savingItinerary,
                                    onBack = ::popScreen,
                                    onVisit = { openScreen(PlaceVisit(place.id, it)) },
                                    onSave = { activities ->
                                        saveTrip(
                                            route, trip.summary.id, place.id, trip.summary.startEpochDay,
                                            trip.summary.endEpochDay, activities,
                                        )
                                    },
                                )
                            }
                        }
                        entry<Settings> {
                            SettingsScreen(
                                themeMode = themeMode,
                                enabled = !savingTheme && !savingDiscoveryPreference && travelPreferences != null,
                                onBack = ::popScreen,
                                onSelect = ::setAppearance,
                                travelPreferences = travelPreferences ?: TravelPreferences(),
                                onSelectTravelStyle = { style ->
                                    saveDiscoveryPreference { tripStore.setTravelStyle(style) }
                                },
                                onResetTravelPreferences = {
                                    saveDiscoveryPreference { tripStore.resetTravelPreferences() }
                                },
                            )
                        }
                        entry<Profile> {
                            ProfileScreen(
                                username = account?.username,
                                syncStatus = syncStatus,
                                onSync = { syncRequests.trySend(Unit) },
                                profile = travelerProfile,
                                onSignIn = { openScreen(AccountAccess) },
                                onReissue = { openScreen(AccountAccess) },
                                onSignOut = { onAccountChanged(null) },
                                onEdit = { openScreen(TravelerProfileEditor) },
                                onOpenCompanions = { openScreen(TravelCompanions) },
                                onOpenSettings = { openScreen(Settings) },
                                onBack = ::popScreen,
                            )
                        }
                        entry<AccountAccess> {
                            AccountScreen(
                                submitting = accountBusy,
                                reissueFor = account?.username,
                                onBack = ::popScreen,
                                authenticate = authenticate,
                                onSignedIn = { identity ->
                                    if (identity == account) popScreen() else onAccountChanged(identity)
                                },
                                onCopyRecoveryCode = onCopyRecoveryCode,
                                recoveryToShow = recoveryToShow,
                                onRecoveryPending = onRecoveryPending,
                            )
                        }
                        entry<TravelCompanions> {
                            val companions = selectedCompanions
                            if (companions == null) {
                                OrbitLoadingContent()
                            } else {
                                CompanionsScreen(
                                    selectedIds = companions,
                                    saving = savingDiscoveryPreference,
                                    username = account?.username,
                                    profile = travelerProfile,
                                    onOpenCompanion = { openScreen(CompanionDetails(it)) },
                                    onEditProfile = { openScreen(TravelerProfileEditor) },
                                    onHome = { openTopLevel(Home) },
                                )
                            }
                        }
                        entry<TravelerProfileEditor> {
                            TravelerProfileEditorScreen(
                                username = account?.username,
                                profile = travelerProfile,
                                saving = savingDiscoveryPreference,
                                onSave = { profile ->
                                    saveDiscoveryPreference {
                                        tripStore.saveTravelerProfile(profile)
                                        if (backStack.lastOrNull() == TravelerProfileEditor) popScreen()
                                    }
                                },
                                onBack = ::popScreen,
                            )
                        }
                        entry<CompanionDetails> { route ->
                            val companions = selectedCompanions
                            if (companions == null) {
                                OrbitLoadingContent()
                            } else {
                                CompanionDetailsScreen(
                                    companionId = route.id,
                                    selected = route.id in companions,
                                    saving = savingDiscoveryPreference,
                                    onToggle = { saveDiscoveryPreference { tripStore.toggleCompanion(route.id) } },
                                    onBack = ::popScreen,
                                )
                            }
                        }
                    },
                )
                SnackbarHost(
                    snackbar,
                    Modifier.align(Alignment.BottomCenter).padding(bottom = if (onHome) 66.dp else 0.dp),
                    snackbar = { OrbitSnackbar(it) },
                )
            }
        }
    }
}

@Composable
private fun SplashScreen(onReady: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(320)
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
    OrbitUnavailableContent(stringResource(Res.string.core_place_unavailable), onBack)
}

private sealed interface DestinationLoad<out T> {
    data object Loading : DestinationLoad<Nothing>
    data object Failed : DestinationLoad<Nothing>
    data class Loaded<T>(val data: T) : DestinationLoad<T>
}

@Composable
private fun TripsDestination(
    store: TripStore,
    onBack: () -> Unit,
    onCreate: () -> Unit,
    onTripSelected: (Long) -> Unit,
) {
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
        DestinationLoad.Loading -> OrbitLoadingContent()
        DestinationLoad.Failed -> OrbitUnavailableContent(stringResource(Res.string.core_trips_load_failed), onBack) { attempt++ }
        is DestinationLoad.Loaded -> TripsScreen(load.data, onBack, onBack, onTripSelected, onCreate)
    }
}

@Composable
private fun StoredTripDestination(
    store: TripStore,
    tripId: Long,
    onBack: () -> Unit,
    content: @Composable (TripDestination, TripPlan) -> Unit,
) {
    var attempt by remember { mutableStateOf(0) }
    val state by produceState<DestinationLoad<TripPlan?>>(DestinationLoad.Loading, store, tripId, attempt) {
        value = DestinationLoad.Loading
        try {
            store.observeTrip(tripId).collect { value = DestinationLoad.Loaded(it) }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            value = DestinationLoad.Failed
        }
    }
    when (val load = state) {
        DestinationLoad.Loading -> OrbitLoadingContent()
        DestinationLoad.Failed -> OrbitUnavailableContent(stringResource(Res.string.core_trip_load_failed), onBack) { attempt++ }
        is DestinationLoad.Loaded -> {
            val trip = load.data
            val place = trip?.let { TripDestination.resolve(it.summary.placeId) }
            if (trip == null || place == null) {
                OrbitUnavailableContent(stringResource(Res.string.core_trip_unavailable), onBack)
            } else {
                content(place, trip)
            }
        }
    }
}
