package com.example.wepick.ui.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.wepick.R
import com.example.wepick.ui.theme.DeepPurple
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val LETTER_COUNT = 7        // W E P I C K !
private const val LETTER_STAGGER_MS = 120 // старт каждой следующей буквы
private const val FALL_MS = 450           // время падения одной буквы
private const val FALL_DIST = 12f         // с какой высоты падает, клеток
private const val SPARK_MS = 300          // искра у "!"
private const val TOTAL_MS = (LETTER_COUNT - 1) * LETTER_STAGGER_MS + FALL_MS + SPARK_MS
private const val SWEEP_PAUSE_MS = 3000L // пауза между проходами блика
private const val SWEEP_MS = 450          // один проход блика по всему тексту
private const val SWEEP_BAND = 7f         // ширина полосы блика, клеток
private const val SWEEP_SLANT = 0.4f      // наклон полосы: вниз она сдвигается вправо
private const val EXCLAMATION = 6         // индекс "!"
private const val PAD = 1                 // запас клеток вокруг логотипа под тень

private val PALETTE = mapOf(
    '0' to Color(0xFF000000),
    'a' to Color(0xFF5A2A8C),
    'b' to Color(0xFF8A2E78),
    'c' to Color(0xFFA0701A),
    'p' to Color(0xFFBC7DF8),
    'k' to Color(0xFFF78BCF),
    'y' to Color(0xFFFFC840),
)
private val HIGHLIGHT = Color.White.copy(alpha = 0.38f)
private val SPARK_COLOR = Color(0xFFFFC840)
private val SWEEP_COLOR = Color.White.copy(alpha = 0.4f)

// Цвет тени под всем логотипом: тёмно-фиолетовый, полупрозрачный (легко поменять)
private val LOGO_SHADOW_COLOR = DeepPurple.copy(alpha = 0.45f)
private const val SHADOW_SHIFT = 1 // сдвиг тени вправо-вниз, клеток

// Направления 5 квадратиков искры (клетки от центра "!")
private val SPARK_DX = floatArrayOf(-9f, -5f, 0f, 6f, 10f)
private val SPARK_DY = floatArrayOf(-4f, -10f, -13f, -9f, -3f)

// Номер буквы для клетки (границы взяты из разрывов между буквами)
private fun letterOf(x: Int, y: Int): Int = when {
    y < 20 -> if (x < 32) 0 else 1          // верхняя строка: W, E
    x < 16 -> 2                             // P
    x < 23 -> 3                             // I
    x < 38 -> 4                             // C
    x < 52 -> 5                             // K
    else -> EXCLAMATION                     // !
}

// Клетка справа от K: тень "!" определяем по соседям, иначе она уезжает с чужой буквой
private fun isExclamation(x: Int, y: Int): Boolean {
    if (y < 20 || x < 52) return false
    if (x >= 54) return true
    // x = 52 или 53: это "!", только если рядом есть жёлтая / тёмно-жёлтая клетка
    for (ny in y - 1..y + 1) for (nx in x - 1..x + 1) {
        val ch = LOGO_ROWS_DATA.getOrNull(ny)?.getOrNull(nx)
        if (ch == 'y' || ch == 'c') return true
    }
    return false
}

// Все клетки логотипа считаются один раз и лежат в массивах
private class LogoData {
    val xs: IntArray
    val ys: IntArray
    val colors: Array<Color>
    val isHighlight: BooleanArray
    val letters: IntArray

    // Тень: копия каждой клетки со сдвигом на SHADOW_SHIFT, едет вместе со своей буквой
    val shXs: IntArray
    val shYs: IntArray

    init {
        val x = ArrayList<Int>()
        val y = ArrayList<Int>()
        val c = ArrayList<Color>()
        val h = ArrayList<Boolean>()
        val l = ArrayList<Int>()
        for (row in 0 until LOGO_ROWS) {
            for (col in 0 until LOGO_COLS) {
                val ch = LOGO_ROWS_DATA[row][col]
                if (ch == '.') continue
                x.add(col); y.add(row)
                c.add(PALETTE.getValue(ch))
                h.add(LOGO_HIGHLIGHT_DATA[row][col] == '#')
                l.add(if (isExclamation(col, row)) EXCLAMATION else letterOf(col, row))
            }
        }
        xs = x.toIntArray(); ys = y.toIntArray()
        colors = c.toTypedArray(); isHighlight = h.toBooleanArray()
        letters = l.toIntArray()

        shXs = IntArray(xs.size) { xs[it] + SHADOW_SHIFT }
        shYs = IntArray(ys.size) { ys[it] + SHADOW_SHIFT }
    }
}

private val logoData by lazy { LogoData() }

// Уже играли вход в этом запуске приложения: общий для Login и SignUp.
// Живёт, пока жив процесс (rememberSaveable терялся при новом экране в стеке)
private var introPlayed = false

// Падение с лёгким перелётом и возвратом (easeOutBack), t в 0..1
private fun fallEase(t: Float): Float {
    val c1 = 1.7f
    val c3 = c1 + 1f
    val u = t - 1f
    return 1f + c3 * u * u * u + c1 * u * u
}

/**
 * Логотип WePick!: буквы падают сверху по одной, у "!" вспыхивает искра.
 * Один Animatable хранит время в мс, смещение каждой буквы считается из него.
 * Тап по логотипу проигрывает падение заново. В покое на "!" мигает блик.
 */
@Composable
fun AnimatedLogo(
    modifier: Modifier = Modifier,
    width: Dp = 176.dp,
    // true - сразу финальный кадр (для превью и тестов)
    forceStatic: Boolean = false,
) {
    val context = LocalContext.current
    val data = logoData
    val animationsOff = remember {
        Settings.Global.getFloat(
            context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f
        ) == 0f
    }
    val static = forceStatic || animationsOff
    // skip считаем один раз: после установки флага он не должен меняться при рекомпозиции
    val skip = remember { static || introPlayed }
    val timeMs = remember { Animatable(if (skip) TOTAL_MS.toFloat() else 0f) }
    val sweep = remember { Animatable(-1f) } // -1 = блика нет, 0..1 = проход слева направо

    // Падение запускаем только через play(): прошлый запуск отменяется, гонок нет
    val scope = rememberCoroutineScope()
    val fallJob = remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    fun play() {
        fallJob.value?.cancel()
        fallJob.value = scope.launch {
            timeMs.snapTo(0f)
            timeMs.animateTo(TOTAL_MS.toFloat(), tween(TOTAL_MS, easing = LinearEasing))
        }
    }

    // Ключ Unit: эффект стартует один раз при появлении, рекомпозиции его не трогают
    LaunchedEffect(Unit) {
        if (!skip) {
            introPlayed = true
            play()
        }
    }
    // Блик по всему тексту: отдельный Animatable, не мешает падению.
    // После первого показа сначала ждём конец падения и искры, потом проход и пауза
    LaunchedEffect(Unit) {
        if (static) return@LaunchedEffect
        if (!skip) delay(TOTAL_MS.toLong())
        while (true) {
            sweep.snapTo(0f)
            sweep.animateTo(1f, tween(SWEEP_MS, easing = LinearEasing))
            sweep.snapTo(-1f)
            delay(SWEEP_PAUSE_MS)
        }
    }

    val description = stringResource(R.string.app_name)
    val replayLabel = stringResource(R.string.logo_replay_label)
    Canvas(
        modifier = modifier
            .width(width)
            .aspectRatio((LOGO_COLS + 2 * PAD).toFloat() / (LOGO_ROWS + 2 * PAD))
            .semantics { contentDescription = description }
            // Тап без ripple; при выключенных анимациях тап ничего не делает
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = !static,
                onClickLabel = replayLabel,
                onClick = { play() },
            )
    ) {
        val cell = size.width / (LOGO_COLS + 2 * PAD)
        val cellSize = Size(cell, cell)
        val now = timeMs.value
        val s = sweep.value
        // Центр полосы идёт от левого края (за пределами) до правого
        val sweepX = -SWEEP_BAND + s * (LOGO_COLS + 2 * SWEEP_BAND + SWEEP_SLANT * LOGO_ROWS)

        // Смещение по вертикали для буквы: падение сверху
        fun fallOffset(letter: Int): Float? {
            val local = ((now - letter * LETTER_STAGGER_MS) / FALL_MS).coerceIn(0f, 1f)
            if (local <= 0f) return null // буква ещё не начала падать
            return -(1f - fallEase(local)) * FALL_DIST
        }

        // Сначала тень (под буквами), потом сами клетки
        for (i in data.shXs.indices) {
            val off = fallOffset(data.letters[i]) ?: continue
            drawRect(
                LOGO_SHADOW_COLOR,
                Offset((data.shXs[i] + PAD) * cell, (data.shYs[i] + PAD + off) * cell),
                cellSize,
            )
        }
        for (i in data.xs.indices) {
            val letter = data.letters[i]
            val off = fallOffset(letter) ?: continue
            val topLeft = Offset((data.xs[i] + PAD) * cell, (data.ys[i] + PAD + off) * cell)
            drawRect(data.colors[i], topLeft, cellSize)
            if (data.isHighlight[i]) drawRect(HIGHLIGHT, topLeft, cellSize)
            // Блик только поверх закрашенных клеток
            if (s >= 0f && kotlin.math.abs(data.xs[i] + data.ys[i] * SWEEP_SLANT - sweepX) < SWEEP_BAND / 2f) {
                drawRect(SWEEP_COLOR, topLeft, cellSize)
            }
        }
        // Искра: стартует, когда "!" приземлился
        val sparkStart = (LETTER_COUNT - 1) * LETTER_STAGGER_MS + FALL_MS * 0.6f
        val sp = ((now - sparkStart) / SPARK_MS).coerceIn(0f, 1f)
        if (sp > 0f && sp < 1f) {
            val cx = 56f + PAD
            val cy = 24f + PAD
            val sparkSize = Size(cell * 2f, cell * 2f)
            for (k in SPARK_DX.indices) {
                drawRect(
                    SPARK_COLOR.copy(alpha = 1f - sp),
                    Offset((cx + SPARK_DX[k] * sp) * cell, (cy + SPARK_DY[k] * sp) * cell),
                    sparkSize,
                )
            }
        }
    }
}

// Финальный кадр на тёмном фоне (градиент) и на жёлтом (карточка Login)
@Preview(showBackground = true, backgroundColor = 0xFF3A1259)
@Composable
private fun AnimatedLogoPreview() {
    AnimatedLogo(forceStatic = true)
}

@Preview(showBackground = true, backgroundColor = 0xFFFFE200)
@Composable
private fun AnimatedLogoOnYellowPreview() {
    AnimatedLogo(forceStatic = true)
}
