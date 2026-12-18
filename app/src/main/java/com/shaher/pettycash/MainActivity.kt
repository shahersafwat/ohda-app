package com.shaher.pettycash

import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = AppStore(applicationContext)
        val reduced = Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        setContent {
            val s = store.settings
            val dark = when (s.theme) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            val direction = if (s.lang == Lang.EN) LayoutDirection.Ltr else LayoutDirection.Rtl
            CompositionLocalProvider(
                LocalLayoutDirection provides direction,
                LocalLang provides s.lang,
                LocalReducedMotion provides reduced
            ) {
                PettyCashTheme(dark = dark, accent = s.accent) {
                    AppRoot(store)
                }
            }
        }
    }
}
