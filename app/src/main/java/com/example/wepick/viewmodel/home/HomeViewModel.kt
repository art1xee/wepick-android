package com.example.wepick.viewmodel.home

import android.util.Log.e
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wepick.data.local.characterList
import com.example.wepick.data.model.ContentType
import com.example.wepick.data.repository.FirebaseUserRepository
import com.example.wepick.domain.characterOfDay
import com.example.wepick.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

class HomeViewModel(
    private val userRepository: UserRepository = FirebaseUserRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userRepository.authStateFlow.collect { isAuth ->
                if (isAuth) {
                    loadUserInfo()
                    loadCharacterOfDay()
                } else {
                    _uiState.update {
                        it.copy(
                            userName = "",
                            userPhotoUrl = null
                        )
                    }
                }
            }
        }
    }


    fun loadUserInfo() {
        viewModelScope.launch {
            userRepository.getUserProfile()
                .onSuccess { profile ->
                    _uiState.update {
                        it.copy(
                            userName = profile?.name ?: "",
                            userPhotoUrl = profile?.photoUrl
                        )
                    }
                }
                .onFailure { e ->
                    e("HomeViewModel", "Error loading userName or userPhotoUrl", e)
                }
        }
    }

    fun loadCharacterOfDay() {
        val calendar = Calendar.getInstance()
        _uiState.update {
            it.copy(
                characterOfDay = characterOfDay(
                    dayOfYear = calendar.get(Calendar.DAY_OF_YEAR),
                    characters = characterList
                )
            )
        }

    }

    fun selectContentType(type: ContentType) {
        _uiState.update {
            it.copy(
                selectedType = if (it.selectedType == type) null else type
            )
        }
    }


}