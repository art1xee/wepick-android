package com.example.wepick.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.ui.theme.TitleShadow
import com.example.wepick.ui.theme.White

// Жёлтая карточка в стиле экрана входа: общий контейнер для содержимого экрана
@Composable
fun RetroCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = CardYellow),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}

// Пиксельный заголовок: белый текст с жёсткой тенью без размытия
@Composable
fun PixelTitle(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 18.sp,
    singleLineAutoSize: Boolean = false
) {
    // Если даже на минимальном шрифте заголовок не влез в одну строку
    // (например, при крупном системном шрифте), разрешаем 2 строки вместо среза
    var needsTwoLines by remember(text, fontSize) { mutableStateOf(false) }
    Text(
        text = text,
        color = White,
        fontFamily = PressStart2P,
        fontSize = fontSize,
        textAlign = TextAlign.Center,
        // Одна строка: шрифт сам уменьшается до 10sp, если заголовок длинный.
        // При singleLineAutoSize параметр fontSize задаёт максимальный размер шрифта
        maxLines = when {
            !singleLineAutoSize -> Int.MAX_VALUE
            needsTwoLines -> 2
            else -> 1
        },
        onTextLayout = { result ->
            if (singleLineAutoSize && !needsTwoLines &&
                (result.didOverflowWidth || result.didOverflowHeight || result.hasVisualOverflow)
            ) {
                needsTwoLines = true
            }
        },
        autoSize = if (singleLineAutoSize) {
            TextAutoSize.StepBased(
                minFontSize = if (fontSize.value < 10f) fontSize else 10.sp,
                maxFontSize = fontSize
            )
        } else {
            null
        },
        style = TextStyle(
            shadow = Shadow(TitleShadow, Offset(8f, 8f), blurRadius = 0f)
        ),
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun RetroCardPreview() {
    RetroCard {
        PixelTitle(text = "Заголовок")
    }
}

@Preview(showBackground = true)
@Composable
private fun PixelTitlePreview() {
    PixelTitle(text = "Заголовок")
}
