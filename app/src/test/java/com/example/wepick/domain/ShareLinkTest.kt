package com.example.wepick.domain

import com.example.wepick.data.model.ContentItem
import org.junit.Assert.assertEquals
import org.junit.Test

class ShareLinkTest {

    // Заготовка тайтла: в тестах меняем только id и mediaType
    private fun item(id: Int, mediaType: String) = ContentItem(
        id = id,
        title = "Inception",
        posterPath = null,
        overview = "",
        mediaType = mediaType,
        releaseDate = "2010",
    )

    @Test
    fun movie_linksToTmdbMovie() {
        // Arrange: готовим данные
        val movie = item(id = 27205, mediaType = "movie")
        // Act: вызываем функцию
        val url = shareUrl(movie)
        // Assert: сравниваем (сначала ожидаемое, потом фактическое)
        assertEquals("https://www.themoviedb.org/movie/27205", url)
    }

    @Test
    fun tv_linksToTmdbTv() {
        // Arrange: готовим данные
        val tvShow = item(id = 27205, mediaType = "tv")
        // Act: вызываем функцию
        val url = shareUrl(tvShow)
        // Assert: сравниваем (сначала ожидаемое, потом фактическое)
        assertEquals("https://www.themoviedb.org/tv/27205", url)
    }

    @Test
    fun anime_linksToMAL() {
        // Arrange: готовим данные
        val anime = item(id = 27205, mediaType = "anime")
        // Act: вызываем функцию
        val url = shareUrl(anime)
        // Assert: сравниваем (сначала ожидаемое, потом фактическое)
        assertEquals("https://myanimelist.net/anime/27205", url)
    }

    @Test
    fun unknownType_linksToTmdbHome() {
        // Arrange: готовим данные
        val unknown = item(id = 27205, mediaType = "")
        // Act: вызываем функцию
        val url = shareUrl(unknown)
        // Assert: сравниваем (сначала ожидаемое, потом фактическое)
        assertEquals("https://www.themoviedb.org", url)
    }
}


