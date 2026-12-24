package com.metalref.app.ui.screens.cutting

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.metalref.app.domain.calc.CuttingModesReference
import com.metalref.app.domain.calc.RoughnessCalculator
import com.metalref.app.ui.AppSettings
import com.metalref.app.ui.components.*
import com.metalref.app.ui.theme.*
import java.util.Locale
import kotlin.math.PI

private data class CutMat(val key: String, val name: String, val vCarbide: Double, val vHss: Double)

private val CUT_MATS = listOf(
    CutMat("steel", "Конструкц. сталь", 140.0, 30.0),
    CutMat("alloy", "Легир. сталь", 110.0, 24.0),
    CutMat("ss", "Нержавеющая", 80.0, 18.0),
    CutMat("cast", "Чугун", 100.0, 22.0),
    CutMat("al", "Алюминий", 350.0, 90.0),
    CutMat("brass", "Латунь, бронза", 220.0, 60.0)
)

private fun f1(v: Double) = String.format(Locale.US, "%.1f", v)
private fun f2(v: Double) = String.format(Locale.US, "%.2f", v)
private fun f3(v: Double) = String.format(Locale.US, "%.3f", v)
private fun parseOpt(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }

private val qLinesSaver = Saver<List<String>, String>(
    save = { it.joinToString("|") },
    restore = { if (it.isEmpty()) emptyList() else it.split("|") }
)

@Composable
fun CuttingScreen(navController: NavController) {
    var mode by rememberSaveable { mutableStateOf("turn") }
    var matKey by rememberSaveable { mutableStateOf("steel") }
    var tool by rememberSaveable { mutableStateOf("carbide") }
    var diameterText by rememberSaveable { mutableStateOf("40") }
    var feedText by rememberSaveable { mutableStateOf("0.25") }
    var teethText by rememberSaveable { mutableStateOf("4") }
    var depthText by rememberSaveable { mutableStateOf("2") }
    var powerText by rememberSaveable { mutableStateOf("3") }
    var result by rememberSaveable { mutableStateOf<String?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var qV by rememberSaveable { mutableStateOf("") }
    var qN by rememberSaveable { mutableStateOf("") }
    var qD by rememberSaveable { mutableStateOf("") }
    var qFeed by rememberSaveable { mutableStateOf("") }
    var qZ by rememberSaveable { mutableStateOf("4") }
    var qSmin by rememberSaveable { mutableStateOf("") }
    var qResult by rememberSaveable(stateSaver = qLinesSaver) { mutableStateOf(emptyList<String>()) }
    var qError by rememberSaveable { mutableStateOf<String?>(null) }
    var roughR by rememberSaveable { mutableStateOf("0.8") }
    var roughF by rememberSaveable { mutableStateOf("0.2") }
    var roughRa by rememberSaveable { mutableStateOf("1.6") }
    var roughResult by rememberSaveable { mutableStateOf<String?>(null) }
    var roughError by rememberSaveable { mutableStateOf<String?>(null) }
    var modeKey by rememberSaveable { mutableStateOf("drill") }
    var modeMat by rememberSaveable { mutableStateOf("Сталь") }
    var modeD by rememberSaveable { mutableStateOf("10") }
    var modeResult by rememberSaveable { mutableStateOf<String?>(null) }
    var modeError by rememberSaveable { mutableStateOf<String?>(null) }

    val mat = CUT_MATS.first { it.key == matKey }
    val large = AppSettings.textScale > 1.15f
    val ctx = LocalContext.current
    val inch = AppSettings.unitsInch

    Column(Modifier.fillMaxSize().background(BgDeep)) {
        MetalHeader("РЕЖИМЫ РЕЗАНИЯ", "Точение и фрезеровка · справочно", { navController.popBackStack() })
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
                FieldLabel("Операция")
                ChipGrid(
                    items = listOf("turn" to "Точение", "mill" to "Фрезерование"),
                    columns = 2,
                    label = { it.second },
                    selected = { mode == it.first },
                    onSelect = { mode = it.first; result = null }
                )
                Spacer(Modifier.height(10.dp))
                FieldLabel("Материал заготовки")
                ChipGrid(
                    items = CUT_MATS,
                    columns = if (large) 2 else 3,
                    label = { it.name },
                    selected = { matKey == it.key },
                    onSelect = { matKey = it.key; result = null }
                )
                Spacer(Modifier.height(10.dp))
                FieldLabel("Материал инструмента")
                ChipGrid(
                    items = listOf("carbide" to "Твёрдый сплав", "hss" to "Быстрорез Р6М5"),
                    columns = 2,
                    label = { it.second },
                    selected = { tool == it.first },
                    onSelect = { tool = it.first; result = null }
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        FieldLabel(if (inch) "Диаметр D, дюйм" else "Диаметр D, мм")
                        CalcField(diameterText, { diameterText = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                    }
                    Column(Modifier.weight(1f)) {
                        FieldLabel(if (mode == "turn") (if (inch) "Подача s, дюйм/об" else "Подача s, мм/об") else (if (inch) "Подача sz, дюйм" else "Подача на зуб sz, мм"))
                        CalcField(feedText, { feedText = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                    }
                }
                if (mode == "mill") {
                    Spacer(Modifier.height(10.dp))
                    FieldLabel("Число зубьев фрезы z")
                    CalcField(teethText, { teethText = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                } else {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f)) {
                            FieldLabel(if (inch) "Глубина t, дюйм" else "Глубина t, мм")
                            CalcField(depthText, { depthText = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                        }
                        Column(Modifier.weight(1f)) {
                            FieldLabel("Мощность, кВт")
                            CalcField(powerText, { powerText = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                PrimaryButton("▶  РАССЧИТАТЬ", {
                    error = null
                    val dIn = diameterText.trim().replace(',', '.').toDoubleOrNull()
                    val feedIn = feedText.trim().replace(',', '.').toDoubleOrNull()
                    val z = teethText.trim().toIntOrNull() ?: 0
                    if (dIn == null || dIn <= 0.0) {
                        error = "Введите корректный диаметр D"
                    } else if (feedIn == null || feedIn <= 0) {
                        error = "Введите корректную подачу"
                    } else if (mode == "mill" && z <= 0) {
                        error = "Введите число зубьев фрезы"
                    } else {
                        val k = if (inch) 25.4 else 1.0
                        val d = dIn * k
                        val feed = feedIn * k
                        val depthIn = depthText.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
                        val depth = depthIn * k
                        val v = if (tool == "carbide") mat.vCarbide else mat.vHss
                        val n = 1000.0 * v / (PI * d)
                        val minuteFeed = if (mode == "turn") n * feed else n * feed * z
                        val kc = when (matKey) {
                            "steel" -> 2000.0
                            "alloy" -> 2200.0
                            "ss" -> 2600.0
                            "cast" -> 1400.0
                            "al" -> 700.0
                            "brass" -> 1100.0
                            else -> 2000.0
                        }
                        val vLine = if (inch) "V ≈ ${f1(v)} м/мин (${f1(v * 3.28084)} ft/min)" else "V ≈ ${f1(v)} м/мин"
                        val sminLine = if (inch) "Sмин ≈ ${f1(minuteFeed)} мм/мин (${f1(minuteFeed / 25.4)} in/min)" else "Sмин ≈ ${f1(minuteFeed)} мм/мин"
                        result = if (mode == "turn") {
                            val q = v * feed * depth
                            val powerLine = if (depth > 0) {
                                val pc = kc * q / 60000.0
                                val need = pc / 0.8
                                val avail = parseOpt(powerText)
                                val verdict = when {
                                    avail == null -> ""
                                    avail >= need -> " — станок ${f2(avail)} кВт: достаточно"
                                    else -> " — станок ${f2(avail)} кВт: НЕДОСТАТОЧНО"
                                }
                                val qLine = if (inch) "Съём металла Q ≈ ${f2(q)} см³/мин (${f2(q * 0.0610237)} in³/min)"
                                else "Съём металла Q ≈ ${f2(q)} см³/мин"
                                "\n$qLine" +
                                    "\nМощность Pc ≈ ${f2(pc)} кВт (k_c≈${kc.toInt()} Н/мм²); с КПД 0,8 ≈ ${f2(need)} кВт" + verdict
                            } else ""
                            val sLine = if (inch) "s = ${f3(feedIn)} дюйм/об" else "s = ${f2(feedIn)} мм/об"
                            "Точение · ${mat.name}\n" +
                                "$vLine\n" +
                                "n ≈ ${f1(n)} об/мин\n" +
                                "$sminLine\n" +
                                sLine + powerLine
                        } else {
                            val szLine = if (inch) "sz = ${f3(feedIn)} дюйм/зуб · z = $z" else "sz = ${f2(feedIn)} мм/зуб · z = $z"
                            "Фрезерование · ${mat.name}\n" +
                                "$vLine\n" +
                                "n ≈ ${f1(n)} об/мин\n" +
                                "$sminLine\n" +
                                szLine
                        }
                    }
                }, Modifier.fillMaxWidth())
            }
            error?.let { SmallNote(it, warn = true) }
            result?.let {
                SectionCard("📊  РЕЗУЛЬТАТ") {
                    Text(it, color = TextPrimary, fontSize = 15.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    SmallNote("Ориентировочные значения для средних условий (стойкость T ≈ 60–90 мин, нормальный износ). Для точной наладки уточняйте по справочнику режимов резания и паспорту станка. n = 1000·V/(π·D), Sмин = n·s (точение) или n·sz·z (фрезерование); Q = V·s·t — объём металла, снимаемый за минуту; Pc = kc·Q/60000, с КПД 0,8.")
                    Spacer(Modifier.height(10.dp))
                    SaveToFavoritesButton("Режимы резания", { result ?: "" }, { "Режим резания" })
                    Spacer(Modifier.height(6.dp))
                    ShareButton({ result ?: "" }, Modifier.fillMaxWidth(), subject = "MetalRef — режимы резания")
                }
            }
            SectionCard("🧮  РАСЧЁТ ПО ИЗВЕСТНЫМ ПАРАМЕТРАМ") {
                SmallNote("Введите то, что известно с пачки пластин или из таблицы: любые два из V (м/мин), n (об/мин), D (мм) — третье посчитается. Подачу тоже можно посчитать из об/мин и минутной подачи или наоборот.")
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        FieldLabel("V, м/мин")
                        CalcField(qV, { qV = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                    }
                    Column(Modifier.weight(1f)) {
                        FieldLabel("n, об/мин")
                        CalcField(qN, { qN = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        FieldLabel("D, мм")
                        CalcField(qD, { qD = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                    }
                    Column(Modifier.weight(1f)) {
                        FieldLabel(if (mode == "turn") "s, мм/об" else "sz, мм/зуб")
                        CalcField(qFeed, { qFeed = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (mode == "mill") {
                        Column(Modifier.weight(1f)) {
                            FieldLabel("z, зубьев")
                            CalcField(qZ, { qZ = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        FieldLabel("Sмин, мм/мин")
                        CalcField(qSmin, { qSmin = it }, modifier = Modifier.fillMaxWidth(), numeric = true)
                    }
                }
                Spacer(Modifier.height(10.dp))
                PrimaryButton("▶  ПОСЧИТАТЬ НЕДОСТАЮЩЕЕ", {
                    qError = null; qResult = emptyList()
                    var V = parseOpt(qV); var N = parseOpt(qN); var D = parseOpt(qD)
                    val known = listOf(V, N, D).count { it != null }
                    if (known < 2) {
                        qError = "Заполните минимум два параметра из трёх: V, n, D"
                    } else {
                        if (V != null && D != null && N == null) N = 1000.0 * V / (PI * D)
                        if (V != null && N != null && D == null) D = 1000.0 * V / (PI * N)
                        if (N != null && D != null && V == null) V = PI * D * N / 1000.0
                        if (V == null || N == null || D == null || V <= 0 || N <= 0 || D <= 0) {
                            qError = "Проверьте значения: V, n и D должны быть положительными"
                        } else {
                            qV = f2(V); qN = f2(N); qD = f2(D)
                            val out = mutableListOf<String>()
                            out.add("V = ${f2(V)} м/мин")
                            out.add("n = ${f2(N)} об/мин")
                            out.add("D = ${f2(D)} мм")
                            var feed = parseOpt(qFeed)
                            var smin = parseOpt(qSmin)
                            if (mode == "turn") {
                                when {
                                    feed != null && smin == null -> { smin = N * feed; qSmin = f2(smin) }
                                    smin != null && feed == null -> { feed = smin / N; qFeed = f2(feed) }
                                }
                                if (feed != null) out.add("s = ${f2(feed)} мм/об")
                                if (smin != null) out.add("Sмин = ${f2(smin)} мм/мин")
                            } else {
                                var z = qZ.trim().toIntOrNull()
                                when {
                                    feed != null && z != null && smin == null -> { smin = N * feed * z; qSmin = f2(smin) }
                                    smin != null && z != null && feed == null -> { feed = smin / (N * z); qFeed = f2(feed) }
                                    smin != null && feed != null && z == null -> {
                                        z = Math.round(smin / (N * feed)).toInt(); qZ = z.toString()
                                    }
                                }
                                if (feed != null) out.add("sz = ${f2(feed)} мм/зуб")
                                if (z != null) out.add("z = $z")
                                if (smin != null) out.add("Sмин = ${f2(smin)} мм/мин")
                            }
                            qResult = out
                        }
                    }
                }, Modifier.fillMaxWidth())
                qError?.let {
                    Spacer(Modifier.height(8.dp))
                    SmallNote(it, warn = true)
                }
                if (qResult.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp))
                            .background(BgCardAlt).border(1.dp, GoldDark, RoundedCornerShape(6.dp)).padding(12.dp)
                    ) {
                        Column {
                            qResult.forEach { line ->
                                Text(line, color = GoldBright, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            SectionCard("📏  ШЕРОХОВАТОСТЬ ПОВЕРХНОСТИ (ТОЧЕНИЕ)") {
                SmallNote("Теоретическая шероховатость при точении: Ra ≈ f²/(8·r), где f — подача (мм/об), r — радиус при вершине (мм). Не учитывает вибрации, износ инструмента и геометрию стружколома.")
                Spacer(Modifier.height(8.dp))
                FieldLabel("Радиус при вершине r, мм")
                val radii = listOf("0.4", "0.8", "1.2", "1.6")
                ChipGrid(
                    items = radii,
                    columns = 4,
                    label = { "R$it" },
                    selected = { roughR == it },
                    onSelect = { roughR = it; roughResult = null; roughError = null }
                )
                Spacer(Modifier.height(6.dp))
                CalcField(
                    value = roughR,
                    onValueChange = { roughR = it; roughResult = null; roughError = null },
                    modifier = Modifier.fillMaxWidth(),
                    numeric = true
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        FieldLabel("Подача s, мм/об")
                        CalcField(roughF, { roughF = it; roughResult = null; roughError = null },
                            modifier = Modifier.fillMaxWidth(), numeric = true)
                    }
                    Column(Modifier.weight(1f)) {
                        FieldLabel("Требуемая Ra, мкм")
                        CalcField(roughRa, { roughRa = it; roughResult = null; roughError = null },
                            modifier = Modifier.fillMaxWidth(), numeric = true)
                    }
                }
                Spacer(Modifier.height(10.dp))
                PrimaryButton("▶  РАССЧИТАТЬ ШЕРОХОВАТОСТЬ", {
                    roughError = null
                    val r = roughR.trim().replace(',', '.').toDoubleOrNull()
                    val f = roughF.trim().replace(',', '.').toDoubleOrNull()
                    val ra = roughRa.trim().replace(',', '.').toDoubleOrNull()
                    if (r == null || r <= 0) {
                        roughError = "Введите корректный радиус при вершине r"
                    } else if (f == null || f <= 0) {
                        roughError = "Введите корректную подачу s"
                    } else {
                        val raCalc = RoughnessCalculator.raUm(f, r)!!
                        val maxF = if (ra != null && ra > 0) RoughnessCalculator.maxFeedMm(ra, r) else null
                        val sb = StringBuilder()
                        sb.append("При r = $r мм и s = $f мм/об:\n")
                        sb.append("Ra ≈ ${f2(raCalc)} мкм (Rz ≈ ${f1(RoughnessCalculator.rzUm(raCalc))} мкм)")
                        if (maxF != null) {
                            sb.append("\nДля Ra ≤ $ra мкм: s_max ≈ ${String.format(Locale.US, "%.4f", maxF)} мм/об")
                            sb.append(if (f <= maxF) "\nТекущая подача условию удовлетворяет" else "\nТекущая подача выше допустимой")
                        }
                        roughResult = sb.toString()
                    }
                }, Modifier.fillMaxWidth())
                roughError?.let {
                    Spacer(Modifier.height(8.dp))
                    SmallNote(it, warn = true)
                }
                roughResult?.let { res ->
                    Spacer(Modifier.height(10.dp))
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .background(BgCardAlt).border(1.dp, GoldDark, RoundedCornerShape(8.dp)).padding(12.dp)
                    ) {
                        Text(res, color = GoldBright, fontSize = 14.sp, fontWeight = FontWeight.Bold, lineHeight = 21.sp)
                    }
                }
            }

            SectionCard("📖  СВЕРЛЕНИЕ · ЗЕНКЕРОВАНИЕ · РАЗВЁРТЫВАНИЕ") {
                val op = CuttingModesReference.operation(modeKey)
                val row = op.rows.firstOrNull { it.material == modeMat } ?: op.rows.first()
                FieldLabel("Операция")
                ChipGrid(
                    items = CuttingModesReference.OPERATIONS,
                    columns = 3,
                    label = { it.name },
                    selected = { modeKey == it.key },
                    onSelect = { modeKey = it.key; modeResult = null; modeError = null }
                )
                Spacer(Modifier.height(8.dp))
                FieldLabel("Материал заготовки")
                ChipGrid(
                    items = op.rows,
                    columns = if (large) 2 else 4,
                    label = { it.material },
                    selected = { modeMat == it.material },
                    onSelect = { modeMat = it.material; modeResult = null; modeError = null }
                )
                Spacer(Modifier.height(10.dp))
                FieldLabel(if (inch) "Диаметр D, дюйм" else "Диаметр D, мм")
                CalcField(
                    value = modeD,
                    onValueChange = { modeD = it; modeResult = null; modeError = null },
                    modifier = Modifier.fillMaxWidth(),
                    numeric = true
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                        .background(BgCardAlt).border(1.dp, GoldDark, RoundedCornerShape(8.dp)).padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${op.name} · ${row.material}", color = GoldBright, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Vc (HSS / Р6М5): ${row.vcHss} м/мин", color = TextPrimary, fontSize = 13.sp)
                        Text("Vc (твёрдый сплав): ${row.vcCarbide} м/мин", color = TextPrimary, fontSize = 13.sp)
                        Text("Подача: ${row.feedMm} мм/об", color = TextPrimary, fontSize = 13.sp)
                        Spacer(Modifier.height(3.dp))
                        Text(op.allowance, color = TextSecond, fontSize = 12.sp, lineHeight = 17.sp)
                        Text(op.note, color = TextDim, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                PrimaryButton("▶  ПОСЧИТАТЬ ОБОРОТЫ", {
                    modeError = null; modeResult = null
                    val d = modeD.trim().replace(',', '.').toDoubleOrNull()
                    if (d == null || d <= 0) {
                        modeError = "Введите корректный диаметр D"
                    } else {
                        val hss = CuttingModesReference.rpmRange(d, row.vcHss)
                        val carb = CuttingModesReference.rpmRange(d, row.vcCarbide)
                        if (hss == null || carb == null) {
                            modeError = "Не удалось разобрать диапазон Vc"
                        } else {
                            modeResult = "D = $d мм\n" +
                                "n (HSS / Р6М5): ${f0(hss.first)}–${f0(hss.second)} об/мин\n" +
                                "n (тв. сплав): ${f0(carb.first)}–${f0(carb.second)} об/мин\n" +
                                "Подача: ${row.feedMm} мм/об"
                        }
                    }
                }, Modifier.fillMaxWidth())
                modeError?.let {
                    Spacer(Modifier.height(8.dp))
                    SmallNote(it, warn = true)
                }
                modeResult?.let { res ->
                    Spacer(Modifier.height(10.dp))
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .background(BgCardAlt).border(1.dp, GoldDark, RoundedCornerShape(8.dp)).padding(12.dp)
                    ) {
                        Text(res, color = GoldBright, fontSize = 14.sp, fontWeight = FontWeight.Bold, lineHeight = 21.sp)
                    }
                }
            }
        }
    }
}

private fun f0(v: Double) = String.format(Locale.US, "%.0f", v)
