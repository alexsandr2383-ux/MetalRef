package com.metalref.app.data

import android.content.Context
import com.metalref.app.domain.grinding.GrindingCalculator
import com.metalref.app.domain.grinding.GrindingDriveMode
import com.metalref.app.domain.grinding.GrindingProfile
import org.json.JSONArray
import org.json.JSONObject

/** Локальные данные калькулятора шлифования: профили станков и последние введённые значения. */
object GrindingStore {

    private const val PREFS = "metalref_grinding"

    data class Inputs(
        val selectedId: String,
        val mode: String = "FREQ",
        val freqInput: String = "FREQ",
        val diameterText: String = "",
        val frequencyText: String = "50",
        val motorRpmText: String = "",
        val targetSpeedText: String = "",
        val stepText: String = "10",
        val measuredRpmText: String = "",
    )

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun loadProfiles(ctx: Context): List<GrindingProfile> {
        val raw = prefs(ctx).getString("profiles", null)
        if (raw.isNullOrBlank()) return GrindingCalculator.presetProfiles()
        val decoded = try {
            decodeProfiles(raw)
        } catch (e: Exception) {
            emptyList()
        }
        if (decoded.isEmpty()) return GrindingCalculator.presetProfiles()
        // Встроенные пресеты всегда должны присутствовать
        val out = decoded.toMutableList()
        GrindingCalculator.presetProfiles().forEachIndexed { index, preset ->
            if (out.none { it.id == preset.id }) out.add(index.coerceAtMost(out.size), preset)
        }
        return out
    }

    fun saveProfiles(ctx: Context, profiles: List<GrindingProfile>) {
        prefs(ctx).edit().putString("profiles", encodeProfiles(profiles)).apply()
    }

    fun loadInputs(ctx: Context, profiles: List<GrindingProfile>): Inputs {
        val p = prefs(ctx)
        val defaultProfile = profiles.firstOrNull()
        val savedId = p.getString("selected_id", null)
        val selectedId = if (profiles.any { it.id == savedId }) savedId!! else defaultProfile?.id ?: ""
        val profile = profiles.firstOrNull { it.id == selectedId } ?: defaultProfile
        return Inputs(
            selectedId = selectedId,
            mode = p.getString("mode", "FREQ") ?: "FREQ",
            freqInput = p.getString("freq_input", "FREQ") ?: "FREQ",
            diameterText = p.getString("diameter_text", null) ?: shortNum(profile?.wheelCurrentMm ?: 250.0),
            frequencyText = p.getString("frequency_text", "50") ?: "50",
            motorRpmText = p.getString("motor_rpm_text", null) ?: shortNum(profile?.motorRatedRpm ?: 2860.0),
            targetSpeedText = p.getString("target_speed_text", null) ?: shortNum(profile?.targetSpeedMs ?: 35.0),
            stepText = p.getString("step_text", "10") ?: "10",
            measuredRpmText = p.getString("measured_rpm_text", "") ?: "",
        )
    }

    fun saveInputs(ctx: Context, i: Inputs) {
        prefs(ctx).edit()
            .putString("selected_id", i.selectedId)
            .putString("mode", i.mode)
            .putString("freq_input", i.freqInput)
            .putString("diameter_text", i.diameterText)
            .putString("frequency_text", i.frequencyText)
            .putString("motor_rpm_text", i.motorRpmText)
            .putString("target_speed_text", i.targetSpeedText)
            .putString("step_text", i.stepText)
            .putString("measured_rpm_text", i.measuredRpmText)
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

    private fun shortNum(v: Double): String {
        if (v == v.toLong().toDouble()) return v.toLong().toString()
        return java.math.BigDecimal.valueOf(v).stripTrailingZeros().toPlainString()
    }
}
