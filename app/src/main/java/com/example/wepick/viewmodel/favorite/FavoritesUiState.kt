package com.example.wepick.viewmodel.favorite

import com.example.wepick.data.model.ContentItem

// Состояние избранного: фильмы, сериалы и аниме, которые пользователь отметил сердечком
data class FavoritesUiState(
    // Пока храним только в памяти: после перезапуска приложения список пустой
    val items: List<ContentItem> = emptyList(),
)
