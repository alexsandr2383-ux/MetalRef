package com.metalref.app.ui.screens.grinding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metalref.app.ui.components.ChipGrid
import com.metalref.app.ui.theme.BgCard
import com.metalref.app.ui.theme.BgCardAlt
import com.metalref.app.ui.theme.BgDeep
import com.metalref.app.ui.theme.Gold
import com.metalref.app.ui.theme.GoldBright
import com.metalref.app.ui.theme.GoldDark
import com.metalref.app.ui.theme.GoldDim
import com.metalref.app.ui.theme.TextDim
import com.metalref.app.ui.theme.TextPrimary
import com.metalref.app.ui.theme.TextSecond

/** Сворачиваемая карточка-раздел в стиле MetalRef. */
@Composable
fun GrindingCollapsibleCard(
    title: String,
    subtitle: String? = null,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(BgCard)
            .border(1.dp, GoldDark, RoundedCornerShape(10.dp))
    ) {
        Row(
            Modifier.fillMaxWidth().background(BgCardAlt).clickable(onClick = onToggle)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, color = Gold, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 1.sp)
                if (!expanded && subtitle != null) {
                    Text(subtitle, color = TextSecond, fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 2.dp))
                }
            }
            Text(
                if (expanded) "▴" else "▾",
                color = GoldBright, fontSize = 18.sp, fontWeight = FontWeight.Bold
            )
        }
        if (expanded) {
            HorizontalDivider(color = GoldDark)
            Column(Modifier.padding(14.dp), content = content)
        }
    }
}

@Composable
fun GrindingReferencePanel(
    expanded: Boolean,
    onToggle: () -> Unit,
    tab: String,
    onTabChange: (String) -> Unit,
) {
    GrindingCollapsibleCard(
        title = "РЕЖИМЫ И КРУГИ",
        subtitle = "Этапы обработки, марки кругов, расшифровка маркировки, памятка",
        expanded = expanded,
        onToggle = onToggle
    ) {
        val tabs = listOf(
            "stage" to "Этапы",
            "wheels" to "Круги",
            "mark" to "Маркировка",
            "notes" to "Памятка",
        )
        ChipGrid(
            items = tabs, columns = 4,
            label = { it.second },
            selected = { it.first == tab },
            onSelect = { onTabChange(it.first) }
        )
        Spacer(Modifier.height(10.dp))
        when (tab) {
            "wheels" -> WheelsTab()
            "mark" -> MarkingTab()
            "notes" -> NotesTab()
            else -> StagesTab()
        }
    }
}

// ---------- Этапы ----------

@Composable
private fun StagesTab() {
    RefTableHeader(
        "Этап" to 1.45f,
        "Vст,\nм/мин" to 0.85f,
        "t,\nмм/проход" to 0.95f,
        "Sпоп" to 0.85f
    )
    HorizontalDivider(color = GoldDark)
    StageRow("Черновое\nRa 3,2–2,5", "8–30", "0,015–0,04", "0,5–0,8·B")
    StageRow("Получистовое\nRa 2,5–1,25", "15–25", "0,008–0,015", "0,3–0,5·B")
    StageRow("Чистовое\nRa 1,25–0,63", "15–25", "0,005–0,015", "0,15–0,3·B")
    StageRow("Выглаживание\nRa 0,63–0,2", "15–25", "0\n(2–5 проходов)", "0–0,1·B")
    Spacer(Modifier.height(8.dp))
    RefNote(
        "Vк = 30–35 м/с, но не выше значения на маркировке круга и паспорта станка. B — ширина круга.\n" +
            "Торцом круга: Vк 20–35 м/с, стол 2–5 м/мин; t 0,01–0,04 черновое, 0,01–0,02 чистовое.\n" +
            "3Л722 по РЭ: стол 2–35 м/мин, Sпоп 1–60 мм/ход, верт. подача 1–48 мкм."
    )
}

@Composable
private fun RefTableHeader(vararg cols: Pair<String, Float>) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        cols.forEach { (title, weight) ->
            Text(
                title, color = GoldDim, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                lineHeight = 13.sp, modifier = Modifier.weight(weight)
            )
        }
    }
}

@Composable
private fun StageRow(stage: String, vst: String, depth: String, cross: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 7.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            stage, color = TextPrimary, fontSize = 11.sp, lineHeight = 15.sp,
            fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.45f)
        )
        Text(vst, color = TextSecond, fontSize = 11.5.sp, modifier = Modifier.weight(0.85f))
        Text(depth, color = TextSecond, fontSize = 11.5.sp, lineHeight = 15.sp, modifier = Modifier.weight(0.95f))
        Text(cross, color = TextSecond, fontSize = 11.5.sp, modifier = Modifier.weight(0.85f))
    }
    HorizontalDivider(color = GoldDark.copy(alpha = 0.5f))
}

// ---------- Круги ----------

@Composable
private fun WheelsTab() {
    val materials = listOf(
        "14А, 15А" to "Электрокорунд нормальный — углеродистые и легированные стали, ковкий чугун; черновое и получистовое",
        "24А, 25А" to "Электрокорунд белый — закалённые и вязкие стали; чистовое, меньше прижогов",
        "43А, 44А" to "Монокорунд — нержавеющие и жаропрочные стали; чистовое",
        "54С" to "Карбид кремния чёрный — чугун, бронза, цветные сплавы",
        "63С, 64С" to "Карбид кремния зелёный — твёрдые сплавы, заточка и доводка",
    )
    materials.forEachIndexed { index, (mark, purpose) ->
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
            Text(
                mark, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 11.5.sp,
                modifier = Modifier.weight(0.72f)
            )
            Text(
                purpose, color = TextSecond, fontSize = 11.5.sp, lineHeight = 15.sp,
                modifier = Modifier.weight(2.28f)
            )
        }
        if (index < materials.lastIndex) HorizontalDivider(color = GoldDark.copy(alpha = 0.5f))
    }
    Spacer(Modifier.height(10.dp))
    Text("Ориентир по шероховатости (сталь):", color = Gold, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
    Spacer(Modifier.height(4.dp))
    RefRaRow("Ra 3,2–2,5", "HRC < 30 — 14А40–50 СМ2 · 30–50 — 14А40–50 СМ1 · > 50 — 14А40–50 М3")
    RefRaRow("Ra 1,25", "HRC < 30 — 14А25 СМ1 · 30–50 — 14А25 СМ2 · > 50 — 14А25 СМ1")
    RefRaRow("Ra 0,63", "HRC < 30 — 14А16 С1 · 30–50 — 14А16 СМ2 · > 50 — 14А16 СМ1")
    Spacer(Modifier.height(8.dp))
    RefNote(
        "Нержавеющие и жаропрочные — 43А/44А; чугун и бронза — 54С/63С (СМ1–С2).\n" +
            "Структура: 4–6 черновое, 6–8 чистовое. Связка: К (V) керамическая, Б (B) бакелитовая.\n" +
            "Правило: чем твёрже материал — тем мягче круг."
    )
}

@Composable
private fun RefRaRow(ra: String, text: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
        Text(ra, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.width(78.dp))
        Text(text, color = TextSecond, fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.weight(1f))
    }
}

// ---------- Маркировка ----------

@Composable
private fun MarkingTab() {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(BgDeep)
            .border(1.dp, GoldDark, RoundedCornerShape(8.dp)).padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            "ПП 250×25×76 14А F60 СМ2 6 К 35 м/с",
            color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 18.sp
        )
    }
    Spacer(Modifier.height(8.dp))
    MarkLine("ПП", "тип 1, прямой профиль")
    MarkLine("250×25×76", "D × T × H, мм")
    MarkLine("14А", "электрокорунд нормальный")
    MarkLine("F60", "зернистость")
    MarkLine("СМ2", "твёрдость")
    MarkLine("6", "структура")
    MarkLine("К", "связка керамическая")
    MarkLine("35 м/с", "допустимая скорость")
    Spacer(Modifier.height(10.dp))
    RefParagraph(
        "Зерно",
        "F40–F60 — черновое и получистовое; F60–F80 — чистовое; F100–F120 — отделочное. " +
            "Старая шкала: F46 ≈ №40, F60 ≈ №25, F80 ≈ №16, F100 ≈ №12."
    )
    RefParagraph(
        "Твёрдость",
        "М3 — мягкий (закалённые стали), СМ1/СМ2 — среднемягкие (универсальные), С1/С2 — средние (чистовые, чугун/бронза)."
    )
    RefParagraph(
        "Структура и связка",
        "4–6 — черновое, 6–8 — чистовое; для плоского шлифования периферией обычно 5–7. " +
            "К / V — керамическая, Б / B, BF — бакелитовая (торцевые круги, чистовые и теплочувствительные операции)."
    )
    RefParagraph(
        "Тип круга",
        "ПП (1) — плоское шлифование периферией; ЧЦ/ЧК (11/6) — торцом; Т (12) — тарельчатые для заточки."
    )
    Spacer(Modifier.height(4.dp))
    RefNote("Полная запись: ПП 250×25×76 14А F60 СМ2 6 К 35 м/с ГОСТ Р 52781-2007.")
}

@Composable
private fun MarkLine(code: String, meaning: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
        Text(
            code, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 11.5.sp,
            modifier = Modifier.width(86.dp)
        )
        Text(meaning, color = TextSecond, fontSize = 11.5.sp, lineHeight = 15.sp, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun RefParagraph(label: String, text: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, color = Gold, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
        Text(text, color = TextSecond, fontSize = 11.5.sp, lineHeight = 15.sp)
    }
}

// ---------- Памятка ----------

@Composable
private fun NotesTab() {
    val items = listOf(
        "СОЖ" to "Эмульсия 2–5 %, обильный чистый поток и правильное направление — главное средство против прижогов, трещин и засаливания.",
        "Правка круга" to "Алмазный карандаш или ролик, малые подачи. Править перед чистовыми проходами и при засаливании.",
        "Безопасность" to "Балансировка, осмотр на трещины, защитный кожух; не превышать скорость с маркировки (3Г71 — 35 м/с, 3Л722 — 34,4 м/с).",
        "Прижоги" to "Уменьшить t и Sпоп, взять более мягкий или крупнозернистый круг, увеличить подачу СОЖ.",
        "Засаливание" to "Править круг, перейти на более мягкий/крупнозернистый; проверить СОЖ и её очистку.",
        "Волнистость, конусность" to "Править круг, уменьшить Sпоп, добавить 2–4 выхаживающих прохода без подачи на глубину.",
        "Вибрации, дребезг" to "Балансировка круга и оправки, проверить жёсткость и зажим, снизить скорость стола.",
    )
    items.forEach { (title, text) ->
        Column(
            Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(7.dp))
                .background(BgDeep).border(1.dp, GoldDark, RoundedCornerShape(7.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(title, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
            Text(text, color = TextSecond, fontSize = 11.5.sp, lineHeight = 15.sp)
        }
    }
    Spacer(Modifier.height(6.dp))
    RefNote(
        "Припуск на плоское шлифование обычно 0,08–0,6 мм; распределение: черновые ~60–70 %, " +
            "получистовые ~20–25 %, чистовые и выхаживание ~5–10 %."
    )
}

@Composable
private fun RefNote(text: String) {
    Text(text, color = TextDim, fontSize = 11.sp, lineHeight = 15.sp)
}
