package com.example.wepick.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
import com.example.wepick.ui.theme.LavenderText
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.viewmodel.favorite.FavoriteViewModel

// Route: берёт состояние из ViewModel и передаёт его stateless-экрану
@Composable
fun FavoriteRoute(
    favoriteVM: FavoriteViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by favoriteVM.uiState.collectAsStateWithLifecycle()

    FavoriteScreen(
        items = uiState.items,
        onToggle = favoriteVM::toggleFavorite,
        modifier = modifier
    )
}

// Экран избранного. Это вкладка нижней панели, поэтому кнопки "назад" нет
// (как и у профиля). Фон-градиент даёт MainScaffold
@Composable
fun FavoriteScreen(
    items: List<ContentItem>,
    onToggle: (ContentItem) -> Unit,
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

        if (items.isEmpty()) {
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
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Ключ из типа и id: у фильма и сериала id может совпасть
                items(items, key = { "${it.mediaType}-${it.id}" }) { item ->
                    FavoriteItemCard(item = item, onToggle = { onToggle(item) })
                }
            }
        }
    }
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
    FavoriteScreen(items = emptyList(), onToggle = {})
}

@Preview(showBackground = true, backgroundColor = 0xFF3A2A6B)
@Composable
private fun FavoriteScreenItemsPreview() {
    FavoriteScreen(items = previewItems, onToggle = {})
}
