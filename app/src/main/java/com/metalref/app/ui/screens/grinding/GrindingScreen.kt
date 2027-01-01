package com.metalref.app.ui.screens.grinding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.metalref.app.data.GrindingStore
import com.metalref.app.domain.grinding.GrindingCalculator
import com.metalref.app.domain.grinding.GrindingDriveMode
import com.metalref.app.domain.grinding.GrindingOutcome
import com.metalref.app.domain.grinding.GrindingProfile
import com.metalref.app.domain.grinding.GrindingWarning
import com.metalref.app.domain.grinding.GrindingWearRow
import com.metalref.app.domain.grinding.GrindingWearTable
import com.metalref.app.ui.components.CalcField
import com.metalref.app.ui.components.ChipButton
import com.metalref.app.ui.components.ChipGrid
import com.metalref.app.ui.components.FieldLabel
import com.metalref.app.ui.components.MetalHeader
import com.metalref.app.ui.components.PrimaryButton
import com.metalref.app.ui.components.SectionCard
import com.metalref.app.ui.components.SmallNote
import com.metalref.app.ui.theme.AccentRed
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
import java.util.Locale
import kotlinx.coroutines.delay

private data class GrindingCalcView(
    val outcome: GrindingOutcome? = null,
    val wear: GrindingWearTable? = null,
    val inputError: String? = null,
)

private fun parseNum(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()

private fun numStr(v: Double): String {
    if (v == v.toLong().toDouble()) return v.toLong().toString()
    return java.math.BigDecimal.valueOf(v).stripTrailingZeros().toPlainString()
}

private fun fmt(v: Double, dec: Int): String = String.format(Locale.US, "%.${dec}f", v)
private fun fmt0(v: Double): String = fmt(v, 0)
private fun fmt1(v: Double): String = fmt(v, 1)
private fun fmt2(v: Double): String = fmt(v, 2)
private fun fmt3(v: Double): String = fmt(v, 3)
private fun fmt4(v: Double): String = fmt(v, 4)
private fun signed(v: Double, dec: Int): String = (if (v >= 0.0) "+" else "") + fmt(v, dec)

private fun computeView(
    p: GrindingProfile,
    mode: String,
    freqInput: String,
    diameterText: String,
    frequencyText: String,
    motorRpmText: String,
    targetSpeedText: String,
    stepText: String,
    measuredRpmText: String,
): GrindingCalcView = when (mode) {
    "FREQ" -> if (freqInput == "FREQ") {
        val f = parseNum(frequencyText)
        when {
            frequencyText.isBlank() -> GrindingCalcView(inputError = "Введите частоту ЧП, Гц")
            f == null -> GrindingCalcView(inputError = "Частота ЧП: введите число (например 50)")
            else -> GrindingCalcView(outcome = GrindingCalculator.fromFrequency(p, f))
        }
    } else {
        val n = parseNum(motorRpmText)
        when {
            motorRpmText.isBlank() -> GrindingCalcView(inputError = "Введите обороты двигателя, об/мин")
            n == null -> GrindingCalcView(inputError = "Обороты двигателя: введите число")
            else -> GrindingCalcView(outcome = GrindingCalculator.fromMotorRpm(p, n))
        }
    }

    "TARGET" -> {
        val d = parseNum(diameterText)
        val v = parseNum(targetSpeedText)
        when {
            diameterText.isBlank() -> GrindingCalcView(inputError = "Введите диаметр круга D, мм")
            d == null -> GrindingCalcView(inputError = "Диаметр круга: введите число")
            targetSpeedText.isBlank() -> GrindingCalcView(inputError = "Введите целевую скорость v, м/с")
            v == null -> GrindingCalcView(inputError = "Целевая скорость: введите число")
            else -> GrindingCalcView(
                outcome = GrindingCalculator.targetFrequency(
                    p, d, v, parseNum(frequencyText)?.takeIf { it > 0.0 }
                )
            )
        }
    }

    "RPM" -> {
        val d = parseNum(diameterText)
        val n = parseNum(measuredRpmText)
        when {
            diameterText.isBlank() -> GrindingCalcView(inputError = "Введите диаметр круга D, мм")
            d == null -> GrindingCalcView(inputError = "Диаметр круга: введите число")
            measuredRpmText.isBlank() -> GrindingCalcView(inputError = "Введите измеренные обороты шпинделя, об/мин")
            n == null -> GrindingCalcView(inputError = "Обороты шпинделя: введите число")
            else -> GrindingCalcView(outcome = GrindingCalculator.fromSpindleRpm(p, n, d))
        }
    }

    "WEAR" -> {
        val step = parseNum(stepText)
        when {
            stepText.isBlank() -> GrindingCalcView(inputError = "Введите шаг по диаметру, мм")
            step == null -> GrindingCalcView(inputError = "Шаг по диаметру: введите число")
            else -> GrindingCalcView(wear = GrindingCalculator.wearTable(p, step))
        }
    }

    else -> GrindingCalcView()
}

@Composable
fun GrindingScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val initialProfiles = remember { GrindingStore.loadProfiles(ctx) }
    val initialInputs = remember { GrindingStore.loadInputs(ctx, initialProfiles) }

    var profiles by remember { mutableStateOf(initialProfiles) }
    var selectedId by rememberSaveable { mutableStateOf(initialInputs.selectedId) }
    var mode by rememberSaveable { mutableStateOf(initialInputs.mode) }
    var freqInput by rememberSaveable { mutableStateOf(initialInputs.freqInput) }
    var diameterText by rememberSaveable { mutableStateOf(initialInputs.diameterText) }
    var frequencyText by rememberSaveable { mutableStateOf(initialInputs.frequencyText) }
    var motorRpmText by rememberSaveable { mutableStateOf(initialInputs.motorRpmText) }
    var targetSpeedText by rememberSaveable { mutableStateOf(initialInputs.targetSpeedText) }
    var stepText by rememberSaveable { mutableStateOf(initialInputs.stepText) }
    var measuredRpmText by rememberSaveable { mutableStateOf(initialInputs.measuredRpmText) }

    var showHelp by rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<GrindingProfile?>(null) }
    var deleting by remember { mutableStateOf<GrindingProfile?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    val selected = profiles.firstOrNull { it.id == selectedId } ?: profiles.first()

    LaunchedEffect(message) {
        if (message != null) {
            delay(3200)
            message = null
        }
    }
    LaunchedEffect(profiles) {
        GrindingStore.saveProfiles(ctx, profiles)
    }
    LaunchedEffect(
        selectedId, mode, freqInput, diameterText, frequencyText,
        motorRpmText, targetSpeedText, stepText, measuredRpmText
    ) {
        GrindingStore.saveInputs(
            ctx,
            GrindingStore.Inputs(
                selectedId = selectedId, mode = mode, freqInput = freqInput,
                diameterText = diameterText, frequencyText = frequencyText,
                motorRpmText = motorRpmText, targetSpeedText = targetSpeedText,
                stepText = stepText, measuredRpmText = measuredRpmText,
            )
        )
    }

    fun selectProfile(p: GrindingProfile) {
        selectedId = p.id
        diameterText = numStr(p.wheelCurrentMm)
        targetSpeedText = numStr(p.targetSpeedMs)
        motorRpmText = numStr(p.motorRatedRpm)
        measuredRpmText = ""
    }

    fun saveProfile(updated: GrindingProfile) {
        val exists = profiles.any { it.id == updated.id }
        profiles = if (exists) profiles.map { if (it.id == updated.id) updated else it } else profiles + updated
        selectProfile(updated)
        editing = null
    }

    fun copyProfile(p: GrindingProfile) {
        var n = 1
        var candidate = "${p.name} (копия)"
        while (profiles.any { it.name == candidate }) {
            n++
            candidate = "${p.name} (копия $n)"
        }
        val copy = p.copy(id = "user_${System.currentTimeMillis()}", name = candidate)
        profiles = profiles + copy
        selectProfile(copy)
        message = "Создан профиль «${copy.name}»"
    }

    val view = computeView(
        selected, mode, freqInput, diameterText, frequencyText,
        motorRpmText, targetSpeedText, stepText, measuredRpmText
    )
    val inputTitle = when (mode) {
        "FREQ" -> "ЧАСТОТА ЧП → СКОРОСТЬ КРУГА"
        "TARGET" -> "ЦЕЛЕВАЯ СКОРОСТЬ → ЧАСТОТА ЧП"
        "WEAR" -> "ТАБЛИЦА ИЗНОСА КРУГА"
        else -> "ИЗМЕРЕННЫЕ ОБОРОТЫ → СКОРОСТЬ"
    }

    Column(Modifier.fillMaxSize().background(BgDeep)) {
        MetalHeader("ШЛИФОВАНИЕ", "Скорость круга и ЧП", onBack) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(BgCardAlt)
                    .border(1.dp, Gold, RoundedCornerShape(6.dp))
                    .clickable { showHelp = true }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text("?  СПРАВКА", color = GoldBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            message?.let { SmallNote(it) }

            SectionCard("СТАНОК") {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    profiles.forEach { p ->
                        ChipButton(
                            text = p.name,
                            selected = p.id == selected.id,
                            onClick = { if (p.id != selected.id) selectProfile(p) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                ProfileSummary(selected)
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ChipButton("✎ Редактировать", false, { editing = selected })
                    ChipButton("＋ Создать", false, {
                        editing = GrindingCalculator.presetProfiles()
                            .first { it.id == "preset_custom" }
                            .copy(id = "user_${System.currentTimeMillis()}", name = "Новый станок")
                    })
                    ChipButton("⧉ Копировать", false, { copyProfile(selected) })
                    ChipButton("🗑 Удалить", false, {
                        if (selected.id.startsWith("preset_")) {
                            message = "Встроенный профиль «${selected.name}» удалить нельзя — его можно изменить или скопировать."
                        } else {
                            deleting = selected
                        }
                    })
                }
            }

            SectionCard("РЕЖИМ РАСЧЁТА") {
                val modeItems = listOf(
                    "FREQ" to "1. Частота ЧП → v",
                    "TARGET" to "2. v → частота ЧП",
                    "WEAR" to "3. Таблица износа",
                    "RPM" to "4. Обороты → v",
                )
                ChipGrid(
                    items = modeItems, columns = 2,
                    label = { it.second },
                    selected = { it.first == mode },
                    onSelect = { mode = it.first }
                )
            }

            SectionCard(inputTitle) {
                when (mode) {
                    "FREQ" -> {
                        ChipGrid(
                            items = listOf("FREQ" to "Частота ЧП, Гц", "MOTOR" to "Обороты двигателя, об/мин"),
                            columns = 2,
                            label = { it.second },
                            selected = { it.first == freqInput },
                            onSelect = { freqInput = it.first }
                        )
                        Spacer(Modifier.height(10.dp))
                        if (freqInput == "FREQ") {
                            FieldLabel("Частота ЧП f, Гц")
                            CalcField(
                                value = frequencyText,
                                onValueChange = { frequencyText = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = "50",
                                numeric = true
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Обороты двигателя считаются с проскальзыванием: n_дв = 60·f/p − Δn. " +
                                    "Макс. частота ЧП по профилю: ${numStr(selected.maxVfdFreqHz)} Гц.",
                                color = TextDim, fontSize = 11.sp, lineHeight = 15.sp
                            )
                        } else {
                            FieldLabel("Обороты двигателя n_дв, об/мин")
                            CalcField(
                                value = motorRpmText,
                                onValueChange = { motorRpmText = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = "2860",
                                numeric = true
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Частота ЧП будет рассчитана обратным пересчётом по оборотам двигателя.",
                                color = TextDim, fontSize = 11.sp, lineHeight = 15.sp
                            )
                        }
                    }

                    "TARGET" -> {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EditField("Диаметр круга D, мм", diameterText, { diameterText = it }, Modifier.weight(1f))
                            EditField("Целевая скорость v, м/с", targetSpeedText, { targetSpeedText = it }, Modifier.weight(1f))
                        }
                        val dWarn = parseNum(diameterText)?.let { GrindingCalculator.diameterWearWarning(selected, it) }
                        if (dWarn != null) {
                            Spacer(Modifier.height(8.dp))
                            WarningBanner(dWarn)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Текущая частота для сравнения берётся с вкладки 1: ${frequencyText.ifBlank { "—" }} Гц.",
                            color = TextDim, fontSize = 11.sp, lineHeight = 15.sp
                        )
                    }

                    "WEAR" -> {
                        FieldLabel("Шаг по диаметру круга, мм")
                        CalcField(
                            value = stepText,
                            onValueChange = { stepText = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = "10",
                            numeric = true
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Диапазон диаметров профиля: ${numStr(selected.wheelNewMm)} → ${numStr(selected.wheelMinMm)} мм, " +
                                "текущий диаметр ${numStr(selected.wheelCurrentMm)} мм. Целевая скорость: ${numStr(selected.targetSpeedMs)} м/с.",
                            color = TextDim, fontSize = 11.sp, lineHeight = 15.sp
                        )
                    }

                    else -> {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EditField("Диаметр круга D, мм", diameterText, { diameterText = it }, Modifier.weight(1f))
                            EditField("Обороты шпинделя, об/мин", measuredRpmText, { measuredRpmText = it }, Modifier.weight(1f))
                        }
                        val dWarn = parseNum(diameterText)?.let { GrindingCalculator.diameterWearWarning(selected, it) }
                        if (dWarn != null) {
                            Spacer(Modifier.height(8.dp))
                            WarningBanner(dWarn)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Введите фактические обороты шпинделя (по тахометру). Скорость круга считается по D, " +
                                "требуемая частота ЧП — если в профиле задан привод.",
                            color = TextDim, fontSize = 11.sp, lineHeight = 15.sp
                        )
                    }
                }
            }

            if (view.inputError != null) {
                SmallNote(view.inputError, warn = true)
            }

            if (mode == "WEAR") {
                val wear = view.wear
                if (wear != null) {
                    wear.errors.forEach { SmallNote(it, warn = true) }
                    wear.warnings.forEach { WarningBanner(it) }
                    if (wear.rows.isNotEmpty()) {
                        SectionCard("ТАБЛИЦА ИЗНОСА КРУГА") {
                            Text(
                                "Обороты шпинделя и частота ЧП для целевой скорости v = ${numStr(selected.targetSpeedMs)} м/с; " +
                                    "последний столбец — скорость при 50 Гц. Текущий диаметр выделен.",
                                color = TextSecond, fontSize = 11.sp, lineHeight = 16.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            WearHeader()
                            HorizontalDivider(color = GoldDark)
                            wear.rows.forEach { row -> WearRow(row) }
                        }
                    }
                }
            } else {
                val outcome = view.outcome
                if (outcome != null) {
                    if (outcome.errors.isNotEmpty() || outcome.speedMs != null) {
                        SectionCard("РЕЗУЛЬТАТ") {
                            outcome.errors.forEach {
                                SmallNote(it, warn = true)
                                Spacer(Modifier.height(6.dp))
                            }
                            if (outcome.speedMs != null) {
                                val speedBad = outcome.warnings.any { it.severe && it.message.contains("недопустимо") }
                                MetricCard(
                                    label = "Скорость круга v",
                                    value = fmt2(outcome.speedMs),
                                    unit = "м/с",
                                    modifier = Modifier.fillMaxWidth(),
                                    highlight = true,
                                    severe = speedBad
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MetricCard(
                                        "Обороты шпинделя n_шп",
                                        outcome.spindleRpm?.let { fmt0(it) } ?: "—",
                                        "об/мин",
                                        Modifier.weight(1f)
                                    )
                                    MetricCard(
                                        "Обороты двигателя n_дв",
                                        outcome.motorRpm?.let { fmt0(it) } ?: "—",
                                        "об/мин",
                                        Modifier.weight(1f)
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MetricCard(
                                        "Частота ЧП f",
                                        outcome.frequencyHz?.let { fmt1(it) } ?: "—",
                                        "Гц",
                                        Modifier.weight(1f)
                                    )
                                    MetricCard(
                                        "От номинала",
                                        outcome.percentNominal?.let { fmt1(it) } ?: "—",
                                        "%",
                                        Modifier.weight(1f)
                                    )
                                }
                                if (mode == "TARGET" && outcome.frequencyDiffHz != null) {
                                    Spacer(Modifier.height(8.dp))
                                    val cur = parseNum(frequencyText)
                                    SmallNote(
                                        "К текущей частоте ${cur?.let { fmt1(it) } ?: "—"} Гц: " +
                                            "${signed(outcome.frequencyDiffHz, 1)} Гц. " +
                                            "Установите ЧП на ${fmt1(outcome.frequencyHz ?: 0.0)} Гц."
                                    )
                                }
                                if (mode == "RPM" && outcome.frequencyHz == null && outcome.errors.isEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    SmallNote(
                                        "Передача не задана или выбран режим «Обороты вручную» — обороты двигателя и требуемая " +
                                            "частота ЧП не рассчитываются. Укажите привод в профиле станка."
                                    )
                                }
                            }
                        }
                    }
                    if (outcome.warnings.isNotEmpty() && outcome.speedMs != null) {
                        outcome.warnings.forEach { WarningBanner(it) }
                    }
                }
            }

            Text(
                "Расчёт проскальзывания приближённый: проверяйте фактические обороты шпинделя тахометром. " +
                    "Скорость круга не должна превышать допустимую по маркировке круга и паспорту станка.",
                color = TextDim, fontSize = 11.sp, lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp)
            )
            Spacer(Modifier.height(4.dp))
        }
    }

    if (showHelp) HelpDialog(onDismiss = { showHelp = false })

    editing?.let { p ->
        ProfileEditorDialog(
            profile = p,
            isNew = profiles.none { it.id == p.id },
            onDismiss = { editing = null },
            onSave = { saveProfile(it) }
        )
    }

    deleting?.let { p ->
        Dialog(onDismissRequest = { deleting = null }) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BgCard)
                    .border(1.dp, GoldDark, RoundedCornerShape(12.dp)).padding(16.dp)
            ) {
                Text("УДАЛИТЬ ПРОФИЛЬ?", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = 1.sp)
                Spacer(Modifier.height(8.dp))
                Text("Профиль «${p.name}» будет удалён с этого устройства.", color = TextSecond, fontSize = 13.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipButton("Отмена", false, { deleting = null }, Modifier.weight(1f))
                    ChipButton("Удалить", true, {
                        val remaining = profiles.filter { it.id != p.id }
                        if (remaining.isNotEmpty()) profiles = remaining
                        deleting = null
                        if (selectedId == p.id) {
                            remaining.firstOrNull()?.let { selectProfile(it) }
                        }
                        message = "Профиль «${p.name}» удалён"
                    }, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ProfileSummary(p: GrindingProfile) {
    val ratio = GrindingCalculator.ratioOf(p)
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(BgCardAlt)
            .border(1.dp, GoldDark, RoundedCornerShape(8.dp)).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(p.name, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(
            "Круг Ø${numStr(p.wheelNewMm)} → Ø${numStr(p.wheelMinMm)} мм, сейчас Ø${numStr(p.wheelCurrentMm)} мм · " +
                "маркировка ${numStr(p.wheelMarkSpeedMs)} м/с, предел станка ${numStr(p.maxWheelSpeedMs)} м/с, цель ${numStr(p.targetSpeedMs)} м/с",
            color = TextPrimary, fontSize = 12.sp, lineHeight = 17.sp
        )
        Text(
            GrindingCalculator.ratioDescription(p, ratio),
            color = TextSecond, fontSize = 12.sp, lineHeight = 17.sp
        )
        Text(
            "Двигатель: p = ${p.polePairs} (${p.polePairs * 2}-полюсный), ${numStr(p.motorRatedRpm)} об/мин при " +
                "${numStr(p.ratedFreqHz)} Гц · ЧП ≤ ${numStr(p.maxVfdFreqHz)} Гц · шпиндель ≤ ${numStr(p.maxSpindleRpm)} об/мин",
            color = TextSecond, fontSize = 11.sp, lineHeight = 16.sp
        )
        if (p.simpleProportion) {
            Text(
                "Обороты двигателя: простая пропорция n_дв = n_ном · f / f_ном",
                color = Gold, fontSize = 11.sp, lineHeight = 16.sp
            )
        }
        GrindingCalculator.diameterWearWarning(p, p.wheelCurrentMm)?.let { w ->
            Spacer(Modifier.height(4.dp))
            WarningBanner(w)
        }
    }
}

@Composable
private fun WarningBanner(w: GrindingWarning) {
    val color = if (w.severe) AccentRed else Gold
    val textColor = if (w.severe) AccentRed else GoldBright
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.13f))
            .border(1.dp, color.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
            .padding(10.dp)
    ) {
        Text(
            (if (w.severe) "⛔ " else "⚠ ") + w.message,
            color = textColor, fontSize = 12.sp, lineHeight = 17.sp
        )
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    severe: Boolean = false,
) {
    val border = if (severe) AccentRed else if (highlight) Gold else GoldDark
    val bg = if (severe) AccentRed.copy(alpha = 0.12f) else if (highlight) Gold.copy(alpha = 0.14f) else BgCardAlt
    Column(
        modifier.clip(RoundedCornerShape(8.dp)).background(bg)
            .border(1.dp, border, RoundedCornerShape(8.dp)).padding(10.dp)
    ) {
        Text(
            label.uppercase(), color = if (severe) AccentRed else GoldDim,
            fontSize = 10.sp, letterSpacing = 0.5.sp, lineHeight = 13.sp
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                value,
                color = if (severe) AccentRed else if (highlight) GoldBright else TextPrimary,
                fontSize = if (highlight) 25.sp else 18.sp,
                fontWeight = FontWeight.Bold, lineHeight = if (highlight) 28.sp else 21.sp
            )
            if (unit.isNotEmpty()) {
                Spacer(Modifier.width(4.dp))
                Text(unit, color = TextSecond, fontSize = 11.sp, modifier = Modifier.padding(bottom = 2.dp))
            }
        }
    }
}

@Composable
private fun WearHeader() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Text("D, мм", color = GoldDim, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.0f))
        Text("n_шп, об/мин", color = GoldDim, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.35f), textAlign = TextAlign.End)
        Text("f, Гц", color = GoldDim, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.0f), textAlign = TextAlign.End)
        Text("v при 50 Гц", color = GoldDim, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.15f), textAlign = TextAlign.End)
    }
}

@Composable
private fun WearRow(row: GrindingWearRow) {
    val base = if (row.isCurrent) {
        Modifier.fillMaxWidth().padding(vertical = 2.dp).clip(RoundedCornerShape(6.dp))
            .background(Gold.copy(alpha = 0.16f)).border(1.dp, Gold, RoundedCornerShape(6.dp))
            .padding(horizontal = 4.dp, vertical = 6.dp)
    } else {
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 7.dp)
    }
    Row(base, verticalAlignment = Alignment.CenterVertically) {
        Text(
            (if (row.isCurrent) "● " else "") + numStr(row.diameterMm),
            color = if (row.isCurrent) GoldBright else TextPrimary,
            fontWeight = if (row.isCurrent) FontWeight.Bold else FontWeight.Normal,
            fontSize = 12.sp, modifier = Modifier.weight(1.0f)
        )
        Text(fmt0(row.spindleRpm), color = TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1.35f), textAlign = TextAlign.End)
        Text(fmt1(row.frequencyHz), color = GoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.0f), textAlign = TextAlign.End)
        Text(fmt2(row.speedAt50HzMs), color = TextSecond, fontSize = 12.sp, modifier = Modifier.weight(1.15f), textAlign = TextAlign.End)
    }
}

@Composable
private fun EditField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        FieldLabel(label)
        CalcField(
            value = value, onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(), numeric = true
        )
    }
}

@Composable
private fun HelpDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp)
                .clip(RoundedCornerShape(14.dp)).background(BgCard)
                .border(1.dp, GoldDark, RoundedCornerShape(14.dp)).padding(16.dp)
        ) {
            Text("КАЛЬКУЛЯТОР ШЛИФОВАНИЯ", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = 1.sp)
            Spacer(Modifier.height(4.dp))
            Text("Скорость круга и частота преобразователя частоты", color = TextSecond, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = GoldDark)
            Spacer(Modifier.height(10.dp))
            Text(
                "ОСНОВНЫЕ ФОРМУЛЫ\n" +
                    "• Окружная скорость круга: v = π·D·n_шп / 60000, где D — диаметр круга, мм; n_шп — обороты шпинделя, об/мин; v — м/с.\n" +
                    "• Обороты шпинделя для заданной скорости: n_шп = 60000·v / (π·D).\n" +
                    "• Передача: i = n_шп / n_дв. i < 1 — шпиндель медленнее двигателя (редуктор), i > 1 — ускоряющая передача, i = 1 — прямой привод.\n" +
                    "• Шкивы: i = d_дв / d_шп (диаметры ведущего и ведомого шкивов).\n" +
                    "• Многоступенчатая передача: i = i1 · i2 · …\n\n" +
                    "ДВИГАТЕЛЬ И ЧП\n" +
                    "• Синхронные обороты: n_синх = 60·f / p, где p — число пар полюсов (1 — 2-полюсный, 2 — 4-полюсный…).\n" +
                    "• Проскальзывание: Δn = 60·f_ном / p − n_ном.\n" +
                    "• Обороты от частоты: n_дв = 60·f / p − Δn.\n" +
                    "• Обратный расчёт частоты: f = (n_дв + Δn)·p / 60.\n" +
                    "• Альтернатива (переключатель «Простая пропорция»): n_дв = n_ном · f / f_ном.\n" +
                    "• Обороты шпинделя: n_шп = n_дв · i.\n\n" +
                    "РЕЖИМЫ\n" +
                    "1. Частота ЧП → скорость: по частоте или оборотам двигателя.\n" +
                    "2. Целевая скорость → частота: подбор частоты для нужной v при текущем D.\n" +
                    "3. Таблица износа: для диаметров от нового до минимального — требуемые n_шп и f, а также фактическая v при 50 Гц.\n" +
                    "4. Измеренные обороты: по тахометру — фактическая v и требуемая частота ЧП (если задана передача).\n\n" +
                    "ПРЕДУПРЕЖДЕНИЯ\n" +
                    "• v выше допустимой по маркировке круга или паспорту станка — «недопустимо» (красным).\n" +
                    "• Частота выше макс. частоты ЧП или обороты выше предела шпинделя — предупреждение (жёлтым): возможны ослабление поля двигателя и потеря момента; проверьте паспорт станка и маркировку круга.\n" +
                    "• D меньше минимального — круг изношен, заменить.\n\n" +
                    "3Г71: D 250→150 мм, i = 0,937 (n_шп ≈ 2680 при n_дв = 2860 об/мин), v ≈ 35,08 м/с при 50 Гц.\n" +
                    "3Л722: D 450→300 мм, прямой привод через муфту i = 1,0; двигатель 4-полюсный 1460 об/мин; v ≈ 34,4 м/с при 50 Гц (предел станка 34,4 м/с).\n\n" +
                    "Расчёт проскальзывания приближённый — проверяйте обороты шпинделя тахометром. Все данные хранятся только на устройстве, интернет не требуется.",
                color = TextPrimary, fontSize = 12.sp, lineHeight = 18.sp
            )
            Spacer(Modifier.height(12.dp))
            PrimaryButton("Понятно", onDismiss, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ProfileEditorDialog(
    profile: GrindingProfile,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (GrindingProfile) -> Unit,
) {
    var name by remember(profile) { mutableStateOf(profile.name) }
    var newD by remember(profile) { mutableStateOf(numStr(profile.wheelNewMm)) }
    var curD by remember(profile) { mutableStateOf(numStr(profile.wheelCurrentMm)) }
    var minD by remember(profile) { mutableStateOf(numStr(profile.wheelMinMm)) }
    var markV by remember(profile) { mutableStateOf(numStr(profile.wheelMarkSpeedMs)) }
    var maxV by remember(profile) { mutableStateOf(numStr(profile.maxWheelSpeedMs)) }
    var targetV by remember(profile) { mutableStateOf(numStr(profile.targetSpeedMs)) }
    var driveMode by remember(profile) { mutableStateOf(profile.driveMode) }
    var ratioText by remember(profile) { mutableStateOf(numStr(profile.ratio)) }
    var pulleyMotorText by remember(profile) { mutableStateOf(numStr(profile.pulleyMotorMm)) }
    var pulleySpindleText by remember(profile) { mutableStateOf(numStr(profile.pulleySpindleMm)) }
    var stages by remember(profile) { mutableStateOf(profile.stages.map { numStr(it) }) }
    var polePairsText by remember(profile) { mutableStateOf(profile.polePairs.toString()) }
    var ratedRpmText by remember(profile) { mutableStateOf(numStr(profile.motorRatedRpm)) }
    var ratedFreqText by remember(profile) { mutableStateOf(numStr(profile.ratedFreqHz)) }
    var maxVfdText by remember(profile) { mutableStateOf(numStr(profile.maxVfdFreqHz)) }
    var maxSpindleText by remember(profile) { mutableStateOf(numStr(profile.maxSpindleRpm)) }
    var simple by remember(profile) { mutableStateOf(profile.simpleProportion) }
    var errors by remember(profile) { mutableStateOf<List<String>>(emptyList()) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(14.dp)
                .clip(RoundedCornerShape(14.dp)).background(BgCard)
                .border(1.dp, GoldDark, RoundedCornerShape(14.dp)).padding(14.dp)
        ) {
            Text(
                if (isNew) "НОВЫЙ ПРОФИЛЬ СТАНКА" else "РЕДАКТИРОВАНИЕ ПРОФИЛЯ",
                color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = 1.sp
            )
            Spacer(Modifier.height(10.dp))

            FieldLabel("Название станка")
            CalcField(
                value = name, onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(), numeric = false
            )

            EditorGroup("КРУГ")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EditField("Новый D, мм", newD, { newD = it }, Modifier.weight(1f))
                EditField("Текущий D, мм", curD, { curD = it }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EditField("Минимальный D, мм", minD, { minD = it }, Modifier.weight(1f))
                EditField("v по маркировке, м/с", markV, { markV = it }, Modifier.weight(1f))
            }
            val edNewD = parseNum(newD)
            val edCurD = parseNum(curD)
            val edMinD = parseNum(minD)
            if (edNewD != null && edCurD != null && edMinD != null && edNewD > 0.0 && edCurD > 0.0 && edMinD > 0.0) {
                val dWarn = when {
                    edCurD > edNewD + 1e-9 -> GrindingWarning(
                        "Фактический диаметр ${numStr(edCurD)} мм больше нового ${numStr(edNewD)} мм — проверьте значения.", true
                    )
                    edNewD < edMinD - 1e-9 -> GrindingWarning(
                        "Новый диаметр ${numStr(edNewD)} мм меньше минимального ${numStr(edMinD)} мм — проверьте значения.", true
                    )
                    else -> GrindingCalculator.diameterWearWarning(
                        profile.copy(wheelNewMm = edNewD, wheelMinMm = edMinD), edCurD
                    )
                }
                if (dWarn != null) {
                    Spacer(Modifier.height(8.dp))
                    WarningBanner(dWarn)
                }
            }

            EditorGroup("СКОРОСТИ")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EditField("Предел станка, м/с", maxV, { maxV = it }, Modifier.weight(1f))
                EditField("Целевая v, м/с", targetV, { targetV = it }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Целевая скорость — для режимов «v → частота» и «Таблица износа».",
                color = TextDim, fontSize = 11.sp, lineHeight = 15.sp
            )

            EditorGroup("ПРИВОД ШПИНДЕЛЯ")
            ChipGrid(
                items = GrindingDriveMode.entries.toList(), columns = 2,
                label = { it.title },
                selected = { it == driveMode },
                onSelect = { driveMode = it }
            )
            Spacer(Modifier.height(8.dp))
            when (driveMode) {
                GrindingDriveMode.RATIO -> {
                    EditField("Коэффициент i = n_шп / n_дв", ratioText, { ratioText = it }, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "i < 1 — шпиндель медленнее двигателя (редуктор); i > 1 — ускоряющая передача (шпиндель быстрее двигателя); i = 1 — прямой привод.",
                        color = TextDim, fontSize = 11.sp, lineHeight = 15.sp
                    )
                }
                GrindingDriveMode.PULLEYS -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EditField("d двигателя, мм", pulleyMotorText, { pulleyMotorText = it }, Modifier.weight(1f))
                        EditField("d шпинделя, мм", pulleySpindleText, { pulleySpindleText = it }, Modifier.weight(1f))
                    }
                    val pm = parseNum(pulleyMotorText)
                    val ps = parseNum(pulleySpindleText)
                    val preview = if (pm != null && ps != null && pm > 0.0 && ps > 0.0) {
                        "i = d_дв / d_шп = ${fmt4(pm)} / ${fmt4(ps)} = ${fmt4(pm / ps)}" +
                            when {
                                pm / ps < 1.0 -> " — шпиндель медленнее двигателя"
                                pm / ps > 1.0 -> " — шпиндель быстрее двигателя"
                                else -> " — прямой привод 1:1"
                            }
                    } else "i = d_дв / d_шп (диаметры в одних единицах)"
                    Spacer(Modifier.height(4.dp))
                    Text(preview, color = Gold, fontSize = 11.sp, lineHeight = 15.sp)
                }
                GrindingDriveMode.MULTI -> {
                    stages.forEachIndexed { idx, st ->
                        Row(
                            Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            EditField(
                                "Ступень i${idx + 1}", st,
                                { value -> stages = stages.toMutableList().also { it[idx] = value } },
                                Modifier.weight(1f)
                            )
                            if (stages.size > 1) {
                                ChipButton("✕", false, {
                                    stages = stages.toMutableList().also { it.removeAt(idx) }
                                }, Modifier.padding(top = 18.dp))
                            }
                        }
                    }
                    ChipButton("＋ Добавить ступень", false, { stages = stages + "1" }, Modifier.fillMaxWidth())
                    val parsedStages = stages.map { parseNum(it) }
                    val prod = if (parsedStages.isNotEmpty() && parsedStages.all { it != null && it > 0.0 }) {
                        parsedStages.fold(1.0) { acc, v -> acc * v!! }
                    } else null
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (prod != null) "i = i1 · i2 · … = ${fmt4(prod)}" + when {
                            prod < 1.0 -> " — шпиндель медленнее двигателя"
                            prod > 1.0 -> " — ускоряющая передача"
                            else -> " — прямой привод 1:1"
                        } else "i = произведение ступеней (все значения должны быть больше 0)",
                        color = Gold, fontSize = 11.sp, lineHeight = 15.sp
                    )
                }
                GrindingDriveMode.MANUAL -> {
                    SmallNote(
                        "Режим «Обороты вручную»: передача не задаётся. Обороты шпинделя вводятся вручную на вкладке " +
                            "«4. Обороты → v»; частота ЧП в этом режиме не рассчитывается."
                    )
                }
            }

            EditorGroup("ДВИГАТЕЛЬ")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EditField("Пары полюсов p", polePairsText, { polePairsText = it }, Modifier.weight(1f))
                EditField("Номинальные об/мин", ratedRpmText, { ratedRpmText = it }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "p: 1 — 2-полюсный (3000 об/мин), 2 — 4-полюсный (1500 об/мин), 3 — 6-полюсный (1000 об/мин)… " +
                    "Номинальная частота питания — 50 Гц (или 60 Гц для импортного двигателя).",
                color = TextDim, fontSize = 11.sp, lineHeight = 15.sp
            )
            Spacer(Modifier.height(8.dp))
            EditField("Номинальная частота двигателя, Гц", ratedFreqText, { ratedFreqText = it }, Modifier.fillMaxWidth())

            EditorGroup("ОГРАНИЧЕНИЯ И РАСЧЁТ")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EditField("Макс. частота ЧП, Гц", maxVfdText, { maxVfdText = it }, Modifier.weight(1f))
                EditField("Макс. об/мин шпинделя", maxSpindleText, { maxSpindleText = it }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth().clickable { simple = !simple }.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Простая пропорция оборотов", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Вкл.: n_дв = n_ном · f / f_ном. Выкл.: с проскальзыванием n_дв = 60·f/p − Δn.",
                        color = TextDim, fontSize = 11.sp, lineHeight = 15.sp
                    )
                }
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = simple,
                    onCheckedChange = { simple = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = GoldBright,
                        checkedTrackColor = GoldDark,
                        uncheckedThumbColor = TextDim,
                        uncheckedTrackColor = BgCardAlt,
                    )
                )
            }

            if (errors.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                SmallNote(errors.joinToString("\n") { "⛔ $it" }, warn = true)
            }

            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                text = if (isNew) "СОЗДАТЬ ПРОФИЛЬ" else "СОХРАНИТЬ ПРОФИЛЬ",
                onClick = {
                    val errs = mutableListOf<String>()
                    fun numField(label: String, text: String): Double {
                        val v = parseNum(text)
                        if (v == null || !v.isFinite()) {
                            errs.add("$label: введите число")
                            return 0.0
                        }
                        return v
                    }
                    val pNew = numField("Новый диаметр круга", newD)
                    val pCur = numField("Текущий диаметр круга", curD)
                    val pMin = numField("Минимальный диаметр круга", minD)
                    val pMark = numField("Скорость по маркировке", markV)
                    val pMaxW = numField("Предел скорости станка", maxV)
                    val pTarget = numField("Целевая скорость", targetV)
                    val pRpm = numField("Номинальные обороты двигателя", ratedRpmText)
                    val pRatedF = numField("Номинальная частота двигателя", ratedFreqText)
                    val pMaxVfd = numField("Максимальная частота ЧП", maxVfdText)
                    val pMaxSp = numField("Максимальные обороты шпинделя", maxSpindleText)
                    val pPoles = polePairsText.trim().toIntOrNull()
                    if (pPoles == null) errs.add("Число пар полюсов p: введите целое число")

                    var pRatio = profile.ratio
                    var pMotorPulley = profile.pulleyMotorMm
                    var pSpindlePulley = profile.pulleySpindleMm
                    var pStages = profile.stages
                    when (driveMode) {
                        GrindingDriveMode.RATIO -> {
                            pRatio = numField("Коэффициент i", ratioText)
                        }
                        GrindingDriveMode.PULLEYS -> {
                            pMotorPulley = numField("Диаметр шкива двигателя", pulleyMotorText)
                            pSpindlePulley = numField("Диаметр шкива шпинделя", pulleySpindleText)
                            if (pMotorPulley > 0.0 && pSpindlePulley > 0.0) pRatio = pMotorPulley / pSpindlePulley
                        }
                        GrindingDriveMode.MULTI -> {
                            val parsed = mutableListOf<Double>()
                            stages.forEachIndexed { i, s ->
                                val v = parseNum(s)
                                if (v == null || !v.isFinite()) errs.add("Ступень i${i + 1}: введите число")
                                else parsed.add(v)
                            }
                            pStages = parsed
                            if (parsed.isNotEmpty() && parsed.all { it > 0.0 }) {
                                pRatio = parsed.fold(1.0) { acc, v -> acc * v }
                            }
                        }
                        GrindingDriveMode.MANUAL -> {}
                    }
                    if (errs.isNotEmpty()) {
                        errors = errs
                        return@PrimaryButton
                    }
                    val updated = profile.copy(
                        name = name.trim(),
                        wheelNewMm = pNew, wheelCurrentMm = pCur, wheelMinMm = pMin,
                        wheelMarkSpeedMs = pMark, maxWheelSpeedMs = pMaxW, targetSpeedMs = pTarget,
                        driveMode = driveMode, ratio = pRatio,
                        pulleyMotorMm = pMotorPulley, pulleySpindleMm = pSpindlePulley,
                        stages = pStages,
                        polePairs = pPoles ?: 1,
                        motorRatedRpm = pRpm, ratedFreqHz = pRatedF,
                        maxVfdFreqHz = pMaxVfd, maxSpindleRpm = pMaxSp,
                        simpleProportion = simple,
                    )
                    val validation = GrindingCalculator.validateProfile(updated)
                    if (validation.isNotEmpty()) {
                        errors = validation
                        return@PrimaryButton
                    }
                    errors = emptyList()
                    onSave(updated)
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            ChipButton("Отмена", false, onDismiss, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun EditorGroup(title: String) {
    Spacer(Modifier.height(14.dp))
    Text(title, color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
    Spacer(Modifier.height(6.dp))
    HorizontalDivider(color = GoldDark)
    Spacer(Modifier.height(8.dp))
}
