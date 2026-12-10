package com.example.wepick.data.local

import com.example.wepick.R
// class which stores all info about character`s
data class Character(
    val id: String,
    val name: String,
    val imageRes: Int,
    // EN-названия жанров из GenresData.GENRES["en"], самые любимые первыми;
    // берутся первые 3, которые есть у выбранного типа контента
    val likes: List<String>,
    // Нелюбимые жанры: тот же формат и тот же порядок (самые нелюбимые первыми)
    val dislikes: List<String>,
    // Десятилетие персонажа, одно из PlayerViewModel.decades (1920..2020)
    val decade: Int,
)

val characterList = listOf(
    Character(
        id = "joker",
        name = "Joker",
        imageRes = R.drawable.joker,
        likes = listOf("Crime", "Thriller", "Psychological", "Drama", "Mystery"),
        dislikes = listOf("Romance", "Family", "Kids", "Comedy", "Slice of Life"),
        decade = 2010,
    ),
    Character(
        id = "luffy",
        name = "Monkey D. Luffy",
        imageRes = R.drawable.monkey_d_luffy,
        likes = listOf("Adventure", "Action", "Comedy", "Fantasy"),
        dislikes = listOf("Psychological", "Documentary", "Horror", "Historical", "Reality", "War"),
        decade = 2000,
    ),
    Character(
        id = "chopper",
        name = "Chopper",
        imageRes = R.drawable.chopper,
        likes = listOf("Family", "Animation", "Comedy", "Adventure", "Slice of Life"),
        dislikes = listOf("Horror", "Thriller", "War", "Crime", "Western"),
        decade = 2000,
    ),
    Character(
        id = "sherlock",
        name = "Sherlock H.",
        imageRes = R.drawable.sherlock,
        likes = listOf("Mystery", "Crime", "Thriller", "Drama"),
        dislikes = listOf("Romance", "Reality", "Music", "Kids", "Comedy"),
        decade = 2010,
    ),
    Character(
        id = "levi_ackerman",
        name = "Levi Ackerman",
        imageRes = R.drawable.levi_ackerman,
        likes = listOf("Action", "War", "Drama", "Psychological"),
        dislikes = listOf("Comedy", "Romance", "Kids", "Slice of Life", "Family"),
        decade = 2010,
    ),
    Character(
        id = "walter_white",
        name = "Walter White",
        imageRes = R.drawable.walter_white,
        likes = listOf("Crime", "Drama", "Thriller", "Sci-Fi"),
        dislikes = listOf("Comedy", "Romance", "Kids", "Reality", "Music"),
        decade = 2000,
    ),
    Character(
        id = "john_wick",
        name = "John Wick",
        imageRes = R.drawable.john_wick,
        likes = listOf("Action", "Thriller", "Crime", "War"),
        dislikes = listOf("Romance", "Comedy", "Kids", "Family", "Slice of Life"),
        decade = 2010,
    ),
    Character(
        id = "saul_good_man",
        name = "Saul Good Man",
        imageRes = R.drawable.saul_good_man,
        likes = listOf("Comedy", "Crime", "Drama"),
        dislikes = listOf("Horror", "War", "Western", "Sci-Fi"),
        decade = 2000,
    ),
    Character(
        id = "arthur_morgan",
        name = "Arthur M.",
        imageRes = R.drawable.arthur_morgan,
        likes = listOf("Western", "Adventure", "Drama", "Historical"),
        dislikes = listOf("Sci-Fi", "Mecha", "Isekai", "Reality", "Kids", "Romance", "Music"),
        decade = 1960,
    ),
)
