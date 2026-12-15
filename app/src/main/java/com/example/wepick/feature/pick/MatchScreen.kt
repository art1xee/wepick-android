package com.example.wepick.feature.pick

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.wepick.R
import com.example.wepick.data.local.GenresData
import com.example.wepick.data.model.ContentItem
import com.example.wepick.data.model.ContentType
import com.example.wepick.domain.buildMatchPlan
import com.example.wepick.feature.favorite.FavoriteViewModel
import com.example.wepick.navigation.ScreenNav
import com.example.wepick.ui.components.DarkRetroButton
import com.example.wepick.ui.components.PixelTitle
import com.example.wepick.ui.components.typeColor
import com.example.wepick.ui.components.typeLabelRes
import com.example.wepick.ui.theme.Black
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.LavenderText
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.PinkAccent
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.ui.theme.SoftLavender
import com.example.wepick.ui.theme.White
import com.example.wepick.util.Language
import com.example.wepick.util.Paging
import com.example.wepick.util.shareContent
import java.util.Locale
import kotlinx.coroutines.launch

// Ниже этой высоты экрана (dp) места мало: прокручивается весь экран, постер фиксированной высоты
private const val COMPACT_SCREEN_HEIGHT_DP = 700
// Крупнее этого масштаба шрифта текст не влезает: тоже compact
private const val COMPACT_FONT_SCALE = 1.3f
// Постер в compact: фиксированная высота вместо weight (в прокрутке weight не работает)
private val CompactPosterHeight = 220.dp
// Минимальная высота постера в обычном режиме, чтобы его не сжало длинным текстом
private val MinPosterHeight = 180.dp
// Место под пустое состояние в compact (вместо weight)
private val CompactEmptyHeight = 160.dp
// Расстояние между карточками при свайпе
private val PageSpacing = 16.dp
// Доля высоты постера под раскрытое описание: сверху остаётся полоска постера
private const val OVERVIEW_PANEL_HEIGHT_FRACTION = 0.9f

@Composable
fun MatchScreen(
    navController: NavController,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
    playerVM: PlayerViewModel,
    contentVM: ContentViewModel,
    favoriteVM: FavoriteViewModel,
) {
    val favoriteState by favoriteVM.uiState.collectAsStateWithLifecycle()
    val matchedItems by contentVM.items
    // Пейджер сам хранит текущую страницу и переживает поворот экрана
    val pagerState = rememberPagerState(pageCount = { matchedItems.size })
    // animateScrollToPage - suspend-функция, её нельзя вызвать из onClick напрямую:
    // запускаем в корутине из rememberCoroutineScope (живёт, пока жив экран)
    val scope = rememberCoroutineScope()
    // Ключ "mediaType-id" тайтла с раскрытым описанием (null - все свёрнуты);
    // на уровне экрана, чтобы BackHandler мог его сбросить
    var expandedKey by rememberSaveable { mutableStateOf<String?>(null) }
    val currentKey = matchedItems.getOrNull(pagerState.currentPage)?.let { "${it.mediaType}-${it.id}" }
    // Ушли на другую страницу (или список сменился): описание сворачиваем
    LaunchedEffect(currentKey) {
        if (expandedKey != null && expandedKey != currentKey) expandedKey = null
    }
    // Системное "назад" сначала сворачивает панель описания
    BackHandler(enabled = expandedKey != null) { expandedKey = null }
    val context = LocalContext.current
    // Низкий экран (альбом, маленький телефон) или крупный шрифт: места мало, прокручивается весь экран
    val configuration = LocalConfiguration.current
    val compact = configuration.screenHeightDp < COMPACT_SCREEN_HEIGHT_DP || configuration.fontScale > COMPACT_FONT_SCALE
    // Уходим с экрана: уходящий Match живёт до конца анимации NavHost,
    // за это время не рисуем "Ничего не найдено"
    var leaving by remember { mutableStateOf(false) }

    // Выход из подбора: сначала уходим на Home, потом сбрасываем состояние
    val restart = restart@{
        if (leaving) return@restart // защита от двойного тапа
        leaving = true
        navController.navigate(ScreenNav.Home.route) {
            popUpTo(ScreenNav.Home.route) {
                inclusive = true
            }
        }
        viewModel.resetAll(
            playerViewModel = playerVM,
            contentViewModel = contentVM
        )
    }

    // Плашка "ФИЛЬМЫ: БОЕВИК, 2000-2019": тип, общие жанры, годы
    val selectedType by viewModel.selectedContentType
    val lang = when (viewModel.currentLanguage.value) {
        Language.UK -> Language.UA
        Language.RU -> Language.RU
        else -> Language.EN
    }
    val typeName = when (selectedType) {
        ContentType.Movie -> stringResource(R.string.selection_movie)
        ContentType.Tv -> stringResource(R.string.selection_series)
        ContentType.Anime -> stringResource(R.string.selection_anime)
        null -> ""
    }.uppercase()
    // Копии списков как ключи: remember пересчитает плашку только при смене выбора
    val likes = playerVM.selectedLikes.toList()
    val likesFriend = playerVM.selectedLikesFriend.toList()
    val decade = playerVM.selectedDecade
    val decadeFriend = playerVM.selectedDecadeFriend
    val dislikes = playerVM.selectedDislikes.toList()
    val dislikesFriend = playerVM.selectedDislikesFriend.toList()
    val plan = remember(likes, likesFriend, dislikes, dislikesFriend, decade, decadeFriend) {
        buildMatchPlan(
            likes = likes,
            likesFriend = likesFriend,
            dislikes = dislikes,
            dislikesFriend = dislikesFriend,
            decade = decade,
            decadeFriend = decadeFriend
        )
    }
    val years = "${plan.yearFrom}-${plan.yearTo}"
    val genreNames = remember(plan, lang) {
        plan.commonLikes
            .mapNotNull { GenresData.GENRES[lang]?.getOrNull(it) }
            .joinToString(", ")
            .uppercase()
    }
    val badgeText = if (genreNames.isEmpty()) {
        stringResource(R.string.match_badge_no_genres, typeName, years)
    } else {
        stringResource(R.string.match_badge, typeName, genreNames, years)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp)
            // В альбоме прокручиваем весь экран, чтобы кнопки были достижимы
            .then(if (compact) Modifier.verticalScroll(rememberScrollState()) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MatchHeader(
            counter = if (matchedItems.isNotEmpty()) {
                (pagerState.currentPage + 1).coerceAtMost(matchedItems.size) to matchedItems.size
            } else {
                null
            },
            onClose = { restart() }
        )

        Spacer(Modifier.height(12.dp))

        // Тип не выбран (зашли в обход Home): плашку не показываем
        if (selectedType != null) {
            MatchBadge(text = badgeText)
            Spacer(Modifier.height(12.dp))
        }

        if (matchedItems.isNotEmpty()) {
            val safeIndex = pagerState.currentPage.coerceIn(0, matchedItems.lastIndex)

            // Листается только карточка; низ экрана остаётся на месте
            HorizontalPager(
                state = pagerState,
                modifier = if (compact) {
                    Modifier.fillMaxWidth()
                } else {
                    Modifier.fillMaxWidth().weight(1f)
                },
                pageSpacing = PageSpacing,
                // Ключ страницы: состояние соседних страниц не смешивается
                key = { index -> matchedItems.getOrNull(index)?.let { "${it.mediaType}-${it.id}" } ?: index }
            ) { page ->
                val item = matchedItems.getOrNull(page)
                if (item != null) {
                    val itemKey = "${item.mediaType}-${item.id}"
                    val isFav = favoriteState.isFavorite(item)
                    val favLabel = stringResource(
                        if (isFav) R.string.favorite_remove else R.string.favorite_add
                    )
                    val favState = stringResource(
                        if (isFav) R.string.favorite_state_on else R.string.favorite_state_off
                    )
                    MatchCard(
                        item = item,
                        compact = compact,
                        expanded = expandedKey == itemKey,
                        onExpandedChange = { open -> expandedKey = if (open) itemKey else null },
                        favLabel = favLabel,
                        favState = favState,
                        isFav = isFav,
                        onFavorite = {
                            favoriteVM.toggleFavorite(item)
                            // На Match Snackbar нет: гасим событие, иначе оно всплывёт на вкладке Избранное
                            favoriteVM.onUndoShown()
                        },
                        onShare = { shareContent(context, item) },
                        modifier = if (compact) Modifier.fillMaxWidth() else Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Стрелки и прогресс
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MatchArrowButton(
                    iconRes = R.drawable.ic_chevron_left,
                    contentDescription = stringResource(R.string.match_prev),
                    enabled = pagerState.canScrollBackward,
                    onClick = {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                    }
                )
                MatchProgress(
                    current = safeIndex + 1,
                    total = matchedItems.size,
                    modifier = Modifier.weight(1f)
                )
                MatchArrowButton(
                    iconRes = R.drawable.ic_chevron_right,
                    contentDescription = stringResource(R.string.match_next),
                    enabled = pagerState.canScrollForward,
                    onClick = {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                )
            }

            // Место под "это последний" зарезервировано всегда, высота блока не меняется
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp),
                contentAlignment = Alignment.Center
            ) {
                if (safeIndex == matchedItems.lastIndex) {
                    Text(
                        text = stringResource(R.string.result_end),
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = LavenderText,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            DarkRetroButton(
                text = pluralStringResource(R.plurals.match_more, Paging.BATCH_SIZE, Paging.BATCH_SIZE),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    expandedKey = null
                    contentVM.showNextBatch()
                    // Новая порция: возвращаемся к первому тайтлу
                    scope.launch { pagerState.scrollToPage(0) }
                }
            )
        } else if (leaving) {
            // Уходим: пустой фон вместо "Ничего не найдено"
            Spacer(if (compact) Modifier.height(CompactEmptyHeight) else Modifier.weight(1f))
        } else {
            // Ничего не найдено
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (compact) Modifier.height(CompactEmptyHeight) else Modifier.weight(1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.result_not_find),
                    fontFamily = PressStart2P,
                    color = White,
                    fontSize = 12.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Текстовая ссылка: зона касания не меньше 48dp
        Text(
            text = stringResource(R.string.result_restart),
            fontFamily = Nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = SoftLavender,
            textDecoration = TextDecoration.Underline,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clickable(role = Role.Button, onClick = { restart() })
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
        Spacer(Modifier.height(8.dp))
    }
}

// Карточка тайтла: сверху постер целиком (фон - он же, размытый), снизу название, мета и описание
@Composable
private fun MatchCard(
    item: ContentItem,
    compact: Boolean,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    favLabel: String,
    favState: String,
    isFav: Boolean,
    onFavorite: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(18.dp)
    // Раскрытое описание: панель поверх постера, размер постера не меняется.
    // Состояние (expanded) хранит экран: так его сбрасывает и "назад", и смена страницы
    Column(
        modifier = modifier
            .clip(cardShape)
            .background(DarkButtonPurple)
            .border(2.dp, Black, cardShape)
    ) {
        // Область постера: в портрете забирает всё свободное место, в альбоме фиксированная
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clipToBounds()
                .then(
                    if (compact) Modifier.height(CompactPosterHeight)
                    else Modifier.weight(1f).heightIn(min = MinPosterHeight)
                )
        ) {
            // Фон: тот же постер, обрезанный по области, размытый (на API < 31 blur не работает) и затемнённый
            AsyncImage(
                model = item.posterPath,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(24.dp, BlurredEdgeTreatment.Rectangle),
                contentScale = ContentScale.Crop,
                placeholder = ColorPainter(DarkButtonPurple),
                error = ColorPainter(DarkButtonPurple)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkButtonPurple.copy(alpha = 0.6f))
            )
            // Передний план: постер целиком, без обрезки
            AsyncImage(
                model = item.posterPath,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                contentScale = ContentScale.Fit
            )

            // Кнопки прячем, пока открыта панель описания: текст не должен их перекрывать
            if (!expanded) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PosterActionButton(
                        iconRes = if (isFav) R.drawable.ic_heart_filled else R.drawable.ic_genre_romance,
                        contentDescription = favLabel,
                        stateText = favState,
                        tint = PinkAccent,
                        onClick = onFavorite
                    )
                    PosterActionButton(
                        iconRes = R.drawable.ic_share,
                        contentDescription = stringResource(R.string.share_title),
                        stateText = null,
                        tint = CardYellow,
                        onClick = onShare
                    )
                }
            }

            // Панель с полным описанием выезжает снизу поверх постера.
            // Полное имя: внутри BoxScope короткое AnimatedVisibility резолвится в другую перегрузку
            // (с receiver Box), а нужна обычная
            androidx.compose.animation.AnimatedVisibility(
                visible = expanded,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                val panelShape = RoundedCornerShape(14.dp)
                val collapseLabel = stringResource(R.string.match_overview_collapse)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(OVERVIEW_PANEL_HEIGHT_FRACTION)
                        .padding(8.dp)
                        .clip(panelShape)
                        .background(DarkButtonPurple.copy(alpha = 0.96f))
                        .border(2.dp, Black, panelShape)
                        .clickable(
                            onClickLabel = collapseLabel,
                            role = Role.Button,
                            onClick = { onExpandedChange(false) }
                        )
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp)
                ) {
                    Text(
                        text = item.overview,
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        color = SoftLavender
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 14.dp)
        ) {
            // minLines = 2: высота не зависит от длины названия
            Text(
                text = item.title,
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                color = White,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            MatchMeta(
                mediaType = item.mediaType,
                year = item.releaseDate,
                rating = item.rating
            )
            Spacer(Modifier.height(8.dp))
            MatchOverview(
                text = item.overview,
                onExpand = { onExpandedChange(true) }
            )
        }
    }
}

// Описание под постером: ровно 3 строки; тап раскрывает панель на постере, только если текст обрезан
@Composable
private fun MatchOverview(text: String, onExpand: () -> Unit) {
    var overflows by remember(text) { mutableStateOf(false) }
    val label = stringResource(R.string.match_overview_expand)
    // Пустой текст тоже занимает 3 строки (minLines), но не кликабелен
    Text(
        text = text,
        fontFamily = Nunito,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        color = SoftLavender,
        minLines = 3,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { overflows = it.hasVisualOverflow },
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (overflows) {
                    Modifier.clickable(onClickLabel = label, role = Role.Button, onClick = onExpand)
                } else {
                    Modifier
                }
            )
    )
}

// Шапка: крестик слева, заголовок по центру, счётчик "1/20" справа
@Composable
private fun MatchHeader(
    counter: Pair<Int, Int>?,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clickable(role = Role.Button, onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.match_close),
                tint = CardYellow,
                modifier = Modifier.size(24.dp)
            )
        }
        PixelTitle(
            text = stringResource(R.string.match_title),
            fontSize = 18.sp,
            singleLineAutoSize = true,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        // Справа зона не меньше 48dp, чтобы заголовок остался по центру
        val counterDescription = counter?.let {
            stringResource(R.string.match_counter_desc, it.first, it.second)
        }
        Box(
            modifier = Modifier
                .widthIn(min = 48.dp)
                .clearAndSetSemantics {
                    counterDescription?.let { contentDescription = it }
                },
            contentAlignment = Alignment.CenterEnd
        ) {
            if (counter != null) {
                Text(
                    text = "${counter.first}/${counter.second}",
                    fontFamily = PressStart2P,
                    fontSize = 9.sp,
                    color = CardYellow,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

// Жёлтая плашка: тип, общие жанры и годы
@Composable
private fun MatchBadge(text: String) {
    val shape = RoundedCornerShape(8.dp)
    Text(
        text = text,
        fontFamily = PressStart2P,
        fontSize = 8.sp,
        lineHeight = 13.sp,
        color = DarkButtonPurple,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .background(CardYellow, shape)
            .border(2.dp, Black, shape)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

// Плашка типа, год и рейтинг. Год "0000" и рейтинг 0.0 не показываем
@Composable
private fun MatchMeta(mediaType: String, year: String, rating: Double) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(typeLabelRes(mediaType)).uppercase(),
            fontFamily = PressStart2P,
            fontSize = 7.sp,
            color = White,
            maxLines = 1,
            modifier = Modifier
                .background(typeColor(mediaType), RoundedCornerShape(6.dp))
                .border(2.dp, Black, RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp)
        )
        if (year.isNotBlank() && year != "0000") {
            Text(
                text = year,
                fontFamily = PressStart2P,
                fontSize = 8.sp,
                color = LavenderText,
                maxLines = 1
            )
        }
        if (rating >= 0.05) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = CardYellow,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = String.format(Locale.US, "%.1f", rating),
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = CardYellow
                )
            }
        }
    }
}

// Квадратная кнопка 48dp на постере (сердечко, "Поделиться")
@Composable
private fun PosterActionButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    stateText: String?,
    tint: Color,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(shape)
            .background(DarkButtonPurple.copy(alpha = 0.92f))
            .border(2.dp, Black, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { stateText?.let { stateDescription = it } },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
    }
}

// Жёлтая стрелка 40dp в зоне касания 48dp; на краю списка неактивна
@Composable
private fun MatchArrowButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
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

// Подпись "1 ИЗ 20" и тонкая полоска прогресса
@Composable
private fun MatchProgress(current: Int, total: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.match_counter_desc, current, total)
    Column(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = stringResource(R.string.match_counter, current, total),
            fontFamily = PressStart2P,
            fontSize = 9.sp,
            color = White
        )
        val trackShape = RoundedCornerShape(4.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(trackShape)
                .background(DarkButtonPurple)
                .border(2.dp, Black, trackShape)
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(current.toFloat() / total)
                    .background(CardYellow)
            )
        }
    }
}
