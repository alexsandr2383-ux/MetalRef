package com.metalref.app.ui.screens.home

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import com.metalref.app.ui.AppLinks
import com.metalref.app.ui.AppSettings
import com.metalref.app.ui.components.*
import com.metalref.app.BuildConfig
import com.metalref.app.ui.navigation.Screen
import com.metalref.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.floor
import kotlin.math.roundToInt

private data class MenuItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String,
    val accent: Color,
)

private val ALL_ITEMS = listOf(
    MenuItem("Резьбы", "М, UNC, UNF, G, Tr", Icons.Default.Settings, Screen.ThreadCalc.route, Color(0xFFD4A020)),
    MenuItem("Делительная головка", "УДГ 1:40", Icons.Default.Explore, Screen.DividingHead.route, Color(0xFF60A040)),
    MenuItem("Допуски", "ISO 286", Icons.Default.Tune, Screen.Tolerances.route, SteelBlue),
    MenuItem("Режимы резания", "Точение, фрезеровка", Icons.Default.Speed, Screen.Cutting.route, Color(0xFF60A040)),
    MenuItem("Пластины", "ISO 1832", Icons.Default.Layers, Screen.Inserts.route, Color(0xFFCC6020)),
    MenuItem("Вес проката", "Профили", Icons.Default.Scale, Screen.Weight.route, Color(0xFFD4A020)),
    MenuItem("Марки сталей", "ГОСТ ↔ DIN ↔ AISI", Icons.Default.Inventory, Screen.Steels.route, SteelBlue),
    MenuItem("Конвертер", "Единицы", Icons.Default.SwapHoriz, Screen.Converter.route, Color(0xFF60A040)),
    MenuItem("Шлифование", "Круг и частота ЧП", GrindingIcon, Screen.Grinding.route, Color(0xFFCE7A30)),
    MenuItem("Избранное", "Сохранённое", Icons.Default.Star, Screen.Favorites.route, Color(0xFFCC2000)),
    MenuItem("Связь и отзывы", "Группа MAX", Icons.Default.Email, Screen.Feedback.route, Color(0xFF58AEE8)),
    MenuItem("Поиск", "По всему справочнику", Icons.Default.Search, Screen.Search.route, Color(0xFF58AEE8))
)

private sealed class HomeCell {
    data class App(val item: MenuItem) : HomeCell()
    data class Folder(val id: String, val name: String, val routes: List<String>) : HomeCell()
}

private data class HiddenTab(val item: MenuItem, val folderName: String?)

/** Акцентный цвет иконки следует текущей теме для разделов с тематическим акцентом. */
private val MenuItem.accentColor: Color
    @Composable get() = when (route) {
        Screen.ThreadCalc.route, Screen.Weight.route -> Gold
        Screen.Favorites.route -> AccentRed
        else -> accent
    }

private fun defaultSlots(): List<HomeCell?> =
    ALL_ITEMS.map { HomeCell.App(it) } + listOf(null, null, null)

private fun encodeSlots(slots: List<HomeCell?>): String {
    val arr = JSONArray()
    slots.forEach { c ->
        val o = JSONObject()
        when (c) {
            null -> o.put("t", "e")
            is HomeCell.App -> { o.put("t", "a"); o.put("r", c.item.route) }
            is HomeCell.Folder -> {
                o.put("t", "f"); o.put("id", c.id); o.put("n", c.name)
                val rs = JSONArray(); c.routes.forEach { rs.put(it) }; o.put("rs", rs)
            }
        }
        arr.put(o)
    }
    return arr.toString()
}

private fun decodeSlots(raw: String?): List<HomeCell?> {
    if (raw.isNullOrBlank()) return defaultSlots()
    return try {
        val arr = JSONArray(raw)
        val out = mutableListOf<HomeCell?>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            when (o.optString("t")) {
                "a" -> {
                    val route = o.optString("r")
                    val item = ALL_ITEMS.firstOrNull { it.route == route }
                    out.add(item?.let { HomeCell.App(it) })
                }
                "f" -> {
                    val rs = mutableListOf<String>()
                    val ja = o.optJSONArray("rs") ?: JSONArray()
                    for (j in 0 until ja.length()) rs.add(ja.getString(j))
                    out.add(HomeCell.Folder(o.optString("id"), o.optString("n"), rs))
                }
                else -> out.add(null)
            }
        }
        out
    } catch (e: Exception) {
        defaultSlots()
    }
}

private fun nextGroupNumber(slots: List<HomeCell?>): Int {
    var max = 0
    slots.filterIsInstance<HomeCell.Folder>().forEach { f ->
        Regex("(\\d+)$").find(f.name)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { if (it > max) max = it }
    }
    return max + 1
}

private fun itemByRoute(route: String): MenuItem? = ALL_ITEMS.firstOrNull { it.route == route }

@Composable
fun HomeScreen(navController: NavController) {
    val ctx = LocalContext.current
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val iconScale = AppSettings.iconScale
    val textScale = AppSettings.textScale
    val prefs: SharedPreferences = remember { ctx.getSharedPreferences("metalref_home", Context.MODE_PRIVATE) }
    val initialSlots = remember {
        val savedLayout = prefs.getString("layout_v2", null)
        val decoded = if (savedLayout.isNullOrBlank()) defaultSlots() else decodeSlots(savedLayout)
        val list = decoded.toMutableList()
        // Один раздел может находиться только в одном месте: убираем дубли
        val seen = mutableSetOf<String>()
        for (i in list.indices) {
            when (val c = list[i]) {
                is HomeCell.App -> if (!seen.add(c.item.route)) list[i] = null
                is HomeCell.Folder -> {
                    val kept = c.routes.filter { route -> itemByRoute(route) != null && seen.add(route) }
                    if (kept.size != c.routes.size) list[i] = c.copy(routes = kept)
                }
                null -> {}
            }
        }
        // Новые разделы после обновления приложения добавляем один раз;
        // намеренно скрытые и лежащие в папках разделы не трогаем.
        val known = prefs.getStringSet("known_routes", null)
        val routesToAdd = when {
            savedLayout.isNullOrBlank() -> ALL_ITEMS.map { it.route }.filter { it !in seen }
            known == null -> emptyList()
            else -> ALL_ITEMS.map { it.route }.filter { it !in known && it !in seen }
        }
        routesToAdd.forEach { route ->
            val item = itemByRoute(route) ?: return@forEach
            val empty = list.indexOfFirst { it == null }
            if (empty >= 0) list[empty] = HomeCell.App(item) else {
                list.add(HomeCell.App(item))
                while (list.size % 3 != 0) list.add(null)
            }
        }
        while (list.size % 3 != 0) list.add(null)
        list.toList()
    }
    var slots by remember { mutableStateOf(initialSlots) }
    LaunchedEffect(Unit) {
        prefs.edit()
            .putString("layout_v2", encodeSlots(initialSlots))
            .putStringSet("known_routes", ALL_ITEMS.map { it.route }.toSet())
            .apply()
    }

    fun updateSlots(newSlots: List<HomeCell?>) {
        slots = newSlots
        prefs.edit().putString("layout_v2", encodeSlots(newSlots)).apply()
    }

    var openFolderId by rememberSaveable { mutableStateOf<String?>(null) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showThemes by rememberSaveable { mutableStateOf(false) }
    var showHelpAbout by rememberSaveable { mutableStateOf(false) }
    var showSize by rememberSaveable { mutableStateOf(false) }
    var folderMenuId by rememberSaveable { mutableStateOf<String?>(null) }
    var hintHidden by remember { mutableStateOf(prefs.getBoolean("hint_hidden", false)) }
    var message by remember { mutableStateOf<String?>(null) }
    var dragCell by remember { mutableStateOf<HomeCell?>(null) }
    var dragSourceSlot by remember { mutableIntStateOf(-1) }
    var dragPos by remember { mutableStateOf(Offset.Zero) }
    var targetSlot by remember { mutableStateOf<Int?>(null) }
    var dragOverZone by remember { mutableStateOf(false) }
    val dropZonePos = remember { mutableStateOf(Offset.Zero) }
    val dropZoneSize = remember { mutableStateOf(IntSize.Zero) }
    val homeHaptic = LocalHapticFeedback.current
    var folderDragRoute by remember { mutableStateOf<String?>(null) }
    var folderDragPos by remember { mutableStateOf(Offset.Zero) }
    var folderTargetIdx by remember { mutableStateOf<Int?>(null) }
    val homeOrigin = remember { mutableStateOf(Offset.Zero) }
    val homeSize = remember { mutableStateOf(IntSize.Zero) }
    val homeScroll = rememberScrollState()

    LaunchedEffect(message) {
        val m = message
        if (m != null) {
            delay(2600)
            if (message == m) message = null
        }
    }

    fun performDrop(srcIdx: Int, tgtIdx: Int?) {
        val src = slots.getOrNull(srcIdx) ?: return
        if (tgtIdx == null || tgtIdx == srcIdx || tgtIdx !in slots.indices) return
        val tgt = slots[tgtIdx]
        val list = slots.toMutableList()
        when {
            tgt == null -> {
                list[tgtIdx] = src
                list[srcIdx] = null
                message = if (src is HomeCell.Folder) "Папка «${src.name}» перемещена"
                else "«${(src as HomeCell.App).item.title}» перемещено"
            }
            src is HomeCell.App && tgt is HomeCell.App -> {
                if (src.item.route == tgt.item.route) return
                val folder = HomeCell.Folder(
                    "f_${System.currentTimeMillis()}",
                    "Группа ${nextGroupNumber(list)}",
                    listOf(src.item.route, tgt.item.route)
                )
                list[srcIdx] = null
                list[tgtIdx] = folder
                message = "Создана группа «${folder.name}»"
            }
            src is HomeCell.App && tgt is HomeCell.Folder -> {
                if (src.item.route in tgt.routes) return
                list[srcIdx] = null
                list[tgtIdx] = tgt.copy(routes = tgt.routes + src.item.route)
                message = "«${src.item.title}» добавлено в «${tgt.name}»"
            }
            src is HomeCell.Folder && tgt is HomeCell.App -> {
                list[srcIdx] = null
                list[tgtIdx] = src.copy(routes = (src.routes + tgt.item.route).distinct())
                message = "«${tgt.item.title}» добавлено в «${src.name}»"
            }
            src is HomeCell.Folder && tgt is HomeCell.Folder -> {
                if (src.id == tgt.id) return
                if (src.routes.isEmpty() || tgt.routes.isEmpty()) {
                    message = "Пустая папка не объединяется — перетащите её на свободное место"
                    return
                }
                val mergedName = if (tgt.name.startsWith("Группа ") && !src.name.startsWith("Группа ")) src.name else tgt.name
                list[srcIdx] = null
                list[tgtIdx] = tgt.copy(name = mergedName, routes = (tgt.routes + src.routes).distinct())
                message = "Папки объединены в «$mergedName»" + if (src.name != mergedName) " (из «${src.name}»)" else ""
            }
        }
        updateSlots(list)
    }

    fun createGroup() {
        val list = slots.toMutableList()
        val name = "Группа ${nextGroupNumber(list)}"
        val folder = HomeCell.Folder("f_${System.currentTimeMillis()}", name, emptyList())
        val empty = list.indexOfFirst { it == null }
        if (empty >= 0) list[empty] = folder
        else {
            list.add(folder)
            while (list.size % 3 != 0) list.add(null)
        }
        updateSlots(list)
        message = "Создана «$name» — перетащите на неё иконки"
    }

    fun removeFromFolder(folderId: String, route: String) {
        val list = slots.toMutableList()
        val fi = list.indexOfFirst { it is HomeCell.Folder && it.id == folderId }
        if (fi < 0) return
        val folder = list[fi] as HomeCell.Folder
        list[fi] = folder.copy(routes = folder.routes - route)
        val item = itemByRoute(route)
        if (item != null) {
            val empty = list.indexOfFirst { it == null }
            if (empty >= 0) list[empty] = HomeCell.App(item)
            else {
                list.add(HomeCell.App(item))
                while (list.size % 3 != 0) list.add(null)
            }
        }
        updateSlots(list)
        message = "Раздел возвращён на главный экран"
    }

    fun renameFolder(folderId: String, newName: String) {
        val nn = newName.trim().ifBlank { return }
        val list = slots.map { c ->
            if (c is HomeCell.Folder && c.id == folderId) c.copy(name = nn) else c
        }
        updateSlots(list)
        message = "Папка переименована: «$nn»"
    }

    fun deleteEmptyFolder(folderId: String) {
        val list = slots.toMutableList()
        val fi = list.indexOfFirst { it is HomeCell.Folder && it.id == folderId }
        if (fi < 0) return
        val folder = list[fi] as HomeCell.Folder
        if (folder.routes.isNotEmpty()) return
        list[fi] = null
        updateSlots(list)
        message = "Папка «${folder.name}» удалена"
    }

    fun dissolveFolder(folderId: String) {
        val list = slots.toMutableList()
        val fi = list.indexOfFirst { it is HomeCell.Folder && it.id == folderId }
        if (fi < 0) return
        val folder = list[fi] as HomeCell.Folder
        list[fi] = null
        folder.routes.forEach { route ->
            val item = itemByRoute(route) ?: return@forEach
            val empty = list.indexOfFirst { it == null }
            if (empty >= 0) list[empty] = HomeCell.App(item)
            else {
                list.add(HomeCell.App(item))
                while (list.size % 3 != 0) list.add(null)
            }
        }
        updateSlots(list)
        openFolderId = null
        message = if (folder.routes.isEmpty()) "Папка «${folder.name}» удалена" else "Папка «${folder.name}» разгруппирована"
    }

    fun reorderFolder(folderId: String, newRoutes: List<String>) {
        val list = slots.toMutableList()
        val fi = list.indexOfFirst { it is HomeCell.Folder && it.id == folderId }
        if (fi < 0) return
        val folder = list[fi] as HomeCell.Folder
        list[fi] = folder.copy(routes = newRoutes)
        updateSlots(list)
    }

    fun restoreHiddenRoute(route: String) {
        val item = itemByRoute(route) ?: return
        val list = slots.toMutableList()
        for (i in list.indices) {
            val c = list[i]
            if (c is HomeCell.Folder && route in c.routes) {
                list[i] = c.copy(routes = c.routes - route)
            }
        }
        if (list.none { it is HomeCell.App && it.item.route == route }) {
            val empty = list.indexOfFirst { it == null }
            if (empty >= 0) list[empty] = HomeCell.App(item) else {
                list.add(HomeCell.App(item))
                while (list.size % 3 != 0) list.add(null)
            }
        }
        updateSlots(list)
        message = "«${item.title}» возвращено на главный экран"
    }

    fun dropHint(d: HomeCell, t: HomeCell?): String = when {
        t == null -> {
            if (d is HomeCell.Folder) "Переместить папку «${d.name}» на свободное место"
            else "Переместить «${(d as HomeCell.App).item.title}» на свободное место"
        }
        d is HomeCell.App && t is HomeCell.App ->
            if (d.item.route == t.item.route) "Вернуть на место"
            else "Отпустите — создать группу с «${t.item.title}»"
        d is HomeCell.App && t is HomeCell.Folder -> "Отпустите — добавить «${d.item.title}» в папку «${t.name}»"
        d is HomeCell.Folder && t is HomeCell.App -> "Отпустите — добавить «${t.item.title}» в папку «${d.name}»"
        d is HomeCell.Folder && t is HomeCell.Folder -> when {
            d.id == t.id -> "Вернуть на место"
            d.routes.isEmpty() || t.routes.isEmpty() -> "Пустая папка не объединяется"
            else -> "Отпустите — объединить папки «${d.name}» и «${t.name}»"
        }
        else -> ""
    }

    val openFolder = openFolderId?.let { id -> slots.filterIsInstance<HomeCell.Folder>().firstOrNull { it.id == id } }
    BackHandler(enabled = openFolderId != null) { openFolderId = null }
    LaunchedEffect(openFolderId) { folderDragRoute = null; folderTargetIdx = null }

    val density = LocalDensity.current
    val ghostHalfPx = with(density) { 28.dp.toPx() }

    fun isOverDropZone(pos: Offset): Boolean {
        if (dragCell !is HomeCell.Folder) return false
        val size = dropZoneSize.value
        if (size == IntSize.Zero) return false
        val global = pos + homeOrigin.value
        val z = dropZonePos.value
        val pad = with(density) { 8.dp.toPx() }
        return global.x >= z.x - pad && global.x <= z.x + size.width + pad &&
            global.y >= z.y - pad && global.y <= z.y + size.height + pad
    }

    val hiddenTabs = ALL_ITEMS.mapNotNull { item ->
        if (slots.any { it is HomeCell.App && it.item.route == item.route }) null
        else {
            val folderName = slots.filterIsInstance<HomeCell.Folder>()
                .firstOrNull { item.route in it.routes }?.name
            HiddenTab(item, folderName)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(BgDeep)
            .onGloballyPositioned {
                homeOrigin.value = it.positionInRoot()
                homeSize.value = it.size
            }
    ) {
        if (openFolderId != null && openFolder != null) {
            // ── Содержимое папки ───────────────────────────────────────────
            val items = openFolder.routes.mapNotNull { itemByRoute(it) }
            val folderScroll = rememberScrollState()
            val haptic = LocalHapticFeedback.current

            fun moveFolderItem(from: Int, to: Int) {
                if (from == to || from !in items.indices || to !in items.indices) return
                val next = items.toMutableList()
                val moved = next.removeAt(from)
                next.add(to.coerceIn(0, next.size), moved)
                reorderFolder(openFolder.id, next.map { it.route })
                message = "Порядок разделов изменён"
            }

            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().background(BgCard).padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.clip(RoundedCornerShape(6.dp)).background(GoldDark)
                            .clickable { openFolderId = null }.padding(horizontal = 11.dp, vertical = 8.dp)
                    ) { Text("←  НАЗАД", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(openFolder.name, color = GoldBright, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Разделов: ${items.size} · удерживайте для порядка", color = TextDim, fontSize = 11.sp)
                    }
                    Box(
                        Modifier.clip(RoundedCornerShape(6.dp)).background(BgCardAlt)
                            .border(1.dp, GoldDark, RoundedCornerShape(6.dp))
                            .clickable { folderMenuId = openFolder.id }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) { Text("✎", color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                }
                HorizontalDivider(color = Gold, thickness = 2.dp)
                if (items.isEmpty()) {
                    Column(
                        Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📁", fontSize = 44.sp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Папка пустая",
                            color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Вернитесь на главный экран и перетащите на папку нужные разделы.",
                            color = TextSecond, fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 19.sp
                        )
                    }
                } else {
                    BoxWithConstraints(Modifier.fillMaxSize().verticalScroll(folderScroll)) {
                        val gapPx = with(density) { 8.dp.toPx() }
                        val padPx = with(density) { 12.dp.toPx() }
                        val cols = ((maxWidth - 24.dp) / (104.dp * iconScale + 8.dp)).toInt().coerceIn(2, 6)
                        val cellSize = (maxWidth - 24.dp - 8.dp * (cols - 1)) / cols
                        val cellPx = with(density) { cellSize.toPx() }
                        val rows = (items.size + cols - 1) / cols
                        val folderGridOrigin = remember { mutableStateOf(Offset.Zero) }
                        val folderOrigins = remember { mutableStateMapOf<String, Offset>() }

                        fun targetAt(posRoot: Offset): Int? {
                            val gx = posRoot.x - homeOrigin.value.x - folderGridOrigin.value.x - padPx
                            val gy = posRoot.y - homeOrigin.value.y - folderGridOrigin.value.y - padPx
                            if (gx < -gapPx / 2 || gy < -gapPx / 2) return null
                            val col = floor((gx + gapPx / 2) / (cellPx + gapPx)).toInt()
                            val row = floor((gy + gapPx / 2) / (cellPx + gapPx)).toInt()
                            if (col !in 0 until cols || row < 0 || row >= rows) return null
                            return (row * cols + col).takeIf { it in items.indices }
                        }

                        Box(
                            Modifier.fillMaxWidth().padding(12.dp)
                                .onGloballyPositioned { folderGridOrigin.value = it.positionInRoot() }
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (r in 0 until rows) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        for (c in 0 until cols) {
                                            val idx = r * cols + c
                                            val item = items.getOrNull(idx)
                                            if (item == null) {
                                                Spacer(Modifier.size(cellSize))
                                            } else {
                                                val isDragging = folderDragRoute == item.route
                                                val isTarget = folderDragRoute != null && folderTargetIdx == idx && !isDragging
                                                Box(
                                                    Modifier.size(cellSize)
                                                        .onGloballyPositioned { folderOrigins[item.route] = it.positionInRoot() }
                                                        .pointerInput(item.route, items) {
                                                            detectDragGesturesAfterLongPress(
                                                                onDragStart = { offset ->
                                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                    val origin = folderOrigins[item.route] ?: Offset.Zero
                                                                    folderDragRoute = item.route
                                                                    folderDragPos = origin + offset - homeOrigin.value
                                                                    folderTargetIdx = items.indexOfFirst { it.route == item.route }
                                                                },
                                                                onDrag = { change, dragAmount ->
                                                                    change.consume()
                                                                    folderDragPos += dragAmount
                                                                    folderTargetIdx = targetAt(folderDragPos + homeOrigin.value)
                                                                },
                                                                onDragEnd = {
                                                                    val from = folderDragRoute?.let { route -> items.indexOfFirst { it.route == route } } ?: -1
                                                                    val to = folderTargetIdx
                                                                    folderDragRoute = null; folderTargetIdx = null
                                                                    if (from >= 0 && to != null) moveFolderItem(from, to)
                                                                },
                                                                onDragCancel = { folderDragRoute = null; folderTargetIdx = null }
                                                            )
                                                        }
                                                        .clickable { navController.navigate(item.route) }
                                                        .alpha(if (isDragging) 0.25f else 1f)
                                                ) {
                                                    Box(
                                                        Modifier.matchParentSize().clip(RoundedCornerShape(10.dp))
                                                            .background(BgCard)
                                                            .border(
                                                                if (isTarget) 2.dp else 1.dp,
                                                                if (isTarget) Gold else GoldDark,
                                                                RoundedCornerShape(10.dp)
                                                            )
                                                    )
                                                    Column(
                                                        Modifier.fillMaxSize().padding(6.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center
                                                    ) {
                                                        Box(
                                                            Modifier.size(62.dp * iconScale).clip(RoundedCornerShape(11.dp))
                                                                .background(item.accentColor.copy(alpha = 0.18f))
                                                                .border(1.dp, item.accentColor.copy(alpha = 0.6f), RoundedCornerShape(11.dp)),
                                                            contentAlignment = Alignment.Center
                                                        ) { Icon(item.icon, null, tint = item.accentColor, modifier = Modifier.size(23.dp * iconScale)) }
                                                        Spacer(Modifier.height(5.dp))
                                                        Text(item.title, color = TextPrimary, fontSize = 11.sp, lineHeight = 14.sp,
                                                            textAlign = TextAlign.Center, maxLines = 2, fontWeight = FontWeight.Medium)
                                                    }
                                                    Box(
                                                        Modifier.align(Alignment.TopEnd).padding(4.dp).size(22.dp)
                                                            .clip(RoundedCornerShape(6.dp)).background(AccentRed.copy(alpha = 0.12f))
                                                            .border(1.dp, AccentRed, RoundedCornerShape(6.dp))
                                                            .clickable { removeFromFolder(openFolder.id, item.route) },
                                                        contentAlignment = Alignment.Center
                                                    ) { Text("✕", color = AccentRed, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // ── Главный экран: иконки и папки ──────────────────────────────
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().background(BgCard)
                        .padding(horizontal = 8.dp, vertical = if (isLandscape) 6.dp else 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmallIconBtn("◐", "Выбор темы оформления") { showThemes = true }
                    Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "METALREF",
                            color = GoldBright,
                            fontSize = if (isLandscape) 19.sp else 22.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "Справочник металлообработчика",
                            color = TextSecond,
                            fontSize = if (isLandscape) 10.sp else 11.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                        if (!isLandscape || textScale <= 1.05f) {
                            Text(
                                "© 2026 А. М. Скляров · v${BuildConfig.VERSION_NAME}",
                                color = TextDim,
                                fontSize = 9.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    SmallIconBtn("⚙", "Настройки") { showSettings = true }
                }
                HorizontalDivider(color = Gold, thickness = 2.dp)
                if (!hintHidden) {
                    Row(
                        Modifier.fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = if (isLandscape) 3.dp else 6.dp)
                            .clip(RoundedCornerShape(8.dp)).background(BgCardAlt)
                            .border(1.dp, GoldDark, RoundedCornerShape(8.dp))
                            .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "💡 Удерживайте иконку: перемещение и группы",
                            color = TextSecond, fontSize = 11.sp, lineHeight = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            Modifier.size(28.dp).clip(RoundedCornerShape(6.dp)).clickable {
                                hintHidden = true
                                prefs.edit().putBoolean("hint_hidden", true).apply()
                            },
                            contentAlignment = Alignment.Center
                        ) { Text("✕", color = TextDim, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    }
                }
                BoxWithConstraints(Modifier.fillMaxSize().weight(1f)) {
                    val cols = ((maxWidth - 24.dp) / (107.dp * iconScale)).toInt().coerceIn(2, 8)
                    val cellSize = (maxWidth - 24.dp - 8.dp * (cols - 1)) / cols
                    val cellPx = with(density) { cellSize.toPx() }
                    val gapPx = with(density) { 8.dp.toPx() }
                    val padPx = with(density) { 12.dp.toPx() }
                    val rows = (slots.size + cols - 1) / cols
                    val gridOrigin = remember { mutableStateOf(Offset.Zero) }

                    fun targetAt(localPos: Offset): Int? {
                        val gx = localPos.x + homeOrigin.value.x - gridOrigin.value.x - padPx
                        val gy = localPos.y + homeOrigin.value.y - gridOrigin.value.y - padPx
                        if (gx < -gapPx / 2 || gy < -gapPx / 2) return null
                        val col = floor((gx + gapPx / 2) / (cellPx + gapPx)).toInt()
                        val row = floor((gy + gapPx / 2) / (cellPx + gapPx)).toInt()
                        if (col !in 0 until cols || row < 0 || row >= rows) return null
                        val idx = row * cols + col
                        return if (idx in slots.indices) idx else null
                    }

                    LaunchedEffect(dragCell) {
                        while (dragCell != null && isActive) {
                            if (!dragOverZone) {
                                val gridTop = gridOrigin.value.y - homeOrigin.value.y
                                val y = dragPos.y
                                if (y < gridTop + with(density) { 56.dp.toPx() }) homeScroll.scrollBy(-20f)
                                else if (y > homeSize.value.height - with(density) { 120.dp.toPx() }) homeScroll.scrollBy(20f)
                            }
                            delay(16)
                        }
                    }

                    Column(Modifier.fillMaxSize().verticalScroll(homeScroll)) {
                        Box(
                            Modifier.fillMaxWidth().onGloballyPositioned { gridOrigin.value = it.positionInRoot() }
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (r in 0 until rows) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        for (c in 0 until cols) {
                                            val idx = r * cols + c
                                            val cell = slots.getOrNull(idx)
                                            val isTarget = dragCell != null && targetSlot == idx && dragSourceSlot != idx
                                            val isDragging = dragCell != null && dragSourceSlot == idx
                                            key(idx) {
                                                DragIconCell(
                                                    cell = cell,
                                                    index = idx,
                                                    cellSize = cellSize,
                                                    iconScale = iconScale,
                                                    isTarget = isTarget,
                                                    isDragging = isDragging,
                                                    showEmptySlot = dragCell != null,
                                                    onTap = {
                                                        when (cell) {
                                                            is HomeCell.App -> navController.navigate(cell.item.route)
                                                            is HomeCell.Folder -> openFolderId = cell.id
                                                            null -> {}
                                                        }
                                                    },
                                                    onStart = { i, picked, globalPos ->
                                                        dragCell = picked
                                                        dragSourceSlot = i
                                                        dragPos = globalPos - homeOrigin.value
                                                        targetSlot = i
                                                        dragOverZone = false
                                                        dropZonePos.value = Offset.Zero
                                                        dropZoneSize.value = IntSize.Zero
                                                    },
                                                    onMove = { delta ->
                                                        dragPos += delta
                                                        val over = isOverDropZone(dragPos)
                                                        if (over && !dragOverZone) {
                                                            homeHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        }
                                                        dragOverZone = over
                                                        targetSlot = if (over) null else targetAt(dragPos)
                                                    },
                                                    onEnd = {
                                                        val dc = dragCell
                                                        if (dc != null) {
                                                            if (dc is HomeCell.Folder && dragOverZone) {
                                                                if (dc.routes.isEmpty()) deleteEmptyFolder(dc.id)
                                                                else dissolveFolder(dc.id)
                                                            } else {
                                                                performDrop(dragSourceSlot, targetSlot)
                                                            }
                                                        }
                                                        dragCell = null
                                                        dragSourceSlot = -1
                                                        targetSlot = null
                                                        dragOverZone = false
                                                    },
                                                    onCancel = {
                                                        dragCell = null
                                                        dragSourceSlot = -1
                                                        targetSlot = null
                                                        dragOverZone = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── Зона удаления/разгруппировки папки ─────────────────────────────
        (dragCell as? HomeCell.Folder)?.let { folder ->
            val isEmpty = folder.routes.isEmpty()
            val accent = if (isEmpty) AccentRed else Gold
            Box(
                Modifier.align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
                    .fillMaxWidth()
                    .onGloballyPositioned {
                        dropZonePos.value = it.positionInRoot()
                        dropZoneSize.value = it.size
                    }
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (dragOverZone) accent.copy(alpha = 0.20f) else BgCardAlt)
                    .border(
                        if (dragOverZone) 2.dp else 1.dp,
                        if (dragOverZone) accent else accent.copy(alpha = 0.55f),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isEmpty) "🗑" else "📂", fontSize = 24.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (isEmpty) {
                                if (dragOverZone) "ОТПУСТИТЕ — УДАЛИТЬ ПАПКУ" else "УДАЛИТЬ ПАПКУ"
                            } else {
                                if (dragOverZone) "ОТПУСТИТЕ — РАЗГРУППИРОВАТЬ" else "РАЗГРУППИРОВАТЬ"
                            },
                            color = if (isEmpty) AccentRed else GoldBright,
                            fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 16.sp
                        )
                        Text(
                            if (isEmpty) "Пустая папка «${folder.name}»"
                            else "Разделы папки «${folder.name}» вернутся на главный",
                            color = TextSecond, fontSize = 11.sp, lineHeight = 14.sp
                        )
                    }
                }
            }
        }

        // ── Перетаскиваемая иконка (ghost) ─────────────────────────────────
        dragCell?.let { dc ->
            val isFolderDrag = dc is HomeCell.Folder
            val targetCell = targetSlot?.let { slots.getOrNull(it) }
            val showGridHint = !isFolderDrag || (!dragOverZone && targetSlot != null && targetSlot != dragSourceSlot)
            if (showGridHint) {
                Box(
                    Modifier.align(Alignment.BottomCenter)
                        .padding(start = 16.dp, end = 16.dp, bottom = if (isFolderDrag) 104.dp else 24.dp)
                        .clip(RoundedCornerShape(20.dp)).background(BgCardAlt)
                        .border(1.dp, Gold, RoundedCornerShape(20.dp)).padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(dropHint(dc, targetCell), color = GoldBright, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            }
            Box(
                Modifier
                    .offset { IntOffset((dragPos.x - ghostHalfPx).roundToInt(), (dragPos.y - ghostHalfPx).roundToInt()) }
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(BgCardAlt)
                    .border(2.dp, Gold, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                when (dc) {
                    is HomeCell.App -> Icon(dc.item.icon, null, tint = dc.item.accentColor, modifier = Modifier.size(30.dp))
                    is HomeCell.Folder -> Text("📁", fontSize = 24.sp)
                }
            }
        }

        // ── Перетаскиваемая иконка внутри папки ────────────────────────────
        folderDragRoute?.let { route ->
            val item = itemByRoute(route)
            if (item != null && openFolderId != null) {
                Box(
                    Modifier
                        .offset { IntOffset((folderDragPos.x - ghostHalfPx).roundToInt(), (folderDragPos.y - ghostHalfPx).roundToInt()) }
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(BgCardAlt)
                        .border(2.dp, Gold, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(item.icon, null, tint = item.accentColor, modifier = Modifier.size(30.dp))
                }
            }
        }

        // ── Всплывающее сообщение после действия ───────────────────────────
        if (message != null && dragCell == null && folderDragRoute == null) {
            Box(
                Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
                    .clip(RoundedCornerShape(20.dp)).background(BgCardAlt)
                    .border(1.dp, Gold, RoundedCornerShape(20.dp)).padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(message!!, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
        }
    }

    if (showSettings) SettingsDialog(
        onDismiss = { showSettings = false },
        onGroup = { showSettings = false; createGroup() },
        onSize = { showSettings = false; showSize = true },
        onHelpAbout = { showSettings = false; showHelpAbout = true },
        hiddenTabs = hiddenTabs,
        onRestoreHidden = { route -> restoreHiddenRoute(route) }
    )
    if (showThemes) ThemePickerDialog(onDismiss = { showThemes = false })
    if (showHelpAbout) HelpAboutDialog(
        onDismiss = { showHelpAbout = false },
        onReset = { updateSlots(defaultSlots()); showHelpAbout = false; message = "Раскладка сброшена" }
    )
    if (showSize) DisplaySettingsDialog(onDismiss = { showSize = false })
    val folderMenu = folderMenuId?.let { id -> slots.filterIsInstance<HomeCell.Folder>().firstOrNull { it.id == id } }
    if (folderMenu != null) {
        FolderEditDialog(
            folder = folderMenu,
            onRename = { newName -> renameFolder(folderMenu.id, newName); folderMenuId = null },
            onDissolve = { dissolveFolder(folderMenu.id); folderMenuId = null },
            onDismiss = { folderMenuId = null }
        )
    }
}

@Composable
private fun HelpAboutDialog(onDismiss: () -> Unit, onReset: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    var tab by rememberSaveable { mutableStateOf(0) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp)
                .clip(RoundedCornerShape(14.dp)).background(BgCard)
                .border(1.dp, GoldDark, RoundedCornerShape(14.dp)).padding(16.dp)
        ) {
            Text("СПРАВКА И О ПРОГРАММЕ", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = 1.sp)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ChipButton("Справка", tab == 0, { tab = 0 }, Modifier.weight(1f))
                ChipButton("О программе", tab == 1, { tab = 1 }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = GoldDark)
            Spacer(Modifier.height(10.dp))
            if (tab == 0) {
                Text(
                    "ГЛАВНЫЙ ЭКРАН\n" + "• Долгое нажатие на иконку — взять и перетащить.\n" + "• Отпустить на свободном месте — переместить / изменить порядок.\n" + "• Иконка на иконку — создать группу из двух разделов.\n" + "• Иконка на папку — добавить раздел в папку.\n" + "• Папка на папку — объединить группы; внутри папки «✕» возвращает раздел на главный, долгое нажатие меняет порядок. Папку можно перетащить в зону внизу экрана: «Удалить папку» или «Разгруппировать».\n" + "• Кнопка «⚙» → «Создать группу» — новая пустая папка.\n" + "• Кнопка «✎» в папке — переименовать, разгруппировать или удалить пустую папку. Кнопка «⚙» → «Скрытые разделы» — вернуть вкладки, которых нет на главном.\n" + "\n" + "РАЗДЕЛЫ\n" + "• Резьбы: ГОСТ 24705/16093, ISO 965-1; отверстия — ГОСТ 19257-73.\n" + "• Допуски: ISO 286 / ГОСТ 25346, отдельные степени точности отверстия и вала.\n" + "• УДГ: простое, угловое и дифференциальное деление (N=40 по умолчанию).\n" + "• Шлифование: скорость круга и частота ЧП, профили станков (3Г71, 3Л722, свои).\n" + "• Пластины, режимы резания, вес, стали, конвертер — справочные расчёты.\n" + "\n" + "ТЕМЫ И РАЗМЕР\n" + "• Кнопка «◐» слева вверху — выбор темы оформления.\n" + "• Кнопка «⚙» справа вверху — размер, группа, «Скрытые разделы», справка.",
                    color = TextSecond, fontSize = 13.sp, lineHeight = 19.sp
                )
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(AccentRed.copy(alpha = 0.12f))
                        .border(1.dp, AccentRed.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .clickable(onClick = onReset).padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) { Text("СБРОСИТЬ РАСКЛАДКУ", color = AccentRed, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    AppLogo(size = 76.dp)
                    Spacer(Modifier.height(8.dp))
                    Text("MetalRef", color = GoldBright, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("Справочник металлообработчика", color = TextSecond, fontSize = 12.sp)
                    Text("Версия ${BuildConfig.VERSION_NAME}", color = TextDim, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Резьбы, УДГ, допуски и посадки, режимы резания, шлифование, сменные пластины, вес проката, марки сталей, конвертер единиц, избранное.",
                        color = TextSecond, fontSize = 12.sp, lineHeight = 18.sp, textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Автор: Александр Михайлович Скляров", color = Gold, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text("© 2026 А. М. Скляров · MetalRef", color = TextDim, fontSize = 11.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Иконка — оригинальная векторная графика MetalRef: монограмма MR с синей гайкой в тёмной шестерне с золотым ободом. Справочные данные: ГОСТ, ISO, ASME и каталоги производителей.",
                        color = TextDim, fontSize = 11.sp, lineHeight = 16.sp, textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "✈  Группа обратной связи в Telegram — открыть",
                        color = SteelBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(BgCardAlt)
                            .clickable { runCatching { uriHandler.openUri(AppLinks.TELEGRAM_GROUP) } }.padding(vertical = 10.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "💬  Группа обратной связи в MAX — открыть",
                        color = SteelBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(BgCardAlt)
                            .clickable { runCatching { uriHandler.openUri(AppLinks.MAX_GROUP) } }.padding(vertical = 10.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(GoldDark)
                    .clickable(onClick = onDismiss).padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) { Text("ЗАКРЫТЬ", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        }
    }
}

@Composable
private fun SmallIconBtn(symbol: String, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp).semantics { contentDescription = description }
            .clip(RoundedCornerShape(7.dp))
            .background(BgCardAlt)
            .border(1.dp, GoldDark, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SettingsDialog(
    onDismiss: () -> Unit,
    onGroup: () -> Unit,
    onSize: () -> Unit,
    onHelpAbout: () -> Unit,
    hiddenTabs: List<HiddenTab>,
    onRestoreHidden: (String) -> Unit,
) {
    var hiddenExpanded by rememberSaveable { mutableStateOf(false) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp)
                .clip(RoundedCornerShape(14.dp)).background(BgCard)
                .border(1.dp, GoldDark, RoundedCornerShape(14.dp)).padding(16.dp)
        ) {
            Text("⚙  НАСТРОЙКИ", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = 1.sp)
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = GoldDark)
            Spacer(Modifier.height(10.dp))
            SettingRow("＋  Создать группу", "Новая папка на главном экране") { onGroup() }
            SettingRow(
                "👁  Скрытые разделы" + if (hiddenTabs.isNotEmpty()) " (${hiddenTabs.size})" else "",
                when {
                    hiddenTabs.isEmpty() -> "Все разделы отображаются на главном экране"
                    hiddenExpanded -> "Нажмите, чтобы свернуть список"
                    else -> "Вкладки не на главном экране — нажмите, чтобы раскрыть"
                }
            ) { if (hiddenTabs.isNotEmpty()) hiddenExpanded = !hiddenExpanded }
            if (hiddenExpanded && hiddenTabs.isNotEmpty()) {
                Column(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    hiddenTabs.forEach { ht ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(BgDeep)
                                .border(1.dp, GoldDark, RoundedCornerShape(8.dp))
                                .clickable { onRestoreHidden(ht.item.route) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(ht.item.icon, null, tint = ht.item.accentColor, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(ht.item.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    if (ht.folderName != null) "в папке «${ht.folderName}»" else "не на главном экране",
                                    color = TextDim, fontSize = 11.sp
                                )
                            }
                            Text("ВЕРНУТЬ →", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            SettingRow("Aa  Размер иконок и текста", "Крупнее для слабого зрения") { onSize() }
            SettingRow("❓  Справка и о программе", "Инструкция, автор, версия, ссылки") { onHelpAbout() }
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(BgCardAlt)
                    .clickable(onClick = onDismiss).padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) { Text("ЗАКРЫТЬ", color = TextSecond, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
        }
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(8.dp))
            .background(BgCardAlt).border(1.dp, GoldDark, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick).padding(12.dp)
    ) {
        Text(title, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(subtitle, color = TextDim, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun ThemePickerDialog(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp)
                .clip(RoundedCornerShape(14.dp)).background(BgCard)
                .border(1.dp, GoldDark, RoundedCornerShape(14.dp)).padding(16.dp)
        ) {
            Text("◐  ТЕМА ОФОРМЛЕНИЯ", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = 1.sp)
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = GoldDark)
            Spacer(Modifier.height(10.dp))
            AppTheme.values().forEach { theme ->
                val p = theme.palette
                val selected = ThemeManager.current == theme
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(10.dp))
                        .background(BgCardAlt)
                        .border(if (selected) 2.dp else 1.dp, if (selected) Gold else GoldDark, RoundedCornerShape(10.dp))
                        .clickable { ThemeManager.setTheme(ctx, theme) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(p.bgDeep).border(1.dp, p.goldDark, RoundedCornerShape(4.dp)))
                        Box(Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(p.gold))
                        Box(Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(p.textPrimary))
                        Box(Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(p.steelBlue))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(theme.label, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(theme.description, color = TextDim, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier.size(42.dp).clip(RoundedCornerShape(8.dp)).background(p.bgCard)
                            .border(1.dp, p.goldDark, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) { Text("M10", color = p.goldBright, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    if (selected) {
                        Spacer(Modifier.width(4.dp))
                        Text("✓", color = Gold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(BgCardAlt)
                    .clickable(onClick = onDismiss).padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) { Text("ГОТОВО", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
        }
    }
}

@Composable
private fun DragIconCell(
    cell: HomeCell?,
    index: Int,
    cellSize: Dp,
    iconScale: Float,
    isTarget: Boolean,
    isDragging: Boolean,
    showEmptySlot: Boolean,
    onTap: () -> Unit,
    onStart: (Int, HomeCell, Offset) -> Unit,
    onMove: (Offset) -> Unit,
    onEnd: () -> Unit,
    onCancel: () -> Unit
) {
    var origin by remember { mutableStateOf(Offset.Zero) }
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .size(cellSize)
            .onGloballyPositioned { origin = it.positionInRoot() }
            .pointerInput(cell, index, cellSize) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { offset ->
                        if (cell != null) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onStart(index, cell, origin + offset)
                        }
                    },
                    onDrag = { change, dragAmount -> change.consume(); onMove(dragAmount) },
                    onDragEnd = { onEnd() },
                    onDragCancel = { onCancel() }
                )
            }
            .clickable(enabled = cell != null) { onTap() }
            .alpha(if (isDragging) 0.25f else 1f),
        contentAlignment = Alignment.Center
    ) {
        if (isTarget) {
            Box(
                Modifier.matchParentSize().clip(RoundedCornerShape(12.dp))
                    .background(Gold.copy(alpha = 0.12f))
                    .border(2.dp, Gold, RoundedCornerShape(12.dp))
            )
        }
        if (cell != null) {
            CellContent(cell, iconScale, cellSize)
        } else if (showEmptySlot) {
            Box(
                Modifier.matchParentSize().clip(RoundedCornerShape(12.dp))
                    .border(1.dp, GoldDark.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            )
        }
    }
}

@Composable
private fun CellContent(cell: HomeCell, iconScale: Float, cellSize: Dp) {
    val baseBox = 74.dp * iconScale
    val box = if (AppSettings.textScale > 1.1f) {
        minOf(baseBox, (cellSize - 5.dp - 28.dp * AppSettings.textScale).coerceAtLeast(36.dp))
    } else baseBox
    val k = box.value / baseBox.value
    when (cell) {
        is HomeCell.App -> Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                Modifier.size(box).clip(RoundedCornerShape(12.dp))
                    .background(cell.item.accentColor.copy(alpha = 0.18f))
                    .border(1.dp, cell.item.accentColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) { Icon(cell.item.icon, cell.item.title, tint = cell.item.accentColor, modifier = Modifier.size(41.dp * iconScale * k)) }
            Spacer(Modifier.height(5.dp))
            Text(
                cell.item.title, color = TextPrimary, fontSize = 11.sp, lineHeight = 14.sp,
                textAlign = TextAlign.Center, maxLines = 2, fontWeight = FontWeight.Medium
            )
        }
        is HomeCell.Folder -> Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                Modifier.size(box).clip(RoundedCornerShape(12.dp))
                    .background(BgCardAlt).border(1.dp, GoldDark, RoundedCornerShape(12.dp)).padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                val routes = cell.routes.take(4).mapNotNull { itemByRoute(it) }
                if (routes.isEmpty()) {
                    Text("＋", color = Gold, fontSize = 28.sp * iconScale * k, fontWeight = FontWeight.Bold)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        routes.chunked(2).forEach { r ->
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                r.forEach { item -> Icon(item.icon, null, tint = item.accentColor, modifier = Modifier.size(22.dp * iconScale * k)) }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(5.dp))
            Text(
                cell.name, color = GoldBright, fontSize = 11.sp, lineHeight = 14.sp,
                textAlign = TextAlign.Center, maxLines = 2, fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun FolderEditDialog(
    folder: HomeCell.Folder,
    onRename: (String) -> Unit,
    onDissolve: () -> Unit,
    onDismiss: () -> Unit
) {
    var name by rememberSaveable(folder.id) { mutableStateOf(folder.name) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp)
                .clip(RoundedCornerShape(14.dp)).background(BgCard)
                .border(1.dp, GoldDark, RoundedCornerShape(14.dp)).padding(16.dp)
        ) {
            Text("✎  ПАПКА «${folder.name}»", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = GoldDark)
            Spacer(Modifier.height(10.dp))
            Text("Новое название папки:", color = TextSecond, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(name, { name = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            ChipButton("💾  СОХРАНИТЬ НАЗВАНИЕ", true, { onRename(name) }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(AccentRed.copy(alpha = 0.12f))
                    .border(1.dp, AccentRed, RoundedCornerShape(8.dp))
                    .clickable(onClick = onDissolve).padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (folder.routes.isEmpty()) "УДАЛИТЬ ПУСТУЮ ПАПКУ" else "РАЗГРУППИРОВАТЬ (вернуть разделы на главный)",
                    color = AccentRed, fontWeight = FontWeight.Bold, fontSize = 12.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(BgCardAlt)
                    .clickable(onClick = onDismiss).padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) { Text("ОТМЕНА", color = TextSecond, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
        }
    }
}

@Composable
private fun DisplaySettingsDialog(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val iconScale = AppSettings.iconScale
    val textScale = AppSettings.textScale
    val iconOpts = listOf("Обычные" to 1.0f, "Крупные" to 1.25f, "Очень крупные" to 1.5f)
    val textOpts = listOf("Обычный" to 1.0f, "Крупный" to 1.2f, "Очень крупный" to 1.4f)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp).clip(RoundedCornerShape(14.dp))
                .background(BgCard).border(1.dp, GoldDark, RoundedCornerShape(14.dp)).padding(16.dp)
        ) {
            Text("Aa  РАЗМЕР, ТЕКСТ И ЕДИНИЦЫ", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = GoldDark)
            Spacer(Modifier.height(10.dp))
            Text("Размер иконок на главном экране и в папках:", color = TextSecond, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                iconOpts.forEach { (label, v) ->
                    ChipButton(label, kotlin.math.abs(iconScale - v) < 0.01f, {
                        AppSettings.setIconScale(ctx, v)
                    }, Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Размер текста (действует во всём приложении):", color = TextSecond, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                textOpts.forEach { (label, v) ->
                    ChipButton(label, kotlin.math.abs(textScale - v) < 0.01f, {
                        AppSettings.setTextScale(ctx, v)
                    }, Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Единицы размеров в «Весе» и «Режимах резания»:", color = TextSecond, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            val unitInch = AppSettings.unitsInch
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ChipButton("Метрика (мм)", !unitInch, { AppSettings.setUnitsInch(ctx, false) }, Modifier.weight(1f))
                ChipButton("Дюймы (in)", unitInch, { AppSettings.setUnitsInch(ctx, true) }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(BgCardAlt)
                    .border(1.dp, GoldDark, RoundedCornerShape(8.dp)).padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(74.dp * iconScale).clip(RoundedCornerShape(12.dp))
                            .background(Gold.copy(alpha = 0.18f))
                            .border(1.dp, Gold.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) { Text("⚙", color = Gold, fontSize = 40.sp * iconScale) }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Пример надписи", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Резьбы · M10×1.5 · 6g/6H", color = TextSecond, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Выбор сохраняется и применяется сразу. Если крупный текст где-то обрезается — уменьшите размер на ступень.",
                color = TextDim, fontSize = 11.sp, lineHeight = 16.sp)
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(GoldDark)
                    .clickable(onClick = onDismiss).padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) { Text("ГОТОВО", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        }
    }
}
