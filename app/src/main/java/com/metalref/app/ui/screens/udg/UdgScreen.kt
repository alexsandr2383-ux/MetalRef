package com.metalref.app.ui.screens.udg

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metalref.app.domain.udg.UdgCalculator
import com.metalref.app.ui.components.*
import com.metalref.app.ui.theme.*

private data class UdgResultView(
    val summary: String,
    val headers: List<String>,
    val rows: List<List<String>>,
)

private val udgResultSaver = Saver<UdgResultView?, String>(
    save = { r ->
        if (r == null) "" else r.summary + "§§" + r.headers.joinToString("|") + "§§" +
            r.rows.joinToString("¶¶") { it.joinToString("|") }
    },
    restore = { s ->
        if (s.isEmpty()) null else {
            val parts = s.split("§§")
            if (parts.size < 3) null else {
                val headers = if (parts[1].isEmpty()) emptyList() else parts[1].split("|")
                val rows = if (parts[2].isEmpty()) emptyList() else parts[2].split("¶¶").map { it.split("|") }
                UdgResultView(parts[0], headers, rows)
            }
        }
    }
)

@Composable
fun UdgScreen(onBack: () -> Unit) {
    var nText by rememberSaveable { mutableStateOf("40") }
    var mode by rememberSaveable { mutableStateOf("simple") } // simple | angle | diff
    var zText by rememberSaveable { mutableStateOf("30") }
    var angleText by rememberSaveable { mutableStateOf("15") }
    var platesText by rememberSaveable { mutableStateOf(UdgCalculator.DEFAULT_PLATES.joinToString(",")) }
    var gearsText by rememberSaveable { mutableStateOf(UdgCalculator.DEFAULT_GEARS.joinToString(",")) }
    var result by rememberSaveable(stateSaver = udgResultSaver) { mutableStateOf<UdgResultView?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    fun calculate() {
        error = null
        val N = nText.trim().toIntOrNull()
        if (N == null || N < 1) { error = "Укажите корректное передаточное число N"; return }
        val plates = UdgCalculator.parseInts(platesText)
        val gears = UdgCalculator.parseInts(gearsText)
        if (plates.isEmpty()) { error = "Укажите набор дисков (числа отверстий)"; return }
        val uniquePlates = plates.distinct().sorted()

        fun renderSimple(z: Int, headerPrefix: String): UdgResultView? {
            val sr = UdgCalculator.simpleResult(z, N, uniquePlates)
            val best = sr.best
            if (best != null) {
                val frac = if (sr.q == 0 && sr.fractionNum == 0) "0" else
                    if (sr.fractionNum == 0) "${sr.q}" else "${sr.q} + ${sr.fractionNum}/${sr.fractionDen}"
                val summary = "$headerPrefix N/z = $N/$z = $frac.\n" +
                    "Рекомендация: повернуть рукоятку на ${UdgCalculator.formatTurns(best)}."
                val rows = sr.options.take(10).map { listOf(it.H.toString(), it.q.toString(), it.k.toString()) }
                return UdgResultView(summary, listOf("Круг H", "Обороты q", "Отверстия k"), rows)
            }
            return null
        }

        fun renderDiff(z: Int): UdgResultView {
            val lines = mutableListOf<String>()
            val sr = UdgCalculator.simpleResult(z, N, uniquePlates)
            if (sr.best != null) {
                lines.add("Для z = $z доступно простое деление: ${UdgCalculator.formatTurns(sr.best!!)}. Дифференциальное деление не требуется.")
            }
            val cands = UdgCalculator.diffCandidates(z, N, uniquePlates, gears)
            if (cands.isEmpty()) {
                lines.add("Не удалось подобрать z₀ и шестерни из указанного набора. Проверьте набор шестерён или добавьте нужные.")
                return UdgResultView(lines.joinToString("\n"), emptyList(), emptyList())
            }
            lines.add("Подобраны z₀ рядом с z, для которых простое деление выполнимо, а гитара собирается из ваших шестерён. Знак «−» — вращение диска противоположное (паразитная шестерня).")
            val rows = cands.take(10).map { c ->
                val simpleStr = UdgCalculator.formatTurns(c.simple)
                val gearsStr = c.combos.joinToString("; ") { combo ->
                    combo.pairs.joinToString(" × ") { "${it.first}/${it.second}" }
                }
                val dir = if (c.ratio < 0) "паразитная шестерня (реверс)" else "прямое"
                listOf(c.z0.toString(), simpleStr, String.format("%.4f", c.ratio), gearsStr, dir)
            }
            return UdgResultView(lines.joinToString("\n"), listOf("z₀", "Простое деление", "i", "Гитара", "Направление"), rows)
        }

        when (mode) {
            "angle" -> {
                val ar = UdgCalculator.angleResult(N, angleText, uniquePlates)
                if (ar == null) { error = "Укажите корректный угол в градусах (например 15 или 15.5)"; return }
                val best = ar.options.firstOrNull()
                if (best == null) { error = "Нет подходящих дисков"; return }
                val frac = if (ar.rn == 0) "целое число оборотов" else "${ar.q} + ${ar.rn}/${ar.rd} оборота"
                val sb = StringBuilder()
                sb.append("Угол α = ${ar.angleDeg}°.\n")
                sb.append("Число оборотов рукоятки: α·N/360 = ${ar.angleDeg}·$N/360 = $frac.\n")
                if (best.exact) {
                    sb.append("Рекомендация: повернуть рукоятку на ${UdgCalculator.formatTurns(best.q, best.k, best.H)} — точно ${ar.angleDeg}°.")
                } else {
                    sb.append("Точного сочетания на дисках нет.\nБлижайшее: ${UdgCalculator.formatTurns(best.q, best.k, best.H)} → " +
                        String.format("%.4f", best.actualDeg) + "° (погрешность " + String.format("%.1f", best.errDeg * 60) + " угл. мин).")
                }
                val rows = ar.options.map { o ->
                    listOf(
                        o.H.toString(), o.q.toString(), o.k.toString(),
                        String.format("%.4f", o.actualDeg) + "°",
                        if (o.exact) "точно" else String.format("%.1f", o.errDeg * 60) + "′"
                    )
                }
                result = UdgResultView(sb.toString(), listOf("Круг H", "Обороты q", "Отверстия k", "Угол", "Погрешность"), rows)
            }
            "simple" -> {
                val z = zText.trim().toIntOrNull()
                if (z == null || z < 2) { error = "Укажите число делений z (не меньше 2)"; return }
                val simple = renderSimple(z, "Простое деление:")
                if (simple != null) {
                    result = simple
                } else {
                    val need = z / UdgCalculator.gcd(z, N)
                    val fallback = renderDiff(z)
                    result = fallback.copy(
                        summary = "Простое деление невозможно: для z = $z требуется круг, кратный $need отверстиям, но его нет в наборе.\n" + fallback.summary
                    )
                }
            }
            else -> {
                val z = zText.trim().toIntOrNull()
                if (z == null || z < 2) { error = "Укажите число делений z (не меньше 2)"; return }
                result = renderDiff(z)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {
        MetalHeader("ДЕЛИТЕЛЬНАЯ ГОЛОВКА", "УДГ · простое, угловое, дифф.", onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionCard("⚙  ПАРАМЕТРЫ") {
                FieldLabel("Передаточное число N (1:40 → 40)")
                CalcField(
                    value = nText, onValueChange = { nText = it; error = null },
                    modifier = Modifier.fillMaxWidth(), numeric = true
                )
                Spacer(Modifier.height(10.dp))

                FieldLabel("Режим расчёта")
                val modes = listOf(
                    "simple" to "Простое деление",
                    "angle" to "Угловое",
                    "diff" to "Дифференциальное"
                )
                ChipGrid(
                    items = modes,
                    columns = 2,
                    label = { it.second },
                    selected = { mode == it.first },
                    onSelect = { mode = it.first; error = null }
                )
                Spacer(Modifier.height(10.dp))

                if (mode == "angle") {
                    FieldLabel("Угол поворота α, градусы")
                    CalcField(
                        value = angleText, onValueChange = { angleText = it; error = null },
                        modifier = Modifier.fillMaxWidth(), numeric = true
                    )
                } else {
                    FieldLabel("Число делений z (зубьев, шлицов)")
                    CalcField(
                        value = zText, onValueChange = { zText = it; error = null },
                        modifier = Modifier.fillMaxWidth(), numeric = true
                    )
                }
                Spacer(Modifier.height(10.dp))

                FieldLabel("Набор дисков (числа отверстий)")
                CalcField(
                    value = platesText, onValueChange = { platesText = it },
                    modifier = Modifier.fillMaxWidth(), singleLine = false, maxLines = 3
                )
                Spacer(Modifier.height(10.dp))

                FieldLabel("Набор сменных шестерён (зубья)")
                CalcField(
                    value = gearsText, onValueChange = { gearsText = it },
                    modifier = Modifier.fillMaxWidth(), singleLine = false, maxLines = 3
                )
                Spacer(Modifier.height(12.dp))

                PrimaryButton("▶  РАССЧИТАТЬ", { calculate() }, Modifier.fillMaxWidth())
            }

            error?.let { SmallNote(it, warn = true) }

            result?.let { r ->
                SectionCard("🧭  РЕЗУЛЬТАТ") {
                    Text(r.summary, color = TextPrimary, fontSize = 15.sp, lineHeight = 22.sp)
                    if (r.headers.isNotEmpty() && r.rows.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth()) {
                            r.headers.forEachIndexed { idx, h ->
                                Text(
                                    h,
                                    color = Gold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(if (idx == 1 || idx == 3) 1.6f else 1f)
                                )
                            }
                        }
                        HorizontalDivider(color = GoldDark, modifier = Modifier.padding(vertical = 6.dp))
                        r.rows.forEach { row ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                row.forEachIndexed { idx, cell ->
                                    Text(
                                        cell,
                                        color = if (idx == 2 && r.headers.getOrNull(2) == "Отверстия k") GoldBright else TextSecond,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(if (idx == 1 || idx == 3) 1.6f else 1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            result?.let { r ->
                val udgShare = {
                    r.summary + if (r.rows.isNotEmpty()) "\n" + r.rows.take(3).joinToString("\n") { it.joinToString(" | ") } else ""
                }
                SaveToFavoritesButton(
                    type = "УДГ",
                    textProvider = { udgShare() },
                    labelProvider = { "Расчёт УДГ" }
                )
                Spacer(Modifier.height(6.dp))
                ShareButton({ udgShare() }, Modifier.fillMaxWidth(), subject = "MetalRef — УДГ")
            }

            SectionCard("📖  СПРАВКА ДЛЯ НАЧИНАЮЩИХ") {
                HelpBlock(
                    "Что такое УДГ и что значит 1:40",
                    "Универсальная делительная головка (УДГ) поворачивает заготовку на заданный угол и делит окружность на равные части: зубья, шлицы, грани, отверстия.\n\n" +
                        "Передаточное число 1:40 означает: 40 полных оборотов рукоятки = 1 оборот шпинделя (заготовки). Один оборот рукоятки = 360°/40 = 9°.\n" +
                        "Если у вашей головки другое число (например 1:24 или 1:32), укажите его в поле N — расчёт пересчитается."
                )
                HelpBlock(
                    "Простое деление — основной режим",
                    "Чтобы разделить окружность на z равных частей, рукоятку надо повернуть на i = N/z оборотов.\n\n" +
                        "N/z = q + r/z, где q — целых оборотов, r/z — дробная часть. Дробь переводим в отверстия диска: на круге с H отверстиями нужно k = r·H/z отверстий.\n\n" +
                        "Пример: z = 30, N = 40: 40/30 = 1 + 1/3. На диске с 24 отверстиями k = (1/3)·24 = 8. Значит: 1 полный оборот + 8 отверстий на круге 24.\n\n" +
                        "Как считать: фиксатор ставят в отверстие круга H, поворачивают рукоятку на q полных оборотов и дополнительно k отверстий (считают отверстия, а не промежутки). Сектор удобно выставить по k отверстиям, чтобы не сбиться.\n\n" +
                        "Диск подходит, если H делится на z / НОД(z, N). Если ни один круг не подходит — калькулятор подскажет дифференциальное деление."
                )
                HelpBlock(
                    "Угловое деление",
                    "Для поворота на угол α (в градусах): i = α·N/360 оборотов рукоятки.\n\n" +
                        "При N = 40 один оборот = 9°, одно отверстие на круге H стоит 9°/H. Например, на круге 54 отверстия цена деления — 10 угловых минут.\n" +
                        "Если точного попадания на диск нет, калькулятор покажет ближайшее сочетание и погрешность в угловых минутах."
                )
                HelpBlock(
                    "Дифференциальное деление",
                    "Применяется, когда простое деление не получается (например, z = 63, 67, 127): на диске нет нужного числа отверстий.\n\n" +
                        "1. Выбирают вспомогательное z₀ рядом с z, для которого простое деление выполнимо.\n" +
                        "2. Рукоятку настраивают на простое деление N/z₀.\n" +
                        "3. Шпиндель через сменные шестерни вращает делительный диск; передаточное отношение гитары: i = N·(z₀ − z)/z₀.\n\n" +
                        "Знак «минус» — диск должен вращаться в противоположную сторону (дополнительная паразитная шестерня), «плюс» — прямое вращение.\n" +
                        "В этом режиме фиксатор делительного диска отключают (или следуют схеме паспорта головки), а после работы убирают люфт гитары. Точную схему установки шестерён смотрите в паспорте своей УДГ."
                )
                HelpBlock(
                    "Наборы дисков и шестерён",
                    "В полях указаны типовые наборы. Сверьте их с паспортом своей головки — у разных моделей (НГФ-110, 6Р82 и др.) число отверстий на дисках и набор сменных шестерён может отличаться. Списки можно править: числа вводятся через запятую, порядок не важен.\n" +
                        "Если в наборе нет нужной шестерни, добавьте свою и нажмите «Рассчитать» заново."
                )
            }
        }
    }
}

@Composable
private fun HelpBlock(title: String, body: String) {
    var open by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(BgCardAlt)
            .border(1.dp, GoldDark, RoundedCornerShape(6.dp))
            .clickable { open = !open }
            .padding(12.dp)
    ) {
        Text(
            (if (open) "▾ " else "▸ ") + title,
            color = Gold,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        if (open) {
            Spacer(Modifier.height(8.dp))
            Text(body, color = TextSecond, fontSize = 13.sp, lineHeight = 20.sp)
        }
    }
}


