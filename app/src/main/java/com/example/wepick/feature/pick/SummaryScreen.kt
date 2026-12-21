package com.example.wepick.feature.pick

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wepick.R
import com.example.wepick.data.local.GenresData
import com.example.wepick.data.local.characterList
import com.example.wepick.data.model.ContentType
import com.example.wepick.domain.buildMatchPlan
import com.example.wepick.domain.groupGenres
import com.example.wepick.domain.tmdbLanguage
import com.example.wepick.ui.components.DarkRetroButton
import com.example.wepick.ui.components.PlayerAvatar
import com.example.wepick.ui.components.ScreenHeader
import com.example.wepick.ui.components.genreIconRes
import com.example.wepick.ui.theme.AccentRed
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.ErrorBannerBg
import com.example.wepick.ui.theme.ErrorBannerText
import com.example.wepick.ui.theme.FieldBorder
import com.example.wepick.ui.theme.FriendColor
import com.example.wepick.ui.theme.LavenderText
import com.example.wepick.ui.theme.LikeTeal
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.ui.theme.White
import com.example.wepick.util.Language
import com.example.wepick.util.LocaleSettings

@Composable
fun SummaryScreen(
    navController: NavController,
    viewModel: MainViewModel,
    modifier: Modifier,
    playerVM: PlayerViewModel,
    contentVM: ContentViewModel
) {
    val selectedType by viewModel.selectedContentType
    val userName = playerVM.userName
    val friendName = playerVM.friendName
    val isFriend = playerVM.isPartnerFriend
    val matchState by contentVM.uiState.collectAsStateWithLifecycle()

    // Поиск закончился: переходим на Match и гасим Success,
    // чтобы при возврате на Summary не перейти снова
    LaunchedEffect(matchState) {
        if (matchState is ContentUiState.Success) {
            viewModel.navigateToMatch(navController)
            contentVM.onNavigationHandled()
        }
    }

    val lang = when (viewModel.currentLanguage.value) {
        Language.UK -> Language.UA
        Language.RU -> Language.RU
        else -> Language.EN
    }

    val contentDisplayName = when (selectedType) {
        ContentType.Movie -> stringResource(R.string.selection_movie)
        ContentType.Tv -> stringResource(R.string.selection_series)
        ContentType.Anime -> stringResource(R.string.selection_anime)
        null -> ""
    }

    // Выход назад: сначала останавливаем поиск, потом закрываем экран
    val goBack: () -> Unit = {
        contentVM.cancelMatching()
        navController.popBackStack()
    }

    // Отменяем поиск при уходе, иначе он сам переведёт на Match (при повороте не срабатывает)
    BackHandler(onBack = goBack)

    // Внешний Column: сверху прокручиваемое содержимое, снизу закреплённая кнопка
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            // Шапка и плашка внутри прокрутки: в альбомной ориентации листается всё, кроме кнопки
            ScreenHeader(
                title = stringResource(R.string.summary_screen_title),
                onBack = goBack,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Тип не выбран (зашли в обход Home): плашку не показываем
            if (selectedType != null) {
                WatchingBadge(
                    text = stringResource(
                        R.string.summary_watching,
                        contentDisplayName.uppercase()
                    ),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Тёмная карточка VS: два игрока и "VS" между ними
            val enGenres = GenresData.GENRES[Language.EN] ?: emptyList()
            // Общие лайки считает общая функция правила подбора, в UI правило не дублируем
            val plan = buildMatchPlan(
                likes = playerVM.selectedLikes,
                likesFriend = playerVM.selectedLikesFriend,
                dislikes = playerVM.selectedDislikes,
                dislikesFriend = playerVM.selectedDislikesFriend,
                decade = playerVM.selectedDecade,
                decadeFriend = playerVM.selectedDecadeFriend
            )
            val character = characterList.find { it.name == playerVM.selectedCharacterName }
            val partnerName = if (isFriend) friendName else playerVM.selectedCharacterName
            // Для TalkBack: при пустом имени называем игрока по роли
            val roleYou = stringResource(R.string.summary_role_you)
            val rolePartner = if (isFriend) stringResource(R.string.summary_role_friend)
            else stringResource(R.string.summary_role_character)
            val spokenName1 = userName.ifBlank { roleYou }
            val spokenName2 = partnerName.ifBlank { rolePartner }

            val groups = groupGenres(plan, playerVM.selectedLikes, playerVM.selectedLikesFriend)
            val partnerImage = if (isFriend) null else character?.imageRes
            val shape = RoundedCornerShape(22.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkButtonPurple, shape)
                    .border(2.dp, FieldBorder, shape)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                // Шапка: игрок 1, "VS", игрок 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayerAvatar(
                        name = userName,
                        photoUrl = playerVM.userPhotoUrl,
                        imageRes = null,
                        letterBackground = CardYellow,
                        size = 44.dp
                    )
                    PlayerLabel(
                        role = stringResource(R.string.summary_role_you),
                        name = userName,
                        alignEnd = false,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp)
                    )
                    Text(
                        text = "VS",
                        fontFamily = PressStart2P,
                        fontSize = 13.sp,
                        color = CardYellow,
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .clearAndSetSemantics {}
                    )
                    PlayerLabel(
                        role = if (isFriend) stringResource(R.string.summary_role_friend)
                        else stringResource(R.string.summary_role_character),
                        name = partnerName,
                        alignEnd = true,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    // У друга фото нет (не аккаунт), у бота картинка персонажа
                    PlayerAvatar(
                        name = partnerName,
                        photoUrl = null,
                        imageRes = partnerImage,
                        letterBackground = FriendColor,
                        size = 44.dp
                    )
                }
                CardDivider(Modifier.padding(top = 12.dp))

                // Группа "ИЩЕМ": общие жанры или пустое состояние
                GroupLabel(stringResource(R.string.summary_group_search))
                if (groups.search.isEmpty()) {
                    NoCommonBlock()
                } else {
                    GenreRows(
                        indexes = groups.search,
                        likes1 = playerVM.selectedLikes,
                        dislikes1 = playerVM.selectedDislikes,
                        likes2 = playerVM.selectedLikesFriend,
                        dislikes2 = playerVM.selectedDislikesFriend,
                        lang = lang,
                        enGenres = enGenres,
                        name1 = spokenName1,
                        name2 = spokenName2,
                        textColor = DarkButtonPurple,
                        textWeight = FontWeight.ExtraBold,
                        textSize = 15.sp,
                        rowBackground = CardYellow,
                        likeTint = DarkButtonPurple,
                        commonLabel = stringResource(R.string.summary_common_genre)
                    )
                }
                if (groups.oneSide.isNotEmpty()) {
                    GroupLabel(stringResource(R.string.summary_group_one_side))
                    GenreRows(
                        indexes = groups.oneSide,
                        likes1 = playerVM.selectedLikes,
                        dislikes1 = playerVM.selectedDislikes,
                        likes2 = playerVM.selectedLikesFriend,
                        dislikes2 = playerVM.selectedDislikesFriend,
                        lang = lang,
                        enGenres = enGenres,
                        name1 = spokenName1,
                        name2 = spokenName2,
                        textColor = White.copy(alpha = 0.78f),
                        textWeight = FontWeight.Bold,
                        textSize = 15.sp
                    )
                }
                if (groups.exclude.isNotEmpty()) {
                    GroupLabel(stringResource(R.string.summary_group_exclude))
                    GenreRows(
                        indexes = groups.exclude,
                        likes1 = playerVM.selectedLikes,
                        dislikes1 = playerVM.selectedDislikes,
                        likes2 = playerVM.selectedLikesFriend,
                        dislikes2 = playerVM.selectedDislikesFriend,
                        lang = lang,
                        enGenres = enGenres,
                        name1 = spokenName1,
                        name2 = spokenName2,
                        textColor = SummaryDislike,
                        textWeight = FontWeight.Bold,
                        textSize = 15.sp,
                        textDecoration = TextDecoration.LineThrough
                    )
                }

                // Низ: десятилетия игроков и общий диапазон лет; читается одной фразой
                CardDivider(Modifier.padding(top = 12.dp))
                val yearsRange = "${plan.yearFrom} - ${plan.yearTo}"
                val yearsLabel = stringResource(R.string.summary_years)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .clearAndSetSemantics { contentDescription = "$yearsLabel $yearsRange" },
                    // Десятилетия на одной линии с диапазоном
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = stringResource(R.string.decade_value, playerVM.selectedDecade),
                        fontFamily = PressStart2P, fontSize = 10.sp, color = SummaryMuted,
                        modifier = Modifier.weight(1f)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = yearsLabel,
                            fontFamily = PressStart2P, fontSize = 8.sp, color = SummaryMuted
                        )
                        Text(
                            text = yearsRange,
                            fontFamily = PressStart2P, fontSize = 13.sp, color = CardYellow,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.decade_value, playerVM.selectedDecadeFriend),
                        fontFamily = PressStart2P, fontSize = 10.sp, color = SummaryMuted,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }

        val context = LocalContext.current
        val language = tmdbLanguage(LocaleSettings.getLanguage(context))
        // Запуск ре-подбора: им пользуется кнопка "Найти" и "Попробовать снова"
        val startMatching: () -> Unit = {
            val type = selectedType
            if (type != null) {
                contentVM.processMatches(
                    type = type,
                    selectedLikes = playerVM.selectedLikes,
                    selectedLikesFriend = playerVM.selectedLikesFriend,
                    selectedDislikes = playerVM.selectedDislikes,
                    selectedDislikesFriend = playerVM.selectedDislikesFriend,
                    selectedDecade = playerVM.selectedDecade,
                    selectedDecadeFriend = playerVM.selectedDecadeFriend,
                    language = language
                )
            }
        }

        // Состояние поиска над кнопкой: идёт поиск или ошибка
        AnimatedVisibility(visible = matchState is ContentUiState.Loading) {
            SearchingIndicator(modifier = Modifier.padding(top = 12.dp))
        }
        AnimatedVisibility(visible = matchState is ContentUiState.Error) {
            MatchErrorBanner(
                text = stringResource(R.string.summary_error),
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        if (matchState is ContentUiState.Error) {
            // При ошибке вместо "Найти" одна кнопка повтора
            DarkRetroButton(
                onClick = startMatching,
                text = stringResource(R.string.summary_retry),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
        } else {
            DarkRetroButton(
                onClick = startMatching,
                text = stringResource(R.string.summary_find_button, contentDisplayName).uppercase(),
                enabled = matchState !is ContentUiState.Loading && selectedType != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

// Блок "ИЩЕМ": три мигающих квадрата по очереди и подсказка про ожидание
@Composable
private fun SearchingIndicator(modifier: Modifier = Modifier) {
    val title = stringResource(R.string.summary_searching)
    val hint = stringResource(R.string.summary_searching_hint)
    val transition = rememberInfiniteTransition(label = "searching")
    Column(
        modifier = modifier
            .fillMaxWidth()
            // Один текст на весь блок, Polite: озвучится без прерывания
            .semantics(mergeDescendants = true) {
                contentDescription = "$title. $hint"
                liveRegion = LiveRegionMode.Polite
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = title, fontFamily = PressStart2P, fontSize = 12.sp, color = CardYellow)
            Spacer(Modifier.width(10.dp))
            repeat(3) { index ->
                // Каждый квадрат стартует со сдвигом: мигают по очереди
                val alpha by transition.animateFloat(
                    initialValue = 0.2f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(450),
                        repeatMode = RepeatMode.Reverse,
                        initialStartOffset = StartOffset(index * 150)
                    ),
                    label = "dot$index"
                )
                Box(
                    Modifier
                        .padding(horizontal = 3.dp)
                        .size(10.dp)
                        .alpha(alpha)
                        .background(CardYellow)
                )
            }
        }
        Text(
            text = hint,
            fontFamily = Nunito,
            fontSize = 13.sp,
            color = LavenderText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

// Плашка ошибки подбора: тёмно-красная подложка с рамкой и светлый текст (контраст выше 4.5:1)
@Composable
private fun MatchErrorBanner(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite }
            .background(ErrorBannerBg, RoundedCornerShape(11.dp))
            .border(3.dp, AccentRed, RoundedCornerShape(11.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = ErrorBannerText,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = Nunito,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF3A1F6B)
@Composable
private fun SearchingIndicatorPreview() {
    SearchingIndicator()
}

@Preview(showBackground = true, backgroundColor = 0xFF3A1F6B)
@Composable
private fun MatchErrorBannerPreview() {
    MatchErrorBanner(text = stringResource(R.string.summary_error))
}

// Плашка "СМОТРИМ: ФИЛЬМЫ": тёмный фон, рамка, жёлтый текст
@Composable
private fun WatchingBadge(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontFamily = PressStart2P,
        fontSize = 12.sp,
        color = CardYellow,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .background(DarkButtonPurple, RoundedCornerShape(12.dp))
            .border(2.dp, FieldBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    )
}

// Цвета карточки VS
private val SummaryMuted = Color(0xFFB9A3D6)
private val SummaryDislike = Color(0xFFFF8A99)

// Роль и имя игрока; у правого игрока выравнивание по правому краю
@Composable
private fun PlayerLabel(
    role: String,
    name: String,
    alignEnd: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start
    ) {
        Text(text = role, fontFamily = PressStart2P, fontSize = 8.sp, color = SummaryMuted)
        // Имя шрифтом Nunito: латиница в PressStart2P читается как кириллица
        Text(
            text = name,
            fontFamily = Nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            color = White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// Тонкий разделитель внутри карточки
@Composable
private fun CardDivider(modifier: Modifier = Modifier) {
    Spacer(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(FieldBorder.copy(alpha = 0.35f))
    )
}

// Подпись группы жанров
@Composable
private fun GroupLabel(text: String) {
    Text(
        text = text,
        fontFamily = PressStart2P,
        fontSize = 8.sp,
        color = SummaryMuted,
        modifier = Modifier
            .padding(top = 10.dp, bottom = 4.dp)
            .semantics { heading() }
    )
}

// Пустое состояние "ИЩЕМ": блок с пунктирной рамкой
@Composable
private fun NoCommonBlock() {
    val dashColor = CardYellow.copy(alpha = 0.45f)
    Text(
        text = stringResource(R.string.summary_no_common),
        fontFamily = Nunito,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = CardYellow,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawRoundRect(
                    color = dashColor,
                    cornerRadius = CornerRadius(10.dp.toPx()),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                    )
                )
            }
            .padding(12.dp)
    )
}

// Список строк жанров одной группы
@Composable
private fun GenreRows(
    indexes: List<Int>,
    likes1: List<Int>,
    dislikes1: List<Int>,
    likes2: List<Int>,
    dislikes2: List<Int>,
    lang: String,
    enGenres: List<String>,
    name1: String,
    name2: String,
    textColor: Color,
    textWeight: FontWeight,
    textSize: TextUnit,
    rowBackground: Color? = null,
    likeTint: Color = LikeTeal,
    textDecoration: TextDecoration? = null,
    commonLabel: String? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        indexes.forEach { index ->
            // Название и иконка берутся по индексу и локали
            val genreName = GenresData.GENRES[lang]?.getOrNull(index) ?: ""
            val shape = RoundedCornerShape(10.dp)
            // Одно описание на всю строку: жанр и состояние каждого игрока
            val state1 = when {
                index in likes1 -> stringResource(R.string.summary_player_likes, name1)
                index in dislikes1 -> stringResource(R.string.summary_player_dislikes, name1)
                else -> stringResource(R.string.summary_player_none, name1)
            }
            val state2 = when {
                index in likes2 -> stringResource(R.string.summary_player_likes, name2)
                index in dislikes2 -> stringResource(R.string.summary_player_dislikes, name2)
                else -> stringResource(R.string.summary_player_none, name2)
            }
            val rowDescription = "$genreName. $state1. $state2"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 34.dp)
                    .then(
                        if (rowBackground != null) Modifier.background(
                            rowBackground,
                            shape
                        ) else Modifier
                    )
                    .clearAndSetSemantics {
                        contentDescription = rowDescription
                        if (commonLabel != null) stateDescription = commonLabel
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                GenreBadgeCell(index in likes1, index in dislikes1, likeTint)
                // Жанр по центру между значками: он общий для обоих игроков
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(genreIconRes(enGenres.getOrNull(index) ?: "")),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        colorFilter = ColorFilter.tint(textColor)
                    )
                    Text(
                        text = genreName,
                        fontFamily = Nunito,
                        fontWeight = textWeight,
                        fontSize = textSize,
                        color = textColor,
                        textDecoration = textDecoration,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        // fill = false: короткое название не растягивается и остаётся по центру,
                        // длинное обрезается многоточием, а не выталкивает значок справа
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .weight(1f, fill = false)
                    )
                }
                GenreBadgeCell(index in likes2, index in dislikes2, likeTint)
            }
        }
    }
}

// Ячейка 40dp со значком игрока: лайк, дизлайк или чёрточка
@Composable
private fun GenreBadgeCell(isLike: Boolean, isDislike: Boolean, likeTint: Color) {
    Box(
        modifier = Modifier
            .width(40.dp)
            .height(38.dp), contentAlignment = Alignment.Center
    ) {
        when {
            isLike -> Image(
                painter = painterResource(R.drawable.ic_badge_like),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                colorFilter = ColorFilter.tint(likeTint)
            )

            isDislike -> Image(
                painter = painterResource(R.drawable.ic_badge_dislike),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                colorFilter = ColorFilter.tint(SummaryDislike)
            )

            else -> Spacer(
                Modifier
                    .size(width = 8.dp, height = 2.dp)
                    .background(White.copy(alpha = 0.18f))
            )
        }
    }
}
