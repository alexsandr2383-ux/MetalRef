package com.metalref.app.ui.screens.inserts

import android.graphics.Paint
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.metalref.app.R
import com.metalref.app.domain.inserts.CarbideReference
import com.metalref.app.domain.inserts.InsertInfo
import com.metalref.app.domain.inserts.InsertReference
import com.metalref.app.ui.AppSettings
import com.metalref.app.ui.components.*
import com.metalref.app.ui.theme.*

private fun DrawScope.drawInsertShape(
    ins: InsertInfo, cx: Float, cy: Float, r: Float, strokeW: Float,
    rotDeg: Float = 0f, withHole: Boolean = true, fillAlpha: Float = 0.25f, outline: Color = Gold
) {
    withTransform({ rotate(rotDeg, Offset(cx, cy)) }) {
        val stroke = Stroke(width = strokeW)
        if (ins.shape == 'R') {
            drawCircle(color = outline.copy(alpha = fillAlpha), radius = r, center = Offset(cx, cy))
            drawCircle(color = outline, radius = r, center = Offset(cx, cy), style = stroke)
        } else {
            val p = Path()
            when (ins.shape) {
                'C', 'D', 'V', 'Q' -> {
                    val ang = (ins.angleDeg ?: 80).toDouble()
                    val k = if (ins.shape == 'Q') 0.62 else Math.tan(Math.toRadians(ang / 2.0))
                    val hx = r
                    val hy = (r * k).toFloat().coerceAtMost(r)
                    p.moveTo(cx - hx, cy); p.lineTo(cx, cy - hy)
                    p.lineTo(cx + hx, cy); p.lineTo(cx, cy + hy); p.close()
                }
                'A', 'L', 'K' -> {
                    val hx = r; val hy = r * 0.82f; val sh = r * 0.28f
                    p.moveTo(cx - hx + sh, cy - hy); p.lineTo(cx + hx, cy - hy)
                    p.lineTo(cx + hx - sh, cy + hy); p.lineTo(cx - hx, cy + hy); p.close()
                }
                'S' -> {
                    val q = r * 0.78f
                    p.moveTo(cx - q, cy - q); p.lineTo(cx + q, cy - q)
                    p.lineTo(cx + q, cy + q); p.lineTo(cx - q, cy + q); p.close()
                }
                'G' -> {
                    val hx = r * 0.78f; val hy = r * 0.34f
                    p.moveTo(cx - hx, cy - hy); p.lineTo(cx + hx, cy - hy)
                    p.lineTo(cx + hx, cy + hy); p.lineTo(cx - hx, cy + hy); p.close()
                }
                'T' -> {
                    for (i in 0..2) {
                        val a = Math.toRadians(-90.0 + 120.0 * i)
                        val x = cx + (r * Math.cos(a)).toFloat()
                        val y = cy + (r * Math.sin(a)).toFloat()
                        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                    }
                    p.close()
                }
                'W' -> {
                    for (i in 0..5) {
                        val a = Math.toRadians(30.0 + 60.0 * i)
                        val x = cx + (r * Math.cos(a)).toFloat()
                        val y = cy + (r * Math.sin(a)).toFloat()
                        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                    }
                    p.close()
                }
                else -> {
                    val q = r * 0.78f
                    p.moveTo(cx - q, cy - q); p.lineTo(cx + q, cy - q)
                    p.lineTo(cx + q, cy + q); p.lineTo(cx - q, cy + q); p.close()
                }
            }
            drawPath(p, color = outline.copy(alpha = fillAlpha))
            drawPath(p, color = outline, style = stroke)
        }
        if (withHole && ins.holeMm > 0 && ins.shape != 'G' && ins.shape != 'Q') {
            drawCircle(color = BgDeep, radius = r * 0.22f, center = Offset(cx, cy))
            drawCircle(color = outline, radius = r * 0.22f, center = Offset(cx, cy), style = stroke)
        }
    }
}

@Composable
private fun InsertSketch(ins: InsertInfo, sizeDp: Int = 128) {
    Canvas(
        Modifier.size(sizeDp.dp).semantics {
            contentDescription = "Схема пластины ${ins.code}: ${ins.shapeName}"
        }
    ) {
        val sw = if (sizeDp < 80) 1.5.dp.toPx() else 2.2.dp.toPx()
        drawInsertShape(ins, size.width / 2f, size.height / 2f, size.minDimension * 0.37f, sw)
    }
}

private fun DrawScope.drawLabel(text: String, x: Float, y: Float, colorInt: Int, sizePx: Float = size.minDimension * 0.06f) {
    val paint = Paint().apply {
        isAntiAlias = true
        color = colorInt
        textSize = sizePx
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    }
    drawContext.canvas.nativeCanvas.drawText(text, x, y, paint)
}

private fun leadAngleOf(ins: InsertInfo): Int {
    val code = ins.holders.firstOrNull()?.uppercase() ?: ""
    return when {
        code.contains("SS") || code.contains("SN") -> 45
        code.contains("TG") || code.contains("TF") -> 90
        code.contains("CL") -> 95
        code.contains("DJ") || code.contains("TJ") || code.contains("VJ") || code.contains("CKJ") -> 93
        code.contains("WL") || code.contains("WN") || code.contains("WK") -> 95
        else -> 90
    }
}

/** Схема расположения пластины в державке / фрезе */
@Composable
private fun HolderSketch(ins: InsertInfo) {
    Column(Modifier.fillMaxWidth()) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(BgCardAlt)
                .border(1.dp, GoldDark, RoundedCornerShape(6.dp))
                .semantics { contentDescription = "Схема державки с пластиной ${ins.code}" }
        ) {
            val w = size.width
            val h = size.height
            val goldInt = 0xFFF0B830.toInt()
            val steelInt = 0xFF58AEE8.toInt()
            val muteInt = 0xFFA08040.toInt()
            val lw = 2.2.dp.toPx()

            when {
                ins.kind == "Фрезерование" -> {
                    val cx = w * 0.42f
                    val cy = h * 0.56f
                    val bodyR = h * 0.30f
                    drawCircle(color = SteelBlue.copy(alpha = 0.22f), radius = bodyR, center = Offset(cx, cy))
                    drawCircle(color = SteelBlue, radius = bodyR, center = Offset(cx, cy), style = Stroke(width = lw))
                    drawCircle(color = SteelBlue, radius = bodyR * 0.20f, center = Offset(cx, cy), style = Stroke(width = lw))
                    for (i in 0..3) {
                        val deg = 45.0 + 90.0 * i
                        val a = Math.toRadians(deg)
                        val px = cx + (bodyR * 0.92 * Math.cos(a)).toFloat()
                        val py = cy + (bodyR * 0.92 * Math.sin(a)).toFloat()
                        drawInsertShape(ins, px, py, h * 0.10f, lw * 0.7f,
                            rotDeg = deg.toFloat(), withHole = true, fillAlpha = 0.35f, outline = SteelBlue)
                        drawInsertShape(ins, px, py, h * 0.082f, lw * 0.7f,
                            rotDeg = deg.toFloat(), withHole = true, fillAlpha = 0.35f)
                    }
                    val a0 = Math.toRadians(45.0)
                    val px = cx + (bodyR * 0.92 * Math.cos(a0)).toFloat()
                    val py = cy + (bodyR * 0.92 * Math.sin(a0)).toFloat()
                    drawLine(Gold, Offset(px, py), Offset(w * 0.68f, h * 0.16f), strokeWidth = 1.5.dp.toPx())
                    drawLabel("пластина в гнезде", w * 0.68f, h * 0.14f, goldInt)
                    drawLabel("корпус фрезы", w * 0.06f, h * 0.92f, steelInt)
                    drawLabel("винт", cx - 8f, cy + 4f, muteInt, h * 0.045f)
                }
                ins.kind == "Канавки" || ins.kind == "Резьба" -> {
                    val p = Path().apply {
                        moveTo(w * 0.04f, h * 0.50f)
                        lineTo(w * 0.60f, h * 0.50f)
                        lineTo(w * 0.78f, h * 0.40f)
                        lineTo(w * 0.84f, h * 0.46f)
                        lineTo(w * 0.78f, h * 0.66f)
                        lineTo(w * 0.04f, h * 0.66f)
                        close()
                    }
                    drawPath(p, color = SteelBlue.copy(alpha = 0.22f))
                    drawPath(p, color = SteelBlue, style = Stroke(width = lw))
                    val px = w * 0.82f
                    val py = h * 0.36f
                    drawInsertShape(ins, px, py, h * 0.14f, lw, rotDeg = 0f, withHole = false, fillAlpha = 0.35f, outline = SteelBlue)
                    drawInsertShape(ins, px, py, h * 0.11f, lw, rotDeg = 0f, withHole = false)
                    drawLine(Gold, Offset(px, py), Offset(w * 0.74f, h * 0.14f), strokeWidth = 1.5.dp.toPx())
                    drawLabel("пластина", w * 0.70f, h * 0.12f, goldInt)
                    drawLabel("державка", w * 0.08f, h * 0.45f, steelInt)
                }
                ins.kind == "Сверление" -> {
                    val p = Path().apply {
                        moveTo(w * 0.06f, h * 0.40f)
                        lineTo(w * 0.62f, h * 0.40f)
                        lineTo(w * 0.76f, h * 0.30f)
                        lineTo(w * 0.76f, h * 0.72f)
                        lineTo(w * 0.62f, h * 0.64f)
                        lineTo(w * 0.06f, h * 0.64f)
                        close()
                    }
                    drawPath(p, color = SteelBlue.copy(alpha = 0.22f))
                    drawPath(p, color = SteelBlue, style = Stroke(width = lw))
                    drawInsertShape(ins, w * 0.76f, h * 0.30f, h * 0.09f, lw * 0.8f, rotDeg = 20f, withHole = false, fillAlpha = 0.4f, outline = SteelBlue)
                    drawInsertShape(ins, w * 0.76f, h * 0.30f, h * 0.075f, lw * 0.8f, rotDeg = 20f, withHole = false)
                    drawInsertShape(ins, w * 0.76f, h * 0.72f, h * 0.09f, lw * 0.8f, rotDeg = 20f, withHole = false, fillAlpha = 0.4f, outline = SteelBlue)
                    drawInsertShape(ins, w * 0.76f, h * 0.72f, h * 0.075f, lw * 0.8f, rotDeg = 20f, withHole = false)
                    drawLine(Gold, Offset(w * 0.76f, h * 0.30f), Offset(w * 0.66f, h * 0.12f), strokeWidth = 1.5.dp.toPx())
                    drawLabel("пластины", w * 0.62f, h * 0.10f, goldInt)
                    drawLabel("корпус сверла", w * 0.08f, h * 0.35f, steelInt)
                }
                else -> {
                    val lead = leadAngleOf(ins)
                    val p = Path().apply {
                        moveTo(w * 0.05f, h * 0.56f)
                        lineTo(w * 0.52f, h * 0.56f)
                        lineTo(w * 0.78f, h * 0.22f)
                        lineTo(w * 0.90f, h * 0.28f)
                        lineTo(w * 0.76f, h * 0.62f)
                        lineTo(w * 0.68f, h * 0.82f)
                        lineTo(w * 0.05f, h * 0.82f)
                        close()
                    }
                    drawPath(p, color = SteelBlue.copy(alpha = 0.22f))
                    drawPath(p, color = SteelBlue, style = Stroke(width = lw))
                    val px = w * 0.80f
                    val py = h * 0.31f
                    val rot = (lead - 90).toFloat()
                    drawInsertShape(ins, px + 2f, py + 3f, h * 0.155f, lw,
                        rotDeg = rot, withHole = false, fillAlpha = 0.45f, outline = SteelBlue)
                    drawInsertShape(ins, px, py, h * 0.135f, lw, rotDeg = rot, withHole = true)
                    drawLine(SteelBlue, Offset(px - w * 0.10f, py + h * 0.13f), Offset(px - w * 0.01f, py + h * 0.03f), strokeWidth = 4.dp.toPx())
                    drawCircle(color = Gold, radius = h * 0.022f, center = Offset(px, py))
                    drawLine(Gold, Offset(px, py), Offset(w * 0.70f, h * 0.10f), strokeWidth = 1.5.dp.toPx())
                    drawLabel("пластина", w * 0.64f, h * 0.10f, goldInt)
                    drawLine(Color(0xFFA08040), Offset(px, py), Offset(w * 0.94f, h * 0.62f), strokeWidth = 1.2.dp.toPx())
                    drawLabel("гнездо", w * 0.84f, h * 0.74f, muteInt)
                    drawLabel("державка", w * 0.10f, h * 0.52f, steelInt)
                    drawLabel("врезание ${lead}°", w * 0.10f, h * 0.94f, muteInt, h * 0.05f)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("▬ державка / корпус", color = SteelBlue, fontSize = 11.sp)
            Spacer(Modifier.width(12.dp))
            Text("◆ пластина", color = Gold, fontSize = 11.sp)
            Spacer(Modifier.width(12.dp))
            Text("схема условная", color = TextDim, fontSize = 11.sp)
        }
    }
}

@Composable
private fun InsertRow(
    ins: InsertInfo,
    expanded: Boolean,
    query: String,
    onToggle: () -> Unit,
    titleOverride: String? = null,
    subtitleOverride: String? = null,
) {
    val uriHandler = LocalUriHandler.current
    var tab by remember(ins.code) { mutableStateOf(0) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BgCard)
            .border(1.dp, if (expanded) Gold else GoldDark, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InsertSketch(ins, sizeDp = 54)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(titleOverride ?: ins.code, color = GoldBright,
                    fontSize = if (titleOverride != null) 20.sp else 17.sp, fontWeight = FontWeight.Bold)
                Text(subtitleOverride ?: "${ins.kind} · ${ins.shapeName}", color = TextDim,
                    fontSize = 11.sp, lineHeight = 15.sp)
            }
            Text(if (expanded) "▾" else "▸", color = Gold, fontSize = 18.sp)
        }

        if (expanded) {
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = GoldDark)
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Размеры", "Схема", "Державки").forEachIndexed { i, title ->
                    ChipButton(title, tab == i, { tab = i }, Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(10.dp))

            when (tab) {
                0 -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InsertSketch(ins, sizeDp = 110)
                        Column(Modifier.weight(1f)) {
                            GeoRow("Форма", "${ins.shape} — ${ins.shapeName}")
                            GeoRow("IC / размер", "${ins.icMm} мм")
                            GeoRow("Толщина", "${ins.thicknessMm} мм")
                            GeoRow("Отверстие", if (ins.holeMm > 0) "⌀${ins.holeMm} мм" else "без отверстия")
                            GeoRow("Радиус", "R${ins.noseRadiusMm} мм")
                            GeoRow("Задний угол", "${ins.clearanceCode} = ${ins.clearanceDeg}°")
                            GeoRow("Точность", "${ins.toleranceCode} · код ${ins.sizeCode}")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    SectionTitle("📝  НАЗНАЧЕНИЕ")
                    Text(ins.description, color = TextSecond, fontSize = 13.sp, lineHeight = 19.sp)
                    Spacer(Modifier.height(10.dp))
                    SectionTitle("🏷  СПЛАВ И РЕЖИМЫ (СПРАВОЧНО)")
                    val isNonFerrous = ins.code.contains("GT") || ins.code.contains("SEHT")
                    Text(
                        if (isNonFerrous) "ISO 513: группа N — алюминий и цветные сплавы (полированная пластина)."
                        else "ISO 513: группы P / M / K — сталь, нержавеющая сталь, чугун (выбор марки сплава — по каталогу).",
                        color = TextPrimary, fontSize = 13.sp, lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    val vcRef = when (ins.kind) {
                        "Точение" -> "Vc ≈ 120–220 м/мин, s ≈ 0.15–0.4 мм/об (твёрдый сплав)"
                        "Фрезерование" -> "Vc ≈ 150–300 м/мин, sz ≈ 0.1–0.25 мм/зуб"
                        "Канавки" -> "Vc ≈ 80–140 м/мин, подача 0.05–0.15 мм/об"
                        "Резьба" -> "Vc ≈ 60–120 м/мин, 6–12 проходов"
                        else -> "Vc ≈ 80–150 м/мин, подача 0.08–0.2 мм/об"
                    }
                    Text(vcRef + ". Ориентировочно — уточняйте по каталогу производителя и паспорту станка.",
                        color = TextSecond, fontSize = 12.sp, lineHeight = 17.sp)
                }
                1 -> {
                    SectionTitle(
                        when (ins.kind) {
                            "Фрезерование" -> "🛠  СХЕМА ФРЕЗЫ С ПЛАСТИНОЙ"
                            "Канавки", "Резьба" -> "🛠  СХЕМА ДЕРЖАВКИ С ПЛАСТИНОЙ"
                            "Сверление" -> "🛠  СХЕМА СВЕРЛА С ПЛАСТИНАМИ"
                            else -> "🛠  СХЕМА РЕЗЦА С ПЛАСТИНОЙ"
                        }
                    )
                    HolderSketch(ins)
                    Spacer(Modifier.height(8.dp))
                    Text(ins.description, color = TextSecond, fontSize = 13.sp, lineHeight = 19.sp)
                }
                else -> {
                    SectionTitle("🔧  ПОДХОДЯЩИЕ ДЕРЖАВКИ / ФРЕЗЫ (${ins.holders.size})")
                    ins.holders.forEach { h ->
                        val hl = query.isNotBlank() && h.lowercase().contains(query.trim().lowercase())
                        Text(
                            "•  $h",
                            color = if (hl) GoldBright else TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = if (hl) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    SmallNote("Соответствие державок ориентировочное: сверяйте размерный код пластины (${ins.sizeCode}) с маркировкой державки или каталогом производителя.\nДля точных чертежей и изображений откройте каталог производителя:")
                    Spacer(Modifier.height(6.dp))
                    InsertReference.CATALOGS.forEach { (name, url) ->
                        Text(
                            "📖 $name — каталог",
                            color = SteelBlue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { runCatching { uriHandler.openUri(url) } }
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            val insShare = {
                "${ins.code} · ${ins.shapeName}\nIC ${ins.icMm} мм · толщина ${ins.thicknessMm} мм · R${ins.noseRadiusMm} мм\n${ins.description}"
            }
            SaveToFavoritesButton(
                type = "Пластина",
                textProvider = { insShare() },
                labelProvider = { ins.code }
            )
            Spacer(Modifier.height(6.dp))
            ShareButton({ insShare() }, Modifier.fillMaxWidth(), subject = "MetalRef — пластина ${ins.code}")
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp, modifier = Modifier.padding(bottom = 4.dp))
}

@Composable
private fun GeoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
        Text(label, color = TextDim, fontSize = 12.sp, modifier = Modifier.weight(0.9f))
        Spacer(Modifier.width(8.dp))
        Text(value, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1.3f))
    }
}

private fun pluralVariants(n: Int): String {
    val m10 = n % 10
    val m100 = n % 100
    return when {
        m10 == 1 && m100 != 11 -> "$n вариант"
        m10 in 2..4 && m100 !in 12..14 -> "$n варианта"
        else -> "$n вариантов"
    }
}

private fun kindLabel(kind: String): String = when (kind) {
    "Фрезерование" -> "Фрезеровка"
    "Канавки" -> "Отрезка"
    else -> kind
}

private fun kindTitle(kind: String): String = if (kind == "Канавки") "Отрезка и канавки" else kind

private fun seriesInserts(series: String): List<InsertInfo> =
    InsertReference.INSERTS.filter { InsertReference.seriesOf(it.code) == series }

@Composable
private fun SeriesCard(
    series: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val variants = remember(series) { seriesInserts(series) }
    val rep = variants.firstOrNull()
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(BgCard)
            .border(1.dp, GoldDark, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (rep != null) {
            InsertSketch(rep, sizeDp = 54)
            Spacer(Modifier.height(6.dp))
            Text(series, color = GoldBright, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(rep.shapeName, color = TextDim, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(pluralVariants(variants.size), color = TextSecond, fontSize = 11.sp)
        }
    }
}

@Composable
fun InsertsScreen(navController: NavController) {
    var query by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf("Все") }
    var openSeries by rememberSaveable { mutableStateOf<String?>(null) }
    var expandedCode by rememberSaveable { mutableStateOf<String?>(null) }
    var refOpen by rememberSaveable { mutableStateOf(false) }
    var refTab by rememberSaveable { mutableIntStateOf(0) }
    var refQuery by rememberSaveable { mutableStateOf("") }
    val filtered = remember(query, kind) { InsertReference.search(query, kind) }
    val decoded = remember(query, filtered) {
        if (filtered.isEmpty() && query.isNotBlank()) InsertReference.decode(query) else null
    }
    val large = AppSettings.textScale > 1.15f
    val seriesCount = remember(filtered) { filtered.map { InsertReference.seriesOf(it.code) }.distinct().size }
    val sections = remember(filtered) {
        InsertReference.KINDS.filter { it != "Все" }.mapNotNull { k ->
            val list = filtered.filter { it.kind.equals(k, ignoreCase = true) }
            if (list.isEmpty()) null else {
                val names = list.map { InsertReference.seriesOf(it.code) }.distinct()
                    .sortedWith(compareBy({ InsertReference.seriesOrder(it) }, { it }))
                k to names
            }
        }
    }

    BackHandler(enabled = refOpen || openSeries != null) {
        if (refOpen) refOpen = false
        else {
            openSeries = null
            expandedCode = null
        }
    }

    Column(Modifier.fillMaxSize().background(BgDeep)) {
        val series = openSeries
        if (refOpen) {
            InsertsReferenceContent(
                query = refQuery,
                onQuery = { refQuery = it },
                tab = refTab,
                onTab = { refTab = it; refQuery = "" },
                onBack = { refOpen = false }
            )
        } else if (series == null) {
            MetalHeader("ПЛАСТИНЫ", "ISO 1832 / ГОСТ 19042", { navController.popBackStack() })
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChipButton(
                    text = "📖  СПРАВКА: СПЛАВЫ И СТРУЖКОЛОМЫ",
                    selected = false,
                    onClick = { refOpen = true },
                    modifier = Modifier.fillMaxWidth()
                )
                SectionCard("🔍  ПОИСК") {
                    CalcField(
                        value = query,
                        onValueChange = { query = it; expandedCode = null },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = "Марка, размер, державка…"
                    )
                    Spacer(Modifier.height(10.dp))
                    ChipGrid(
                        items = InsertReference.KINDS,
                        columns = if (large) 2 else 3,
                        label = { kindLabel(it) },
                        selected = { kind == it },
                        onSelect = { kind = it; expandedCode = null }
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (query.isBlank()) "Марок: $seriesCount · пластин: ${filtered.size}"
                        else "По запросу «$query»: марок $seriesCount · пластин ${filtered.size}",
                        color = TextDim, fontSize = 12.sp
                    )
                }

                if (filtered.isEmpty() && decoded == null) {
                    SmallNote("Ничего не найдено. Проверьте марку или державку: CNMG, WNMG, DCMT, KNUX, MGMN, PCLNR, BAP 400R.", warn = true)
                }

                sections.forEach { (kindKey, seriesList) ->
                    Text(
                        "${kindTitle(kindKey)} · ${seriesList.size}",
                        color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        seriesList.chunked(2).forEach { row ->
                            Row(
                                Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { name ->
                                    SeriesCard(
                                        series = name,
                                        onClick = { openSeries = name; expandedCode = null },
                                        modifier = Modifier.weight(1f).fillMaxHeight()
                                    )
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (decoded != null) {
                    SectionCard("📋  РАСШИФРОВКА КОДА «${query.uppercase()}»") {
                        decoded.forEach { line ->
                            Text("•  $line", color = TextPrimary, fontSize = 14.sp, lineHeight = 21.sp,
                                modifier = Modifier.padding(vertical = 2.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        SmallNote("Произвольный код расшифрован по ISO 1832: 1) форма, 2) задний угол, 3) допуск, 4) отверстие/стружколом; далее 2 цифры — размер, 2 — толщина, 2 — радиус.")
                    }
                }

                if (query.isBlank() && kind == "Все") {
                    SmallNote("Пластины сгруппированы по буквенной марке: CNMG, WNMG, DCMT, KNUX, MGMN… Нажмите на марку — откроется список размеров (120408, 120412 и т.д.). Внутри размера — вкладки «Размеры», «Схема», «Державки».")
                }
            }
        } else {
            val variants = remember(series) { seriesInserts(series) }
            val rep = variants.firstOrNull()
            MetalHeader(
                series,
                rep?.let { "${it.shapeName} · ${pluralVariants(variants.size)}" } ?: "",
                { openSeries = null; expandedCode = null }
            )
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (rep != null) {
                    SectionCard("📐  ${series} · ${rep.shapeName}") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            InsertSketch(rep, sizeDp = 88)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                GeoRow("Форма", "${rep.shape} — ${rep.shapeName}")
                                GeoRow("Задний угол", "${rep.clearanceCode} = ${rep.clearanceDeg}°")
                                GeoRow("Точность", rep.toleranceCode.toString())
                                GeoRow("Вариантов", variants.size.toString())
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        SmallNote("Марка $series: выберите размер ниже, чтобы открыть геометрию, схему и подходящие державки.")
                    }
                }
                variants.forEach { ins ->
                    val sizeLabel = ins.code.removePrefix(series).trim().ifEmpty { ins.code }
                    InsertRow(
                        ins = ins,
                        expanded = expandedCode == ins.code,
                        query = query,
                        onToggle = { expandedCode = if (expandedCode == ins.code) null else ins.code },
                        titleOverride = sizeLabel,
                        subtitleOverride = "${ins.code} · R${ins.noseRadiusMm} · ${ins.icMm}×${ins.thicknessMm} мм"
                    )
                }
            }
        }
    }
}

@Composable
private fun InsertsReferenceContent(
    query: String,
    onQuery: (String) -> Unit,
    tab: Int,
    onTab: (Int) -> Unit,
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        MetalHeader("СПРАВОЧНИК", "Твёрдые сплавы и стружколомы", onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ChipGrid(
                items = listOf(0 to "Сплавы", 1 to "Стружколомы"),
                columns = 2,
                label = { it.second },
                selected = { tab == it.first },
                onSelect = { onTab(it.first) }
            )
            SectionCard("🔍  ПОИСК") {
                CalcField(
                    value = query,
                    onValueChange = onQuery,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = if (tab == 0) "ВК8, Т15К6, P, чугун…" else "G, T, чистовая, алюминий…"
                )
                Spacer(Modifier.height(8.dp))
                val q = query.trim()
                Text(
                    if (q.isEmpty()) {
                        if (tab == 0) "Введите группу ISO 513, марку ГОСТ или материал"
                        else "Введите задачу, материал или обозначение стружколома"
                    } else "Поиск: «$q»",
                    color = TextDim, fontSize = 12.sp
                )
            }
            val uriHandler = LocalUriHandler.current
            if (tab == 0) {
                ReferencePhoto(
                    resId = R.drawable.photo_inserts_cateb,
                    caption = "Твёрдосплавные пластины разных форм и марок",
                    credit = "Фото: Mauro Cateb · Wikimedia Commons · CC BY-SA 4.0",
                    url = "https://commons.wikimedia.org/wiki/File:Tungsten_carbide_inserts.jpg"
                )
            } else {
                ReferencePhoto(
                    resId = R.drawable.photo_inserts_sevela,
                    caption = "Сменные пластины: отверстия, стружколомы, вершины",
                    credit = "Фото: Sevela.p · Wikimedia Commons · CC BY-SA 3.0",
                    url = "https://commons.wikimedia.org/wiki/File:Cutting_inserts_(4).jpg"
                )
            }

            if (tab == 0) {
                val iso = remember(query) { CarbideReference.searchIso(query) }
                val gost = remember(query) { CarbideReference.searchGost(query) }
                if (iso.isEmpty() && gost.isEmpty()) {
                    SmallNote("Ничего не найдено. Примеры: P, M, K, N, S, H, ВК8, Т15К6, чугун, нержавеющая, алюминий.", warn = true)
                }
                if (iso.isNotEmpty()) {
                    Text(
                        "ISO 513 · ГРУППЫ ПРИМЕНЕНИЯ (${iso.size})",
                        color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    iso.forEach { IsoGroupCard(it) }
                }
                if (gost.isNotEmpty()) {
                    Text(
                        "ГОСТ 3882-74 · МАРКИ СПЛАВОВ (${gost.size})",
                        color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    gost.forEach { GostGradeCard(it) }
                }
                if (query.isBlank()) {
                    SmallNote("ISO 513 делит твёрдые сплавы по обрабатываемому материалу: P — стали, M — нержавеющие и жаропрочные, K — чугуны, N — цветные сплавы, S — титан и жаропрочные, H — закалённые стали. Цвет и буква на упаковке пластин помогают быстро выбрать группу.")
                }
            } else {
                val fix = remember(query) { CarbideReference.searchFixings(query) }
                val cb = remember(query) { CarbideReference.searchChipbreakers(query) }
                if (fix.isEmpty() && cb.isEmpty()) {
                    SmallNote("Ничего не найдено. Примеры: G, T, X (4-я буква ISO), чистовая, черновая, алюминий, нержавеющая, отрезка.", warn = true)
                }
                if (cb.isNotEmpty()) {
                    Text(
                        "СТРУЖКОЛОМЫ ПО ЗАДАЧАМ (${cb.size})",
                        color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    cb.forEach { ChipbreakerCard(it) }
                }
                if (fix.isNotEmpty()) {
                    Text(
                        "4-Я БУКВА ISO 1832 · ОТВЕРСТИЕ И СТРУЖКОЛОМ (${fix.size})",
                        color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    fix.forEach { FixingRow(it) }
                }
                if (query.isBlank()) {
                    SmallNote("Типовые обозначения стружколомов у производителей различаются (-PF, -PM, -PR, -MM и т.п.): смотрите расшифровку в каталоге. В коде ISO 1832 4-я буква (M, G, T, X…) указывает отверстие и наличие стружколома.")
                }
            }
        }
    }
}

@Composable
private fun IsoGroupCard(g: CarbideReference.IsoGroup) {
    val base = Color(g.color)
    val letterColor = if (ThemeManager.palette.isDark) base
    else Color(base.red * 0.72f, base.green * 0.72f, base.blue * 0.72f, 1f)
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(BgCard).border(1.dp, GoldDark, RoundedCornerShape(10.dp)).padding(12.dp)
    ) {
        Box(
            Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                .background(base.copy(alpha = 0.20f)).border(1.dp, base.copy(alpha = 0.8f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) { Text(g.code, color = letterColor, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("${g.code} — ${g.title}", color = GoldBright, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(g.materials, color = TextPrimary, fontSize = 13.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(2.dp))
            Text(g.composition, color = TextSecond, fontSize = 12.sp, lineHeight = 17.sp)
            Text(g.cuttingData, color = TextSecond, fontSize = 12.sp, lineHeight = 17.sp)
            Text(g.notes, color = TextDim, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun GostGradeCard(g: CarbideReference.GostGrade) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(BgCard).border(1.dp, GoldDark, RoundedCornerShape(10.dp)).padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(g.mark, color = GoldBright, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(g.family, color = TextDim, fontSize = 11.sp, textAlign = TextAlign.End)
        }
        Spacer(Modifier.height(4.dp))
        Text(g.composition, color = TextSecond, fontSize = 12.sp, lineHeight = 17.sp)
        Spacer(Modifier.height(3.dp))
        Text(g.application, color = TextPrimary, fontSize = 13.sp, lineHeight = 18.sp)
        Spacer(Modifier.height(2.dp))
        Text(g.notes, color = TextDim, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun ChipbreakerCard(cb: CarbideReference.Chipbreaker) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(BgCard).border(1.dp, GoldDark, RoundedCornerShape(10.dp)).padding(12.dp)
    ) {
        Text(cb.code, color = GoldBright, fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 20.sp)
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier.clip(RoundedCornerShape(20.dp)).background(SteelBlue.copy(alpha = 0.16f))
                .border(1.dp, SteelBlue.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) { Text(cb.task, color = SteelBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
        if (cb.title.isNotBlank() && cb.title != cb.task) {
            Spacer(Modifier.height(4.dp))
            Text(cb.title, color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(5.dp))
        Text(cb.description, color = TextPrimary, fontSize = 13.sp, lineHeight = 18.sp)
        Spacer(Modifier.height(3.dp))
        Text("Материалы: ${cb.materials}", color = TextSecond, fontSize = 12.sp, lineHeight = 17.sp)
        Text("Подача: ${cb.feed} · глубина: ${cb.depth}", color = TextSecond, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun ReferencePhoto(resId: Int, caption: String, credit: String, url: String) {
    val uriHandler = LocalUriHandler.current
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(BgCard).border(1.dp, GoldDark, RoundedCornerShape(10.dp)).padding(10.dp)
    ) {
        Image(
            painter = painterResource(resId),
            contentDescription = caption,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(150.dp)
                .clip(RoundedCornerShape(8.dp)).border(1.dp, GoldDark, RoundedCornerShape(8.dp))
        )
        Spacer(Modifier.height(5.dp))
        Text(caption, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(
            credit + " · открыть источник",
            color = SteelBlue, fontSize = 10.sp, lineHeight = 14.sp,
            modifier = Modifier.clickable { runCatching { uriHandler.openUri(url) } }
        )
    }
}

@Composable
private fun FixingRow(f: CarbideReference.Fixing) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
            .background(BgCard).border(1.dp, GoldDark, RoundedCornerShape(8.dp)).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(7.dp)).background(BgCardAlt)
                .border(1.dp, GoldDark, RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center
        ) { Text(f.code.toString(), color = GoldBright, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("${f.hole} · ${f.chipbreaker}", color = TextPrimary, fontSize = 13.sp,
                fontWeight = FontWeight.Bold, lineHeight = 18.sp)
            Text(f.description, color = TextSecond, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}
