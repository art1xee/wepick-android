package com.example.wepick.viewmodel.favorite

import com.example.wepick.data.model.ContentItem

// Состояние избранного: фильмы, сериалы и аниме, которые пользователь отметил сердечком
data class FavoritesUiState(
    // Пока храним только в памяти: после перезапуска приложения список пустой
    val items: List<ContentItem> = emptyList(),
) {
    // Есть ли тайтл в избранном. Тот же тайтл = совпали и id, и тип:
    // у фильма и сериала TMDB (и у аниме Jikan) id могут совпасть.
    // Живёт в state, чтобы экран читал его через state и перерисовывался
    fun isFavorite(item: ContentItem): Boolean {
        return items.any { it.id == item.id && it.mediaType == item.mediaType }
    }
}
