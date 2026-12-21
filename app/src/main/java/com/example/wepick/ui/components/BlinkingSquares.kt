package com.example.wepick.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.wepick.R
import com.example.wepick.ui.theme.CardYellow

// Три квадрата, которые мигают по очереди: "идёт проверка"
@Composable
fun BlinkingSquares(
    modifier: Modifier = Modifier,
    color: Color = CardYellow,
    squareSize: Dp = 8.dp,
) {
    val transition = rememberInfiniteTransition(label = "blinking")
    val description = stringResource(R.string.checking_progress)
    Row(
        modifier = modifier.semantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            // Каждый квадрат стартует со сдвигом
            val alpha by transition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(450),
                    repeatMode = RepeatMode.Reverse,
                    initialStartOffset = StartOffset(index * 150)
                ),
                label = "square$index"
            )
            Box(
                Modifier
                    .padding(horizontal = 2.dp)
                    .size(squareSize)
                    .alpha(alpha)
                    .background(color)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF3A1259)
@Composable
private fun BlinkingSquaresPreview() {
    BlinkingSquares(modifier = Modifier.padding(16.dp))
}
