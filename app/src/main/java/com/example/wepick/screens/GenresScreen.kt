package com.example.wepick.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.wepick.data.local.GenresData
import com.example.wepick.data.model.ContentType
import com.example.wepick.viewmodel.MainViewModel
import com.example.wepick.R
import com.example.wepick.ui.components.SaveGenres
import com.example.wepick.navigation.ScreenNav
import com.example.wepick.ui.theme.AccentRed
import com.example.wepick.ui.theme.Black
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.ui.theme.TextTeal
import com.example.wepick.ui.theme.White
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.wepick.screens.auth.components.AuthErrorBanner
import com.example.wepick.ui.components.PixelTitle
import com.example.wepick.ui.components.genreIconRes
import com.example.wepick.ui.components.RetroCard
import com.example.wepick.ui.theme.FieldBeige
import com.example.wepick.ui.theme.FieldBorder
import com.example.wepick.ui.theme.InkSoft
import com.example.wepick.ui.theme.Muted
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.util.GenreStep
import com.example.wepick.util.Language
import com.example.wepick.util.Players
import com.example.wepick.viewmodel.PlayerViewModel


@Composable
fun GenresScreen(
    navController: NavController,
    viewModel: MainViewModel,
    playerVM: PlayerViewModel,
    modifier: Modifier
) {
    val local = LocalConfiguration.current.locales[0]
    val lang = when (local.language) {
        Language.UK -> Language.UA
        Language.RU -> Language.RU
        else -> Language.EN
    }
    val dislikesStep = playerVM.currentStep == GenreStep.DISLIKES
    val genreList = GenresData.GENRES[lang] ?: emptyList()
    // Английские названия нужны как ключи для иконок
    val enGenres = GenresData.GENRES[Language.EN] ?: emptyList()
    // Тип не выбран (только после сброса) - как в Summary, считаем, что это фильмы
    val selectedType = viewModel.selectedContentType.value ?: ContentType.Movie
    val lockedMessage = stringResource(R.string.genres_error_duplicate)


    val currentPlayerName =
        if (playerVM.activePlayer == 1) playerVM.userName.ifEmpty { Players.PLAYER_1 } else playerVM.friendName.ifEmpty { Players.PLAYER_2 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        if (playerVM.isPartnerFriend) {
            Text(
                text = "${
                    stringResource(
                        R.string.summary_player,
                        playerVM.activePlayer
                    )
                }$currentPlayerName",
                fontFamily = PressStart2P,
                fontSize = 12.sp,
                color = White,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        RetroCard(modifier = Modifier.fillMaxWidth(0.98f)) {
            PixelTitle(
                text = stringResource(
                    if (dislikesStep) R.string.genres_dislike_title else R.string.genres_like_title,
                    currentPlayerName
                ),
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Место под ошибку зарезервировано всегда, сетка не прыгает.
            // Текст запоминаем, чтобы при затухании не пропадал раньше времени
            val errorText = playerVM.errorMessage
            var lastError by remember { mutableStateOf("") }
            if (errorText != null) lastError = errorText
            val errorAlpha by animateFloatAsState(
                targetValue = if (errorText != null) 1f else 0f,
                label = "errorAlpha"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(errorAlpha)
                    .padding(bottom = 8.dp)
            ) {
                // Баннер рисуем всегда, даже с пустым текстом: пустой Text занимает высоту одной строки,
                // поэтому место под ошибку зарезервировано сразу и сетка не прыгает
                AuthErrorBanner(text = lastError)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                // Индексы жанров, которые есть в API выбранного типа (индексы исходного списка не сдвигаются)
                val visibleIndices = genreList.indices.filter { GenresData.isGenreSupported(it, selectedType) }

                // Сами режем список на ряды по 3: Row с weight(1f) делит ширину поровну и не переносит плитки
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    visibleIndices.chunked(3).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { index ->
                                val genre = genreList[index]

                                // Логика блокировки живёт в PlayerViewModel
                                val isLocked = playerVM.isGenreLocked(index, isDislike = dislikesStep)

                                val isSelected = if (dislikesStep) {
                                    if (playerVM.activePlayer == 1) playerVM.selectedDislikes.contains(
                                        index
                                    ) else playerVM.selectedDislikesFriend.contains(index)
                                } else {
                                    if (playerVM.activePlayer == 1) playerVM.selectedLikes.contains(
                                        index
                                    ) else playerVM.selectedLikesFriend.contains(index)
                                }

                                GenreChip(
                                    genre = genre,
                                    iconRes = genreIconRes(enGenres.getOrNull(index) ?: ""),
                                    modifier = Modifier.weight(1f),
                                    isSelected = isSelected,
                                    isLocked = isLocked,
                                    isDislikeStep = dislikesStep,
                                    onClick = {
                                        if (isLocked) {
                                            playerVM.showLockedError(lockedMessage)
                                        } else {
                                            playerVM.toggleGenre(index, isDislike = dislikesStep)
                                        }
                                    }
                                )
                            }
                            // Неполный ряд добиваем пустышками, чтобы плитки оставались шириной 1/3
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!dislikesStep) {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut(),
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .border(1.dp, FieldBorder, RoundedCornerShape(14.dp)),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(FieldBeige)
                    ) {
                        DecadePicker(playerVM = playerVM)
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }

            SaveGenres(
                navController = navController,
                modifier = Modifier,
                route = "",
                enabled = (if (dislikesStep) {
                    if (playerVM.activePlayer == 1) playerVM.selectedDislikes.size else playerVM.selectedDislikesFriend.size
                } else {
                    if (playerVM.activePlayer == 1) playerVM.selectedLikes.size else playerVM.selectedLikesFriend.size
                }) == 3,
                onNextClick = {
                    if (dislikesStep) {
                        playerVM.currentStep = GenreStep.LIKES
                    } else {
                        if (playerVM.isPartnerFriend && playerVM.activePlayer == 1) {
                            playerVM.activePlayer = 2
                            playerVM.currentStep = GenreStep.DISLIKES
                        } else {
                            navController.navigate(ScreenNav.Summary.route)
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun DecadePicker(
    modifier: Modifier = Modifier,
    playerVM: PlayerViewModel,
) {
    val currentDecade =
        if (playerVM.activePlayer == 1) playerVM.selectedDecade else playerVM.selectedDecadeFriend

    val currentPlayerName =
        if (playerVM.activePlayer == 1) playerVM.userName.ifEmpty { Players.PLAYER_1 }
        else playerVM.friendName.ifEmpty { Players.PLAYER_2 }


    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = stringResource(R.string.decade_title, currentPlayerName),
            fontFamily = Nunito,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = InkSoft,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.wrapContentWidth()
        ) {
            Text(
                text = "<",
                fontFamily = PressStart2P,
                fontSize = 18.sp,
                modifier = Modifier
                    .clickable { playerVM.prevDecade() }
                    .padding(12.dp),
                color = AccentRed,
            )

            Box(
                modifier = Modifier
                    .background(White, RoundedCornerShape(14.dp))
                    .border(1.dp, FieldBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "${currentDecade}s",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = Black
                )
            }

            Text(
                text = ">",
                fontFamily = PressStart2P,
                fontSize = 18.sp,
                modifier = Modifier
                    .clickable { playerVM.nextDecade() }
                    .padding(12.dp),
                color = AccentRed,
            )
        }
    }
}

// Плитка жанра: иконка сверху, название снизу, значок состояния в правом верхнем углу
@Composable
fun GenreChip(
    genre: String,
    @DrawableRes iconRes: Int,
    isSelected: Boolean,
    isLocked: Boolean,
    isDislikeStep: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Один цвет на рамку, иконку, текст и значок; приоритет: заблокирован, потом выбран
    val stateColor = when {
        isLocked -> Muted
        isSelected -> if (isDislikeStep) AccentRed else TextTeal
        else -> Black
    }
    val borderColor = if (isSelected || isLocked) stateColor else FieldBorder
    val borderWidth = if (isSelected && !isLocked) 2.dp else 1.dp

    // Значок состояния: нейтральная плитка без значка
    val badgeRes = when {
        isLocked -> R.drawable.ic_badge_locked
        isSelected -> if (isDislikeStep) R.drawable.ic_badge_dislike else R.drawable.ic_badge_like
        else -> null
    }
    val shape = RoundedCornerShape(14.dp)

    // Состояние для TalkBack; у нейтральной плитки описания нет
    val stateText = when {
        isLocked -> stringResource(R.string.genre_state_locked)
        isSelected -> stringResource(if (isDislikeStep) R.string.genre_state_dislike else R.string.genre_state_like)
        else -> null
    }

    Box(
        modifier = modifier
            .height(84.dp)
            .semantics { stateText?.let { stateDescription = it } }
            .alpha(if (isLocked) 0.5f else 1f)
            .clip(shape)
            .background(color = FieldBeige, shape = shape)
            .border(width = borderWidth, color = borderColor, shape = shape)
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = stateColor,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = genre,
                color = stateColor,
                fontFamily = Nunito,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                // Длинные слова ужимаются с 13sp до 8sp, а не рвутся посреди слова
                autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 13.sp)
            )
        }
        if (badgeRes != null) {
            Icon(
                painter = painterResource(badgeRes),
                contentDescription = null,
                tint = stateColor,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
                    .size(16.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GenreChipPreview() {
    val icon = genreIconRes("Supernatural")
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GenreChip("Сверхъестественное", icon, isSelected = false, isLocked = false, isDislikeStep = false, onClick = {}, modifier = Modifier.width(100.dp))
            GenreChip("Лайк", icon, isSelected = true, isLocked = false, isDislikeStep = false, onClick = {}, modifier = Modifier.width(100.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GenreChip("Дизлайк", icon, isSelected = true, isLocked = false, isDislikeStep = true, onClick = {}, modifier = Modifier.width(100.dp))
            GenreChip("Занят", icon, isSelected = false, isLocked = true, isDislikeStep = false, onClick = {}, modifier = Modifier.width(100.dp))
        }
    }
}
