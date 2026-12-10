package com.example.wepick.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wepick.R
import com.example.wepick.ui.theme.Black
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.SoftLavender
import com.example.wepick.ui.theme.White
import androidx.annotation.DrawableRes

// Жёсткая чёрная тень без размытия, как у ретро-кнопок
fun Modifier.hardShadow(offset: Dp, corner: Dp): Modifier = drawBehind {
    drawRoundRect(
        color = Black,
        topLeft = Offset(offset.toPx(), offset.toPx()),
        size = size,
        cornerRadius = CornerRadius(corner.toPx(), corner.toPx())
    )
}

// Плитка выбора типа контента (Home): иконка и подпись, выбранная подсвечена
@Composable
fun ContentTypeTile(
    @DrawableRes iconRes: Int,
    text: String,
    typeColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    val contentColor = if (isSelected) White else SoftLavender

    Box(
        modifier = modifier
            .height(96.dp)
            .hardShadow(offset = 4.dp, corner = 14.dp)
            .clip(shape)
            .background(if (isSelected) typeColor else DarkButtonPurple, shape)
            .border(if (isSelected) 3.dp else 2.dp, if (isSelected) CardYellow else Black, shape)
            // toggleable: повторное нажатие снимает выбор, поэтому роль Checkbox, а не радио
            .toggleable(
                value = isSelected,
                onValueChange = { onClick() },
                role = Role.Checkbox,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = if (isSelected) White else typeColor,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = text,
                fontFamily = com.example.wepick.ui.theme.PressStart2P,
                color = contentColor,
                fontSize = 10.sp,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center
            )
        }

        if (isSelected) {
            // Жёлтый квадратик-галочка в правом верхнем углу
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(22.dp)
                    .background(CardYellow, RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = DarkButtonPurple,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
