package com.example.wepick.data.network

import com.example.wepick.data.model.tmdb.TmdbResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface TmdbApiService {
    @GET("discover/movie")
    suspend fun getDiscoveryMovie(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genres: String?,
        @Query("primary_release_date.gte") dateStart: String,
        @Query("primary_release_date.lte") dateEnd: String,
        @Query("without_genres") withoutGenres: String? = null, // исключаемые жанры, ID через запятую
        @Query("page") page: Int = 1,
        @Query("language") language: String = "ru_RU",
    ): TmdbResponse

    @GET("discover/tv")
    suspend fun getDiscoveryTV(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genres: String?,
        @Query("first_air_date.gte") dateStart: String,
        @Query("first_air_date.lte") dateEnd: String,
        @Query("without_genres") withoutGenres: String? = null, // исключаемые жанры, ID через запятую
        @Query("page") page: Int = 1,
        @Query("language") language: String = "ru_RU",
    ): TmdbResponse
}