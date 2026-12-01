package com.example.travelplanner

import androidx.compose.ui.uikit.LocalUIViewController
import androidx.compose.ui.window.ComposeUIViewController
import com.example.travelplanner.data.trip.ThemeMode
import com.example.travelplanner.data.trip.getTripStore
import platform.UIKit.UIViewController
import platform.UIKit.UIUserInterfaceStyle

fun MainViewController(): UIViewController {
    val tripStore = getTripStore()
    return ComposeUIViewController {
        val viewController = LocalUIViewController.current
        App(tripStore, onThemeChanged = { mode, _ ->
            viewController.overrideUserInterfaceStyle = when (mode) {
                ThemeMode.SYSTEM -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
                ThemeMode.LIGHT -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
                ThemeMode.DARK -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
            }
        })
    }
}
