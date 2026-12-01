package com.ott.platform.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ott.platform.shared.OttApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Hold the blank OS splash until Compose brand splash is on screen —
        // prevents any interim loader / empty frame from flashing first.
        var keepOsSplash by mutableStateOf(true)
        installSplashScreen().setKeepOnScreenCondition { keepOsSplash }
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            OttApp(
                isTv = false,
                onBrandSplashVisible = { keepOsSplash = false },
            )
        }
    }
}
