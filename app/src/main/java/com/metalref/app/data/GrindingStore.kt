package com.metalref.app.data

import android.content.Context
import com.metalref.app.domain.grinding.GrindingCalculator
import com.metalref.app.domain.grinding.GrindingDriveMode
import com.metalref.app.domain.grinding.GrindingProfile
import org.json.JSONArray
import org.json.JSONObject

/** Локальное хранение 3 профилей калькулятора шлифования (интернет не требуется). */
object GrindingStore {

    private const val PREFS = "metalref_grinding_v3"
    private const val KEY_PROFILES = "profiles"
    private const val KEY_SELECTED = "selected_id"
    private const val KEY_PARAMS_OPEN = "ui_params_open"
    private const val KEY_REF_OPEN = "ui_ref_open"
    private const val KEY_TABLE_OPEN = "ui_table_open"
    private const val KEY_REF_TAB = "ui_ref_tab"

    private val REF_TABS = setOf("stage", "wheels", "mark", "notes")

    data class UiState(
        val paramsExpanded: Boolean = false,
        val refExpanded: Boolean = false,
        val tableExpanded: Boolean = false,
        val refTab: String = "stage",
    )

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun loadProfiles(ctx: Context): List<GrindingProfile> {
        val presets = GrindingCalculator.presetProfiles()
        val raw = prefs(ctx).getString(KEY_PROFILES, null)
        if (raw.isNullOrBlank()) return presets
        val decoded = try {
            decodeProfiles(raw)
        } catch (e: Exception) {
            emptyList()
        }
        // Ровно 3 профиля: встроенные 3Г71, 3Л722 и «Свой станок» с сохранёнными правками
        return presets.map { preset -> decoded.firstOrNull { it.id == preset.id } ?: preset }
    }

    fun saveProfiles(ctx: Context, profiles: List<GrindingProfile>) {
        prefs(ctx).edit().putString(KEY_PROFILES, encodeProfiles(profiles)).apply()
    }

    fun loadSelectedId(ctx: Context, profiles: List<GrindingProfile>): String {
        val saved = prefs(ctx).getString(KEY_SELECTED, null)
        return if (profiles.any { it.id == saved }) saved!! else profiles.first().id
    }

    fun saveSelectedId(ctx: Context, id: String) {
        prefs(ctx).edit().putString(KEY_SELECTED, id).apply()
    }

    fun loadUi(ctx: Context): UiState {
        val p = prefs(ctx)
        val tab = p.getString(KEY_REF_TAB, "stage") ?: "stage"
        return UiState(
            paramsExpanded = p.getBoolean(KEY_PARAMS_OPEN, false),
            refExpanded = p.getBoolean(KEY_REF_OPEN, false),
            tableExpanded = p.getBoolean(KEY_TABLE_OPEN, false),
            refTab = if (tab in REF_TABS) tab else "stage",
        )
    }

    fun saveUi(ctx: Context, ui: UiState) {
        prefs(ctx).edit()
            .putBoolean(KEY_PARAMS_OPEN, ui.paramsExpanded)
            .putBoolean(KEY_REF_OPEN, ui.refExpanded)
            .putBoolean(KEY_TABLE_OPEN, ui.tableExpanded)
            .putString(KEY_REF_TAB, ui.refTab)
            .apply()
    }

    fun encodeProfiles(profiles: List<GrindingProfile>): String {
        val arr = JSONArray()
        profiles.forEach { p ->
            val o = JSONObject()
            o.put("id", p.id)
            o.put("name", p.name)
            o.put("wheelNewMm", p.wheelNewMm)
            o.put("wheelCurrentMm", p.wheelCurrentMm)
            o.put("wheelMinMm", p.wheelMinMm)
            o.put("wheelMarkSpeedMs", p.wheelMarkSpeedMs)
            o.put("maxWheelSpeedMs", p.maxWheelSpeedMs)
            o.put("targetSpeedMs", p.targetSpeedMs)
            o.put("driveMode", p.driveMode.name)
            o.put("ratio", p.ratio)
            o.put("pulleyMotorMm", p.pulleyMotorMm)
            o.put("pulleySpindleMm", p.pulleySpindleMm)
            val st = JSONArray()
            p.stages.forEach { st.put(it) }
            o.put("stages", st)
            o.put("polePairs", p.polePairs)
            o.put("motorRatedRpm", p.motorRatedRpm)
            o.put("ratedFreqHz", p.ratedFreqHz)
            o.put("maxVfdFreqHz", p.maxVfdFreqHz)
            o.put("maxSpindleRpm", p.maxSpindleRpm)
            o.put("simpleProportion", p.simpleProportion)
            arr.put(o)
        }
        return arr.toString()
    }

    fun decodeProfiles(raw: String): List<GrindingProfile> {
        val arr = JSONArray(raw)
        val out = mutableListOf<GrindingProfile>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val stages = mutableListOf<Double>()
            val st = o.optJSONArray("stages")
            if (st != null) {
                for (j in 0 until st.length()) stages.add(st.getDouble(j))
            }
            val mode = try {
                GrindingDriveMode.valueOf(o.optString("driveMode", "RATIO"))
            } catch (e: Exception) {
                GrindingDriveMode.RATIO
            }
            out.add(
                GrindingProfile(
                    id = o.optString("id", "profile_$i"),
                    name = o.optString("name", "Станок"),
                    wheelNewMm = o.num("wheelNewMm", 250.0),
                    wheelCurrentMm = o.num("wheelCurrentMm", 250.0),
                    wheelMinMm = o.num("wheelMinMm", 150.0),
                    wheelMarkSpeedMs = o.num("wheelMarkSpeedMs", 35.0),
                    maxWheelSpeedMs = o.num("maxWheelSpeedMs", 35.0),
                    targetSpeedMs = o.num("targetSpeedMs", 35.0),
                    driveMode = mode,
                    ratio = o.num("ratio", 0.937),
                    pulleyMotorMm = o.num("pulleyMotorMm", 150.0),
                    pulleySpindleMm = o.num("pulleySpindleMm", 160.0),
                    stages = if (stages.isEmpty()) listOf(0.937) else stages,
                    polePairs = o.optInt("polePairs", 1).coerceAtLeast(1),
                    motorRatedRpm = o.num("motorRatedRpm", 2860.0),
                    ratedFreqHz = o.num("ratedFreqHz", 50.0),
                    maxVfdFreqHz = o.num("maxVfdFreqHz", 50.0),
                    maxSpindleRpm = o.num("maxSpindleRpm", 2680.0),
                    simpleProportion = o.optBoolean("simpleProportion", false),
                )
            )
        }
        return out
    }

    private fun JSONObject.num(key: String, def: Double): Double {
        if (!has(key) || isNull(key)) return def
        val v = optDouble(key, def)
        return if (v.isFinite()) v else def
    }
}
