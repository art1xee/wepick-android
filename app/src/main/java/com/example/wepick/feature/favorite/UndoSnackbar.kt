package com.example.wepick.feature.favorite

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wepick.R
import com.example.wepick.data.model.ContentItem
import com.example.wepick.ui.components.YellowRetroButton
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.White
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Сколько показывать "Удалено" до автозакрытия
private const val UNDO_DURATION_MS = 5000
private const val UNDO_SECONDS = UNDO_DURATION_MS / 1000
private val UNDO_TIMER_SIZE = 32.dp
private val UNDO_TIMER_STROKE = 3.dp
private val UNDO_CORNER = 12.dp
private val UNDO_OUTER_PADDING = 16.dp

// Нижний отступ списка, чтобы плашка не закрывала последнюю карточку
val UNDO_LIST_BOTTOM_PADDING = 88.dp

// Плашка отмены внизу экрана. Сама следит за удалением (removed) и таймером:
// появляется при новом удалении, через 5 секунд уезжает и вызывает onShown,
// по кнопке уезжает сразу и вызывает onUndo
@Composable
fun UndoSnackbarHost(
    removed: ContentItem?,
    onUndo: () -> Unit,
    onShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Свежие колбэки: эффект живёт долго, старые лямбды в нём устарели бы
    val currentOnUndo by rememberUpdatedState(onUndo)
    val currentOnShown by rememberUpdatedState(onShown)

    var visible by remember { mutableStateOf(false) }
    // Последний показанный тайтл: нужен, пока плашка уезжает (removed уже null)
    var lastItem by remember { mutableStateOf<ContentItem?>(null) }
    // Линия кружка (1 -> 0) и цифра (5..1)
    val progress = remember { Animatable(1f) }
    var secondsLeft by remember { mutableIntStateOf(UNDO_SECONDS) }

    // Новое удаление меняет ключ: старый таймер отменяется, отсчёт идёт заново
    LaunchedEffect(removed) {
        if (removed == null) {
            visible = false
            return@LaunchedEffect
        }
        lastItem = removed
        progress.snapTo(1f)
        secondsLeft = UNDO_SECONDS
        visible = true
        coroutineScope {
            // Линия кружка плавно убывает параллельно с цифрами
            launch {
                progress.animateTo(0f, tween(UNDO_DURATION_MS, easing = LinearEasing))
            }
            // Цифра на delay, чтобы работала и при выключенных системных анимациях
            repeat(UNDO_SECONDS) { i ->
                secondsLeft = UNDO_SECONDS - i
                delay(UNDO_DURATION_MS.toLong() / UNDO_SECONDS)
            }
        }
        // Время вышло: прячем плашку и сообщаем, что показ закончен
        visible = false
        currentOnShown()
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(UNDO_OUTER_PADDING),
            enter = slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialOffsetY = { it }
            ) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            lastItem?.let { item ->
                UndoSnackbar(
                    message = stringResource(R.string.favorite_removed, item.title),
                    progress = progress.value,
                    secondsLeft = secondsLeft,
                    onUndo = {
                        visible = false
                        currentOnUndo()
                    }
                )
            }
        }
    }
}

// Сама плашка (stateless): кружок с отсчётом, текст и ретро-кнопка отмены
@Composable
fun UndoSnackbar(
    message: String,
    progress: Float,
    secondsLeft: Int,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(UNDO_CORNER))
            .background(DarkButtonPurple)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // TalkBack кружок не читает, чтобы цифра не озвучивалась каждую секунду
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(UNDO_TIMER_SIZE)
                .clearAndSetSemantics { }
        ) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxSize(),
                color = CardYellow,
                trackColor = Color.Transparent,
                strokeWidth = UNDO_TIMER_STROKE
            )
            Text(
                text = secondsLeft.toString(),
                color = White,
                fontSize = 14.sp,
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Text(
            text = message,
            color = White,
            fontSize = 14.sp,
            fontFamily = Nunito,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
        YellowRetroButton(
            text = stringResource(R.string.favorite_undo),
            onClick = onUndo
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF3A2A6B)
@Composable
private fun UndoSnackbarPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        UndoSnackbar(
            message = stringResource(R.string.favorite_removed, "Joker"),
            progress = 0.6f,
            secondsLeft = 3,
            onUndo = {}
        )
    }
}
