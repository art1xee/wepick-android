package com.example.wepick.data.local

import com.example.wepick.data.model.ContentType
import com.example.wepick.util.Language


object GenresData {
    val GENRES = mapOf(
        "ua" to listOf(
            "Бойовик",
            "Пригоди",
            "Комедія",
            "Драма",
            "Романтика",
            "Фентезі",
            "Наукова фантастика",
            "Містика / Детектив",
            "Жахи",
            "Трилер",
            "Повсякденність",
            "Спорт",
            "Надприродне",
            "Історичний",
            "Військовий",
            "Кримінал",
            "Мультфільм",
            "Документальний",
            "Сімейний",
            "Вестерн",
            "Музика",
            "Реаліті-шоу",
            "Дитячий",
            "Психологічний",
            "Меха",
            "Ісекай",
            "Школа"
        ),
        "ru" to listOf(
            "Боевик",
            "Приключения",
            "Комедия",
            "Драма",
            "Романтика",
            "Фэнтези",
            "Научная фантастика",
            "Мистика / Детектив",
            "Ужасы",
            "Триллер",
            "Повседневность",
            "Спорт",
            "Сверхъестественное",
            "Исторический",
            "Военный",
            "Криминал",
            "Мультфильм",
            "Документальный",
            "Семейный",
            "Вестерн",
            "Музыка",
            "Реалити-шоу",
            "Детский",
            "Психологический",
            "Меха",
            "Исекай",
            "Школа"
        ),
        "en" to listOf(
            "Action",
            "Adventure",
            "Comedy",
            "Drama",
            "Romance",
            "Fantasy",
            "Sci-Fi",
            "Mystery",
            "Horror",
            "Thriller",
            "Slice of Life",
            "Sports",
            "Supernatural",
            "Historical",
            "War",
            "Crime",
            "Animation",
            "Documentary",
            "Family",
            "Western",
            "Music",
            "Reality",
            "Kids",
            "Psychological",
            "Mecha",
            "Isekai",
            "School"
        )
    )

    // Жанр, которого нет в карте выбранного типа, toApiGenreIds пропускает, а isGenreSupported прячет на экране Genres.
    // Только в Jikan: Slice of Life, Sports, Supernatural, Psychological, Mecha, Isekai, School.
    // Только в TMDB: Animation, Documentary, Family, Western (Music ещё и в Jikan, Reality и Kids только у TV).
    // У TV в TMDB нет Romance, Horror, Thriller, Historical, Music.
    val tmdbMovieGenreIds = mapOf(
        "Action" to 28, "Adventure" to 12, "Comedy" to 35, "Drama" to 18,
        "Romance" to 10749, "Fantasy" to 14, "Sci-Fi" to 878, "Mystery" to 9648,
        "Horror" to 27, "Thriller" to 53, "Historical" to 36, "War" to 10752, "Crime" to 80,
        "Animation" to 16, "Documentary" to 99, "Family" to 10751, "Western" to 37, "Music" to 10402
    )

    val tmdbTvGenreIds = mapOf(
        "Action" to 10759, "Adventure" to 10759, "Comedy" to 35, "Drama" to 18,
        "Fantasy" to 10765, "Sci-Fi" to 10765, "Mystery" to 9648, "War" to 10768, "Crime" to 80,
        "Animation" to 16, "Documentary" to 99, "Family" to 10751, "Western" to 37,
        "Reality" to 10764, "Kids" to 10762
    )

    val jikanGenreIds = mapOf(
        "Action" to 1, "Adventure" to 2, "Comedy" to 4, "Drama" to 8,
        "Romance" to 22, "Fantasy" to 10, "Sci-Fi" to 24, "Mystery" to 7,
        "Horror" to 14, "Thriller" to 41, "Slice of Life" to 36,
        "Sports" to 30, "Supernatural" to 37, "Historical" to 13,
        "War" to 38,
        // 68 = Organized Crime (50 у MAL это Adult Cast)
        "Crime" to 68,
        "Music" to 19, "Psychological" to 40, "Mecha" to 18, "Isekai" to 62, "School" to 23
    )

    fun isGenreSupported(index: Int, type: ContentType?): Boolean {
        val name = GENRES[Language.EN]!![index]
        return when (type) {
            ContentType.Movie -> name in tmdbMovieGenreIds
            ContentType.Tv -> name in tmdbTvGenreIds
            ContentType.Anime, null -> name in jikanGenreIds
        }
    }
}