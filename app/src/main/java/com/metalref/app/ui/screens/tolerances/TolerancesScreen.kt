package com.metalref.app.ui.screens.tolerances

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.metalref.app.domain.tolerance.GdtReference
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.metalref.app.domain.tolerance.Iso286
import com.metalref.app.ui.AppSettings
import com.metalref.app.ui.components.*
import com.metalref.app.ui.theme.*
import java.util.Locale

private fun f3(v: Double): String = String.format(Locale.US, "%.3f", v)

private val rowsSaver = Saver<List<List<String>>, String>(
    save = { rows -> rows.joinToString("\u001E") { it.joinToString("\u001F") } },
    restore = { s ->
        if (s.isEmpty()) emptyList()
        else s.split("\u001E").map { it.split("\u001F") }
    }
)

@Composable
fun TolerancesScreen(navController: NavController) {
    var sizeText by rememberSaveable { mutableStateOf("30") }
    var holeGrade by rememberSaveable { mutableIntStateOf(7) }
    var shaftGrade by rememberSaveable { mutableIntStateOf(6) }
    var holeField by rememberSaveable { mutableStateOf("H") }
    var shaftField by rememberSaveable { mutableStateOf("g") }
    var result by rememberSaveable { mutableStateOf<String?>(null) }
    var rows by rememberSaveable(stateSaver = rowsSaver) { mutableStateOf(emptyList<List<String>>()) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var showGdt by rememberSaveable { mutableStateOf(false) }
    val large = AppSettings.textScale > 1.15f

    fun calculate() {
        error = null
        val d = sizeText.trim().replace(',', '.').toDoubleOrNull()
        if (d == null || d <= 0 || d > 400) {
            error = "Введите размер от 1 до 400 мм"
        } else {
            val r = Iso286.calculate(d, holeGrade, shaftGrade, holeField, shaftField)
            result = "Ø${sizeText.trim()} ${holeField}$holeGrade/${shaftField}$shaftGrade · IT отв. = ${r.holeItUm} мкм, IT вала = ${r.shaftItUm} мкм\n${r.fitName}"
            rows = listOf(
                listOf("Отверстие ${holeField}${holeGrade}", "нижн. ${f3(r.holeMin)}", "верхн. ${f3(r.holeMax)}"),
                listOf("Вал ${shaftField}${shaftGrade}", "нижн. ${f3(r.shaftMin)}", "верхн. ${f3(r.shaftMax)}"),
                listOf("Зазор/натяг", "мин. ${f3(r.minGap)}", "макс. ${f3(r.maxGap)}")
            )
        }
    }

    Column(Modifier.fillMaxSize().background(BgDeep)) {
        MetalHeader("ДОПУСКИ И ПОСАДКИ", "ЕСДП · ISO 286 / ГОСТ 25346", { navController.popBackStack() })
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionCard("⚙  ПАРАМЕТРЫ") {
                FieldLabel("Номинальный размер, мм")
                CalcField(
                    value = sizeText,
                    onValueChange = { sizeText = it; result = null; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Например 30",
                    numeric = true
                )
                Spacer(Modifier.height(10.dp))
                FieldLabel("Степень точности отверстия")
                ChipGrid(
                    items = listOf(6, 7, 8, 9, 10, 11),
                    columns = 3,
                    label = { "IT$it" },
                    selected = { holeGrade == it },
                    onSelect = { holeGrade = it; result = null }
                )
                Spacer(Modifier.height(8.dp))
                FieldLabel("Степень точности вала")
                ChipGrid(
                    items = listOf(6, 7, 8, 9, 10, 11),
                    columns = 3,
                    label = { "IT$it" },
                    selected = { shaftGrade == it },
                    onSelect = { shaftGrade = it; result = null }
                )
                Spacer(Modifier.height(10.dp))
                FieldLabel("Поле допуска отверстия")
                ChipGrid(
                    items = Iso286.HOLE_FIELDS,
                    columns = if (large) 3 else 5,
                    label = { it },
                    selected = { holeField == it },
                    onSelect = { holeField = it; result = null }
                )
                Spacer(Modifier.height(10.dp))
                FieldLabel("Поле допуска вала")
                ChipGrid(
                    items = Iso286.SHAFT_FIELDS,
                    columns = if (large) 3 else 5,
                    label = { it },
                    selected = { shaftField == it },
                    onSelect = { shaftField = it; result = null }
                )
                Spacer(Modifier.height(10.dp))
                FieldLabel("Предпочтительные посадки")
                ChipGrid(
                    items = Iso286.PREFERRED_FITS,
                    columns = if (large) 2 else 3,
                    label = { it.label },
                    selected = { f ->
                        holeField == f.hole && holeGrade == f.holeGrade &&
                            shaftField == f.shaft && shaftGrade == f.shaftGrade
                    },
                    onSelect = { f ->
                        holeField = f.hole
                        holeGrade = f.holeGrade
                        shaftField = f.shaft
                        shaftGrade = f.shaftGrade
                        calculate()
                    }
                )
                Spacer(Modifier.height(12.dp))
                PrimaryButton("▶  РАССЧИТАТЬ", { calculate() }, Modifier.fillMaxWidth())
            }
            error?.let { SmallNote(it, warn = true) }
            result?.let { res ->
                SectionCard("📏  РЕЗУЛЬТАТ") {
                    Text(res, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
                    Spacer(Modifier.height(10.dp))
                    rows.forEach { r ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                            Text(r[0], color = TextSecond, fontSize = 13.sp, modifier = Modifier.weight(1.3f))
                            Text(r[1], color = GoldBright, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Text(r[2], color = GoldBright, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    SmallNote("Расчёт по ISO 286-1 / ГОСТ 25346-2013: IT = k·i, i = 0,45·∛D + 0,001·D (мкм), D — средний размер интервала. Валы: h/g/f/e/d (es), js, k, m, n, p (ei); отверстия: H/G/F/E/D (ei), JS, K, M, N, P (ES). Для отверстий K, M, N (до IT8) и P (до IT7) учтено правило Δ = ITn − IT(n−1). js/JS — симметрично ±IT/2; округление до 1 мкм (js/JS — 0,5 мкм), возможно отличие от таблиц ISO 286-2 на 1–2 мкм.")
                    Spacer(Modifier.height(10.dp))
                    SaveToFavoritesButton("Допуск", { result ?: "" }, { "Посадка ISO 286" })
                    Spacer(Modifier.height(6.dp))
                    ShareButton({ result ?: "" }, Modifier.fillMaxWidth(), subject = "MetalRef — допуски")
                }
            }
            ChipButton(
                text = "📖  СПРАВОЧНИК ISO 1101 / ГОСТ 2.308: ФОРМА И РАСПОЛОЖЕНИЕ",
                selected = false,
                onClick = { showGdt = true },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
    if (showGdt) GdtReferenceDialog(onDismiss = { showGdt = false })
}

@Composable
private fun GdtReferenceDialog(onDismiss: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxSize().padding(8.dp).clip(RoundedCornerShape(12.dp))
                .background(BgDeep).border(1.dp, GoldDark, RoundedCornerShape(12.dp))
        ) {
            Row(
                Modifier.fillMaxWidth().background(BgCardAlt).padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("📖  ISO 1101 / ГОСТ 2.308", color = GoldBright, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Геометрические допуски: форма, ориентация, расположение, биение", color = TextDim, fontSize = 10.sp, lineHeight = 13.sp)
                }
                Box(
                    Modifier.clip(RoundedCornerShape(6.dp)).background(GoldDark)
                        .clickable(onClick = onDismiss).padding(horizontal = 10.dp, vertical = 7.dp)
                ) { Text("ЗАКРЫТЬ", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }
            HorizontalDivider(color = GoldDark)
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CalcField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Плоскостность, позиционный, база, биение…"
                )
                val items = remember(query) { GdtReference.searchItems(query) }
                val rules = remember(query) { GdtReference.searchRules(query) }
                if (items.isEmpty() && rules.isEmpty()) {
                    SmallNote("Ничего не найдено. Примеры: плоскостность, перпендикулярность, позиция, соосность, биение, база, Ⓜ.", warn = true)
                }
                if (items.isNotEmpty()) {
                    Text("СИМВОЛЫ · ${items.size}", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    items.forEach { GdtItemCard(it) }
                }
                if (rules.isNotEmpty()) {
                    Text(
                        "ПРАВИЛА И ОБОЗНАЧЕНИЯ", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    rules.forEach { r ->
                        Column(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(BgCard)
                                .border(1.dp, GoldDark, RoundedCornerShape(8.dp)).padding(12.dp)
                        ) {
                            Text(r.title, color = GoldBright, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(3.dp))
                            Text(r.text, color = TextSecond, fontSize = 12.sp, lineHeight = 18.sp)
                        }
                    }
                }
                SmallNote("Обозначения по ISO 1101:2017 и ГОСТ 2.308-2011; на чертежах применяйте рамку допуска с символом, числом и при необходимости буквами баз (A, B, C).")
            }
        }
    }
}

@Composable
private fun GdtItemCard(item: GdtReference.Item) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(BgCard)
            .border(1.dp, GoldDark, RoundedCornerShape(8.dp)).padding(10.dp)
    ) {
        Box(
            Modifier.size(42.dp).clip(RoundedCornerShape(8.dp)).background(BgCardAlt)
                .border(1.dp, GoldDark, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(item.symbol, color = GoldBright, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.name, color = GoldBright, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(item.category, color = SteelBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Text(item.latin + if (item.datumRequired) " · требует базу" else " · без базы", color = TextDim, fontSize = 10.sp)
            Spacer(Modifier.height(3.dp))
            Text(item.description, color = TextPrimary, fontSize = 12.sp, lineHeight = 17.sp)
            Text(item.example, color = TextSecond, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}
