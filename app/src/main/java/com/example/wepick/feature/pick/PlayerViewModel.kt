package com.example.wepick.feature.pick

import android.util.Log.e
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wepick.data.local.Character
import com.example.wepick.data.model.ContentType
import com.example.wepick.data.repository.FirebaseUserRepository
import com.example.wepick.domain.pickGenres
import com.example.wepick.domain.repository.UserRepository
import com.example.wepick.util.GenreStep
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class PlayerViewModel(
    private val userRepository: UserRepository = FirebaseUserRepository()
) : ViewModel() {
    companion object {
        // Сколько жанров можно выбрать в одном списке (лайки или дизлайки)
        const val MAX_GENRES = 3

        // Максимальная длина имени друга
        const val MAX_FRIEND_NAME = 20
    }

    // Ссылка на фото профиля, null = фото нет
    var userPhotoUrl: String? by mutableStateOf(null)

    // Names
    var userName: String by mutableStateOf("")
    var friendName by mutableStateOf("")

    // true - на Genres видна заставка смены игрока ("Теперь выбирает ...")
    var isPlayerSwitching by mutableStateOf(false)
        private set

    // Partner
    var isPartnerFriend by mutableStateOf(false)
    var selectedCharacterName by mutableStateOf("")

    fun selectCharacter(name: String) {
        selectedCharacterName = name
    }

    // Сохраняет имя друга: без пробелов по краям и не длиннее MAX_FRIEND_NAME
    fun updateFriendName(name: String) {
        friendName = name.trim().take(MAX_FRIEND_NAME)
    }

    init {
        viewModelScope.launch {
            userRepository.authStateFlow.collect { isAuth ->
                if (isAuth) {
                    loadUserProfile()
                } else {
                    userName = ""
                    userPhotoUrl = null
                }
            }
        }
    }

    // Active player and step
    var activePlayer by mutableIntStateOf(1)
    var currentStep by mutableStateOf(GenreStep.DISLIKES)

    // Самая первая фаза экрана Genres (игрок 1, дизлайки): "назад" отсюда закрывает экран
    val isFirstGenrePhase: Boolean
        get() = activePlayer == 1 && currentStep == GenreStep.DISLIKES

    // Шаг назад по фазам Genres: лайки -> дизлайки того же игрока,
    // дизлайки игрока 2 -> лайки игрока 1. С первой фазы ничего не делает.
    // Выбранные жанры не трогаем, чтобы при возврате выбор сохранился
    fun prevStep() {
        if (currentStep == GenreStep.LIKES) {
            currentStep = GenreStep.DISLIKES
        } else if (activePlayer == 2 && currentStep == GenreStep.DISLIKES) {
            activePlayer = 1
            currentStep = GenreStep.LIKES
            // Если "назад" нажали, пока висит заставка, прячем её сразу
            isPlayerSwitching = false
        }
    }

    // Decades
    val decades = listOf(1920, 1930, 1940, 1950, 1960, 1970, 1980, 1990, 2000, 2010, 2020)
    var selectedDecade by mutableIntStateOf(2000)
    var selectedDecadeFriend by mutableIntStateOf(2000)


    // Стрелки на табло: листаем на 1 десятилетие вперёд или назад
    fun nextDecade() = changeDecade(+1)
    fun prevDecade() = changeDecade(-1)

    // Декада игрока, который сейчас выбирает
    val currentDecade: Int
        get() = if (activePlayer == 1) selectedDecade else selectedDecadeFriend

    // Назад можно, если текущее десятилетие не первое в списке
    val canGoPrev: Boolean
        get() = currentDecade != decades.firstOrNull()

    // Вперёд можно, если текущее десятилетие не последнее в списке
    val canGoNext: Boolean
        get() = currentDecade != decades.lastOrNull()

    private fun changeDecade(step: Int) {
        val nextIndex = decades.indexOf(currentDecade) + step
        if (nextIndex !in decades.indices) return
        val newValue = decades[nextIndex]
        if (activePlayer == 1) selectedDecade = newValue else selectedDecadeFriend = newValue
    }

    // Genres
    private val _selectedDislikes = mutableStateListOf<Int>()
    val selectedDislikes: List<Int> = _selectedDislikes

    private val _selectedLikes = mutableStateListOf<Int>()
    val selectedLikes: List<Int> = _selectedLikes

    private val _selectedDislikesFriend = mutableStateListOf<Int>()
    val selectedDislikesFriend: List<Int> = _selectedDislikesFriend

    private val _selectedLikesFriend = mutableStateListOf<Int>()
    val selectedLikesFriend: List<Int> = _selectedLikesFriend


    // Жанр нельзя выбрать в одном списке, если он уже есть в противоположном у этого же участника
    fun isGenreLocked(index: Int, isDislike: Boolean): Boolean {
        val opposite = if (activePlayer == 1) {
            if (isDislike) _selectedLikes else _selectedDislikes
        } else {
            if (isDislike) _selectedLikesFriend else _selectedDislikesFriend
        }
        return opposite.contains(index)
    }

    fun toggleGenre(index: Int, isDislike: Boolean) {
        if (isGenreLocked(index, isDislike)) return
        val list = if (activePlayer == 1) {
            if (isDislike) _selectedDislikes else _selectedLikes
        } else {
            if (isDislike) _selectedDislikesFriend else _selectedLikesFriend
        }
        if (list.contains(index)) list.remove(index)
        else if (list.size < MAX_GENRES) list.add(index)
    }

    fun prepareForGenres() {
        activePlayer = 1
        currentStep = GenreStep.DISLIKES
        _selectedDislikes.clear()
        _selectedLikes.clear()
        _selectedLikesFriend.clear()
        _selectedDislikesFriend.clear()
        isPlayerSwitching = false
        // У нового аккаунта профиль создаётся уже после входа, а подписка на вход
        // сработала раньше: имя пустое. Подгружаем его перед подбором
        if (userName.isBlank()) loadUserProfile()
    }

    // Error (заблокированное действие)
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun showLockedError(message: String) {
        viewModelScope.launch {
            errorMessage = message
            delay(2000.milliseconds)
            errorMessage = null
        }
    }

    // Character
    fun generateCharacterFullProfile(character: Character, type: ContentType) {
        val likes = pickGenres(character.likes, type)
        val dislikes = pickGenres(character.dislikes, type)
        val decade = character.decade

        _selectedLikesFriend.clear()
        _selectedLikesFriend.addAll(likes)
        _selectedDislikesFriend.clear()
        _selectedDislikesFriend.addAll(dislikes)
        selectedDecadeFriend = decade
    }

    // Сбрасывает данные подбора для "Начать сначала".
    // Имя и фото пользователя не трогаем: это данные аккаунта,
    // их очищает подписка на authStateFlow при выходе
    fun reset() {
        friendName = ""
        isPartnerFriend = false
        selectedCharacterName = ""
        activePlayer = 1
        currentStep = GenreStep.DISLIKES
        selectedDecade = 2000
        selectedDecadeFriend = 2000
        _selectedDislikes.clear()
        _selectedLikes.clear()
        _selectedDislikesFriend.clear()
        _selectedLikesFriend.clear()
    }


    // Загружает имя и аватарку пользователя для экранов Genres и Summary
    fun loadUserProfile() {
        viewModelScope.launch {
            userRepository.getUserProfile()
                .onSuccess { profile ->
                    userName = profile?.name ?: ""
                    userPhotoUrl = profile?.photoUrl
                }
                .onFailure { e ->
                    e("PlayerViewModel", "Error loading userName or userPhotoUrl", e)
                }
        }
    }

    // Ход переходит к другу: дизлайки игрока 2 и заставка с его именем
    fun switchToFriend() {
        activePlayer = 2
        currentStep = GenreStep.DISLIKES
        isPlayerSwitching = true
    }

    fun confirmPlayerReady() {
        isPlayerSwitching = false
    }

}
