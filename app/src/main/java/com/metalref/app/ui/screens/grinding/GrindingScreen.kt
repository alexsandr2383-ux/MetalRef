package com.metalref.app.ui.screens.grinding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metalref.app.data.GrindingStore
import com.metalref.app.domain.grinding.GrindingCalculator
import com.metalref.app.domain.grinding.GrindingDriveMode
import com.metalref.app.domain.grinding.GrindingProfile
import com.metalref.app.domain.grinding.GrindingWearRow
import com.metalref.app.ui.components.CalcField
import com.metalref.app.ui.components.ChipGrid
import com.metalref.app.ui.components.FieldLabel
import com.metalref.app.ui.components.MetalHeader
import com.metalref.app.ui.components.SmallNote
import com.metalref.app.ui.theme.BgCardAlt
import com.metalref.app.ui.theme.BgDeep
import com.metalref.app.ui.theme.Gold
import com.metalref.app.ui.theme.GoldBright
import com.metalref.app.ui.theme.GoldDark
import com.metalref.app.ui.theme.GoldDim
import com.metalref.app.ui.theme.TextDim
import com.metalref.app.ui.theme.TextPrimary
import com.metalref.app.ui.theme.TextSecond
import java.util.Locale
import kotlin.math.abs

private fun parseNum(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()

private fun numStr(v: Double): String {
    if (v == v.toLong().toDouble()) return v.toLong().toString()
    return java.math.BigDecimal.valueOf(v).stripTrailingZeros().toPlainString()
}

private fun fmt(v: Double, dec: Int): String = String.format(Locale.US, "%.${dec}f", v)

/** Число пар полюсов по номинальным оборотам при 50 Гц (2860 → p=1, 1460 → p=2 и т.д.). */
private fun inferPolePairs(rpm: Double): Int {
    val sync = listOf(3000.0, 1500.0, 1000.0, 750.0, 600.0, 500.0)
    val nearest = sync.minByOrNull { abs(it - rpm) } ?: 3000.0
    return Math.round(3000.0 / nearest).toInt().coerceAtLeast(1)
}

/** Минимальный диаметр круга сохраняет пропорцию семейства (3Г71: 150/250, 3Л722: 300/450). */
private fun minDiameterFor(p: GrindingProfile, newD: Double): Double {
    val ratio = if (p.wheelNewMm > 0.0 && p.wheelMinMm > 0.0) {
        (p.wheelMinMm / p.wheelNewMm).coerceIn(0.3, 0.9)
    } else 0.6
    return Math.round(newD * ratio).toDouble().coerceAtLeast(1.0)
}

@Composable
fun GrindingScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val initialProfiles = remember { GrindingStore.loadProfiles(ctx) }
    val initialSelectedId = remember { GrindingStore.loadSelectedId(ctx, initialProfiles) }
    val initialProfile = initialProfiles.firstOrNull { it.id == initialSelectedId } ?: initialProfiles.first()

    var profiles by remember { mutableStateOf(initialProfiles) }
    var selectedId by rememberSaveable { mutableStateOf(initialProfile.id) }
    val initialUi = remember { GrindingStore.loadUi(ctx) }
    var paramsExpanded by rememberSaveable { mutableStateOf(initialUi.paramsExpanded) }
    var refExpanded by rememberSaveable { mutableStateOf(initialUi.refExpanded) }
    var tableExpanded by rememberSaveable { mutableStateOf(initialUi.tableExpanded) }
    var refTab by rememberSaveable { mutableStateOf(initialUi.refTab) }
    var iText by rememberSaveable { mutableStateOf(numStr(initialProfile.ratio)) }
    var rpmText by rememberSaveable { mutableStateOf(numStr(initialProfile.motorRatedRpm)) }
    var dText by rememberSaveable { mutableStateOf(numStr(initialProfile.wheelNewMm)) }

    val selected = profiles.firstOrNull { it.id == selectedId } ?: profiles.first()

    LaunchedEffect(profiles) { GrindingStore.saveProfiles(ctx, profiles) }
    LaunchedEffect(selectedId) { GrindingStore.saveSelectedId(ctx, selectedId) }
    LaunchedEffect(paramsExpanded, refExpanded, tableExpanded, refTab) {
        GrindingStore.saveUi(
            ctx,
            GrindingStore.UiState(
                paramsExpanded = paramsExpanded,
                refExpanded = refExpanded,
                tableExpanded = tableExpanded,
                refTab = refTab,
            )
        )
    }

    fun selectProfile(p: GrindingProfile) {
        selectedId = p.id
        iText = numStr(p.ratio)
        rpmText = numStr(p.motorRatedRpm)
        dText = numStr(p.wheelNewMm)
    }

    fun updateSelected(transform: (GrindingProfile) -> GrindingProfile) {
        val id = selectedId
        profiles = profiles.map { if (it.id == id) transform(it) else it }
    }

    val iVal = parseNum(iText)?.takeIf { it > 0.0 && it.isFinite() }
    val rpmVal = parseNum(rpmText)?.takeIf { it > 0.0 && it.isFinite() }
    val dVal = parseNum(dText)?.takeIf { it > 0.0 && it.isFinite() }
    val ready = iVal != null && rpmVal != null && dVal != null

    val calcProfile = if (ready) {
        selected.copy(
            driveMode = GrindingDriveMode.RATIO,
            ratio = iVal!!,
            motorRatedRpm = rpmVal!!,
            polePairs = inferPolePairs(rpmVal),
            ratedFreqHz = 50.0,
            wheelNewMm = dVal!!,
            wheelCurrentMm = dVal,
            wheelMinMm = minDiameterFor(selected, dVal),
            simpleProportion = false,
        )
    } else {
        selected.copy(driveMode = GrindingDriveMode.RATIO, simpleProportion = false)
    }
    val wear = if (ready) GrindingCalculator.wearTable(calcProfile, 10.0) else null
    val outline50 = if (ready) GrindingCalculator.fromFrequency(calcProfile, 50.0) else null

    Column(Modifier.fillMaxSize().background(BgDeep)) {
        MetalHeader("ШЛИФОВАНИЕ", "Круг и частота ЧП", onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ChipGrid(
                items = profiles, columns = 3,
                label = { it.name },
                selected = { it.id == selectedId },
                onSelect = { selectProfile(it) }
            )

            // Раскрывающееся окошко с расчётными данными станка
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(BgCardAlt)
                    .border(1.dp, GoldDark, RoundedCornerShape(10.dp))
            ) {
                Row(
                    Modifier.fillMaxWidth().clickable { paramsExpanded = !paramsExpanded }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "ПАРАМЕТРЫ СТАНКА",
                            color = Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp
                        )
                        if (!paramsExpanded) {
                            Text(
                                "i = ${iText.ifBlank { "—" }} · ${rpmText.ifBlank { "—" }} об/мин · D ${dText.ifBlank { "—" }} мм",
                                color = TextSecond, fontSize = 11.sp, lineHeight = 15.sp
                            )
                        }
                    }
                    Text(
                        if (paramsExpanded) "▴" else "▾",
                        color = GoldBright, fontSize = 20.sp, fontWeight = FontWeight.Bold
                    )
                }
                if (paramsExpanded) {
                    HorizontalDivider(color = GoldDark)
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column {
                            FieldLabel("Передаточное число i = n_шп / n_дв")
                            CalcField(
                                value = iText,
                                onValueChange = { s ->
                                    iText = s
                                    parseNum(s)?.takeIf { it > 0.0 && it.isFinite() }?.let { v ->
                                        updateSelected { p -> p.copy(ratio = v, driveMode = GrindingDriveMode.RATIO) }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = "0,937",
                                numeric = true
                            )
                        }
                        Column {
                            FieldLabel("Обороты двигателя, об/мин (при 50 Гц)")
                            CalcField(
                                value = rpmText,
                                onValueChange = { s ->
                                    rpmText = s
                                    parseNum(s)?.takeIf { it > 0.0 && it.isFinite() }?.let { v ->
                                        updateSelected { p ->
                                            p.copy(
                                                motorRatedRpm = v,
                                                polePairs = inferPolePairs(v),
                                                ratedFreqHz = 50.0,
                                                maxSpindleRpm = v
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = "2860",
                                numeric = true
                            )
                        }
                        Column {
                            FieldLabel("Стандартный диаметр камня D, мм")
                            CalcField(
                                value = dText,
                                onValueChange = { s ->
                                    dText = s
                                    parseNum(s)?.takeIf { it > 0.0 && it.isFinite() }?.let { v ->
                                        updateSelected { p ->
                                            p.copy(
                                                wheelNewMm = v,
                                                wheelCurrentMm = v,
                                                wheelMinMm = minDiameterFor(p, v),
                                                maxWheelSpeedMs = p.targetSpeedMs
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = "250",
                                numeric = true
                            )
                        }
                        Text(
                            "Значения сохраняются для выбранного профиля и подставляются в таблицу сразу.",
                            color = TextDim, fontSize = 11.sp, lineHeight = 15.sp
                        )
                    }
                }
            }

            GrindingReferencePanel(
                expanded = refExpanded,
                onToggle = { refExpanded = !refExpanded },
                tab = refTab,
                onTabChange = { refTab = it }
            )

            if (!ready) {
                SmallNote("Введите передаточное число i, обороты двигателя и диаметр камня (числа больше 0).", warn = true)
            } else if (wear != null) {
                GrindingCollapsibleCard(
                    title = "ЧАСТОТА ЧП И ДИАМЕТР КРУГА",
                    subtitle = "Таблица: диаметр круга, обороты и частота ЧП",
                    expanded = tableExpanded,
                    onToggle = { tableExpanded = !tableExpanded }
                ) {
                    val summary = outline50
                    if (summary?.speedMs != null && summary.spindleRpm != null) {
                        Column(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(BgDeep)
                                .border(1.dp, GoldDark, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "При 50 Гц: v = ${fmt(summary.speedMs, 2)} м/с",
                                    color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 16.sp
                                )
                                Text(
                                    "n_шп = ${fmt(summary.spindleRpm, 0)} об/мин",
                                    color = TextPrimary, fontSize = 12.sp
                                )
                            }
                            Text(
                                "D ${numStr(calcProfile.wheelNewMm)} → ${numStr(calcProfile.wheelMinMm)} мм (шаг 10 мм) · " +
                                    "целевая скорость ${numStr(calcProfile.targetSpeedMs)} м/с",
                                color = TextSecond, fontSize = 11.sp, lineHeight = 15.sp
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    WearHeader(calcProfile.targetSpeedMs)
                    HorizontalDivider(color = GoldDark)
                    wear.rows.forEach { row ->
                        WearRow(row, overVfd = row.frequencyHz > calcProfile.maxVfdFreqHz + 0.05)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "f — частота ЧП для целевой скорости; жёлтым — выше 50 Гц (ослабление поля двигателя). " +
                            "Последний столбец — фактическая скорость при 50 Гц.",
                        color = TextDim, fontSize = 11.sp, lineHeight = 15.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "v = π·D·n_шп / 60000 · n_шп = n_дв · i · f = 60·(n_дв + Δn)/p · Δn = 60·50/p − n_ном",
                        color = TextDim, fontSize = 10.sp, lineHeight = 14.sp
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun WearHeader(targetSpeedMs: Double) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Text("D, мм", color = GoldDim, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.0f))
        Text(
            "n_шп,\nоб/мин", color = GoldDim, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1.15f), textAlign = TextAlign.End, lineHeight = 13.sp
        )
        Text(
            "f, Гц\n(для ${numStr(targetSpeedMs)} м/с)", color = GoldDim, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1.55f), textAlign = TextAlign.End, lineHeight = 13.sp
        )
        Text(
            "v при 50 Гц,\nм/с", color = GoldDim, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1.2f), textAlign = TextAlign.End, lineHeight = 13.sp
        )
    }
}

@Composable
private fun WearRow(row: GrindingWearRow, overVfd: Boolean) {
    val base = if (row.isCurrent) {
        Modifier.fillMaxWidth().padding(vertical = 2.dp).clip(RoundedCornerShape(6.dp))
            .background(Gold.copy(alpha = 0.14f)).border(1.dp, Gold.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
            .padding(horizontal = 4.dp, vertical = 6.dp)
    } else {
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 7.dp)
    }
    Row(base, verticalAlignment = Alignment.CenterVertically) {
        Text(
            numStr(row.diameterMm),
            color = if (row.isCurrent) GoldBright else TextPrimary,
            fontWeight = if (row.isCurrent) FontWeight.Bold else FontWeight.Normal,
            fontSize = 12.sp, modifier = Modifier.weight(1.0f)
        )
        Text(
            fmt(row.spindleRpm, 0), color = TextPrimary, fontSize = 12.sp,
            modifier = Modifier.weight(1.15f), textAlign = TextAlign.End
        )
        Text(
            fmt(row.frequencyHz, 1),
            color = if (overVfd) GoldBright else TextPrimary,
            fontWeight = if (overVfd) FontWeight.Bold else FontWeight.Normal,
            fontSize = 12.sp, modifier = Modifier.weight(1.55f), textAlign = TextAlign.End
        )
        Text(
            fmt(row.speedAt50HzMs, 2), color = TextSecond, fontSize = 12.sp,
            modifier = Modifier.weight(1.2f), textAlign = TextAlign.End
        )
    }
}
