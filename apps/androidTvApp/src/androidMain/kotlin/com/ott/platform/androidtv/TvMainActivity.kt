package com.ott.platform.androidtv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ott.platform.shared.OttApp

class TvMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        var keepOsSplash by mutableStateOf(true)
        installSplashScreen().setKeepOnScreenCondition { keepOsSplash }
        super.onCreate(savedInstanceState)
        setContent {
            OttApp(
                isTv = true,
                onBrandSplashVisible = { keepOsSplash = false },
            )
        }
    }
}
