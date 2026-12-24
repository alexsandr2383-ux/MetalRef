package com.metalref.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.metalref.app.ui.AppSettings
import com.metalref.app.ui.navigation.MainScreen
import com.metalref.app.ui.theme.BgDeep
import com.metalref.app.ui.theme.ThemeManager
import com.metalref.app.ui.theme.MetalRefTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppSettings.init(applicationContext)
        ThemeManager.init(applicationContext)
        // Тёмный фон приложения: светлые иконки системных панелей
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            MetalRefTheme {
                val baseDensity = LocalDensity.current
                val textScale = AppSettings.textScale
                val theme = ThemeManager.current
                LaunchedEffect(theme) {
                    val dark = theme.palette.isDark
                    enableEdgeToEdge(
                        statusBarStyle = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                        else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                        navigationBarStyle = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                        else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    )
                }
                CompositionLocalProvider(
                    LocalDensity provides Density(baseDensity.density, baseDensity.fontScale * textScale)
                ) {
                    // Учитываем вырез камеры, статус-бар и системную навигацию,
                    // чтобы верхние надписи не перекрывались камерой.
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(BgDeep)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .imePadding()
                    ) {
                        MainScreen()
                    }
                }
            }
        }
    }
}
