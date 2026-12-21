package com.example.wepick.feature.pick

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.wepick.R
import com.example.wepick.data.local.GenresData
import com.example.wepick.data.model.ContentType
import com.example.wepick.navigation.ScreenNav
import com.example.wepick.navigation.exitPick
import com.example.wepick.ui.components.CustomMatchButton
import com.example.wepick.ui.components.RetroCard
import com.example.wepick.ui.components.DarkRetroButton
import com.example.wepick.ui.components.ScreenHeader
import com.example.wepick.ui.components.genreIconRes
import com.example.wepick.ui.theme.AccentRed
import com.example.wepick.ui.theme.Black
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.FieldBeige
import com.example.wepick.ui.theme.FieldBorder
import com.example.wepick.ui.theme.InkSoft
import com.example.wepick.ui.theme.Muted
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.ui.theme.TextTeal
import com.example.wepick.ui.theme.White
import com.example.wepick.util.GenreStep
import com.example.wepick.util.Language
import com.example.wepick.util.Players

@Composable
fun GenresScreen(
    navController: NavController,
    viewModel: MainViewModel,
    playerVM: PlayerViewModel,
    contentVM: ContentViewModel,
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
    val genreLimit = stringResource(R.string.genre_error_limit)


    val currentPlayerName =
        if (playerVM.activePlayer == 1) playerVM.userName.ifEmpty { Players.PLAYER_1 } else playerVM.friendName.ifEmpty { Players.PLAYER_2 }

    // Сколько жанров текущий игрок выбрал в текущей фазе (счётчик и условие кнопки)
    val selectedCount = if (dislikesStep) {
        if (playerVM.activePlayer == 1) playerVM.selectedDislikes.size else playerVM.selectedDislikesFriend.size
    } else {
        if (playerVM.activePlayer == 1) playerVM.selectedLikes.size else playerVM.selectedLikesFriend.size
    }

    // Низкий экран (например, альбомная ориентация): сетке нельзя отдавать weight, иначе у неё 0 высоты
    val compact = LocalConfiguration.current.screenHeightDp < 600
    // Прокрутка сбрасывается при смене игрока или фазы
    val gridScroll = remember(playerVM.activePlayer, playerVM.currentStep) { ScrollState(0) }
    val outerScroll = remember(playerVM.activePlayer, playerVM.currentStep) { ScrollState(0) }

    // Системное "назад": на первой фазе выключен, и экран закрывает навигация,
    // на остальных фазах шагаем назад внутри экрана
    BackHandler(enabled = !playerVM.isFirstGenrePhase) {
        playerVM.prevStep()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            // В compact прокручивается весь экран целиком
            .then(if (compact) Modifier.verticalScroll(outerScroll) else Modifier)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ScreenHeader(
            title = stringResource(R.string.genres_screen_title),
            onBack = {
                if (playerVM.isFirstGenrePhase) {
                    navController.popBackStack()
                } else {
                    playerVM.prevStep()
                }
            },
            onClose = {
                navController.exitPick(ScreenNav.Genres.route) {
                    viewModel.resetAll(playerViewModel = playerVM, contentViewModel = contentVM)
                }
            },
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Карточка занимает всё оставшееся место, кнопка прижата к низу.
        // Box нужен, чтобы положить заставку смены игрока поверх карточки
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (compact) Modifier else Modifier.weight(1f))
        ) {
            RetroCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (compact) Modifier else Modifier.fillMaxHeight())
            ) {
                // Строка игрока: имя слева, номер шага справа
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            R.string.genres_player,
                            playerVM.activePlayer,
                            currentPlayerName
                        ),
                        fontFamily = Nunito,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = CardYellow,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .background(DarkButtonPurple, RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.genres_step, if (dislikesStep) 1 else 2),
                        fontFamily = PressStart2P,
                        fontSize = 10.sp,
                        color = InkSoft
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Баннер фазы: красный для дизлайков, бирюзовый для лайков, справа счётчик
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (dislikesStep) AccentRed else TextTeal,
                            RoundedCornerShape(14.dp)
                        )
                        .padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(if (dislikesStep) R.string.genres_step_dislike else R.string.genres_step_like),
                        fontFamily = PressStart2P,
                        fontSize = 12.sp,
                        color = White
                    )
                    Text(
                        text = stringResource(R.string.genres_counter, selectedCount),
                        fontFamily = Nunito,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = Black,
                        modifier = Modifier
                            .background(FieldBeige, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Одна строка на 2 строки текста: либо подсказка, либо ошибка (плавная смена через Crossfade)
                val errorText = playerVM.errorMessage
                Crossfade(
                    targetState = errorText,
                    modifier = Modifier.fillMaxWidth(),
                    label = "hintOrError"
                ) { error ->
                    if (error != null) {
                        Text(
                            text = error,
                            fontFamily = Nunito,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = AccentRed,
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(
                            text = stringResource(if (dislikesStep) R.string.genres_hint_dislike else R.string.genres_hint_like),
                            fontFamily = Nunito,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = InkSoft,
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Индексы жанров, которые есть в API выбранного типа (индексы исходного списка не сдвигаются)
                val visibleIndices =
                    genreList.indices.filter { GenresData.isGenreSupported(it, selectedType) }

                // Сетка в одном месте; в обычном режиме прокручивается сама, в compact - вместе с экраном
                val genreGrid: @Composable () -> Unit = {
                    // Сами режем список на ряды по 3: Row с weight(1f) делит ширину поровну и не переносит плитки
                    Column(
                        modifier = if (compact) Modifier else Modifier.verticalScroll(gridScroll),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        visibleIndices.chunked(3).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { index ->
                                    val genre = genreList[index]

                                    // Логика блокировки живёт в PlayerViewModel
                                    val isLocked =
                                        playerVM.isGenreLocked(index, isDislike = dislikesStep)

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
                                            } else if (!isSelected && selectedCount >= PlayerViewModel.MAX_GENRES) {
                                                playerVM.showLockedError(genreLimit)
                                            } else {
                                                playerVM.toggleGenre(
                                                    index,
                                                    isDislike = dislikesStep
                                                )
                                            }
                                        }
                                    )
                                }
                                // Неполный ряд добиваем пустышками, чтобы плитки оставались шириной 1/3
                                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                        // Запас под затухание, чтобы оно не закрывало последний ряд
                        Spacer(Modifier.height(24.dp))
                    }
                }

                if (compact) {
                    // Без weight и без затухания: ряды идут подряд, дальше кнопка
                    genreGrid()
                } else {
                    // Сетка занимает всё свободное место карточки и прокручивается внутри
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    ) {
                        genreGrid()

                        // Затухание внизу: только если есть что прокручивать дальше.
                        // Обычный Box без clickable нажатия не перехватывает, плитки под ним нажимаются
                        if (gridScroll.canScrollForward) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(24.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                CardYellow.copy(alpha = 0f),
                                                CardYellow
                                            )
                                        )
                                    )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (!dislikesStep) {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut(),
                    ) {
                        DecadePicker(
                            playerVM = playerVM,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                }

                DarkRetroButton(
                    modifier = Modifier.fillMaxWidth(),
                    // Дизлайки необязательные, на шаге лайков нужен минимум 1 выбранный жанр.
                    enabled = dislikesStep || selectedCount >= 1,
                    // На шаге дизлайков "ДАЛЬШЕ", на шаге лайков "СОХРАНИТЬ"
                    text = stringResource(
                        if (dislikesStep) R.string.partner_next else R.string.genres_save_button
                    ).uppercase(),
                    onClick = {
                        if (dislikesStep) {
                            playerVM.currentStep = GenreStep.LIKES
                        } else {
                            if (playerVM.isPartnerFriend && playerVM.activePlayer == 1) {
                                playerVM.switchToFriend()
                            } else {
                                navController.navigate(ScreenNav.Summary.route)
                            }
                        }
                    }
                )
            }

            // Заставка "ход переходит". Имя берём текущего игрока: во время fadeOut
            // activePlayer всё ещё 2, поэтому имя друга не пропадает
            // Полное имя функции: иначе Kotlin берёт версию для Column из внешнего блока
            androidx.compose.animation.AnimatedVisibility(
                visible = playerVM.isPlayerSwitching,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.matchParentSize()
            ) {
                PlayerSwitchOverlay(
                    name = currentPlayerName,
                    alignTop = compact,
                    onReady = { playerVM.confirmPlayerReady() }
                )
            }
        }
    }
}

// Плашка смены игрока поверх карточки Genres: перекрывает нажатия, пока игрок не нажмёт "Готов(а)"
@Composable
private fun PlayerSwitchOverlay(
    name: String,
    onReady: () -> Unit,
    alignTop: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(26.dp))
            .background(DarkButtonPurple)
            .border(2.dp, FieldBorder, RoundedCornerShape(26.dp))
            // Глотаем касания: они не проходят к сетке и кнопке под плашкой.
            // pointerInput, а не clickable: TalkBack не объявит плашку кнопкой
            .pointerInput(Unit) { detectTapGestures { } }
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(24.dp),
        // В compact карточка выше экрана: текст по центру ушёл бы вниз, прижимаем к верху
        contentAlignment = if (alignTop) Alignment.TopCenter else Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.player_switch_label),
                fontFamily = PressStart2P,
                fontSize = 12.sp,
                color = White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.player_switch_title),
                fontFamily = PressStart2P,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                color = White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            // Имя шрифтом Nunito: латиница в PressStart2P читается как кириллица
            Text(
                text = name,
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                color = CardYellow,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(24.dp))
            // Кнопка внутри Box с pointerInput получает клик: у неё свой clickable ближе к касанию
            CustomMatchButton(
                text = stringResource(R.string.player_switch_ready),
                color = CardYellow,
                onClick = onReady
            )
        }
    }
}

@Preview
@Composable
private fun PlayerSwitchOverlayPreview() {
    Box(Modifier.size(width = 360.dp, height = 480.dp)) {
        PlayerSwitchOverlay(name = "Аня", onReady = {})
    }
}


// Тёмное табло десятилетия: подпись сверху, под ней [стрелка] [значение] [стрелка]
@Composable
fun DecadePicker(
    modifier: Modifier = Modifier,
    playerVM: PlayerViewModel,
) {
    DecadeBoard(
        decade = playerVM.currentDecade,
        canGoPrev = playerVM.canGoPrev,
        canGoNext = playerVM.canGoNext,
        onPrev = { playerVM.prevDecade() },
        onNext = { playerVM.nextDecade() },
        modifier = modifier
    )
}

// Stateless-часть табло: работает в превью без ViewModel
@Composable
private fun DecadeBoard(
    decade: Int,
    canGoPrev: Boolean,
    canGoNext: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DarkButtonPurple)
            // Рамка отделяет табло от такой же тёмной кнопки "Сохранить" под ним
            .border(2.dp, FieldBorder, shape)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = stringResource(R.string.decade_board_label),
            fontFamily = Nunito,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = White
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            DecadeArrowButton(
                iconRes = R.drawable.ic_chevron_left,
                contentDescription = stringResource(R.string.decade_prev),
                enabled = canGoPrev,
                onClick = onPrev
            )
            Text(
                text = stringResource(R.string.decade_value, decade),
                fontFamily = PressStart2P,
                fontSize = 20.sp,
                color = CardYellow,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            DecadeArrowButton(
                iconRes = R.drawable.ic_chevron_right,
                contentDescription = stringResource(R.string.decade_next),
                enabled = canGoNext,
                onClick = onNext
            )
        }
    }
}

// Жёлтая квадратная кнопка 40dp в зоне касания 48dp; на краю списка выключена
@Composable
private fun DecadeArrowButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .alpha(if (enabled) 1f else 0.35f),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(CardYellow)
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                tint = DarkButtonPurple,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DecadeBoardPreview() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DecadeBoard(decade = 1990, canGoPrev = true, canGoNext = true, onPrev = {}, onNext = {})
        DecadeBoard(decade = 2020, canGoPrev = true, canGoNext = false, onPrev = {}, onNext = {})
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
            GenreChip(
                "Сверхъестественное",
                icon,
                isSelected = false,
                isLocked = false,
                isDislikeStep = false,
                onClick = {},
                modifier = Modifier.width(100.dp)
            )
            GenreChip(
                "Лайк",
                icon,
                isSelected = true,
                isLocked = false,
                isDislikeStep = false,
                onClick = {},
                modifier = Modifier.width(100.dp)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GenreChip(
                "Дизлайк",
                icon,
                isSelected = true,
                isLocked = false,
                isDislikeStep = true,
                onClick = {},
                modifier = Modifier.width(100.dp)
            )
            GenreChip(
                "Занят",
                icon,
                isSelected = false,
                isLocked = true,
                isDislikeStep = false,
                onClick = {},
                modifier = Modifier.width(100.dp)
            )
        }
    }
}
