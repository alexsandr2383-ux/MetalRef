package com.metalref.app.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

data class AppPalette(
    val bgDeep: Color,
    val bgCard: Color,
    val bgCardAlt: Color,
    val bgInput: Color,
    val gold: Color,
    val goldBright: Color,
    val goldDim: Color,
    val goldDark: Color,
    val accentRed: Color,
    val steelBlue: Color,
    val steelLight: Color,
    val textPrimary: Color,
    val textSecond: Color,
    val textDim: Color,
    val sectionRod: Color,
    val sectionDrill: Color,
    val sectionProf: Color,
    val isDark: Boolean,
)

enum class AppTheme(val id: String, val label: String, val description: String, val palette: AppPalette) {
    DARK(
        "dark", "Стандартная",
        "Тёмный графит и золото — исходный стиль MetalRef",
        AppPalette(
            bgDeep = Color(0xFF0F0A04), bgCard = Color(0xFF1A1105), bgCardAlt = Color(0xFF221508),
            bgInput = Color(0xFF160D03), gold = Color(0xFFD4A020), goldBright = Color(0xFFF8E060),
            goldDim = Color(0xFF8A6010), goldDark = Color(0xFF5A3A08), accentRed = Color(0xFFCC2000),
            steelBlue = Color(0xFF8AB0CC), steelLight = Color(0xFFC0D8F0),
            textPrimary = Color(0xFFF0D060), textSecond = Color(0xFFB08030), textDim = Color(0xFF705010),
            sectionRod = Color(0xFF1E2A1A), sectionDrill = Color(0xFF1A1E2A), sectionProf = Color(0xFF2A1A10),
            isDark = true
        )
    ),
    LIGHT(
        "light", "Светлая",
        "Светлый бумажный фон, тёмный текст, золотистые акценты",
        AppPalette(
            bgDeep = Color(0xFFF3EFE4), bgCard = Color(0xFFFFFFFF), bgCardAlt = Color(0xFFEAE2D2),
            bgInput = Color(0xFFF9F6EE), gold = Color(0xFFA06A00), goldBright = Color(0xFF7A4E00),
            goldDim = Color(0xFF9A7B45), goldDark = Color(0xFFD4C5A5), accentRed = Color(0xFFB3261E),
            steelBlue = Color(0xFF1D6FA8), steelLight = Color(0xFF2F8BC8),
            textPrimary = Color(0xFF2B2216), textSecond = Color(0xFF5E4A2E), textDim = Color(0xFF867454),
            sectionRod = Color(0xFFE2ECDA), sectionDrill = Color(0xFFDCE8F3), sectionProf = Color(0xFFF5E4D2),
            isDark = false
        )
    ),
    EMERALD(
        "emerald", "Изумруд",
        "Тёмный фон с мятно-изумрудными акцентами",
        AppPalette(
            bgDeep = Color(0xFF06120E), bgCard = Color(0xFF0C1D17), bgCardAlt = Color(0xFF112A22),
            bgInput = Color(0xFF091812), gold = Color(0xFF39C28E), goldBright = Color(0xFFA8F5D3),
            goldDim = Color(0xFF4E8F76), goldDark = Color(0xFF1D4B3A), accentRed = Color(0xFFD9534F),
            steelBlue = Color(0xFF6FC3E8), steelLight = Color(0xFFB8E7FA),
            textPrimary = Color(0xFFDFF6EA), textSecond = Color(0xFF94C7B1), textDim = Color(0xFF568873),
            sectionRod = Color(0xFF103025), sectionDrill = Color(0xFF0D2433), sectionProf = Color(0xFF1E2B1A),
            isDark = true
        )
    ),
    COPPER(
        "copper", "Графит и медь",
        "Тёмный графит с медными акцентами",
        AppPalette(
            bgDeep = Color(0xFF141414), bgCard = Color(0xFF1E1C1A), bgCardAlt = Color(0xFF2A2622),
            bgInput = Color(0xFF191715), gold = Color(0xFFC8824E), goldBright = Color(0xFFF2BE94),
            goldDim = Color(0xFF8E654B), goldDark = Color(0xFF4E3324), accentRed = Color(0xFFE0523A),
            steelBlue = Color(0xFF8FB4CC), steelLight = Color(0xFFC8DFEF),
            textPrimary = Color(0xFFF0E6DC), textSecond = Color(0xFFC0A592), textDim = Color(0xFF826C5D),
            sectionRod = Color(0xFF232C20), sectionDrill = Color(0xFF1E2833), sectionProf = Color(0xFF2D2119),
            isDark = true
        )
    ),
    STEEL_LIGHT(
        "steel_light", "Сталь и небо",
        "Светлая холодная: серо-голубой фон, стальные акценты",
        AppPalette(
            bgDeep = Color(0xFFEEF2F6), bgCard = Color(0xFFFFFFFF), bgCardAlt = Color(0xFFDEE6EF),
            bgInput = Color(0xFFF6F9FC), gold = Color(0xFF1F6FA8), goldBright = Color(0xFF144E78),
            goldDim = Color(0xFF6C8FA8), goldDark = Color(0xFFB7CADB), accentRed = Color(0xFFB3261E),
            steelBlue = Color(0xFF2F7FB5), steelLight = Color(0xFF5AA3D0),
            textPrimary = Color(0xFF1E2A36), textSecond = Color(0xFF4B5E70), textDim = Color(0xFF7C8FA1),
            sectionRod = Color(0xFFE0EBF2), sectionDrill = Color(0xFFD8E6F2), sectionProf = Color(0xFFF2E6DD),
            isDark = false
        )
    ),
    SEPIA(
        "sepia", "Сепия",
        "Светлая тёплая: бумага и тёмная бронза",
        AppPalette(
            bgDeep = Color(0xFFF5EFE2), bgCard = Color(0xFFFFFBF2), bgCardAlt = Color(0xFFECE2CE),
            bgInput = Color(0xFFFAF5EA), gold = Color(0xFF8C5A2B), goldBright = Color(0xFF6B421C),
            goldDim = Color(0xFF9B7A56), goldDark = Color(0xFFD3BFA3), accentRed = Color(0xFFA53226),
            steelBlue = Color(0xFF4A7A96), steelLight = Color(0xFF6E9CB6),
            textPrimary = Color(0xFF2F2419), textSecond = Color(0xFF5D4A36), textDim = Color(0xFF8B755D),
            sectionRod = Color(0xFFE8E3D2), sectionDrill = Color(0xFFDFE6EA), sectionProf = Color(0xFFF0DFCC),
            isDark = false
        )
    ),
    CONTRAST(
        "contrast", "Контраст",
        "Максимальный контраст: белый фон, чёрный текст, янтарный акцент",
        AppPalette(
            bgDeep = Color(0xFFFFFFFF), bgCard = Color(0xFFFFFFFF), bgCardAlt = Color(0xFFF1F1F1),
            bgInput = Color(0xFFFFFFFF), gold = Color(0xFFB45309), goldBright = Color(0xFF7A3E00),
            goldDim = Color(0xFF6B4A1F), goldDark = Color(0xFFD0C6B8), accentRed = Color(0xFFB00020),
            steelBlue = Color(0xFF005A9C), steelLight = Color(0xFF003D6B),
            textPrimary = Color(0xFF000000), textSecond = Color(0xFF222222), textDim = Color(0xFF555555),
            sectionRod = Color(0xFFF5F5F5), sectionDrill = Color(0xFFE8F1FA), sectionProf = Color(0xFFFDF2E3),
            isDark = false
        )
    )
}

object ThemeManager {
    var current by mutableStateOf(AppTheme.DARK)
        private set

    private const val PREFS = "metalref_settings"
    private const val KEY = "theme_id"

    val palette: AppPalette get() = current.palette

    fun init(ctx: Context) {
        val id = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        current = AppTheme.values().firstOrNull { it.id == id } ?: AppTheme.DARK
    }

    fun setTheme(ctx: Context, theme: AppTheme) {
        current = theme
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, theme.id).apply()
    }
}

val BgDeep: Color get() = ThemeManager.palette.bgDeep
val BgCard: Color get() = ThemeManager.palette.bgCard
val BgCardAlt: Color get() = ThemeManager.palette.bgCardAlt
val BgInput: Color get() = ThemeManager.palette.bgInput
val Gold: Color get() = ThemeManager.palette.gold
val GoldBright: Color get() = ThemeManager.palette.goldBright
val GoldDim: Color get() = ThemeManager.palette.goldDim
val GoldDark: Color get() = ThemeManager.palette.goldDark
val AccentRed: Color get() = ThemeManager.palette.accentRed
val SteelBlue: Color get() = ThemeManager.palette.steelBlue
val SteelLight: Color get() = ThemeManager.palette.steelLight
val TextPrimary: Color get() = ThemeManager.palette.textPrimary
val TextSecond: Color get() = ThemeManager.palette.textSecond
val TextDim: Color get() = ThemeManager.palette.textDim
val SectionRod: Color get() = ThemeManager.palette.sectionRod
val SectionDrill: Color get() = ThemeManager.palette.sectionDrill
val SectionProf: Color get() = ThemeManager.palette.sectionProf
