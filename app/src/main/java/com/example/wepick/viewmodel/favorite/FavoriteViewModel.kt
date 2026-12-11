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
        // Всё считаем внутри update из свежего state: двойной тап не потеряется
        _uiState.update { state ->
            // true = тайтл уже в избранном, значит удаляем
            val removing = state.isFavorite(item)
            val newItems = if (removing) {
                // оставляем все тайтлы, кроме этого: другой id ИЛИ другой тип
                state.items.filter { it.id != item.id || it.mediaType != item.mediaType }
            } else {
                // старый список + этот тайтл
                state.items + item
            }
            // Удалили раскрытую карточку: закрываем её, иначе при повторном добавлении она откроется сама
            val newExpanded = if (removing && state.isExpanded(item)) null else state.expanded
            state.copy(items = newItems, expanded = newExpanded)
        }
    }

    // Поиск: экран передаёт текст из поля при каждом изменении
    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    // Фильтр по типу: "movie" / "tv" / "anime", null = показать все
    fun onTypeFilterChange(type: String?) {
        _uiState.update { it.copy(typeFilter = type) }
    }

    // Выбранная сортировка списка
    fun onSortChange(sort: FavoriteSort) {
        _uiState.update { it.copy(sort = sort) }
    }

    // Тап по карточке: открытую закрываем, иначе открываем эту (прошлая закроется сама).
    // Новое значение считаем внутри update из state: двойной тап не потеряется
    fun toggleExpanded(item: ContentItem) {
        _uiState.update { state ->
            val newExpanded = if (state.isExpanded(item)) null else item
            state.copy(expanded = newExpanded)
        }
    }
}
