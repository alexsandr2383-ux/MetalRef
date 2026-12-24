package com.metalref.app.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metalref.app.data.db.dao.FavoriteDao
import com.metalref.app.data.db.entity.FavoriteEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val dao: FavoriteDao
) : ViewModel() {

    val favorites: StateFlow<List<FavoriteEntity>> =
        dao.getAllFavorites().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun add(type: String, itemId: String, label: String, sortOrder: Int) {
        viewModelScope.launch {
            if (dao.findFavorite(type, itemId) != null) return@launch
            dao.insert(
                FavoriteEntity(
                    itemType = type,
                    itemId = itemId,
                    customLabel = label.ifBlank { null },
                    sortOrder = sortOrder,
                    groupName = null
                )
            )
        }
    }

    fun remove(favorite: FavoriteEntity) {
        viewModelScope.launch { dao.delete(favorite) }
    }
}
