package com.example.wepick.feature.auth.profilesetup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wepick.R
import com.example.wepick.domain.MAX_USERNAME_LENGTH
import com.example.wepick.domain.isUsernameValid
import com.example.wepick.feature.auth.components.AuthErrorBanner
import com.example.wepick.feature.auth.components.ProfileAvatar
import com.example.wepick.navigation.ScreenNav
import com.example.wepick.ui.components.BlinkingSquares
import com.example.wepick.ui.components.DarkRetroButton
import com.example.wepick.ui.components.DarkTextField
import com.example.wepick.ui.components.PixelTitle
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.LavenderText
import com.example.wepick.ui.theme.LikeTeal
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.SoftLavender
import com.example.wepick.ui.theme.SoftRed

// Максимальная длина отображаемого имени
private const val MAX_NAME_LENGTH = 20

@Composable
fun ProfileSetup(
    navController: NavController,
    profileViewModel: ProfileSetupViewModel,
    modifier: Modifier = Modifier
) {

    val uiState by profileViewModel.uiState.collectAsStateWithLifecycle()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                profileViewModel.uploadProfileImage(uri)
            }
        }
    )

    val isUserNameTaken = uiState.userNameStatus == ProfileSetupViewModel.ValidationStatus.TAKEN
    // Ник не пустой, но не подходит под правила
    val isUserNameInvalid = uiState.userName.isNotBlank() && !isUsernameValid(uiState.userName)

    val focusManager = LocalFocusManager.current

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            profileViewModel.clearProfileData()
            navController.navigate(ScreenNav.Home.route) {
                popUpTo(ScreenNav.ProfileSetup.route) { inclusive = true }
            }
        }
    }

    val isChecking = uiState.userNameStatus == ProfileSetupViewModel.ValidationStatus.LOADING
    val isUserNameFree = !isUserNameInvalid &&
            uiState.userName.isNotBlank() &&
            uiState.userNameStatus == ProfileSetupViewModel.ValidationStatus.AVAILABLE

    // Градиент фона даёт MainScaffold; кнопка закреплена внизу, остальное прокручивается
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Заголовок как у ScreenHeader, но без кнопки "назад"
            PixelTitle(
                text = stringResource(R.string.profile_setup_title),
                fontSize = 18.sp,
                singleLineAutoSize = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() }
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.profile_setup_subtitle),
                color = SoftLavender,
                fontFamily = Nunito,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(24.dp))

            ProfileAvatar(
                photoUrl = uiState.photoUrl,
                isImageUploading = uiState.isImageUploading,
                onAddClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.profile_setup_load_photo),
                fontSize = 14.sp,
                fontFamily = Nunito,
                color = LavenderText,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(24.dp))

            DarkTextField(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.name,
                onValueChange = { profileViewModel.updateName(it.take(MAX_NAME_LENGTH)) },
                label = stringResource(R.string.profile_setup_display_name_label),
                placeholder = stringResource(R.string.profile_setup_display_name_example),
                describeField = false,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
            )

            Spacer(Modifier.height(16.dp))

            DarkTextField(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.userName,
                onValueChange = {
                    // +1, чтобы влезла "@" в начале
                    val limited = it.take(MAX_USERNAME_LENGTH + 1)
                    profileViewModel.updateUsername(limited)
                    profileViewModel.checkUsernameAvailability(limited)
                },
                label = stringResource(R.string.profile_setup_display_username_label),
                placeholder = stringResource(R.string.profile_setup_display_username_example),
                describeField = false,
                isError = isUserNameInvalid || isUserNameTaken,
                isSuccess = isUserNameFree,
                // Пока идёт проверка: три мигающих квадрата справа
                trailing = if (isChecking) {
                    { BlinkingSquares(color = CardYellow) }
                } else null,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                supporting = {
                    // Ошибка формата важнее "занят"; до ввода и без проблем - серая подсказка формата
                    val (text, color) = when {
                        isUserNameInvalid -> stringResource(R.string.profile_setup_error_username_format) to SoftRed
                        isUserNameTaken -> stringResource(R.string.profile_setup_error_username_taken) to SoftRed
                        isUserNameFree -> stringResource(R.string.profile_setup_username_free) to LikeTeal
                        else -> stringResource(R.string.profile_setup_error_username_format) to LavenderText
                    }
                    Text(
                        text = text,
                        color = color,
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            )

            Spacer(Modifier.height(16.dp))

            // Email только для чтения, с замком
            DarkTextField(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.email,
                onValueChange = {},
                readOnly = true,
                label = stringResource(R.string.profile_setup_display_email_label),
                trailing = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = LavenderText,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )

            Spacer(Modifier.height(16.dp))
        }

        if (uiState.saveError) {
            AuthErrorBanner(
                text = stringResource(R.string.profile_setup_error_save),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        DarkRetroButton(
            onClick = { profileViewModel.saveProfile() },
            text = if (uiState.isLoading) {
                stringResource(R.string.loading)
            } else {
                stringResource(R.string.profile_setup_save_profile_button)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            enabled = !uiState.isLoading &&
                    uiState.name.isNotBlank() &&
                    isUsernameValid(uiState.userName) &&
                    uiState.userNameStatus == ProfileSetupViewModel.ValidationStatus.AVAILABLE,
        )
    }
}


