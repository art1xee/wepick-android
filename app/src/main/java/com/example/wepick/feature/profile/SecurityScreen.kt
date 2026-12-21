package com.example.wepick.feature.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.wepick.R
import com.example.wepick.ui.components.ScreenHeader
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.LavenderText
import com.example.wepick.ui.theme.LikeTeal
import com.example.wepick.ui.theme.Nunito

private val CheckIconSize = 22.dp

// Route: берёт состояние из ViewModel и передаёт в stateless-экран
@Composable
fun SecurityScreen(
    navController: NavHostController,
    profileSettingViewModel: ProfileSettingViewModel,
) {
    val uiState by profileSettingViewModel.uiState.collectAsStateWithLifecycle()

    SecurityContent(
        isGoogleAuth = uiState.isGoogleAuth,
        isSent = uiState.isPasswordResetSent,
        isSending = uiState.isLoading,
        onBack = { navController.popBackStack() },
        onSendClick = { profileSettingViewModel.sendPasswordResetEmail() }
    )
}

@Composable
private fun SecurityContent(
    isGoogleAuth: Boolean,
    isSent: Boolean,
    isSending: Boolean,
    onBack: () -> Unit,
    onSendClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ScreenHeader(
            title = stringResource(R.string.profile_setting_security_title).uppercase(),
            onBack = onBack
        )

        // Сброс пароля письмом; для входа через Google пароля нет, строка не нажимается
        Group {
            val subtitle = when {
                isGoogleAuth -> stringResource(R.string.security_google_auth_note)
                isSent -> stringResource(R.string.security_reset_email_sent)
                else -> stringResource(R.string.profile_setting_change_password_subtitle)
            }
            val rowModifier = if (isGoogleAuth) {
                Modifier
            } else {
                // пока письмо отправляется, повторные нажатия не шлют ещё письма
                Modifier.clickable(enabled = !isSending, role = Role.Button, onClick = onSendClick)
            }

            SettingRow(
                icon = Icons.Default.Shield,
                title = stringResource(R.string.profile_setting_change_password_title),
                subtitle = subtitle,
                // liveRegion: TalkBack озвучит смену текста на "письмо отправлено"
                modifier = rowModifier.semantics { liveRegion = LiveRegionMode.Polite }
            ) {
                if (!isGoogleAuth) {
                    if (isSent) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = LikeTeal,
                            modifier = Modifier.size(CheckIconSize)
                        )
                    }
                    Text(
                        text = stringResource(
                            if (isSent) R.string.security_resend_button
                            else R.string.security_send_reset_button
                        ),
                        fontFamily = Nunito,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = if (isSent) LavenderText else CardYellow
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF2A1B4D)
@Composable
private fun SecurityPreview() {
    SecurityContent(isGoogleAuth = false, isSent = true, isSending = false, onBack = {}, onSendClick = {})
}

@Preview(showBackground = true, backgroundColor = 0xFF2A1B4D)
@Composable
private fun SecurityGooglePreview() {
    SecurityContent(isGoogleAuth = true, isSent = false, isSending = false, onBack = {}, onSendClick = {})
}
