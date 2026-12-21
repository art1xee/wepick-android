package com.example.wepick.feature.auth.profilesetup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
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
import com.example.wepick.feature.auth.components.FormTextFields
import com.example.wepick.feature.auth.components.LockedEmailField
import com.example.wepick.feature.auth.components.ProfileAvatar
import com.example.wepick.feature.profile.components.ValidationTrailingIcon
import com.example.wepick.navigation.ScreenNav
import com.example.wepick.ui.components.DarkRetroButton
import com.example.wepick.ui.theme.Black
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.ui.theme.PrimaryPurple
import com.example.wepick.ui.theme.White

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardYellow),
            shape = RoundedCornerShape(26.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.profile_setup_title),
                    color = White,
                    fontFamily = PressStart2P,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        shadow = Shadow(
                            color = Color(0xFFC58A1E),
                            offset = Offset(8f, 8f),
                            blurRadius = 0f
                        )
                    )
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    text = stringResource(R.string.profile_setup_subtitle),
                    color = Black,
                    fontFamily = Nunito,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 22.sp
                )
                Spacer(modifier = Modifier.height(24.dp))

                ProfileAvatar(
                    photoUrl = uiState.photoUrl,
                    isImageUploading = uiState.isImageUploading,
                    onAddClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = stringResource(R.string.profile_setup_load_photo),
                    fontSize = 16.sp,
                    fontFamily = Nunito,
                    color = PrimaryPurple,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(24.dp))

                FormTextFields(
                    modifier = Modifier.fillMaxWidth(),
                    value = uiState.name,
                    onValueChanged = { profileViewModel.updateName(it.take(MAX_NAME_LENGTH)) },
                    text = stringResource(R.string.profile_setup_display_name_label),
                    textField = stringResource(R.string.profile_setup_display_name_example),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(FocusDirection.Down)
                        }
                    ),
                )

                Spacer(Modifier.height(16.dp))

                FormTextFields(
                    modifier = Modifier.fillMaxWidth(),
                    value = uiState.userName,
                    onValueChanged = {
                        // +1, чтобы влезла "@" в начале
                        val limited = it.take(MAX_USERNAME_LENGTH + 1)
                        profileViewModel.updateUsername(limited)
                        profileViewModel.checkUsernameAvailability(limited)
                    },
                    text = stringResource(R.string.profile_setup_display_username_label),
                    textField = stringResource(R.string.profile_setup_display_username_example),
                    isError = isUserNameInvalid || isUserNameTaken,
                    errorText = when {
                        isUserNameInvalid -> stringResource(R.string.profile_setup_error_username_format)
                        isUserNameTaken -> stringResource(R.string.profile_setup_error_username_taken)
                        else -> null
                    },
                    trailingIcon = { ValidationTrailingIcon(status = uiState.userNameStatus) },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                        }
                    ),
                )


                Spacer(Modifier.height(16.dp))

                LockedEmailField(email = uiState.email)

                Spacer(modifier = Modifier.height(32.dp))

                if (uiState.saveError) {
                    AuthErrorBanner(text = stringResource(R.string.profile_setup_error_save))
                    Spacer(modifier = Modifier.height(12.dp))
                }

                DarkRetroButton(
                    onClick = { profileViewModel.saveProfile() },
                    text = if (uiState.isLoading) {
                        stringResource(R.string.loading)
                    } else {
                        stringResource(R.string.profile_setup_save_profile_button)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isLoading &&
                            uiState.name.isNotBlank() &&
                            isUsernameValid(uiState.userName) &&
                            uiState.userNameStatus == ProfileSetupViewModel.ValidationStatus.AVAILABLE,
                )
            }
        }
    }
}


