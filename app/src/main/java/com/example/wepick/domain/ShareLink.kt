package com.example.wepick.domain

import com.example.wepick.data.model.ContentItem

// Ссылка на страницу тайтла для кнопки "Поделиться".
// Фильмы и сериалы ведут на TMDB, аниме на MyAnimeList (Jikan берёт id оттуда).
// Слово в адресе TMDB совпадает с mediaType: movie / tv
fun shareUrl(item: ContentItem): String = when (item.mediaType) {
    "movie" -> "https://www.themoviedb.org/movie/${item.id}"
    "tv" -> "https://www.themoviedb.org/tv/${item.id}"
    "anime" -> "https://myanimelist.net/anime/${item.id}"
    // Неизвестный тип: даём рабочую ссылку на главную, а не пустую строку
    else -> "https://www.themoviedb.org"
}
