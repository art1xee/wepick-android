package com.example.wepick.feature.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.wepick.R
import com.example.wepick.feature.auth.profilesetup.ProfileSetupViewModel
import com.example.wepick.ui.theme.AccentRed
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.ui.theme.White


@Composable
fun ActionConfirmDialog(
    title: String,
    text: String,
    confirmText: String,
    isDestructive: Boolean = false,
    // Текст левой кнопки: по умолчанию "Отмена", можно заменить (например, "Остаться")
    dismissText: String = stringResource(R.string.profile_setting_cancel),
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                fontFamily = Nunito,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = text,
                fontFamily = Nunito
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmText,
                    color = if (isDestructive) AccentRed else DarkButtonPurple,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = dismissText,
                    color = Color.Gray
                )
            }
        },
        containerColor = Color.White, // Или цвет твоего фона карточек
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun ValidationTrailingIcon(
    status: ProfileSetupViewModel.ValidationStatus,
    modifier: Modifier = Modifier,
) {
    when (status) {
        ProfileSetupViewModel.ValidationStatus.LOADING -> {
            CircularProgressIndicator(
                modifier = modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = DarkButtonPurple,
            )
        }

        ProfileSetupViewModel.ValidationStatus.AVAILABLE -> {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Available",
                tint = Color(0xFF2E7D32),
                modifier = modifier.size(20.dp)
            )
        }

        ProfileSetupViewModel.ValidationStatus.TAKEN -> {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Taken",
                tint = Color(0xFFD32F2F),
                modifier = modifier.size(20.dp)
            )
        }

        ProfileSetupViewModel.ValidationStatus.IDLE -> {
            // when status is IDLE showing nothing
        }
    }
}


@Composable
fun LabelText(text: String) {
    Text(
        text = text,
        fontFamily = PressStart2P,
        fontSize = 18.sp,
        color = White,
        textAlign = TextAlign.Center,
        style = TextStyle(
            shadow = Shadow(
                color = Color(0xFFC58A1E),
                offset = Offset(x = 8f, y = 8f),
                blurRadius = 0f
            )
        )
    )
}

@Composable
fun BackButton(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 3.dp, vertical = 3.dp)
    ) {
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(32.dp)
                .background(
                    color = Color.White.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(10.dp)
                )
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.5f), RoundedCornerShape(10.dp)
                ),
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBackIosNew,
                contentDescription = "Back",
                tint = DarkButtonPurple,
                modifier = Modifier
                    .size(18.dp)
                    .offset(x = 2.dp)
            )
        }
    }
}
