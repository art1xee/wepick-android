package com.example.wepick.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.wepick.R
import com.example.wepick.data.model.ContentItem
import com.example.wepick.ui.components.PixelTitle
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
import com.example.wepick.ui.theme.TextTeal
import com.example.wepick.viewmodel.favorite.FavoriteSort
import com.example.wepick.viewmodel.favorite.FavoriteViewModel
import com.example.wepick.viewmodel.favorite.FavoritesUiState

// Route: берёт состояние из ViewModel и передаёт его stateless-экрану
@Composable
fun FavoriteRoute(
    favoriteVM: FavoriteViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by favoriteVM.uiState.collectAsStateWithLifecycle()

    FavoriteScreen(
        state = uiState,
        onToggle = favoriteVM::toggleFavorite,
        onQueryChange = favoriteVM::onQueryChange,
        onTypeFilterChange = favoriteVM::onTypeFilterChange,
        onSortChange = favoriteVM::onSortChange,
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
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        PixelTitle(
            text = stringResource(R.string.favorite_title),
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
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                        Text(
                            text = stringResource(R.string.favorite_nothing_found),
                            color = LavenderText,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        )
                    }
                } else {
                    // Ключ из типа и id: у фильма и сериала id может совпасть
                    items(visible, key = { "${it.mediaType}-${it.id}" }) { item ->
                        FavoriteItemCard(item = item, onToggle = { onToggle(item) })
                    }
                }
            }
        }
    }
}

// Поиск, чипы типа и кнопка сортировки
@Composable
private fun FavoriteFilters(
    state: FavoritesUiState,
    onQueryChange: (String) -> Unit,
    onTypeFilterChange: (String?) -> Unit,
    onSortChange: (FavoriteSort) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Поле поиска в стиле полей входа
        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = FieldBeige,
                unfocusedContainerColor = FieldBeige,
                focusedBorderColor = TextTeal,
                unfocusedBorderColor = FieldBorder,
            ),
            textStyle = TextStyle(
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                color = Black,
                fontSize = 15.sp
            ),
            placeholder = {
                Text(
                    text = stringResource(R.string.favorite_search_hint),
                    color = InkSoft,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    fontFamily = Nunito
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null, // декоративная иконка
                    tint = InkSoft
                )
            },
            trailingIcon = {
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
        )

        // Чипы типа: null = все
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TypeChip(
                text = stringResource(R.string.favorite_filter_all),
                selected = state.typeFilter == null,
                onClick = { onTypeFilterChange(null) },
                modifier = Modifier.weight(1f)
            )
            TypeChip(
                text = stringResource(R.string.favorite_filter_movie),
                selected = state.typeFilter == "movie",
                onClick = { onTypeFilterChange("movie") },
                modifier = Modifier.weight(1f)
            )
            TypeChip(
                text = stringResource(R.string.favorite_filter_tv),
                selected = state.typeFilter == "tv",
                onClick = { onTypeFilterChange("tv") },
                modifier = Modifier.weight(1f)
            )
            TypeChip(
                text = stringResource(R.string.favorite_filter_anime),
                selected = state.typeFilter == "anime",
                onClick = { onTypeFilterChange("anime") },
                modifier = Modifier.weight(1f)
            )
        }

        SortButton(current = state.sort, onSortChange = onSortChange)
    }
}

// Чип типа: выбранный жёлтый, остальные тёмные. Высота 48dp для нажатия
@Composable
private fun TypeChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) CardYellow else DarkButtonPurple)
            .border(
                width = 2.dp,
                color = if (selected) FieldBorder else LavenderText,
                shape = RoundedCornerShape(12.dp)
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) Black else SoftLavender,
            fontFamily = Nunito,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

// Кнопка сортировки: показывает текущий вариант и открывает меню
@Composable
private fun SortButton(
    current: FavoriteSort,
    onSortChange: (FavoriteSort) -> Unit,
) {
    // Меню открыто или закрыто, переживает поворот
    var expanded by rememberSaveable { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(DarkButtonPurple)
                .border(2.dp, LavenderText, RoundedCornerShape(12.dp))
                .clickable(role = Role.Button) { expanded = true }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(
                    R.string.favorite_sort_label,
                    stringResource(sortTitleRes(current))
                ),
                color = SoftLavender,
                fontFamily = Nunito,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = SoftLavender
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

// Название варианта сортировки для кнопки и меню
private fun sortTitleRes(sort: FavoriteSort): Int = when (sort) {
    FavoriteSort.ADDED_NEW -> R.string.favorite_sort_added_new
    FavoriteSort.NAME -> R.string.favorite_sort_name
    FavoriteSort.YEAR_NEW -> R.string.favorite_sort_year_new
    FavoriteSort.YEAR_OLD -> R.string.favorite_sort_year_old
    FavoriteSort.RATING_HIGH -> R.string.favorite_sort_rating_high
    FavoriteSort.RATING_LOW -> R.string.favorite_sort_rating_low
}

// Карточка одного тайтла: постер, название, год и сердечко для удаления
@Composable
private fun FavoriteItemCard(
    item: ContentItem,
    onToggle: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(CardYellow),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.posterPath,
                contentDescription = null,
                modifier = Modifier
                    .width(60.dp)
                    .height(90.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontFamily = PressStart2P,
                    fontSize = 11.sp,
                    color = Black
                )
                // Год: первые 4 символа даты, если она есть
                val year = item.releaseDate.take(4)
                if (year.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = year,
                        fontFamily = PressStart2P,
                        fontSize = 10.sp,
                        color = Black
                    )
                }
            }
            // Сердечко удаляет тайтл из избранного
            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_genre_romance),
                    contentDescription = stringResource(R.string.favorite_remove),
                    tint = AccentRed
                )
            }
        }
    }
}

private val previewItems = listOf(
    ContentItem(1, "Joker", null, "", 8.4, "movie", "2019-10-04"),
    ContentItem(1, "Breaking Bad", null, "", 9.5, "tv", "2008-01-20"),
)

@Preview(showBackground = true, backgroundColor = 0xFF3A2A6B)
@Composable
private fun FavoriteScreenEmptyPreview() {
    PreviewScreen(FavoritesUiState())
}

@Preview(showBackground = true, backgroundColor = 0xFF3A2A6B)
@Composable
private fun FavoriteScreenItemsPreview() {
    PreviewScreen(FavoritesUiState(items = previewItems))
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
        onSortChange = {}
    )
}
