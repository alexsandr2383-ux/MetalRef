package com.metalref.app.ui.screens.threads

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metalref.app.domain.thread.ThreadCuttingCalculator
import com.metalref.app.domain.thread.ThreadReference
import com.metalref.app.domain.thread.ThreadResult
import com.metalref.app.domain.thread.ThreadStandardData
import com.metalref.app.domain.thread.UniversalThreadType
import com.metalref.app.ui.components.*
import com.metalref.app.ui.theme.*

@Composable
fun ThreadCalcScreen(
    onBack: () -> Unit,
    viewModel: ThreadCalcViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var activeTab by rememberSaveable { mutableStateOf(0) }
    var showRef by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {
        MetalHeader("РЕЗЬБЫ", "Параметры и допуски", onBack) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(BgCardAlt)
                    .border(1.dp, SteelBlue, RoundedCornerShape(6.dp))
                    .clickable { showRef = true }
                    .padding(horizontal = 9.dp, vertical = 8.dp)
            ) {
                Text("📖 СПРАВКА", color = SteelBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().background(BgCardAlt).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ThreadMode.values().forEach { m ->
                val sel = state.mode == m
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (sel) BgCard else Color.Transparent)
                        .border(if (sel) 1.dp else 0.dp, if (sel) GoldDark else Color.Transparent, RoundedCornerShape(6.dp))
                        .clickable { viewModel.setMode(m); activeTab = 0 }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        m.label,
                        color = if (sel) Gold else TextDim,
                        fontSize = 12.sp,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Панель параметров ─────────────────────────────────────────
            SectionCard("⚙  ПАРАМЕТРЫ РЕЗЬБЫ") {
                if (state.mode == ThreadMode.TABLES) {
                    FieldLabel("Тип резьбы")
                    DropdownField(
                        options = ThreadStandard.values().map { it.label },
                        selected = state.standard.ordinal,
                        onSelect = { viewModel.selectStandard(ThreadStandard.values()[it]) }
                    )
                    Spacer(Modifier.height(12.dp))

                    when (state.standard) {
                    ThreadStandard.METRIC -> {
                        // Диаметр
                        FieldLabel("Номинальный диаметр, мм")
                        DropdownField(
                            options = state.metricDiams.map { fmtNum(it) + " мм" },
                            selected = state.metricDiams.indexOfFirst { it == state.selectedDiam }
                                .coerceAtLeast(0),
                            onSelect = { viewModel.selectMetricDiam(state.metricDiams[it]) }
                        )
                        Spacer(Modifier.height(12.dp))
                        // Шаг
                        if (state.pitches.isNotEmpty()) {
                            FieldLabel("Шаг резьбы, мм")
                            DropdownField(
                                options = state.pitches.map { p ->
                                    val coarse = state.selectedDiam?.let {
                                        com.metalref.app.domain.thread.ThreadCalculator.isCoarse(it, p)
                                    } == true
                                    fmtNum(p) + " мм" + if (coarse) "  ● крупный" else "  ○ мелкий"
                                },
                                selected = state.pitches.indexOfFirst { it == state.selectedPitch }
                                    .coerceAtLeast(0),
                                onSelect = { viewModel.selectMetricPitch(state.pitches[it]) }
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                    ThreadStandard.UNC -> {
                        FieldLabel("Размер UNC")
                        DropdownField(
                            options = state.uncThreads.map { it.designation },
                            selected = state.uncThreads.indexOfFirst { it == state.selectedInch }
                                .coerceAtLeast(0),
                            onSelect = { viewModel.selectInchThread(state.uncThreads[it]) }
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    ThreadStandard.UNF -> {
                        FieldLabel("Размер UNF")
                        DropdownField(
                            options = state.unfThreads.map { it.designation },
                            selected = state.unfThreads.indexOfFirst { it == state.selectedInch }
                                .coerceAtLeast(0),
                            onSelect = { viewModel.selectInchThread(state.unfThreads[it]) }
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    ThreadStandard.TRAPEZOIDAL -> {
                        FieldLabel("Номинальный диаметр, мм")
                        DropdownField(
                            options = state.trapDiams.map { fmtNum(it) + " мм" },
                            selected = state.trapDiams.indexOfFirst { it == state.selectedTrapDiam }
                                .coerceAtLeast(0),
                            onSelect = { viewModel.selectTrapDiam(state.trapDiams[it]) }
                        )
                        Spacer(Modifier.height(12.dp))
                        if (state.trapPitches.isNotEmpty()) {
                            FieldLabel("Шаг резьбы, мм")
                            DropdownField(
                                options = state.trapPitches.map { fmtNum(it) + " мм" },
                                selected = state.trapPitches.indexOfFirst { it == state.selectedTrapPitch }
                                    .coerceAtLeast(0),
                                onSelect = { viewModel.selectTrapPitch(state.trapPitches[it]) }
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                    ThreadStandard.BSP -> {
                        FieldLabel("Обозначение G (BSP)")
                        DropdownField(
                            options = state.bspThreads.map { it.designation },
                            selected = state.bspThreads.indexOfFirst { it == state.selectedBsp }
                                .coerceAtLeast(0),
                            onSelect = { viewModel.selectBspThread(state.bspThreads[it]) }
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    ThreadStandard.CONICAL_K -> {
                        FieldLabel("Обозначение МК (ГОСТ 25229-82)")
                        DropdownField(
                            options = state.conicalK.map { it.label },
                            selected = state.conicalK.indexOfFirst { it.label == state.selectedConicalK }.coerceAtLeast(0),
                            onSelect = { viewModel.selectConicalK(state.conicalK[it].label) }
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    ThreadStandard.NPT -> {
                        FieldLabel("Размер NPT (ASME B1.20.1)")
                        DropdownField(
                            options = state.npt.map { it.label },
                            selected = state.npt.indexOfFirst { it.label == state.selectedNpt }.coerceAtLeast(0),
                            onSelect = { viewModel.selectNpt(state.npt[it].label) }
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    ThreadStandard.BSPT -> {
                        FieldLabel("Размер Rc / BSPT (ISO 7-1)")
                        DropdownField(
                            options = state.bspt.map { it.label },
                            selected = state.bspt.indexOfFirst { it.label == state.selectedBspt }.coerceAtLeast(0),
                            onSelect = { viewModel.selectBspt(state.bspt[it].label) }
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    ThreadStandard.API_DRILL -> {
                        val group = state.apiGroups.firstOrNull { it.key == state.selectedApiGroup } ?: state.apiGroups.first()
                        FieldLabel("Тип замка / резьбы")
                        DropdownField(
                            options = state.apiGroups.map { it.label },
                            selected = state.apiGroups.indexOfFirst { it.key == state.selectedApiGroup }.coerceAtLeast(0),
                            onSelect = { viewModel.selectApiGroup(state.apiGroups[it].key) }
                        )
                        Spacer(Modifier.height(12.dp))
                        FieldLabel("Размер")
                        DropdownField(
                            options = group.sizes.map { it.label },
                            selected = group.sizes.indexOfFirst { it.label == state.selectedApiSize }.coerceAtLeast(0),
                            onSelect = { viewModel.selectApiSize(group.sizes[it].label) }
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
                } else {
                    FieldLabel("Тип резьбы")
                    DropdownField(
                        options = UniversalThreadType.values().map { it.label },
                        selected = state.universalType.ordinal,
                        onSelect = { viewModel.selectUniversalType(UniversalThreadType.values()[it]) }
                    )
                    Spacer(Modifier.height(12.dp))
                    FieldLabel("Наружный диаметр d")
                    CalcField(
                        value = state.universalDText,
                        onValueChange = { viewModel.setUniversalD(it) },
                        modifier = Modifier.fillMaxWidth(),
                        numeric = true
                    )
                    Spacer(Modifier.height(6.dp))
                    ChipGrid(
                        items = listOf(false to "мм", true to "дюйм"),
                        columns = 2,
                        label = { it.second },
                        selected = { state.universalDInch == it.first },
                        onSelect = { viewModel.setUniversalDInch(it.first) }
                    )
                    Spacer(Modifier.height(12.dp))
                    FieldLabel(if (state.universalPTpi) "Шаг резьбы, TPI" else "Шаг резьбы P, мм")
                    CalcField(
                        value = state.universalPText,
                        onValueChange = { viewModel.setUniversalP(it) },
                        modifier = Modifier.fillMaxWidth(),
                        numeric = true
                    )
                    Spacer(Modifier.height(6.dp))
                    ChipGrid(
                        items = listOf(false to "мм", true to "TPI"),
                        columns = 2,
                        label = { it.second },
                        selected = { state.universalPTpi == it.first },
                        onSelect = { viewModel.setUniversalPTpi(it.first) }
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Любой диаметр и шаг: расчёт по формулам (справочный). Для дюймовых резьб можно задать d в дюймах и шаг в TPI.",
                        color = TextDim, fontSize = 11.sp, lineHeight = 15.sp
                    )
                    if (state.result == null) {
                        Spacer(Modifier.height(10.dp))
                        SmallNote("Введите корректные d и P (P < d); для дюймовых — d в дюймах и TPI либо всё в мм.", warn = true)
                    }
                }
            }

            // ── Результаты ────────────────────────────────────────────────
            if (state.result != null) {
                val r = state.result!!

                // Обозначение
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = r.designation,
                        color = GoldBright,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                    val badgeText = if (state.mode == ThreadMode.CALCULATOR) "ПО ФОРМУЛАМ" else when (state.standard) {
                        ThreadStandard.TRAPEZOIDAL -> "ТРАПЕЦИЯ"
                        ThreadStandard.CONICAL_K, ThreadStandard.NPT, ThreadStandard.BSPT -> "КОНИЧЕСКАЯ"
                        ThreadStandard.API_DRILL -> "БУРОВАЯ"
                        else -> if (r.isCoarse) "КРУПНЫЙ" else "МЕЛКИЙ"
                    }
                    Badge(
                        text = badgeText,
                        bg   = if (r.isCoarse) Color(0xFF082008) else Color(0xFF081828),
                        fg   = if (r.isCoarse) Color(0xFF2FA36B) else Color(0xFF80B8FF),
                        border = if (r.isCoarse) Color(0xFF1A4818) else Color(0xFF183870)
                    )
                }
                Text(r.standard, color = TextDim,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp))

                // Вкладки
                val tabs = listOf("ОСНОВНЫЕ", "ДОПУСКИ", "СВЁРЛА", "РЕЗАНИЕ")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .background(BgCardAlt)
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tabs.forEachIndexed { i, title ->
                        val sel = activeTab == i
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (sel) BgCard else Color.Transparent)
                                .border(if (sel) 1.dp else 0.dp,
                                    if (sel) GoldDark else Color.Transparent,
                                    RoundedCornerShape(6.dp))
                                .clickable { activeTab = i }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(title,
                                color = if (sel) Gold else TextDim,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Содержимое вкладки
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                        .background(BgCard)
                        .border(1.dp, GoldDark, RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                        .padding(14.dp)
                ) {
                    when (activeTab) {
                        0 -> TabMain(r)
                        1 -> TabTolerance(r)
                        2 -> TabDrill(r)
                        3 -> TabCutting(r)
                    }
                }
            }
        }
    }

    if (showRef) {
        ThreadReferenceDialog(onDismiss = { showRef = false })
    }
}

// ── Вкладка Основные ─────────────────────────────────────────────────────────

@Composable
private fun TabMain(r: ThreadResult) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ThreadProfileDiagram(r)
        STitle("Диаметры резьбы")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BigCard("Наружный d", "${fmtNum(r.d_nom)} мм", Gold, Modifier.weight(1f))
            BigCard("Средний d₂", "${r.d2_bolt} мм", SteelBlue, Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BigCard("Внутр. болт d₃", "${r.d3_bolt} мм", SteelBlue, Modifier.weight(1f))
            BigCard("Внутр. гайки D₁", "${r.D1_nut} мм", Gold, Modifier.weight(1f))
        }

        STitle("Профиль резьбы")
        ParamRow("Шаг P", "${fmtNum(r.pitch)} мм")
        ParamRow("H — высота профиля", "${r.profileH} мм")
        ParamRow("h — рабочая высота", "${r.profileh} мм")
        r.tpi?.let { ParamRow("Нитей на дюйм (TPI)", "$it") }

        r.engagementMin?.let {
            STitle("Нормальная длина свинчивания (группа N)")
            ParamRow("Минимальная", "${it} мм")
            r.engagementMax?.let { mx -> ParamRow("Максимальная", "${mx} мм") }
            ParamRow("Стандарт", "ГОСТ 16093-2004 / ISO 965-1")
        }

        if (r.area1 != null || r.area2 != null) {
            STitle("Площади сечений")
            r.area1?.let { ParamRow("По d₃ (болт)", "${String.format(java.util.Locale.US, "%.1f", it)} мм²") }
            r.area2?.let { ParamRow("По d₂", "${String.format(java.util.Locale.US, "%.1f", it)} мм²") }
        }
        r.note?.let {
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(BgCardAlt)
                    .border(1.dp, GoldDark, RoundedCornerShape(6.dp))
                    .padding(12.dp)
            ) {
                Text(it, color = TextSecond, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (r.formulas.isNotEmpty()) {
            STitle("Формулы расчёта")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(BgDeep)
                    .border(1.dp, GoldDark, RoundedCornerShape(6.dp))
                    .padding(12.dp)
            ) {
                Text(
                    r.formulas.joinToString("\n"),
                    color = TextPrimary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        val shareThread = { "${r.designation} · ${r.standard}\nШаг P=${r.pitch} мм · d2=${r.d2_bolt} · d3=${r.d3_bolt} · D1=${r.D1_nut}" }
        SaveToFavoritesButton(
            type = "Резьба",
            textProvider = { shareThread() },
            labelProvider = { r.designation }
        )
        Spacer(Modifier.height(6.dp))
        ShareButton({ shareThread() }, Modifier.fillMaxWidth(), subject = "MetalRef — резьба ${r.designation}")
    }
}

// ── Вкладка Допуски ───────────────────────────────────────────────────────────

@Composable
private fun TabTolerance(r: ThreadResult) {
    val t = r.tolerance
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (t != null) {
            STitle("Болт (наружная резьба)  ${t.boltField}")
            ParamRow("d — наружный", "${t.dMin} … ${t.dMax} мм", highlight = true)
            ParamRow("d₂ — средний", "${t.d2Min} … ${t.d2Max} мм")
            ParamRow("d₃ — внутренний, макс.", "${t.d3Max} мм")
            ParamRow("es", "${String.format("%.0f", t.es * 1000)} мкм")
            ParamRow("Td / Td₂", "${String.format("%.0f", t.Td * 1000)} / ${String.format("%.0f", t.Td2 * 1000)} мкм")

            STitle("Гайка (внутренняя резьба)  ${t.nutField}")
            ParamRow("D₂ — средний", "${t.nutD2Min} … ${t.nutD2Max} мм", highlight = true)
            ParamRow("D₁ — внутренний", "${t.D1Min} … ${t.D1Max} мм")
            ParamRow("EI", "${String.format("%.0f", t.ei * 1000)} мкм")
            ParamRow("TD₂ / TD₁", "${String.format("%.0f", t.TD2 * 1000)} / ${String.format("%.0f", t.TD1 * 1000)} мкм")
        } else {
            STitle("Болт (наружная резьба)  ${r.designation}")
            ParamRow("d — наружный (номинал)", "${fmtNum(r.d_nom)} мм", highlight = true)
            ParamRow("d₂ — средний", "${r.d2_bolt} мм")
            ParamRow("d₃ — внутренний", "${r.d3_bolt} мм")

            STitle("Гайка (внутренняя резьба)")
            ParamRow("D — наружный (номинал)", "${fmtNum(r.D_nut)} мм", highlight = true)
            ParamRow("D₂ — средний", "${r.D2_nut} мм")
            ParamRow("D₁ — внутренний", "${r.D1_nut} мм")
        }

        // Информация
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(BgCardAlt)
                .border(1.dp, GoldDark, RoundedCornerShape(6.dp))
                .padding(12.dp)
        ) {
            val noteText = if (t != null) {
                "Основные размеры: ГОСТ 24705-2004 / ISO 724.\n" +
                    "Допуски: ГОСТ 16093-2004 / ISO 965-1 (для метрической резьбы).\n" +
                    "Формулы допусков и фундаментальные отклонения — по ISO 965-1."
            } else {
                "Основные размеры — по ${r.standard}.\n" +
                    "Поля допусков и предельные отклонения уточняйте по стандарту (в приложении приведены табличные/номинальные диаметры)."
            }
            Text(
                noteText,
                color = TextSecond,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 20.sp
            )
        }
    }
}

// ── Вкладка Свёрла / Пруток ───────────────────────────────────────────────────

@Composable
private fun TabDrill(r: ThreadResult) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

        val hasDrill = r.drillHole != null || r.drillViscous != null
        val hasRod   = r.rodMin != null

        if (hasDrill) {
            STitle("Отверстие под метчик  (ГОСТ 19257-73)")
            r.drillHole?.let {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BigCard("Сталь / чугун, 6H", "$it мм", Gold, Modifier.weight(1f))
                    r.drillViscous?.let { c ->
                        BigCard("Вязкие стали (D₁+A)", "$c мм", SteelBlue, Modifier.weight(1f))
                    }
                }
            }
        }

        if (hasRod) {
            STitle("Диаметр прутка (ГОСТ 19258-73)")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                r.rodMin?.let { BigCard("Минимум", "$it мм", Color(0xFF2FA36B), Modifier.weight(1f)) }
                r.rodMax?.let { BigCard("Максимум", "$it мм", Color(0xFF2FA36B), Modifier.weight(1f)) }
            }
        }

        if (!hasDrill && !hasRod) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Данные по свёрлам и прутку\nдоступны только для метрической резьбы",
                    color = TextDim,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }
        }

        // Формула расчёта сверла
        if (hasDrill) {
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(BgCardAlt)
                    .border(1.dp, GoldDark, RoundedCornerShape(6.dp))
                    .padding(12.dp)
            ) {
                val isMetricFormula = r.standard.contains("24705") || r.standard.contains("16093") ||
                    r.standard.contains("ISO 724") || r.standard.contains("ISO 68")
                val text = if (isMetricFormula) {
                    val dCalc = r.d_nom - 1.0825317547 * r.pitch
                    "Расчётный Ø отверстия: D₁ = d − 1.0825×P = " +
                        "${fmtNum(r.d_nom)} − 1.0825×${fmtNum(r.pitch)} = " +
                        "${String.format("%.3f", dCalc)} мм\n" +
                        "Номинальное сверло — по ГОСТ 19257-73 (поле 6H). " +
                        "Для вязких материалов: D₁ + A, A = C·P (C = 0,170 для нержавеющих сталей)."
                } else {
                    "Внутренний диаметр D₁ ≈ ${r.drillHole ?: "—"} мм — справочно по стандарту ${r.standard}."
                }
                Text(
                    text,
                    color = TextSecond,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

// ── Вкладка Резание ───────────────────────────────────────────────────────────

@Composable
private fun TabCutting(r: ThreadResult) {
    val c = ThreadCuttingCalculator.calculate(r)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        STitle("Режимы нарезания резьбы")
        ParamRow("Угол профиля", c.angleText)
        ParamRow("Подача (шаг резьбы)", "${fmtNum(c.feedPerRevMm)} мм/об")
        c.vcHssMin?.let { ParamRow("V рез. (сталь, Р6М5)", "$it м/мин (ориентировочно)") }
        c.vcCarbideMin?.let { ParamRow("V рез. (сталь, ВК6)", "$it м/мин (ориентировочно)") }
        ParamRow("Число проходов", c.passes.size.toString(), highlight = true)

        STitle("Распределение глубины по проходам")
        c.passes.forEachIndexed { i, p ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${i + 1}. ${p.kind}", color = TextSecond, fontSize = 13.sp)
                Text(
                    "${String.format(java.util.Locale.US, "%.3f", p.depthMm)} мм · суммарно ${String.format(java.util.Locale.US, "%.3f", p.cumulativeMm)} мм",
                    color = if (p.kind == "пружинный") TextDim else TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(BgCardAlt)
                .border(1.dp, GoldDark, RoundedCornerShape(6.dp))
                .padding(12.dp)
        ) {
            Text(
                "Угол профиля: 60° — метрическая и дюймовая, 55° — трубная Витворта, 30° — трапецеидальная.\n" +
                    "Глубина убывает от прохода к проходу; финишный 0,05–0,1 мм; последний (пружинный) — без подачи.\n" +
                    "Режимы ориентировочные — уточняйте по справочнику и паспорту станка.",
                color = TextSecond,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 20.sp
            )
        }
        Spacer(Modifier.height(4.dp))
        SaveToFavoritesButton(
            type = "Резьба",
            textProvider = {
                "${r.designation} · ${r.standard}\n" +
                    "Проходов: ${c.passes.size}; подача ${fmtNum(c.feedPerRevMm)} мм/об; угол ${c.angleText}" +
                    (c.vcHssMin?.let { "\nV(Р6М5) ≈ $it м/мин" } ?: "") +
                    (c.vcCarbideMin?.let { "\nV(ВК6) ≈ $it м/мин" } ?: "")
            },
            labelProvider = { r.designation }
        )
    }
}

// ── Общие компоненты ──────────────────────────────────────────────────────────

@Composable
private fun DropdownField(
    options  : List<String>,
    selected : Int,
    onSelect : (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val safeIndex = selected.coerceIn(0, (options.size - 1).coerceAtLeast(0))

    Box {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(BgInput)
                .border(2.dp, GoldDark, RoundedCornerShape(8.dp))
                .clickable { expanded = true }
                .padding(horizontal = 14.dp, vertical = 13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = options.getOrElse(safeIndex) { "" },
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Text("▾", color = GoldDim, fontSize = 16.sp,
                    modifier = Modifier.padding(start = 8.dp))
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(BgCard)
                .border(1.dp, GoldDark, RoundedCornerShape(8.dp))
        ) {
            options.forEachIndexed { i, opt ->
                DropdownMenuItem(
                    text = {
                        Text(opt, color = if (i == safeIndex) GoldBright else TextPrimary,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (i == safeIndex) FontWeight.Bold else FontWeight.Normal)
                    },
                    onClick = { onSelect(i); expanded = false },
                    modifier = Modifier.background(
                        if (i == safeIndex) BgCardAlt else BgCard
                    )
                )
            }
        }
    }
}

@Composable
private fun BigCard(
    label   : String,
    value   : String,
    color   : Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(BgDeep)
            .border(2.dp, color.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text(label, color = TextDim,
            style = MaterialTheme.typography.labelMedium,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 6.dp))
        Text(value, color = color,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            lineHeight = 24.sp)
    }
}

@Composable
private fun ParamRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextSecond,
            fontSize = 13.sp, lineHeight = 18.sp,
            modifier = Modifier.weight(0.9f))
        Spacer(Modifier.width(8.dp))
        Text(value,
            color = if (highlight) GoldBright else TextPrimary,
            fontSize = 14.sp, lineHeight = 18.sp,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.4f))
    }
    HorizontalDivider(color = GoldDark.copy(alpha = 0.4f), thickness = 0.5.dp)
}

@Composable
private fun STitle(text: String) {
    Row(
        modifier = Modifier.padding(top = 6.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(3.dp).height(16.dp).background(Gold))
        Spacer(Modifier.width(8.dp))
        Text(text.uppercase(), color = Gold,
            style = MaterialTheme.typography.labelMedium,
            letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Badge(text: String, bg: Color, fg: Color, border: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(1.5.dp, border, RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(text, color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    }
}

private fun fmtNum(v: Double): String =
    if (v == v.toLong().toDouble()) v.toLong().toString()
    else v.toBigDecimal().stripTrailingZeros().toPlainString()

@Composable
private fun ThreadReferenceDialog(onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BgCard)
                .border(1.dp, GoldDark, RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgCardAlt)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "📖  СПРАВОЧНИК ПО РЕЗЬБАМ",
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(GoldDark)
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text("ЗАКРЫТЬ", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            HorizontalDivider(color = GoldDark)
            var refQuery by rememberSaveable { mutableStateOf("") }
            val entries = remember(refQuery) {
                val q = refQuery.trim().lowercase()
                if (q.isEmpty()) ThreadReference.ENTRIES else ThreadReference.ENTRIES.filter {
                    it.name.lowercase().contains(q) || it.standard.lowercase().contains(q) ||
                        it.description.lowercase().contains(q)
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Краткая справка по видам резьб: стандарт, назначение и ссылки на подробные таблицы.",
                    color = TextDim,
                    fontSize = 12.sp
                )
                CalcField(
                    value = refQuery,
                    onValueChange = { refQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Поиск: метрическая, NPT, упорная, API…"
                )
                Text("Найдено: ${entries.size} из ${ThreadReference.ENTRIES.size}", color = TextDim, fontSize = 11.sp)
                if (entries.isEmpty()) {
                    SmallNote("Ничего не найдено. Попробуйте: метрическая, трубная, трапецеидальная, NPT, API.", warn = true)
                }
                entries.forEach { e ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(BgCardAlt)
                            .border(1.dp, GoldDark, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ThreadProfileSketch(e.name)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("${e.icon}  ${e.name}", color = Gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(e.standard, color = SteelBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(e.description, color = TextSecond, fontSize = 13.sp, lineHeight = 19.sp)
                        Spacer(Modifier.height(5.dp))
                        e.links.forEach { l ->
                            Text(
                                "📖 ${l.title}",
                                color = GoldBright,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        runCatching { uriHandler.openUri(l.url) }
                                    }
                                    .padding(vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThreadProfileSketch(name: String) {
    val low = name.lowercase()
    Canvas(
        Modifier.size(58.dp, 34.dp).clip(RoundedCornerShape(5.dp)).background(BgDeep)
            .border(1.dp, GoldDark, RoundedCornerShape(5.dp))
    ) {
        val w = size.width
        val h = size.height
        val cy = h / 2f
        val amp = h * 0.28f
        val seg = w / 8f
        val pts = mutableListOf<Offset>()
        when {
            low.contains("трапец") || low.contains("tr") -> {
                for (i in 0..8) {
                    val x = i * seg
                    val y = when (i % 4) {
                        0 -> cy + amp; 1 -> cy - amp; 2 -> cy - amp; else -> cy + amp
                    }
                    pts.add(Offset(x, y))
                }
            }
            low.contains("упорн") -> {
                for (i in 0..8) {
                    val x = i * seg
                    val y = when (i % 4) {
                        0 -> cy + amp
                        1 -> cy + amp * 0.2f
                        2 -> cy - amp
                        else -> cy + amp * 0.4f
                    }
                    pts.add(Offset(x, y))
                }
            }
            low.contains("кругл") -> {
                for (i in 0..16) {
                    val x = w * i / 16f
                    val y = cy + amp * kotlin.math.sin(i * Math.PI / 2.0).toFloat()
                    pts.add(Offset(x, y))
                }
            }
            low.contains("конич") || low.contains("npt") || low.contains("api") || low.contains("буров") ||
                low.contains("bspt") || low.contains("rc") -> {
                for (i in 0..8) {
                    val x = i * seg
                    val base = cy + (if (i % 2 == 0) amp * 0.5f else -amp * 0.5f)
                    val slope = (i - 4) * h * 0.05f
                    val y = base + slope
                    pts.add(Offset(x, y))
                }
            }
            low.contains("труб") || low.contains("витворт") || low.contains("g") || low.contains("bsp") || low.contains("bsW".lowercase()) -> {
                for (i in 0..8) {
                    val x = i * seg
                    val y = if (i % 2 == 0) cy + amp else cy - amp
                    pts.add(Offset(x, y))
                }
            }
            else -> {
                for (i in 0..8) {
                    val x = i * seg
                    val y = if (i % 2 == 0) cy + amp else cy - amp
                    pts.add(Offset(x, y))
                }
            }
        }
        for (i in 0 until pts.size - 1) {
            drawLine(Gold, pts[i], pts[i + 1], strokeWidth = 1.8.dp.toPx())
        }
    }
}
