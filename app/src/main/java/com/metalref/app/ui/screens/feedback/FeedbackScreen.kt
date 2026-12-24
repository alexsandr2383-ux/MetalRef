package com.metalref.app.ui.screens.feedback

import android.widget.Toast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.metalref.app.ui.AppLinks
import com.metalref.app.ui.components.*
import com.metalref.app.ui.theme.*

@Composable
fun FeedbackScreen(navController: NavController) {
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize().background(BgDeep)) {
        MetalHeader("СВЯЗЬ И ОТЗЫВЫ", "Группы MAX и Telegram", { navController.popBackStack() })
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionCard("💬  ГРУППА ОБРАТНОЙ СВЯЗИ") {
                Text(
                    "Задавайте вопросы, сообщайте об ошибках и предлагайте улучшения — автор и опытные пользователи подскажут.",
                    color = TextPrimary, fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                SmallNote(
                    "Группы в MAX и Telegram закрытые: после перехода по ссылке отправьте заявку на вступление. " +
                        "Вопросы по расчётам приветствуются — прикладывайте обозначение резьбы/пластины и что именно не сошлось со стандартом."
                )
                Spacer(Modifier.height(12.dp))
                ChipButton("▶  ОТКРЫТЬ ГРУППУ В MAX", true, {
                    runCatching { uriHandler.openUri(AppLinks.MAX_GROUP) }
                }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                ChipButton("▶  ОТКРЫТЬ ГРУППУ В TELEGRAM", true, {
                    runCatching { uriHandler.openUri(AppLinks.TELEGRAM_GROUP) }
                }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChipButton("📋 MAX", false, {
                        clipboard.setText(AnnotatedString(AppLinks.MAX_GROUP))
                        Toast.makeText(ctx, "Ссылка на MAX скопирована", Toast.LENGTH_SHORT).show()
                    }, Modifier.weight(1f))
                    ChipButton("📋 Telegram", false, {
                        clipboard.setText(AnnotatedString(AppLinks.TELEGRAM_GROUP))
                        Toast.makeText(ctx, "Ссылка на Telegram скопирована", Toast.LENGTH_SHORT).show()
                    }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Text("MAX: " + AppLinks.MAX_GROUP, color = TextDim, fontSize = 11.sp, lineHeight = 16.sp)
                Spacer(Modifier.height(4.dp))
                Text("Telegram: " + AppLinks.TELEGRAM_GROUP, color = TextDim, fontSize = 11.sp, lineHeight = 16.sp)
            }
            SectionCard("ℹ  О ПРОГРАММЕ") {
                SmallNote(
                    "MetalRef — справочник металлообработчика: резьбы, УДГ, допуски и посадки, режимы резания, сменные пластины, вес проката, марки сталей, конвертер единиц.\n" +
                        "Автор: Александр Михайлович Скляров · © 2026"
                )
            }
        }
    }
}
