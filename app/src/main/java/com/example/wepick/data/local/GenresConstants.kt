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
            "Кримінал"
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
            "Криминал"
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
            "Crime"
        )
    )

    // Жанров без аналога в TMDB (Slice of Life, Sports, Supernatural; у TV ещё Romance, Horror,
    // Thriller, Historical) в картах нет: toApiGenreIds их пропускает, а isGenreSupported прячет на экране Genres.
    // Для аниме эти жанры работают через jikanGenreIds.
    val tmdbMovieGenreIds = mapOf(
        "Action" to 28, "Adventure" to 12, "Comedy" to 35, "Drama" to 18,
        "Romance" to 10749, "Fantasy" to 14, "Sci-Fi" to 878, "Mystery" to 9648,
        "Horror" to 27, "Thriller" to 53, "Historical" to 36, "War" to 10752, "Crime" to 80
    )

    val tmdbTvGenreIds = mapOf(
        "Action" to 10759, "Adventure" to 10759, "Comedy" to 35, "Drama" to 18,
        "Fantasy" to 10765, "Sci-Fi" to 10765, "Mystery" to 9648, "War" to 10768, "Crime" to 80
    )

    val jikanGenreIds = mapOf(
        "Action" to 1, "Adventure" to 2, "Comedy" to 4, "Drama" to 8,
        "Romance" to 22, "Fantasy" to 10, "Sci-Fi" to 24, "Mystery" to 7,
        "Horror" to 14, "Thriller" to 41, "Slice of Life" to 36,
        "Sports" to 30, "Supernatural" to 37, "Historical" to 13,
        "War" to 38, "Crime" to 50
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