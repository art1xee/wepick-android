package com.example.wepick.data.repository

import com.example.wepick.data.model.ContentItem
import com.google.firebase.firestore.DocumentSnapshot

// Имя документа в Firestore, например "movie-550".
// Тип нужен, потому что id у TMDB и Jikan могут совпасть.
fun ContentItem.favoriteDocId(): String = "$mediaType-$id"

// Превращаем тайтл в Map для записи в Firestore.
// addedAt - время добавления, по нему сортируем "Недавние".
fun ContentItem.toFavoriteMap(): Map<String, Any?> = mapOf(
    "id" to id,
    "title" to title,
    "posterPath" to posterPath,
    "overview" to overview,
    "rating" to rating,
    "mediaType" to mediaType,
    "releaseDate" to releaseDate,
    "addedAt" to System.currentTimeMillis()
)

// Обратно: документ Firestore -> ContentItem.
// Если нет id, названия или типа - документ битый, возвращаем null (его пропускаем).
fun DocumentSnapshot.toContentItem(): ContentItem? {
    // Firestore хранит числа как Long, поэтому приводим к Int
    val id = getLong("id")?.toInt() ?: return null
    val title = getString("title") ?: return null
    val mediaType = getString("mediaType") ?: return null
    return ContentItem(
        id = id,
        title = title,
        posterPath = getString("posterPath"),
        overview = getString("overview") ?: "",
        rating = getDouble("rating") ?: 0.0,
        mediaType = mediaType,
        releaseDate = getString("releaseDate") ?: ""
    )
}
