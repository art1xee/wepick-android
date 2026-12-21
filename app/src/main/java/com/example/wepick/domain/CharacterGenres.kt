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

// Номера жанров -> названия на нужном языке.
// Номер, которого нет в списке, пропускаем, а не падаем
fun genreNames(indices: List<Int>, names: List<String>): List<String> {
    return indices.mapNotNull { index ->
        names.getOrNull(index)
    }
}

// Названия жанров на текущем языке: ищем индекс по EN-названию
fun localizedGenres(enNames: List<String>, lang: String): List<String> {
    val en = GenresData.GENRES[Language.EN].orEmpty()
    val localized = GenresData.GENRES[lang].orEmpty()
    return enNames.mapNotNull { name -> localized.getOrNull(en.indexOf(name)) }
}


