package com.robnugen.tswa

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.robnugen.tswa.settings.TswaPrefs
import com.robnugen.tswa.ui.AppState
import com.robnugen.tswa.ui.TswaApp
import com.robnugen.tswa.ui.TswaTheme
import com.robnugen.tswa.weather.WeatherCache
import com.robnugen.tswa.weather.WeatherController
import java.io.File

private const val WEATHER_CACHE_FILE = "weather_cache.json"
private const val LOG_TAG = "TSWA"

// TSWA's native UI (Jetpack Compose; see the README for why). Start-up
// work (onboarding, the first fetch) lives in ui/StartUp.kt.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Android 15 and later always draw the app behind the system bars.
        // Asking for it makes older phones match; the bars' icons stay
        // light because TSWA is always dark.
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        super.onCreate(savedInstanceState)
        val weather =
            WeatherController(
                WeatherCache(File(filesDir, WEATHER_CACHE_FILE)),
                onFailure = { Log.w(LOG_TAG, "Weather fetch failed", it) },
            )
        val state = AppState(TswaPrefs(this), weather)
        setContent {
            TswaTheme {
                TswaApp(state)
            }
        }
    }
}
