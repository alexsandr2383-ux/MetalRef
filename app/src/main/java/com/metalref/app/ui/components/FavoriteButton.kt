package com.metalref.app.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.metalref.app.ui.screens.favorites.FavoritesViewModel

/**
 * Кнопка «★ В избранное» для результатов калькуляторов.
 * Сохраняет текстовое представление расчёта в Room (FavoriteEntity).
 */
@Composable
fun SaveToFavoritesButton(
    type: String,
    textProvider: () -> String,
    labelProvider: () -> String = { "" },
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    val vm: FavoritesViewModel = hiltViewModel()
    val ctx = LocalContext.current
    val current = textProvider()
    var savedValue by remember { mutableStateOf<String?>(null) }
    val isSaved = current.isNotBlank() && savedValue == current

    ChipButton(
        text = if (isSaved) "★ Сохранено" else "★ В избранное",
        selected = isSaved,
        onClick = {
            val text = textProvider()
            if (text.isNotBlank()) {
                vm.add(type, text, labelProvider(), 0)
                savedValue = text
                Toast.makeText(ctx, "Сохранено в избранное", Toast.LENGTH_SHORT).show()
            }
        },
        modifier = modifier
    )
}
