package com.example.wepick.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wepick.R
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.FieldBeige
import com.example.wepick.ui.theme.FieldBorder

// Шапка экрана: кнопка "назад" слева, заголовок по центру.
// Справа пустой Spacer такого же размера, чтобы заголовок стоял ровно по центру.
@Composable
fun ScreenHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Внешний Box 48dp: область нажатия; видимый квадрат внутри 40dp
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(FieldBeige)
                    .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.back_button),
                    tint = DarkButtonPurple,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        PixelTitle(
            text = title,
            fontSize = 18.sp,
            singleLineAutoSize = true,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        // Ширина как у кнопки (48dp), чтобы заголовок остался по центру
        Spacer(Modifier.size(48.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun ScreenHeaderPreview() {
    ScreenHeader(title = "Изменение профиля", onBack = {})
}
