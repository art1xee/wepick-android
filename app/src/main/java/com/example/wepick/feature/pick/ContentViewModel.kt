package com.example.wepick.feature.pick

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wepick.BuildConfig
import com.example.wepick.data.local.GenresData
import com.example.wepick.data.model.ContentItem
import com.example.wepick.data.model.ContentType
import com.example.wepick.data.model.jikan.AnimeItem
import com.example.wepick.data.model.jikan.toContentItem
import com.example.wepick.data.model.tmdb.toContentItem
import com.example.wepick.data.network.RetrofitClient
import com.example.wepick.domain.buildMatchPlan
import com.example.wepick.util.Language
import com.example.wepick.util.Paging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class ContentViewModel : ViewModel() {
    private val _items = mutableStateOf<List<ContentItem>>(emptyList())
    val items: State<List<ContentItem>> = _items

    private var matchJob: Job? = null
    private var pool: List<ContentItem> = emptyList()
    private var batchStart: Int = 0

    private val _isMatching = mutableStateOf(false)
    val isMatching: State<Boolean> = _isMatching

    init {
        loadContent(ContentType.Movie, BuildConfig.TMDB_API_KEY)
        loadContent(ContentType.Tv, BuildConfig.TMDB_API_KEY)
        loadContent(ContentType.Anime, BuildConfig.JIKAN_BASE_URL)
    }

    private fun setPool(items: List<ContentItem>) {
        pool = items
        batchStart = 0
        emitCurrentBatch()
    }

    private fun emitCurrentBatch() {
        if (pool.isEmpty()) {
            _items.value = emptyList()
            return
        }
        val end = minOf(batchStart + Paging.BATCH_SIZE, pool.size)
        _items.value = pool.subList(batchStart, end)
    }

    fun showNextBatch() {
        if (pool.isEmpty()) return
        batchStart += Paging.BATCH_SIZE
        if (batchStart >= pool.size) batchStart = 0
        emitCurrentBatch()
    }

    fun loadContent(type: ContentType, apiKey: String) {
        viewModelScope.launch {
            try {
                val contentList: List<ContentItem> = when (type) {
                    ContentType.Movie -> RetrofitClient.instanceTmdb.getPopularMovies(apiKey).results.map { it.toContentItem() }
                    ContentType.Tv -> RetrofitClient.instanceTmdb.getPopularTV(apiKey).results.map { it.toContentItem() }
                    ContentType.Anime -> RetrofitClient.instanceJikan.getTopAnime().data.map { it.toContentItem() }
                }
                _items.value = contentList
            } catch (e: Exception) {
                println("CAUGHT ERROR: ${e.message} ")
            }
        }
    }

    fun processMatches(
        type: ContentType,
        selectedLikes: List<Int>,
        selectedLikesFriend: List<Int>,
        selectedDislikes: List<Int>,
        selectedDislikesFriend: List<Int>,
        selectedDecade: Int,
        selectedDecadeFriend: Int,
        onDone: () -> Unit,
    ) {
        matchJob?.cancel()
        _isMatching.value = true
        matchJob = viewModelScope.launch {
            try {
                val plan = buildMatchPlan(
                    likes = selectedLikes,
                    likesFriend = selectedLikesFriend,
                    dislikes = selectedDislikes,
                    dislikesFriend = selectedDislikesFriend,
                    decade = selectedDecade,
                    decadeFriend = selectedDecadeFriend
                )

                val dislikesIds = toApiGenreIds(plan.allDislikes, type)
                val likesIds = toApiGenreIds(plan.commonLikes, type)

                // Дизлайк важнее: жанр, который кто-то из участников не любит, не может быть общим лайком
                // Сравниваем id API, а не номера жанров: у сериалов два жанра бывают с одним id (Action и Adventure = 10759)
                val genreIds = likesIds.filter { it !in dislikesIds }

                val minYear = plan.yearFrom
                val maxYear = plan.yearTo

                // Пустой список -> null, тогда Retrofit не добавит параметр в запрос
                val withoutGenres = dislikesIds.takeIf { it.isNotEmpty() }?.joinToString(",")
                // Пустой список общих жанров -> null, чтобы не отправлять with_genres=""
                val withGenres = genreIds.takeIf { it.isNotEmpty() }?.joinToString("|")

                when (type) {
                    ContentType.Anime -> performJikanSearch(
                        // Jikan: genres=1,4 значит "все жанры сразу" (И), выдача сужается,
                        // поэтому передаём только один общий жанр (первый)
                        genreIds.firstOrNull()?.toString(),
                        withoutGenres,
                        minYear,
                        maxYear
                    )

                    else -> performTmdbDiscover(
                        type,
                        withGenres,
                        withoutGenres,
                        minYear,
                        maxYear
                    )
                }
                onDone()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Search Error: ${e.message}")
            } finally {
                _isMatching.value = false
            }
        }
    }

    // Переводит номера жанров из нашего списка в id жанров для API
    private fun toApiGenreIds(indices: List<Int>, type: ContentType): List<Int> {
        // Таблица жанров зависит от типа контента; when без else: компилятор проверит все варианты
        val genreIdsByName = when (type) {
            ContentType.Anime -> GenresData.jikanGenreIds
            ContentType.Movie -> GenresData.tmdbMovieGenreIds
            ContentType.Tv -> GenresData.tmdbTvGenreIds
        }
        return indices.mapNotNull { index ->
            GenresData.GENRES[Language.EN]?.getOrNull(index)
        }
            .mapNotNull { englishGenre -> genreIdsByName[englishGenre] } // жанра нет в таблице -> пропускаем
            .distinct() // у TV Action и Adventure дают один id 10759
    }

    private suspend fun performJikanSearch(
        genreIds: String?,
        withoutGenres: String?,
        startYear: Int,
        endYear: Int
    ) {
        val startDate = "$startYear-01-01"
        val endDate = "$endYear-12-31"
        val results = mutableListOf<AnimeItem>()

        for (page in 1..Paging.MAX_PAGES) {
            if (page > 1) delay(Paging.JIKAN_DELAY_MS)

            try {
                val response = RetrofitClient.instanceJikan.searchAnime(
                    genres = genreIds,
                    genresExclude = withoutGenres,
                    page = page,
                    startDate = startDate,
                    endDate = endDate,
                )

                val pageData = response.data
                if (pageData.isEmpty()) break
                results += pageData

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Jikan page $page error: ${e.message}")

                if (e.message?.contains("429") == true) {
                    delay(2000)
                }
            }
        }

        val deduped = results.distinctBy { it.malId }.map { it.toContentItem() }
        println("Jikan search finished: raw=${results.size}, deduped=${deduped.size}")
        setPool(deduped)
    }


    private suspend fun performTmdbDiscover(
        type: ContentType,
        genres: String?,
        withoutGenres: String?,
        start: Int,
        end: Int
    ) = coroutineScope {
        val responses = (1..Paging.MAX_PAGES).map { page ->
            async {
                try {
                    if (type == ContentType.Movie) {
                        RetrofitClient.instanceTmdb.getDiscoveryMovie(
                            apiKey = BuildConfig.TMDB_API_KEY,
                            genres = genres,
                            dateStart = "$start-01-01",
                            dateEnd = "$end-12-31",
                            withoutGenres = withoutGenres,
                            page = page,
                        )
                    } else {
                        RetrofitClient.instanceTmdb.getDiscoveryTV(
                            apiKey = BuildConfig.TMDB_API_KEY,
                            genres = genres,
                            dateStart = "$start-01-01",
                            dateEnd = "$end-12-31",
                            withoutGenres = withoutGenres,
                            page = page,
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    println("TMDB page $page error: ${e.message}")
                    null
                }
            }
        }.awaitAll().filterNotNull()
        setPool(
            responses
                .flatMap { it.results }
                .distinctBy { it.id }
                .map { it.toContentItem() }
        )
    }

    fun resetItems() {
        matchJob?.cancel()
        pool = emptyList()
        batchStart = 0
        _items.value = emptyList()
        loadContent(ContentType.Movie, BuildConfig.TMDB_API_KEY)
        loadContent(ContentType.Tv, BuildConfig.TMDB_API_KEY)
        loadContent(ContentType.Anime, BuildConfig.JIKAN_BASE_URL)
    }
}