package com.example.wepick.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.DarkFieldBg
import com.example.wepick.ui.theme.LavenderText
import com.example.wepick.ui.theme.LikeTeal
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.ui.theme.SoftRed
import com.example.wepick.ui.theme.SwitchOffTrack
import com.example.wepick.ui.theme.White

private val FIELD_HEIGHT = 56.dp
private val FIELD_CORNER = 14.dp
private const val PLACEHOLDER_ALPHA = 0.6f

// Тёмное поле ввода: подпись над полем, рамка меняет цвет по состоянию
// (покой / фокус / успех / ошибка), снизу необязательный supporting text.
@Composable
fun DarkTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    isError: Boolean = false,
    isSuccess: Boolean = false,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailing: (@Composable () -> Unit)? = null,
    supporting: (@Composable () -> Unit)? = null,
    // false: не вешать подпись на само поле (см. комментарий у semantics ниже)
    describeField: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    // Ошибка важнее успеха, успех важнее фокуса
    val borderColor = when {
        isError -> SoftRed
        isSuccess -> LikeTeal
        isFocused -> CardYellow
        else -> SwitchOffTrack
    }
    val shape = RoundedCornerShape(FIELD_CORNER)

    Column(modifier = modifier) {
        Text(
            text = label.uppercase(),
            fontFamily = PressStart2P,
            fontSize = 8.sp,
            color = LavenderText,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                // readOnly-поле (например email) не берёт фокус
                .focusProperties { canFocus = !readOnly }
                // TalkBack: читаем подпись поля (и подсказку, пока поле пустое).
                // Побочный эффект: Google Autofill берёт эту подпись как подсказку
                // ("имя") и на каждый символ показывает своё окно, которое на миг
                // забирает фокус окна и съедает быстро набранные буквы. Для полей
                // с именем передаём describeField = false: подпись читается
                // отдельным Text над полем.
                .semantics {
                    if (describeField) contentDescription = if (value.isEmpty() && placeholder != null) {
                        "$label, $placeholder"
                    } else {
                        label
                    }
                },
            readOnly = readOnly,
            singleLine = singleLine,
            interactionSource = interactionSource,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            textStyle = TextStyle(
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = if (readOnly) LavenderText else White
            ),
            cursorBrush = SolidColor(CardYellow),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(FIELD_HEIGHT)
                        .background(DarkFieldBg, shape)
                        .border(2.dp, borderColor, shape)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                fontFamily = Nunito,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = LavenderText.copy(alpha = PLACEHOLDER_ALPHA),
                                maxLines = 1
                            )
                        }
                        innerTextField()
                    }
                    trailing?.invoke()
                }
            }
        )
        if (supporting != null) {
            // liveRegion: TalkBack сам озвучит смену текста (ошибка, "ник свободен")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            ) { supporting() }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF3A1259)
@Composable
private fun DarkTextFieldPreview() {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        DarkTextField(value = "", onValueChange = {}, label = "Имя друга", placeholder = "Введите имя")
        DarkTextField(
            value = "Anya", onValueChange = {}, label = "Ник", isSuccess = true,
            supporting = { Text("Ник свободен", color = LikeTeal, fontFamily = Nunito) }
        )
        DarkTextField(
            value = "a!", onValueChange = {}, label = "Ник", isError = true,
            supporting = { Text("3-20 символов", color = SoftRed, fontFamily = Nunito) }
        )
    }
}
