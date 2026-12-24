package com.metalref.app.ui.components

import android.content.Context
import android.content.Intent

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metalref.app.R
import com.metalref.app.ui.AppSettings
import com.metalref.app.ui.theme.*

@Composable
fun MetalHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    action: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCard)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(GoldDark)
                .clickable(onClick = onBack)
                .padding(horizontal = 11.dp, vertical = 8.dp)
        ) {
            Text("←  НАЗАД", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            val titleSize = when {
                title.length > 14 -> if (AppSettings.textScale > 1.15f) 13.sp else 15.sp
                else -> if (AppSettings.textScale > 1.15f) 15.sp else 18.sp
            }
            Text(
                title, color = GoldBright, fontSize = titleSize, fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp, lineHeight = titleSize * 1.15f, maxLines = 2
            )
            Text(
                subtitle, color = TextDim, fontSize = 11.sp, lineHeight = 14.sp,
                maxLines = 2, modifier = Modifier.padding(top = 1.dp)
            )
        }
        if (action != null) {
            Spacer(Modifier.width(8.dp))
            action()
        }
    }
    HorizontalDivider(color = Gold, thickness = 2.dp)
}

@Composable
fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BgCard)
            .border(1.dp, GoldDark, RoundedCornerShape(10.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(BgCardAlt)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(title, color = Gold, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 1.sp)
        }
        HorizontalDivider(color = GoldDark)
        Column(modifier = Modifier.padding(14.dp), content = content)
    }
}

@Composable
fun ChipButton(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) GoldDark else BgInput)
            .border(1.dp, if (selected) Gold else GoldDark, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (selected) GoldBright else TextSecond,
            fontSize = 12.sp,
            lineHeight = 15.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

/** Сетка чипов с одинаковой высотой кнопок в каждой строке. */
@Composable
fun <T> ChipGrid(
    items: List<T>,
    columns: Int,
    label: (T) -> String,
    selected: (T) -> Boolean,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    spacing: Dp = 6.dp,
) {
    val cols = columns.coerceAtLeast(1)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(spacing)) {
        items.chunked(cols).forEach { row ->
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                row.forEach { item ->
                    ChipButton(
                        label(item), selected(item), { onSelect(item) },
                        Modifier.weight(1f).fillMaxHeight()
                    )
                }
                repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Основная кнопка действия (Рассчитать, Перевести, Сохранить). */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 46.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(GoldDark)
            .border(1.dp, Gold, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text, color = GoldBright, fontWeight = FontWeight.Bold,
            fontSize = 13.sp, letterSpacing = 1.sp, textAlign = TextAlign.Center
        )
    }
}

/** Единое поле ввода в стиле приложения. */
@Composable
fun CalcField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    numeric: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 3,
    textSize: TextUnit = if (singleLine) 15.sp else 13.sp,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder?.let { { Text(it, color = TextDim, fontSize = 13.sp) } },
        singleLine = singleLine,
        maxLines = maxLines,
        shape = RoundedCornerShape(8.dp),
        textStyle = TextStyle(fontSize = textSize, lineHeight = if (singleLine) 20.sp else 18.sp),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text,
            imeAction = if (singleLine) ImeAction.Done else ImeAction.Default
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = BgInput,
            unfocusedContainerColor = BgInput,
            disabledContainerColor = BgInput,
            focusedBorderColor = Gold,
            unfocusedBorderColor = GoldDark,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = Gold,
            focusedPlaceholderColor = TextDim,
            unfocusedPlaceholderColor = TextDim,
        )
    )
}

@Composable
fun FieldLabel(text: String) {
    Text(
        text = text.uppercase(),
        color = GoldDim,
        fontSize = 11.sp,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(bottom = 5.dp)
    )
}

@Composable
fun SmallNote(text: String, warn: Boolean = false) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(if (warn) AccentRed.copy(alpha = 0.12f) else BgCardAlt)
            .border(1.dp, if (warn) AccentRed.copy(alpha = 0.5f) else GoldDark, RoundedCornerShape(6.dp))
            .padding(12.dp)
    ) {
        Text(text, color = if (warn) AccentRed else TextSecond, fontSize = 13.sp, lineHeight = 19.sp)
    }
}

/** Логотип приложения (векторная иконка на тёмной подложке). */
@Composable
fun AppLogo(size: Dp = 72.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.22f))
            .background(Color(0xFF0E0A04))
            .border(2.dp, Gold, RoundedCornerShape(size * 0.22f))
            .padding(size * 0.06f),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_app_foreground),
            contentDescription = "Логотип MetalRef",
            modifier = Modifier.fillMaxSize().scale(1.28f)
        )
    }
}

/** Системное «Поделиться» текстом расчёта (мессенджеры, почта, заметки, печать). */
fun shareText(ctx: Context, text: String, subject: String = "MetalRef") {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching { ctx.startActivity(Intent.createChooser(intent, "Поделиться расчётом")) }
}

@Composable
fun ShareButton(
    textProvider: () -> String,
    modifier: Modifier = Modifier,
    label: String = "📤  Поделиться",
    subject: String = "MetalRef",
) {
    val ctx = LocalContext.current
    ChipButton(
        text = label,
        selected = false,
        onClick = {
            val text = textProvider().trim()
            if (text.isNotEmpty()) shareText(ctx, text, subject)
        },
        modifier = modifier
    )
}
