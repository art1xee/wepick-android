package com.example.wepick.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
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


@OptIn(ExperimentalLayoutApi::class)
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

            AnimatedVisibility( // error message for users when they trying choose already chosen genres
                visible = playerVM.errorMessage != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkOut()
            ) {
                Column {
                    AuthErrorBanner(text = playerVM.errorMessage ?: "")
                    Spacer(Modifier.height(8.dp))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    maxItemsInEachRow = 3
                ) {
                    genreList.forEachIndexed { index, genre ->
                        // Жанр, которого нет в API этого типа, не показываем.
                        // Пропускаем через return@forEachIndexed, чтобы индексы жанров не сдвигались
                        if (!GenresData.isGenreSupported(index, selectedType)) return@forEachIndexed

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

@Composable
fun GenreChip(
    genre: String,
    isSelected: Boolean,
    isLocked: Boolean,
    isDislikeStep: Boolean,
    onClick: () -> Unit,
) {
    // Цвет текста: заблокирован - приглушённый, выбран - зелёный (лайк) или красный (дизлайк)
    val contentColor = when {
        isLocked -> Black.copy(alpha = 0.5f)
        isSelected -> if (isDislikeStep) AccentRed else TextTeal
        else -> Black
    }

    val borderColor = when {
        isLocked -> Muted
        isSelected -> if (isDislikeStep) AccentRed else TextTeal
        else -> FieldBorder
    }

    val backgroundColor = if (isLocked) Muted.copy(alpha = 0.5f) else FieldBeige
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = Modifier
            .padding(4.dp)
            .wrapContentSize()
            .shadow(if (isSelected) 4.dp else 0.dp, shape)
            .clickable { onClick() }
            .background(color = backgroundColor, shape = shape)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = genre,
            color = contentColor,
            fontFamily = Nunito,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun GenreChipPreview() {
    Column(modifier = Modifier.padding(16.dp)) {
        Row {
            GenreChip("Нейтральный", isSelected = false, isLocked = false, isDislikeStep = false, onClick = {})
            GenreChip("Лайк", isSelected = true, isLocked = false, isDislikeStep = false, onClick = {})
        }
        Row {
            GenreChip("Дизлайк", isSelected = true, isLocked = false, isDislikeStep = true, onClick = {})
            GenreChip("Занят", isSelected = false, isLocked = true, isDislikeStep = false, onClick = {})
        }
    }
}
