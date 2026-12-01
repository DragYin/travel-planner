package com.example.travelplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.IntRect
import androidx.core.view.WindowCompat
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import com.example.travelplanner.data.trip.getTripStore
import com.example.travelplanner.data.weather.OpenMeteoForecastSource
import com.example.travelplanner.ui.layout.OrbitWindowHinge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val tripStore = getTripStore(applicationContext)
        val forecastSource = OpenMeteoForecastSource(applicationContext)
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
            App(tripStore, forecastSource = forecastSource, windowHinge = hinge, onThemeChanged = { _, dark ->
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            })
        }
    }
}
