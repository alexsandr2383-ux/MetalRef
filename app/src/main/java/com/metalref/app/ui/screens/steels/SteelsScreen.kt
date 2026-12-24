package com.metalref.app.ui.screens.steels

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.metalref.app.domain.steel.SteelReference
import com.metalref.app.ui.components.*
import com.metalref.app.ui.screens.favorites.FavoritesViewModel
import com.metalref.app.ui.theme.*

private val STEELS = SteelReference.STEELS

@Composable
fun SteelsScreen(
    navController: NavController,
    favoritesViewModel: FavoritesViewModel = hiltViewModel()
) {
    val ctx = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) STEELS else STEELS.filter {
            it.gost.lowercase().contains(q) || it.din.lowercase().contains(q) ||
                it.aisi.lowercase().contains(q) || it.note.lowercase().contains(q)
        }
    }

    Column(Modifier.fillMaxSize().background(BgDeep)) {
        MetalHeader("МАРКИ СТАЛЕЙ", "ГОСТ ↔ DIN ↔ AISI", { navController.popBackStack() })
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionCard("🔍  ПОИСК") {
                CalcField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Марка: 45, 40Х, 12Х18Н10Т, 1045…"
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Найдено: ${filtered.size} из ${STEELS.size}",
                        color = TextDim, fontSize = 12.sp, modifier = Modifier.weight(1f)
                    )
                    if (query.isNotBlank()) {
                        ChipButton("✕  Очистить", false, { query = "" })
                    }
                }
                Spacer(Modifier.height(8.dp))
                SmallNote("Соответствие марок приблизительное — по химическому составу и назначению. Аналоги (*) и знаки «≈» требуют проверки по стандарту и механическим свойствам. Для ответственных деталей сверяйтесь с сертификатом и ГОСТ/EN/ASTM.")
            }
            if (filtered.isEmpty()) {
                SmallNote("Ничего не найдено. Попробуйте ввести часть марки: 40, 18Н10, 1045.", warn = true)
            } else {
                filtered.forEach { s ->
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                            .background(BgCard).border(1.dp, GoldDark, RoundedCornerShape(10.dp))
                            .padding(horizontal = 14.dp, vertical = 11.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(s.gost, color = GoldBright, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .semantics { contentDescription = "Сохранить марку ${s.gost} в избранное" }
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(BgCardAlt)
                                    .border(1.dp, GoldDark, RoundedCornerShape(6.dp))
                                    .clickable {
                                        favoritesViewModel.add(
                                            "Сталь", s.gost,
                                            "${s.din} · ${s.aisi}", 0
                                        )
                                        Toast.makeText(ctx, "Марка ${s.gost} сохранена в избранное", Toast.LENGTH_SHORT).show()
                                    },
                                contentAlignment = Alignment.Center
                            ) { Text("★", color = Gold, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                            Spacer(Modifier.width(6.dp))
                            Text("ГОСТ / РФ", color = TextDim, fontSize = 10.sp, letterSpacing = 0.8.sp)
                        }
                        Spacer(Modifier.height(5.dp))
                        Row {
                            Text("DIN / EN", color = TextDim, fontSize = 11.sp, modifier = Modifier.width(72.dp))
                            Text(s.din, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        }
                        Row(Modifier.padding(top = 2.dp)) {
                            Text("AISI / SAE", color = TextDim, fontSize = 11.sp, modifier = Modifier.width(72.dp))
                            Text(s.aisi, color = SteelBlue, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(s.note, color = TextSecond, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }
            }
        }
    }
}
