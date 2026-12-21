package com.example.wepick.data.network

import com.example.wepick.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val TMDB_BASE_URL = BuildConfig.TMDB_BASE_URL
    private const val JIKAN_BASE_URL = BuildConfig.JIKAN_BASE_URL

    // Логи запросов: в debug видим всё в logcat, в release выключены, иначе api_key из URL попадёт в logcat
    private val logging = HttpLoggingInterceptor().apply {
        level =
            if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
    }
    // Один клиент на оба API, чтобы не собирать одинаковый дважды
    private val client = OkHttpClient.Builder().addInterceptor(logging).build()


    val instanceTmdb: TmdbApiService by lazy {
        val retrofit = Retrofit.Builder()
            .client(client)
            .baseUrl(TMDB_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(TmdbApiService::class.java)
    }

    val instanceJikan: JikanApiService by lazy {
        val retrofit = Retrofit.Builder()
            .client(client)
            .baseUrl(JIKAN_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(JikanApiService::class.java)
    }
}