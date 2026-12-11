package com.example.wepick.viewmodel.favorite

import com.example.wepick.data.model.ContentItem

// Состояние избранного: фильмы, сериалы и аниме, которые пользователь отметил сердечком
data class FavoritesUiState(
    // Пока храним только в памяти: после перезапуска приложения список пустой
    val items: List<ContentItem> = emptyList(),
    // Текст из поля поиска, пустой = без поиска
    val query: String = "",
    // null = все типы, иначе "movie" / "tv" / "anime" (как ContentItem.mediaType)
    val typeFilter: String? = null,
    // Выбранная сортировка
    val sort: FavoriteSort = FavoriteSort.ADDED_NEW
) {
    // Есть ли тайтл в избранном. Тот же тайтл = совпали и id, и тип:
    // у фильма и сериала TMDB (и у аниме Jikan) id могут совпасть.
    // Живёт в state, чтобы экран читал его через state и перерисовывался
    fun isFavorite(item: ContentItem): Boolean {
        return items.any { it.id == item.id && it.mediaType == item.mediaType }
    }

    // Тайтлы, которые видно на экране: поиск по названию, фильтр по типу, сортировка
    fun visibleItems(): List<ContentItem> {
        // Пустой query есть в любом названии, поэтому без поиска проходят все
        val byName = items.filter { contentItem ->
            contentItem.title.contains(query.trim(), ignoreCase = true)
        }
        // null = "Все": список не трогаем
        val byType = if (typeFilter == null) {
            byName
        } else {
            byName.filter { it.mediaType == typeFilter }
        }
        // Сортировка по выбору пользователя
        return when (sort) {
            // Новые тайтлы дописываются в конец списка, поэтому переворачиваем
            FavoriteSort.ADDED_NEW -> byType.reversed()
            // lowercase: иначе маленькие буквы встанут после больших
            FavoriteSort.NAME -> byType.sortedBy { it.title.lowercase() }
            // releaseDate уже год из 4 цифр ("2019", неизвестный = "0000"), take(4) на всякий случай
            FavoriteSort.YEAR_NEW -> byType.sortedByDescending { it.releaseDate.take(4) }
            FavoriteSort.YEAR_OLD -> byType.sortedBy { it.releaseDate.take(4) }
            FavoriteSort.RATING_HIGH -> byType.sortedByDescending { it.rating }
            FavoriteSort.RATING_LOW -> byType.sortedBy { it.rating }
        }
    }
}
