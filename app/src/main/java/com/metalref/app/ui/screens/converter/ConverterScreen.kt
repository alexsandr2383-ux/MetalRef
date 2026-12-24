package com.metalref.app.ui.screens.converter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.metalref.app.domain.calc.UnitConverter
import com.metalref.app.ui.AppSettings
import com.metalref.app.ui.components.*
import com.metalref.app.ui.theme.*
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

private fun fmtNumber(v: Double): String {
    if (!v.isFinite()) return "—"
    val abs = kotlin.math.abs(v)
    if (abs != 0.0 && (abs < 0.0001 || abs >= 1e12)) {
        return String.format(Locale.US, "%.6e", v).replace("e+0", "e").replace("e-0", "e-")
    }
    val s = BigDecimal.valueOf(v).setScale(6, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
    return if (s == "-0") "0" else s
}

@Composable
fun ConverterScreen(navController: NavController) {
    var catKey by rememberSaveable { mutableStateOf("length") }
    var valueText by rememberSaveable { mutableStateOf("1") }
    var fromIdx by rememberSaveable { mutableIntStateOf(0) }
    var toIdx by rememberSaveable { mutableIntStateOf(1) }
    var result by rememberSaveable { mutableStateOf<String?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    val cat = UnitConverter.category(catKey)
    val fromUnit = cat.units[fromIdx.coerceIn(0, cat.units.lastIndex)]
    val toUnit = cat.units[toIdx.coerceIn(0, cat.units.lastIndex)]
    val large = AppSettings.textScale > 1.15f

    Column(Modifier.fillMaxSize().background(BgDeep)) {
        MetalHeader("КОНВЕРТЕР", "Длина, масса, давление, объём…", { navController.popBackStack() })
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionCard("⚙  ПЕРЕВОД ЕДИНИЦ") {
                FieldLabel("Величина")
                ChipGrid(
                    items = UnitConverter.CATEGORIES,
                    columns = if (large) 2 else 3,
                    label = { it.name },
                    selected = { it.key == catKey },
                    onSelect = { c ->
                        catKey = c.key
                        fromIdx = 0; toIdx = 1
                        result = null; error = null
                    }
                )
                Spacer(Modifier.height(10.dp))
                FieldLabel("Значение")
                CalcField(
                    value = valueText,
                    onValueChange = { valueText = it; result = null; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Введите число",
                    numeric = true
                )
                Spacer(Modifier.height(10.dp))
                FieldLabel("Из единицы")
                ChipGrid(
                    items = cat.units,
                    columns = if (large) 2 else 4,
                    label = { it.name },
                    selected = { fromUnit == it },
                    onSelect = { u -> fromIdx = cat.units.indexOf(u); result = null }
                )
                Spacer(Modifier.height(10.dp))
                FieldLabel("В единицу")
                ChipGrid(
                    items = cat.units,
                    columns = if (large) 2 else 4,
                    label = { it.name },
                    selected = { toUnit == it },
                    onSelect = { u -> toIdx = cat.units.indexOf(u); result = null }
                )
                Spacer(Modifier.height(8.dp))
                ChipButton("⇄  Поменять единицы местами", false, {
                    val tmp = fromIdx
                    fromIdx = toIdx
                    toIdx = tmp
                    result = null
                }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                PrimaryButton("▶  ПЕРЕВЕСТИ", {
                    error = null
                    val raw = valueText.trim()
                    val v = raw.replace(',', '.').toDoubleOrNull()
                    if (v == null) {
                        error = "Введите число, например 25 или 12,5"
                        result = null
                    } else {
                        val out = UnitConverter.convert(catKey, v, fromUnit.name, toUnit.name)
                        if (!out.isFinite()) {
                            error = "Значение вне диапазона таблицы перевода (проверьте единицы и диапазон)"
                            result = null
                        } else {
                            val sign = if (catKey == "hardness" || catKey == "roughness") "≈" else "="
                            result = "$raw ${fromUnit.name} $sign ${fmtNumber(out)} ${toUnit.name}"
                        }
                    }
                }, Modifier.fillMaxWidth())
            }
            error?.let { SmallNote(it, warn = true) }
            result?.let {
                SectionCard("📊  РЕЗУЛЬТАТ") {
                    Text(it, color = GoldBright, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp)
                    Spacer(Modifier.height(8.dp))
                    SmallNote(
                        when (catKey) {
                            "hardness" -> "Твёрдость пересчитана по таблице ASTM E140 / ISO 18265 для углеродистых и легированных (неаустенитных) сталей; значения ориентировочные (±5%). Для нержавеющих и цветных сплавов таблицы пересчёта другие. HB не рекомендуется применять выше ~650 HB."
                            "roughness" -> "Ra и Rz — разные параметры профиля; пересчёт условный: Rz ≈ 4·Ra (для периодического профиля). Для ответственных деталей задавайте параметр по чертежу и ГОСТ 2789-73."
                            else -> "Линейные величины пересчитываются по точным коэффициентам СИ: 1 дюйм = 25,4 мм; 1 фунт = 0,45359237 кг; 1 бар = 100 000 Па; 1 атм = 101 325 Па; 1 psi = 6894,757293 Па; 1 кгс/см² = 98 066,5 Па; 1 л.с. = 735,49875 Вт; 1 lbf·фут = 1,355817948 Н·м. Температура: °F = °C·9/5 + 32; K = °C + 273,15."
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                    SaveToFavoritesButton("Конвертер", { result ?: "" }, { "Перевод единиц" })
                    Spacer(Modifier.height(6.dp))
                    ShareButton({ result ?: "" }, Modifier.fillMaxWidth(), subject = "MetalRef — конвертер")
                }
            }
        }
    }
}
