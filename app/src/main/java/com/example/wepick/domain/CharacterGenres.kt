package com.example.wepick.domain

import com.example.wepick.data.local.GenresData
import com.example.wepick.data.model.ContentType
import com.example.wepick.util.Language

// Жанры персонажа для выбранного типа: первые 3, которые есть в API этого типа.
// Общая функция для подбора (PlayerViewModel) и карточки "Персонаж дня" (HomeScreen)
fun pickGenres(names: List<String>, type: ContentType): List<Int> {
    val enGenres = GenresData.GENRES[Language.EN]!!
    return names.map { name ->
        enGenres.indexOf(name)
    }.filter { index ->
        index != -1 && GenresData.isGenreSupported(index, type)
    }.take(3)
}


