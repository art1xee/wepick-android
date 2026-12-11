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

    // Сердечко: тайтл уже в избранном - убираем, нет - добавляем.
    // Старый список не меняем, а собираем новый: StateFlow замечает только новый объект
    fun toggleFavorite(item: ContentItem) {
        // Берём текущее состояние из _uiState, а не создаём новое пустое через FavoritesUiState()
        val state = _uiState.value
        val newItems = if (state.isFavorite(item)) {
            // оставляем все тайтлы, кроме этого: другой id ИЛИ другой тип
            state.items.filter { it.id != item.id || it.mediaType != item.mediaType }
        } else {
            // старый список + этот тайтл
            state.items + item
        }

        _uiState.update { it.copy(items = newItems) }
    }
}