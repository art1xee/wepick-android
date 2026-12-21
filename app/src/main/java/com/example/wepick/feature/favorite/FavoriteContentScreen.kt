package com.example.wepick.feature.favorite

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.wepick.R
import com.example.wepick.data.model.ContentItem
import com.example.wepick.ui.components.PixelTitle
import com.example.wepick.ui.components.hardShadow
import com.example.wepick.ui.components.typeColor
import com.example.wepick.ui.components.typeLabelRes
import com.example.wepick.ui.theme.AccentRed
import com.example.wepick.ui.theme.Black
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.FieldBeige
import com.example.wepick.ui.theme.FieldBorder
import com.example.wepick.ui.theme.InkSoft
import com.example.wepick.ui.theme.LavenderText
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.ui.theme.SoftLavender
import com.example.wepick.ui.theme.White
import java.util.Locale

// Route: берёт состояние из ViewModel и передаёт его stateless-экрану
@Composable
fun FavoriteRoute(
    favoriteVM: FavoriteViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by favoriteVM.uiState.collectAsStateWithLifecycle()

    // Ушли с экрана -> гасим событие, чтобы Snackbar не всплыл при возврате
    DisposableEffect(Unit) {
        onDispose {
            favoriteVM.onUndoShown()
            // Поиск не должен висеть при возврате на вкладку
            favoriteVM.onQueryChange("")
        }
    }

    FavoriteScreen(
        state = uiState,
        onToggle = { item -> favoriteVM.toggleFavorite(item, withUndo = true)},
        onQueryChange = favoriteVM::onQueryChange,
        onTypeFilterChange = favoriteVM::onTypeFilterChange,
        onSortChange = favoriteVM::onSortChange,
        onToggleExpanded = favoriteVM::toggleExpanded,
        onUndoRemove = favoriteVM::undoRemove,
        onUndoShown = favoriteVM::onUndoShown,
        modifier = modifier
    )
}

// Экран избранного. Это вкладка нижней панели, поэтому кнопки "назад" нет
// (как и у профиля). Фон-градиент даёт MainScaffold
@Composable
fun FavoriteScreen(
    state: FavoritesUiState,
    onToggle: (ContentItem) -> Unit,
    onQueryChange: (String) -> Unit,
    onTypeFilterChange: (String?) -> Unit,
    onSortChange: (FavoriteSort) -> Unit,
    onToggleExpanded: (ContentItem) -> Unit,
    onUndoRemove: () -> Unit,
    onUndoShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Клавиатура поиска закрывает низ экрана, где появляется плашка UNDO.
    // При удалении снимаем фокус с поля: клавиатура прячется, плашка видна
    val focusManager = LocalFocusManager.current
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            PixelTitle(
                text = stringResource(R.string.favorite_title).uppercase(),
                singleLineAutoSize = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() }
            )
            Spacer(Modifier.height(16.dp))

            if (state.items.isEmpty()) {
                // Пустое состояние
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Иконка над текстом, по центру, отступ 16dp
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            painter = painterResource(R.drawable.ic_favorite_empty),
                            contentDescription = null, // текст рядом всё объясняет
                            tint = LavenderText,
                            modifier = Modifier.size(96.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.favorite_empty),
                            color = LavenderText,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                val visible = state.visibleItems()
                LazyColumn(
                    contentPadding = PaddingValues(bottom = UNDO_LIST_BOTTOM_PADDING),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Фильтры первым элементом списка: в альбоме прокручиваются вместе
                    // с карточками и не съедают экран
                    item(key = "filters") {
                        FavoriteFilters(
                            state = state,
                            onQueryChange = onQueryChange,
                            onTypeFilterChange = onTypeFilterChange,
                            onSortChange = onSortChange
                        )
                    }
                    if (visible.isEmpty()) {
                        // Тайтлы есть, но поиск или фильтр ничего не оставил
                        item(key = "nothing") {
                            // Текст, под ним разбитая лупа, всё по центру
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.favorite_nothing_found),
                                    color = LavenderText,
                                    fontSize = 16.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(16.dp))
                                Icon(
                                    painter = painterResource(R.drawable.ic_search_empty),
                                    contentDescription = null, // текст рядом всё объясняет
                                    tint = LavenderText,
                                    modifier = Modifier.size(96.dp)
                                )
                            }
                        }
                    } else {
                        // Ключ из типа и id: у фильма и сериала id может совпасть
                        items(visible, key = { "${it.mediaType}-${it.id}" }) { item ->
                            FavoriteItemCard(
                                item = item,
                                expanded = state.isExpanded(item),
                                onToggle = {
                                    focusManager.clearFocus()
                                    onToggle(item)
                                },
                                onClick = { onToggleExpanded(item) },
                                // Плавное исчезновение, подъезд соседей и появление при "ОТМЕНИТЬ"
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
        }

        // Плашка отмены поверх контента внизу (нижняя панель лежит вне этого экрана)
        UndoSnackbarHost(
            removed = state.recentlyRemoved,
            onUndo = onUndoRemove,
            onShown = onUndoShown
        )
    }
}

// Поиск, чипы типа и строка со счётчиком и сортировкой
@Composable
private fun FavoriteFilters(
    state: FavoritesUiState,
    onQueryChange: (String) -> Unit,
    onTypeFilterChange: (String?) -> Unit,
    onSortChange: (FavoriteSort) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        // Компактное поле поиска в стиле полей входа
        val fieldShape = RoundedCornerShape(12.dp)
        BasicTextField(
            value = state.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                color = Black,
                fontSize = 15.sp
            ),
            cursorBrush = SolidColor(Black),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(fieldShape)
                        .background(FieldBeige)
                        .border(2.dp, FieldBorder, fieldShape)
                        .padding(start = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null, // декоративная иконка
                        tint = InkSoft,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (state.query.isEmpty()) {
                            Text(
                                text = stringResource(R.string.favorite_search_hint),
                                color = InkSoft,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                fontFamily = Nunito,
                                maxLines = 1
                            )
                        }
                        innerTextField()
                    }
                    // Кнопка очистки только при непустом тексте
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.favorite_search_clear),
                                tint = InkSoft
                            )
                        }
                    }
                }
            }
        )

        // Чипы типа в один ряд с прокруткой: null = все
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            TypeChip(
                text = stringResource(R.string.favorite_filter_all),
                count = state.countOf(null),
                selected = state.typeFilter == null,
                onClick = { onTypeFilterChange(null) }
            )
            TypeChip(
                text = stringResource(R.string.favorite_filter_movie),
                count = state.countOf("movie"),
                selected = state.typeFilter == "movie",
                onClick = { onTypeFilterChange("movie") }
            )
            TypeChip(
                text = stringResource(R.string.favorite_filter_tv),
                count = state.countOf("tv"),
                selected = state.typeFilter == "tv",
                onClick = { onTypeFilterChange("tv") }
            )
            TypeChip(
                text = stringResource(R.string.favorite_filter_anime),
                count = state.countOf("anime"),
                selected = state.typeFilter == "anime",
                onClick = { onTypeFilterChange("anime") }
            )
        }

        // Счётчик слева, сортировка справа
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val total = state.visibleItems().size
            Text(
                text = pluralStringResource(R.plurals.favorite_titles_count, total, total),
                color = LavenderText,
                fontFamily = PressStart2P,
                fontSize = 8.sp
            )
            SortButton(current = state.sort, onSortChange = onSortChange)
        }
    }
}

// Чип типа: визуально 36dp, зона нажатия 48dp (minimumInteractiveComponentSize)
@Composable
private fun TypeChip(
    text: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .height(36.dp)
                // Жёсткая тень только у выбранного
                .then(
                    if (selected) Modifier.hardShadow(
                        offset = 2.dp,
                        corner = 10.dp
                    ) else Modifier
                )
                .clip(shape)
                .background(if (selected) CardYellow else DarkButtonPurple)
                .border(2.dp, if (selected) Black else InkSoft, shape)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            val mainColor = if (selected) DarkButtonPurple else SoftLavender
            val countColor = if (selected) InkSoft else LavenderText
            Text(
                text = buildAnnotatedString {
                    append(text)
                    append(" ")
                    withStyle(SpanStyle(color = countColor)) { append(count.toString()) }
                },
                color = mainColor,
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                maxLines = 1
            )
        }
    }
}

// Текстовая кнопка сортировки: короткое название текущего варианта и меню
@Composable
private fun SortButton(
    current: FavoriteSort,
    onSortChange: (FavoriteSort) -> Unit,
) {
    // Меню открыто или закрыто, переживает поворот
    var expanded by rememberSaveable { mutableStateOf(false) }
    val description = stringResource(
        R.string.favorite_sort_desc,
        stringResource(sortTitleRes(current))
    )

    Box {
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(role = Role.Button) { expanded = true }
                .semantics { contentDescription = description }
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(sortShortRes(current)),
                color = CardYellow,
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = CardYellow
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            FavoriteSort.entries.forEach { sort ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(sortTitleRes(sort)),
                            fontFamily = Nunito,
                            fontWeight = if (sort == current) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onSortChange(sort)
                        expanded = false
                    }
                )
            }
        }
    }
}

// Длинное название варианта сортировки для меню
private fun sortTitleRes(sort: FavoriteSort): Int = when (sort) {
    FavoriteSort.ADDED_NEW -> R.string.favorite_sort_added_new
    FavoriteSort.NAME -> R.string.favorite_sort_name
    FavoriteSort.YEAR_NEW -> R.string.favorite_sort_year_new
    FavoriteSort.YEAR_OLD -> R.string.favorite_sort_year_old
    FavoriteSort.RATING_HIGH -> R.string.favorite_sort_rating_high
    FavoriteSort.RATING_LOW -> R.string.favorite_sort_rating_low
}

// Короткое название для кнопки
private fun sortShortRes(sort: FavoriteSort): Int = when (sort) {
    FavoriteSort.ADDED_NEW -> R.string.favorite_sort_short_added_new
    FavoriteSort.NAME -> R.string.favorite_sort_short_name
    FavoriteSort.YEAR_NEW -> R.string.favorite_sort_short_year_new
    FavoriteSort.YEAR_OLD -> R.string.favorite_sort_short_year_old
    FavoriteSort.RATING_HIGH -> R.string.favorite_sort_short_rating_high
    FavoriteSort.RATING_LOW -> R.string.favorite_sort_short_rating_low
}

// Компактная карточка тайтла. Тап раскрывает описание, сердечко убирает из избранного
@Composable
private fun FavoriteItemCard(
    item: ContentItem,
    expanded: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .clip(shape)
            .background(DarkButtonPurple)
            .border(2.dp, if (expanded) CardYellow else Black, shape)
            .clickable(
                onClickLabel = stringResource(
                    if (expanded) R.string.favorite_hide_overview else R.string.favorite_show_overview
                ),
                role = Role.Button,
                onClick = onClick
            )
            .padding(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = item.posterPath,
                contentDescription = null,
                modifier = Modifier
                    .size(width = 52.dp, height = 78.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(2.dp, Black, RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Плашка типа
                    Text(
                        text = stringResource(typeLabelRes(item.mediaType)).uppercase(),
                        fontFamily = PressStart2P,
                        fontSize = 7.sp,
                        color = White,
                        maxLines = 1,
                        modifier = Modifier
                            .background(typeColor(item.mediaType), RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 3.dp)
                    )
                    // "0000" = год неизвестен
                    if (item.releaseDate.isNotBlank() && item.releaseDate != "0000") {
                        Text(
                            text = item.releaseDate,
                            fontFamily = PressStart2P,
                            fontSize = 8.sp,
                            color = LavenderText,
                            maxLines = 1
                        )
                    }
                    // Рейтинг 0.0 не показываем
                    if (item.rating >= 0.05) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = CardYellow,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f", item.rating),
                                fontFamily = Nunito,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = CardYellow
                            )
                        }
                    }
                }
            }
            // Заполненное сердечко (тайтл в избранном), тап удаляет его
            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_heart_filled),
                    contentDescription = stringResource(R.string.favorite_remove),
                    tint = AccentRed
                )
            }
        }
        // Описание видно только у раскрытой карточки
        AnimatedVisibility(visible = expanded) {
            Text(
                text = item.overview.ifBlank { stringResource(R.string.favorite_no_overview) },
                fontFamily = Nunito,
                fontSize = 13.sp,
                color = SoftLavender,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

private val previewItems = listOf(
    ContentItem(
        1,
        "Joker",
        null,
        "Gotham, a failed comedian and a very bad year.",
        8.4,
        "movie",
        "2019"
    ),
    ContentItem(1, "Breaking Bad", null, "", 9.5, "tv", "2008"),
)

@Preview(showBackground = true, backgroundColor = 0xFF3A2A6B)
@Composable
private fun FavoriteScreenEmptyPreview() {
    PreviewScreen(FavoritesUiState())
}

@Preview(showBackground = true, backgroundColor = 0xFF3A2A6B)
@Composable
private fun FavoriteScreenItemsPreview() {
    // Первая карточка раскрыта
    PreviewScreen(FavoritesUiState(items = previewItems, expanded = previewItems.first()))
}

@Preview(showBackground = true, backgroundColor = 0xFF3A2A6B)
@Composable
private fun FavoriteScreenNothingFoundPreview() {
    PreviewScreen(FavoritesUiState(items = previewItems, query = "zzz"))
}

// Заглушки колбэков для превью
@Composable
private fun PreviewScreen(state: FavoritesUiState) {
    FavoriteScreen(
        state = state,
        onToggle = {},
        onQueryChange = {},
        onTypeFilterChange = {},
        onSortChange = {},
        onToggleExpanded = {},
        onUndoRemove = {},
        onUndoShown = {}
    )
}
