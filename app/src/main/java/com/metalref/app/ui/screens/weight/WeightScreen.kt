package com.metalref.app.ui.screens.weight

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.metalref.app.domain.calc.WeightCalculator
import com.metalref.app.ui.AppSettings
import com.metalref.app.ui.components.*
import com.metalref.app.ui.theme.*
import java.util.Locale

private fun ff(v: Double, dec: Int) = String.format(Locale.US, "%.${dec}f", v)
private fun densityLabel(name: String) = if (name == "Нержавеющая сталь") "Нерж. сталь" else name

@Composable
fun WeightScreen(navController: NavController) {
    var shapeKey by rememberSaveable { mutableStateOf("circle") }
    var densityIdx by rememberSaveable { mutableIntStateOf(0) }
    var aText by rememberSaveable { mutableStateOf("20") }
    var bText by rememberSaveable { mutableStateOf("2") }
    var cText by rememberSaveable { mutableStateOf("2") }
    var lenText by rememberSaveable { mutableStateOf("1") }
    var qtyText by rememberSaveable { mutableStateOf("1") }
    var sortType by rememberSaveable { mutableStateOf("beam") }
    var sortSize by rememberSaveable { mutableStateOf("20") }
    var sortResult by rememberSaveable { mutableStateOf<String?>(null) }
    var result by rememberSaveable { mutableStateOf<String?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    val shape = WeightCalculator.SHAPES.first { it.key == shapeKey }
    val density = WeightCalculator.DENSITIES[densityIdx.coerceIn(0, WeightCalculator.DENSITIES.lastIndex)]
    val large = AppSettings.textScale > 1.15f
    val ctx = LocalContext.current
    val inch = AppSettings.unitsInch
    fun ul(lbl: String) = if (inch) lbl.replace("мм", "дюйм") else lbl

    Column(Modifier.fillMaxSize().background(BgDeep)) {
        MetalHeader("КАЛЬКУЛЯТОР ВЕСА", "Прокат и профили · масса и вес", { navController.popBackStack() })
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionCard("⚙  ПАРАМЕТРЫ") {
                FieldLabel("Единицы размеров")
                ChipGrid(
                    items = listOf(false to "Метрика (мм)", true to "Дюймы (in)"),
                    columns = 2,
                    label = { it.second },
                    selected = { inch == it.first },
                    onSelect = { AppSettings.setUnitsInch(ctx, it.first); result = null; error = null }
                )
                Spacer(Modifier.height(10.dp))
                FieldLabel("Профиль")
                ChipGrid(
                    items = WeightCalculator.SHAPES,
                    columns = if (large) 1 else 2,
                    label = { it.name },
                    selected = { shapeKey == it.key },
                    onSelect = { shapeKey = it.key; result = null; error = null }
                )
                Spacer(Modifier.height(10.dp))
                FieldLabel("Материал")
                ChipGrid(
                    items = WeightCalculator.DENSITIES,
                    columns = if (large) 2 else 3,
                    label = { densityLabel(it.name) },
                    selected = { density == it },
                    onSelect = { densityIdx = WeightCalculator.DENSITIES.indexOf(it); result = null }
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        FieldLabel(ul(shape.labelA))
                        CalcField(aText, { aText = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                    }
                    shape.labelB?.let { lbl ->
                        Column(Modifier.weight(1f)) {
                            FieldLabel(ul(lbl))
                            CalcField(bText, { bText = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                        }
                    }
                }
                shape.labelC?.let { lbl ->
                    Spacer(Modifier.height(10.dp))
                    FieldLabel(ul(lbl))
                    CalcField(cText, { cText = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        FieldLabel(if (inch) "Длина, фут" else "Длина, м")
                        CalcField(lenText, { lenText = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                    }
                    Column(Modifier.weight(1f)) {
                        FieldLabel("Количество, шт")
                        CalcField(qtyText, { qtyText = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                    }
                }
                Spacer(Modifier.height(12.dp))
                PrimaryButton("▶  РАССЧИТАТЬ", {
                    error = null
                    val aIn = aText.trim().replace(',', '.').toDoubleOrNull()
                    val bIn = bText.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
                    val cIn = cText.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
                    val lenIn = lenText.trim().replace(',', '.').toDoubleOrNull()
                    val qty = qtyText.trim().toIntOrNull() ?: 1
                    if (aIn == null || aIn <= 0) {
                        error = "Введите корректный размер"
                    } else if (lenIn == null || lenIn <= 0) {
                        error = "Введите корректную длину"
                    } else {
                        val k = if (inch) 25.4 else 1.0
                        val lenM = if (inch) lenIn * 0.3048 else lenIn
                        val r = WeightCalculator.calculate(shapeKey, aIn * k, bIn * k, cIn * k, density.value, lenM, qty)
                        if (r == null) {
                            error = "Проверьте размеры: толщина/стенка должна быть меньше размера"
                        } else if (inch) {
                            result = "Профиль: ${shape.name} · ${density.name} (${ff(density.value, 2)} г/см³)\n" +
                                "Площадь сечения: ${ff(r.areaMm2, 1)} мм² (${ff(r.areaMm2 / 645.16, 3)} in²)\n" +
                                "Масса 1 м: ${ff(r.massPerMeterKg, 3)} кг (${ff(r.massPerMeterKg * 0.671968975, 2)} lb/ft)\n" +
                                "Масса 1 шт (L = ${ff(lenIn, 2)} фут): ${ff(r.massKg, 3)} кг (${ff(r.massKg * 2.20462262, 2)} lb)\n" +
                                "Вес 1 шт: ${ff(r.weightN, 2)} Н (${ff(r.weightN * 0.224808943, 2)} lbf)\n" +
                                "Всего ($qty шт): ${ff(r.totalKg, 3)} кг (${ff(r.totalKg * 2.20462262, 2)} lb)"
                        } else {
                            result = "Профиль: ${shape.name} · ${density.name} (${ff(density.value, 2)} г/см³)\n" +
                                "Площадь сечения: ${ff(r.areaMm2, 1)} мм²\n" +
                                "Масса 1 м: ${ff(r.massPerMeterKg, 3)} кг\n" +
                                "Масса 1 шт (L = ${ff(lenIn, 2)} м): ${ff(r.massKg, 3)} кг\n" +
                                "Вес 1 шт: ${ff(r.weightN, 2)} Н\n" +
                                "Всего ($qty шт): ${ff(r.totalKg, 3)} кг"
                        }
                    }
                }, Modifier.fillMaxWidth())
            }
            error?.let { SmallNote(it, warn = true) }
            result?.let {
                SectionCard("⚖  РЕЗУЛЬТАТ") {
                    Text(it, color = TextPrimary, fontSize = 15.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    SmallNote("Масса = площадь сечения × длина × плотность. Для уголка, труб и шестигранника учтены номинальные размеры без скруглений и допусков; для точных расчётов используйте таблицы сортамента ГОСТ 8509, ГОСТ 3262, ГОСТ 8645 и т.п. Плотности номинальные: сталь 7,85; нерж. 7,90; чугун 7,20; алюминий 2,70; латунь 8,50; медь 8,90; титан 4,51 г/см³.")
                    Spacer(Modifier.height(10.dp))
                    SaveToFavoritesButton("Вес проката", { result ?: "" }, { "Расчёт веса" })
                    Spacer(Modifier.height(6.dp))
                    ShareButton({ result ?: "" }, Modifier.fillMaxWidth(), subject = "MetalRef — вес проката")
                }
            }

            SectionCard("🏗  СОРТАМЕНТ ГОСТ") {
                val table = when (sortType) {
                    "beam" -> WeightCalculator.IBEAMS
                    "channel" -> WeightCalculator.CHANNELS
                    "angle" -> WeightCalculator.ANGLES
                    else -> WeightCalculator.PIPES
                }
                val kindName = when (sortType) {
                    "beam" -> "Двутавр"
                    "channel" -> "Швеллер"
                    "angle" -> "Уголок"
                    else -> "Труба ВГП"
                }
                ChipGrid(
                    items = listOf("beam", "channel", "angle", "pipe"),
                    columns = 2,
                    label = {
                        when (it) {
                            "beam" -> "Двутавр ГОСТ 8239"
                            "channel" -> "Швеллер ГОСТ 8240"
                            "angle" -> "Уголок ГОСТ 8509"
                            else -> "Труба ВГП ГОСТ 3262"
                        }
                    },
                    selected = { sortType == it },
                    onSelect = { key ->
                        sortType = key
                        sortSize = when (key) {
                            "beam" -> "20"
                            "channel" -> "10П"
                            "angle" -> "50×5"
                            else -> "DN50×3.5"
                        }
                        sortResult = null
                    }
                )
                Spacer(Modifier.height(10.dp))
                FieldLabel(if (sortType == "pipe") "Ду / стенка" else "Номер / сечение")
                ChipGrid(
                    items = table.keys.toList(),
                    columns = if (large) 2 else if (sortType == "beam" || sortType == "channel") 5 else 3,
                    label = { it },
                    selected = { sortSize == it },
                    onSelect = { sortSize = it; sortResult = null }
                )
                Spacer(Modifier.height(10.dp))
                SmallNote("Используется длина и количество из блока «Параметры» выше. Масса 1 м — табличная по ГОСТ 8239-89, ГОСТ 8240-97, ГОСТ 8509-93 и ГОСТ 3262-75.")
                Spacer(Modifier.height(10.dp))
                PrimaryButton("▶  РАССЧИТАТЬ ПО СОРТАМЕНТУ", {
                    val len = lenText.trim().replace(',', '.').toDoubleOrNull()
                    val qty = qtyText.trim().toIntOrNull() ?: 1
                    val m1 = table[sortSize]
                    if (len == null || len <= 0) {
                        sortResult = "Введите корректную длину в блоке «Параметры»"
                    } else if (m1 == null) {
                        sortResult = "Выберите сечение"
                    } else {
                        val mass = m1 * len
                        sortResult = "${kindName} $sortSize: ${ff(m1, 2)} кг/м\n" +
                            "Масса 1 шт (L = ${ff(len, 2)} м): ${ff(mass, 3)} кг\n" +
                            "Всего ($qty шт): ${ff(mass * qty.coerceAtLeast(1), 3)} кг"
                    }
                }, Modifier.fillMaxWidth())
                sortResult?.let { res ->
                    Spacer(Modifier.height(10.dp))
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .background(BgCardAlt).border(1.dp, GoldDark, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(res, color = GoldBright, fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
                        Spacer(Modifier.height(8.dp))
                        SaveToFavoritesButton("Вес проката", { res }, { "Сортамент" })
                    }
                }
            }
        }
    }
}
