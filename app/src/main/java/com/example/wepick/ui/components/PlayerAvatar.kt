package com.example.wepick.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.wepick.R
import com.example.wepick.ui.theme.Black
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.FriendColor
import com.example.wepick.ui.theme.PressStart2P

// Что написать в кружке аватарки без фото: первая буква имени или "?"
// Пример: "  anya" -> "A", "" -> "?"
fun avatarLetter(name: String): String {
    return name.trim().firstOrNull()?.uppercase() ?: "?"
}

// Аватарка игрока. Порядок: картинка бота -> фото из профиля -> буква имени.
// letterBackground: цвет фона буквы, чтобы два игрока отличались
@Composable
fun PlayerAvatar(
    name: String,
    photoUrl: String?,
    @DrawableRes imageRes: Int?,
    modifier: Modifier = Modifier,
    letterBackground: Color = CardYellow,
    size: Dp = 56.dp,
    // Описание для TalkBack: null, если имя рядом уже читается отдельным текстом
    contentDescription: String? = null
) {
    val shape = RoundedCornerShape(12.dp)
    val frame = modifier
        .size(size)
        .clip(shape)
        .border(2.dp, Black, shape)
        .then(
            if (contentDescription != null) {
                Modifier.semantics { this.contentDescription = contentDescription }
            } else Modifier
        )

    when {
        imageRes != null -> Image(
            painter = painterResource(imageRes),
            contentDescription = null,
            modifier = frame,
            contentScale = ContentScale.Crop
        )

        photoUrl != null -> {
            // Пока фото грузится или упало с ошибкой, показываем букву
            var showLetter by remember(photoUrl) { mutableStateOf(true) }
            Box(modifier = frame.background(letterBackground), contentAlignment = Alignment.Center) {
                if (showLetter) AvatarLetter(name)
                AsyncImage(
                    model = photoUrl,
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop,
                    onSuccess = { showLetter = false },
                    onError = { showLetter = true }
                )
            }
        }

        else -> Box(modifier = frame.background(letterBackground), contentAlignment = Alignment.Center) {
            AvatarLetter(name)
        }
    }
}

@Composable
private fun AvatarLetter(name: String) {
    Text(
        text = avatarLetter(name),
        fontFamily = PressStart2P,
        fontSize = 20.sp,
        color = DarkButtonPurple
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF2A1044)
@Composable
private fun PlayerAvatarPreview() {
    Row(modifier = Modifier.padding(16.dp)) {
        PlayerAvatar(name = "Anya", photoUrl = null, imageRes = null, letterBackground = FriendColor)
        PlayerAvatar(
            name = "Joker",
            photoUrl = null,
            imageRes = R.drawable.joker,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}
