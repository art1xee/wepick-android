package com.example.wepick.viewmodel.favorite

import androidx.lifecycle.ViewModel
import com.example.wepick.data.model.ContentItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Общая ViewModel избранного для экранов Match (сердечко) и Favorite (список)
class FavoriteViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    // Есть ли фильм с таким id в избранном
    fun isFavorite(id: Int): Boolean {
        return _uiState.value.items.any { it.id == id }
    }

    // Сердечко: фильм уже в избранном - убираем, нет - добавляем.
    // Старый список не меняем, а собираем новый: StateFlow замечает только новый объект
    fun toggleFavorite(item: ContentItem) {
        val currentItems = _uiState.value.items
        val newItems = if (isFavorite(item.id)) {
            // оставляем все фильмы, кроме этого
            currentItems.filter { it.id != item.id }
        } else {
            // старый список + этот фильм
            currentItems + item
        }

        _uiState.update { it.copy(items = newItems) }
    }
}