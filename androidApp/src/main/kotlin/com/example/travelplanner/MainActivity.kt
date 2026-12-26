package com.example.travelplanner

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.PersistableBundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.IntRect
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import com.example.travelplanner.data.account.OrbitAccountClient
import com.example.travelplanner.data.account.SyncHttpException
import com.example.travelplanner.data.trip.SyncReply
import com.example.travelplanner.data.trip.retainTripStore
import com.example.travelplanner.data.weather.OpenMeteoForecastSource
import com.example.travelplanner.ui.layout.OrbitWindowHinge
import com.example.travelplanner.ui.screens.AppLanguage
import com.example.travelplanner.ui.screens.LanguageSelection
import com.example.travelplanner.ui.screens.LocalLanguageSelection
import java.io.IOException
import kotlinx.coroutines.CancellationException

class MainActivity : ComponentActivity() {
    private var language by mutableStateOf(AppLanguage.SYSTEM)
    private var permissionAnswers by mutableIntStateOf(0)
    private val requestNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { permissionAnswers++ }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.withAppLanguage())
    }

    override fun onResume() {
        super.onResume()
        language = selectedLanguage()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val session by viewModels<AccountSession>()
        val forecastSource = OpenMeteoForecastSource(applicationContext)
        val reminders = TripReminders(this)
        val windowInfo = WindowInfoTracker.getOrCreate(this).windowLayoutInfo(this)
        setContent {
            val layout by windowInfo.collectAsState(initial = null)
            val hinge = layout?.displayFeatures?.filterIsInstance<FoldingFeature>()
                ?.firstOrNull { it.isSeparating || it.occlusionType == FoldingFeature.OcclusionType.FULL }
                ?.let { feature ->
                    val bounds = feature.bounds
                    OrbitWindowHinge(
                        IntRect(bounds.left, bounds.top, bounds.right, bounds.bottom),
                        vertical = feature.orientation == FoldingFeature.Orientation.VERTICAL,
                    )
                }
            if (session.working || session.pending != null) {
                DisposableEffect(window) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    onDispose { window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
                }
            }
            if (session.restoring) return@setContent
            val foreground by lifecycle.currentStateFlow.collectAsState()
            val token = session.token
            val account = session.identity
            val selection = remember(language) {
                LanguageSelection(language) { requested ->
                    if (requested != language) {
                        language = requested
                        selectLanguage(requested)
                    }
                }
            }
            CompositionLocalProvider(LocalLanguageSelection provides selection) {
                key(account?.accountId) {
                    val tripStore = retainTripStore(account)
                    val visible = foreground.isAtLeast(Lifecycle.State.STARTED)
                    // Check again when the app returns or the permission is answered. The date may have changed too.
                    LaunchedEffect(tripStore, visible, permissionAnswers) {
                        remindSafely {
                            if (account == null) reminders.clearAccounts()
                            tripStore.trips.collect { trips ->
                                if (reminders.update(account, trips) && reminders.claimPermissionRequest()) {
                                    requestNotifications.launch(NotificationPermission)
                                }
                            }
                        }
                    }
                    App(
                        tripStore,
                        account = account,
                        syncActive = token != null && visible,
                        syncRequest = { body ->
                            try {
                                SyncReply(200, OrbitAccountClient.sync(checkNotNull(token), body))
                            } catch (failure: SyncHttpException) {
                                SyncReply(failure.status)
                            } catch (_: IOException) {
                                SyncReply(0)
                            }
                        },
                        onSessionExpired = { if (token != null) session.invalidate(token) },
                        sessionExpired = session.expired,
                        authenticate = session::authenticate,
                        onAccountChanged = session::switchTo,
                        onCopyRecoveryCode = ::copyRecoveryCode,
                        recoveryToShow = session.pending,
                        onRecoveryPending = { session.pending = it },
                        accountBusy = session.working,
                        forecastSource = forecastSource,
                        windowHinge = hinge,
                        onComposeItineraryEmail = ::composeItineraryEmail,
                        onThemeChanged = { _, dark ->
                            WindowCompat.getInsetsController(window, window.decorView).apply {
                                isAppearanceLightStatusBars = !dark
                                isAppearanceLightNavigationBars = !dark
                            }
                        },
                    )
                }
            }
        }
    }

    /** Reminders are optional. A storage or scheduling error must not close the app. */
    private suspend fun remindSafely(work: suspend () -> Unit) {
        try {
            work()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Log.w("TripReminders", "Trip reminders could not be updated.", error)
        }
    }

    private fun copyRecoveryCode(code: String) {
        val clip = ClipData.newPlainText("Orbit", code)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            clip.description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            }
        }
        getSystemService(ClipboardManager::class.java)?.setPrimaryClip(clip)
    }

    private fun composeItineraryEmail(subject: String, body: String): Boolean {
        val intent = Intent(Intent.ACTION_SENDTO, "mailto:".toUri()).apply {
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        return try {
            startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
