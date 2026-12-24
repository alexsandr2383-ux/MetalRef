package com.metalref.app.ui.screens.favorites

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.metalref.app.ui.AppSettings
import com.metalref.app.ui.navigation.Screen
import com.metalref.app.ui.components.*
import com.metalref.app.ui.theme.*

private fun routeFor(type: String): String? = when (type.trim()) {
    "Резьба" -> Screen.ThreadCalc.route
    "УДГ" -> Screen.DividingHead.route
    "Допуск" -> Screen.Tolerances.route
    "Пластина" -> Screen.Inserts.route
    "Сталь" -> Screen.Steels.route
    "Вес проката" -> Screen.Weight.route
    "Режимы резания" -> Screen.Cutting.route
    "Конвертер" -> Screen.Converter.route
    else -> null
}

@Composable
fun FavoritesScreen(
    navController: NavController,
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current
    val ctx = LocalContext.current
    var type by rememberSaveable { mutableStateOf("Резьба") }
    var value by rememberSaveable { mutableStateOf("") }
    var label by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val types = listOf("Резьба", "УДГ", "Допуск", "Расчёт", "Пластина", "Сталь")
    val large = AppSettings.textScale > 1.15f

    Column(Modifier.fillMaxSize().background(BgDeep)) {
        MetalHeader("ИЗБРАННОЕ", "Сохранённые расчёты и параметры", { navController.popBackStack() })
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionCard("➕  ДОБАВИТЬ ЗАПИСЬ") {
                FieldLabel("Тип")
                ChipGrid(
                    items = types,
                    columns = if (large) 2 else 3,
                    label = { it },
                    selected = { type == it },
                    onSelect = { type = it }
                )
                Spacer(Modifier.height(10.dp))
                FieldLabel("Параметр / обозначение")
                CalcField(
                    value = value,
                    onValueChange = { value = it; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Например: M10×1.5 6g/6H"
                )
                Spacer(Modifier.height(10.dp))
                FieldLabel("Подпись (необязательно)")
                CalcField(
                    value = label,
                    onValueChange = { label = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Например: болт М10 — стойка"
                )
                Spacer(Modifier.height(12.dp))
                PrimaryButton("💾  СОХРАНИТЬ", {
                    error = null
                    if (value.isBlank()) error = "Введите параметр или обозначение"
                    else {
                        viewModel.add(type, value.trim(), label.trim(), favorites.size)
                        Toast.makeText(ctx, "Сохранено в избранное", Toast.LENGTH_SHORT).show()
                        value = ""; label = ""
                    }
                }, Modifier.fillMaxWidth())
            }
            error?.let { SmallNote(it, warn = true) }

            SectionCard("⭐  СОХРАНЁННЫЕ (${favorites.size})") {
                if (favorites.isNotEmpty()) {
                    val allText = favorites.joinToString("\n\n") { f ->
                        (f.customLabel?.takeIf { it.isNotBlank() }?.let { it + "\n" } ?: "") + "${f.itemType}: ${f.itemId}"
                    }
                    ShareButton(
                        textProvider = { allText },
                        modifier = Modifier.fillMaxWidth(),
                        label = "📤  ПОДЕЛИТЬСЯ СПИСКОМ",
                        subject = "MetalRef — избранное"
                    )
                    Spacer(Modifier.height(10.dp))
                }
                if (favorites.isEmpty()) {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("☆", color = GoldDim, fontSize = 44.sp, lineHeight = 48.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Пока пусто",
                            color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Добавьте расчёт или параметр выше, либо сохраните результат калькулятора кнопкой «★ В избранное».",
                            color = TextSecond, fontSize = 13.sp, lineHeight = 19.sp, textAlign = TextAlign.Center
                        )
                    }
                } else {
                    favorites.forEach { f ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(BgCardAlt)
                                .border(1.dp, GoldDark, RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(f.customLabel?.takeIf { it.isNotBlank() } ?: f.itemId,
                                    color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("${f.itemType} · ${f.itemId}", color = TextSecond, fontSize = 12.sp, lineHeight = 16.sp)
                            }
                            val route = routeFor(f.itemType)
                            if (route != null) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(BgCard)
                                        .border(1.dp, GoldDark, RoundedCornerShape(6.dp))
                                        .clickable { navController.navigate(route) },
                                    contentAlignment = Alignment.Center
                                ) { Text("↗", color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                                Spacer(Modifier.width(6.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(BgCard)
                                    .border(1.dp, GoldDark, RoundedCornerShape(6.dp))
                                    .clickable {
                                        val text = (f.customLabel?.takeIf { it.isNotBlank() }?.let { it + "\n" } ?: "") + f.itemId
                                        clipboard.setText(AnnotatedString(text))
                                        Toast.makeText(ctx, "Скопировано в буфер", Toast.LENGTH_SHORT).show()
                                    },
                                contentAlignment = Alignment.Center
                            ) { Text("📋", color = SteelBlue, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AccentRed.copy(alpha = 0.12f))
                                    .border(1.dp, AccentRed, RoundedCornerShape(6.dp))
                                    .clickable {
                                        viewModel.remove(f)
                                        Toast.makeText(ctx, "Запись удалена", Toast.LENGTH_SHORT).show()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("✕", color = AccentRed, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
