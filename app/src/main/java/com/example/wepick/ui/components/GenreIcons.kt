package com.example.wepick.ui.components

import androidx.annotation.DrawableRes
import com.example.wepick.R

// Иконка жанра по его английскому названию (ключи из GENRES[Language.EN])
@DrawableRes
fun genreIconRes(enName: String): Int = when (enName) {
    "Action" -> R.drawable.ic_genre_action
    "Adventure" -> R.drawable.ic_genre_adventure
    "Comedy" -> R.drawable.ic_genre_comedy
    "Drama" -> R.drawable.ic_genre_drama
    "Romance" -> R.drawable.ic_genre_romance
    "Fantasy" -> R.drawable.ic_genre_fantasy
    "Sci-Fi" -> R.drawable.ic_genre_scifi
    "Mystery" -> R.drawable.ic_genre_mystery
    "Horror" -> R.drawable.ic_genre_horror
    "Thriller" -> R.drawable.ic_genre_thriller
    "Historical" -> R.drawable.ic_genre_historical
    "War" -> R.drawable.ic_genre_war
    "Crime" -> R.drawable.ic_genre_crime
    "Slice of Life" -> R.drawable.ic_genre_slice_of_life
    "Sports" -> R.drawable.ic_genre_sports
    "Supernatural" -> R.drawable.ic_genre_supernatural
    "Animation" -> R.drawable.ic_genre_animation
    "Documentary" -> R.drawable.ic_genre_documentary
    "Family" -> R.drawable.ic_genre_family
    "Western" -> R.drawable.ic_genre_western
    "Music" -> R.drawable.ic_genre_music
    "Reality" -> R.drawable.ic_genre_reality
    "Kids" -> R.drawable.ic_genre_kids
    "Psychological" -> R.drawable.ic_genre_psychological
    "Mecha" -> R.drawable.ic_genre_mecha
    "Isekai" -> R.drawable.ic_genre_isekai
    "School" -> R.drawable.ic_genre_school
    else -> R.drawable.ic_genre_adventure // нейтральная иконка для неизвестного жанра
}
