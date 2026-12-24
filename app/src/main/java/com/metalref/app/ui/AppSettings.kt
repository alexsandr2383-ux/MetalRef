package com.metalref.app.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Пользовательские настройки отображения (размер иконок и текста). */
object AppSettings {
    var iconScale by mutableStateOf(1.0f)
    var textScale by mutableStateOf(1.0f)
    var unitsInch by mutableStateOf(false)

    private const val PREFS = "metalref_settings"
    private const val KEY_ICON = "icon_scale"
    private const val KEY_TEXT = "text_scale"
    private const val KEY_INCH = "units_inch"

    fun init(ctx: Context) {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        iconScale = p.getFloat(KEY_ICON, 1.0f).coerceIn(1.0f, 1.6f)
        textScale = p.getFloat(KEY_TEXT, 1.0f).coerceIn(1.0f, 1.5f)
        unitsInch = p.getBoolean(KEY_INCH, false)
    }

    fun setIconScale(ctx: Context, v: Float) {
        iconScale = v
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putFloat(KEY_ICON, v).apply()
    }

    fun setTextScale(ctx: Context, v: Float) {
        textScale = v
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putFloat(KEY_TEXT, v).apply()
    }

    fun setUnitsInch(ctx: Context, v: Boolean) {
        unitsInch = v
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_INCH, v).apply()
    }
}
