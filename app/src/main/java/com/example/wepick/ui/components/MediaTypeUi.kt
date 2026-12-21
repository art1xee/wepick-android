package com.example.wepick.ui.components

import androidx.compose.ui.graphics.Color
import com.example.wepick.R
import com.example.wepick.ui.theme.Anime
import com.example.wepick.ui.theme.Movie
import com.example.wepick.ui.theme.Series

// Цвет плашки типа: те же, что у плиток на Home
fun typeColor(mediaType: String): Color = when (mediaType) {
    "tv" -> Series
    "anime" -> Anime
    else -> Movie
}

// Название типа для плашки ("Фильмы" / "Сериалы" / "Аниме")
fun typeLabelRes(mediaType: String): Int = when (mediaType) {
    "tv" -> R.string.favorite_filter_tv
    "anime" -> R.string.favorite_filter_anime
    else -> R.string.favorite_filter_movie
}
