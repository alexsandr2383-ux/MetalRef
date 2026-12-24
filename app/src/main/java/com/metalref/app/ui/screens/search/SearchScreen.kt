package com.metalref.app.ui.screens.search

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.metalref.app.domain.search.AppSearch
import com.metalref.app.ui.components.*
import com.metalref.app.ui.theme.*

@Composable
fun SearchScreen(navController: NavController) {
    var query by rememberSaveable { mutableStateOf("") }
    val sections = remember(query) { AppSearch.searchSections(query) }
    val hits = remember(query) { AppSearch.searchAll(query) }

    Column(Modifier.fillMaxSize().background(BgDeep)) {
        MetalHeader("ПОИСК", "По разделам и справочникам MetalRef", { navController.popBackStack() })
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionCard("🔍  ПОИСК ПО СПРАВОЧНИКУ") {
                CalcField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Резьба, CNMG, ВК8, 45, ISO 1101…"
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (query.isBlank()) "Введите запрос: резьба, пластина, сталь, сплав, стружколом, допуск или раздел"
                    else "Найдено: ${hits.size}",
                    color = TextDim, fontSize = 12.sp, lineHeight = 17.sp
                )
            }

            if (query.isBlank()) {
                Text(
                    "РАЗДЕЛЫ · ${sections.size}",
                    color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
                sections.forEach { s ->
                    SearchRow(s.title, s.subtitle, SteelBlue) { navController.navigate(s.route) }
                }
                SmallNote("Поиск работает офлайн по встроенным справочникам: резьбы, пластины (марки, размеры, державки), марки сталей, твёрдые сплавы ISO 513 и ГОСТ 3882, стружколомы, допуски и разделы приложения.")
            } else if (hits.isEmpty()) {
                SmallNote("Ничего не найдено. Примеры запросов: M10, CNMG, KNUX, ВК8, Т15К6, 40Х, твёрдый сплав, ISO 1101, шероховатость, УДГ.", warn = true)
            } else {
                hits.groupBy { it.category }.forEach { (category, list) ->
                    Text(
                        "${category.uppercase()} · ${list.size}",
                        color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    list.forEach { hit ->
                        SearchRow(hit.title, hit.subtitle, Gold) { navController.navigate(hit.route) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchRow(title: String, subtitle: String, arrowColor: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
            .background(BgCard).border(1.dp, GoldDark, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = GoldBright, fontSize = 14.sp, fontWeight = FontWeight.Bold, lineHeight = 19.sp)
            Text(subtitle, color = TextSecond, fontSize = 12.sp, lineHeight = 17.sp)
        }
        Spacer(Modifier.width(8.dp))
        Text("→", color = arrowColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}
