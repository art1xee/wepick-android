package com.example.wepick.viewmodel.favorite

// Как упорядочить список избранного
enum class FavoriteSort {
    ADDED_NEW,   // сначала добавленные последними (по умолчанию)
    NAME,        // по названию А-Я
    YEAR_NEW,    // сначала новые по году выхода
    YEAR_OLD,    // сначала старые
    RATING_HIGH, // сначала высокий рейтинг
    RATING_LOW,  // сначала низкий
}
