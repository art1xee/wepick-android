package com.example.wepick.viewmodel.home

import com.example.wepick.data.local.Character
import com.example.wepick.data.model.ContentType

data class HomeUiState(
    val userName: String = "",
    val userPhotoUrl: String? = null,
    val selectedType: ContentType? = null,
    val characterOfDay: Character? = null
)