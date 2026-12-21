package com.example.wepick.feature.favorite

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wepick.data.model.ContentItem
import com.example.wepick.data.repository.FirebaseUserRepository
import com.example.wepick.domain.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Общая ViewModel избранного для экранов Match (сердечко) и Favorite (список)
class FavoriteViewModel(
    private val userRepository: UserRepository = FirebaseUserRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    // Текущая загрузка избранного: храним, чтобы отменить устаревшую
    private var loadJob: Job? = null

    // Следим за входом и выходом из аккаунта
    init {
        viewModelScope.launch {
            userRepository.authStateFlow.collect { isAuth ->
                if (isAuth) {
                    // вошёл: загружаем избранное из Firestore
                    loadFavorites()
                } else {
                    // вышел: загрузка прошлого аккаунта больше не нужна
                    loadJob?.cancel()
                    // вышел: чистим список, поиск и фильтры, чтобы другой аккаунт не увидел чужое
                    _uiState.update {
                        FavoritesUiState()
                    }
                }

            }
        }
    }

    // Загружает избранное из Firestore и кладёт в state
    private fun loadFavorites() {
        // прошлая загрузка (например, другого аккаунта) больше не нужна
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            userRepository.getFavorites()
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(items = list)
                    }
                }
                .onFailure { e ->
                    Log.e("FavoriteViewModel", "Cannot load favorite list", e)
                }
        }
    }

    // Сердечко: тайтл уже в избранном - убираем, нет - добавляем.
    // Старый список не меняем, а собираем новый: StateFlow замечает только новый объект
    fun toggleFavorite(item: ContentItem, withUndo: Boolean = false) {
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
            // Удалили -> запоминаем тайтл для Snackbar, добавили -> сообщение не нужно
            val newRemoved = if (removing && withUndo) item else null
            val index =
                state.items.indexOfFirst { it.id == item.id && it.mediaType == item.mediaType }
            state.copy(
                items = newItems,
                expanded = newExpanded,
                recentlyRemoved = newRemoved,
                removedIndex = index
            )
        }
        // экран уже обновился, теперь сохраняем то же самое в Firestore
        val nowFavorite = _uiState.value.isFavorite(item)
        viewModelScope.launch {
            val result = if (nowFavorite) {
                userRepository.addFavorite(item)
            } else {
                userRepository.removeFavorite(item)
            }
            result.onFailure { e ->
                Log.e("FavoriteViewModel", "Cannot save favorite list", e)
            }
        }
    }

    // Кнопка "Отменить" в Snackbar: возвращаем только что удалённый тайтл
    fun undoRemove() {
        // Что удалили: сам тайтл
        val removed = _uiState.value.recentlyRemoved ?: return
        _uiState.update { state ->
            // Какой индекс был у этого тайтла
            val index = state.removedIndex
            val newItems = if (index in 0..state.items.size) {
                state.items.take(index) + removed + state.items.drop(index)
            } else {
                state.items + removed
            }
            state.copy(
                items = newItems,
                recentlyRemoved = null
            )
        }
        viewModelScope.launch {
            userRepository.addFavorite(removed).onFailure { e ->
                Log.e("FavoriteViewModel", "Cannot restore favorite", e)
            }
        }
    }

    fun onUndoShown() {
        _uiState.update {
            it.copy(
                recentlyRemoved = null
            )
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
