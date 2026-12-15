package com.example.wepick.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.wepick.R
import com.example.wepick.data.model.ContentType
import com.example.wepick.feature.auth.AuthViewModel
import com.example.wepick.feature.auth.profilesetup.ProfileSetupViewModel
import com.example.wepick.ui.theme.AccentRed
import com.example.wepick.ui.theme.Black
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.Muted
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.ui.theme.White


// the parent button
@Composable
private fun BaseRetroButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color,
    showShadow: Boolean,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val shadowOffset = 4.dp
    val targetOffset = if (isPressed) shadowOffset else 0.dp

    Box(
        modifier = modifier
            .offset(x = targetOffset, y = targetOffset)
            .drawBehind {
                if (showShadow && !isPressed) {
                    drawRoundRect(
                        color = Color(0xFF111111),
                        topLeft = Offset(shadowOffset.toPx(), shadowOffset.toPx()),
                        size = size,
                        cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx())
                    )
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .background(containerColor, RoundedCornerShape(11.dp))
            .border(4.dp, Color(0xFF111111), RoundedCornerShape(11.dp))
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

// button for choose navigation between screens
@Composable
fun NextButton(
    navController: NavController,
    modifier: Modifier = Modifier,
    route: String,
    enabled: Boolean,
    onNextClick: () -> Unit
) {
    BaseRetroButton(
        onClick = {
            if (enabled) {
                onNextClick()
                if (route.isNotEmpty()) {
                    navController.navigate(route)
                }
            }
        },
        modifier = modifier,
        enabled = enabled,
        containerColor = if (enabled) AccentRed else Muted.copy(alpha = 0.5f),
        showShadow = enabled,
        content = {
            Text(
                text = stringResource(R.string.selection_next),
                fontFamily = PressStart2P,
                color = if (enabled) White else Black.copy(alpha = 0.5f),
                fontSize = 16.sp
            )
        }
    )
}

@Composable
fun CustomMatchButton(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    BaseRetroButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        containerColor = color,
        showShadow = true,
        enabled = true,
        content = {
            Text(
                text = text,
                fontFamily = PressStart2P,
                color = Black,
                fontSize = 10.sp,
                textAlign = TextAlign.Center
            )
        }
    )
}

// button which saves all genres and decades from users
@Composable
fun SaveGenres(
    navController: NavController,
    modifier: Modifier = Modifier,
    route: String,
    enabled: Boolean,
    onNextClick: () -> Unit
) {
    BaseRetroButton(
        onClick = {
            if (enabled) {
                onNextClick()
                if (route.isNotEmpty()) {
                    navController.navigate(route)
                }
            }
        },
        modifier = modifier,
        enabled = enabled,
        // Тёмный вид как у LoginButton: фиолетовый контейнер, жёлтый текст
        containerColor = if (enabled) DarkButtonPurple else Muted.copy(alpha = 0.5f),
        showShadow = enabled,
        content = {
            Text(
                text = stringResource(R.string.genres_save_button),
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                color = if (enabled) CardYellow else Black,
                fontSize = 15.5.sp
            )
        }
    )
}

@Composable
fun FindContentButton(
    navController: NavController,
    modifier: Modifier = Modifier,
    route: String,
    enabled: Boolean,
    onNextClick: () -> Unit,
    text: String,
) {
    BaseRetroButton(
        onClick = {
            if (enabled) {
                onNextClick()
                if (route.isNotEmpty()) {
                    navController.navigate(route)
                }
            }
        },
        modifier = modifier,
        enabled = enabled,
        // Тёмный вид как у SaveGenres; при неактивной кнопке светлый непрозрачный серый фон и чёрный текст
        containerColor = if (enabled) DarkButtonPurple else Muted,
        showShadow = enabled,
        content = {
            Text(
                text = text,
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                color = if (enabled) CardYellow else Black,
                fontSize = 15.5.sp
            )
        }
    )
}

// Общая тёмная кнопка без навигации: действие задаёт вызывающий экран
@Composable
fun DarkRetroButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    BaseRetroButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        containerColor = if (enabled) DarkButtonPurple else Muted,
        showShadow = enabled,
        content = {
            Text(
                text = text,
                fontFamily = PressStart2P,
                maxLines = 1,
                softWrap = false,
                color = if (enabled) CardYellow else Black,
                fontSize = 14.sp
            )
        }
    )
}

// Жёлтая кнопка для действий на тёмном фоне (отмена удаления): тёмный текст,
// минимум 48dp по высоте, тень пропадает при нажатии (это делает BaseRetroButton)
@Composable
fun YellowRetroButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
) {
    BaseRetroButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics { role = Role.Button },
        containerColor = CardYellow,
        showShadow = true,
        content = {
            Text(
                text = text,
                fontFamily = PressStart2P,
                maxLines = 1,
                softWrap = false,
                color = DarkButtonPurple,
                fontSize = 10.sp
            )
        }
    )
}

// button for choose content type
@Composable
fun ContentTypeButton(
    type: ContentType,
    isSelected: Boolean,
    onClick: () -> Unit,
    activeColor: Color,
    modifier: Modifier = Modifier,
    text: String
) {
    BaseRetroButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        containerColor = if (isSelected) activeColor else Muted,
        showShadow = true,
        content = {
            Text(
                text = text,
                fontFamily = PressStart2P,
                color = Black,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    )
}

@Composable
fun PartnerChooseButton(
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String,
    activeColor: Color,
) {
    BaseRetroButton(
        onClick = onClick,
        containerColor = if (isSelected) activeColor else Muted,
        showShadow = true,
        modifier = modifier.fillMaxWidth(),
        content = {
            Text(
                text = text,
                fontFamily = PressStart2P,
                color = Black,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
        }
    )
}


@Composable
fun LoginButton(
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier,
    enabled: Boolean,
    text: String,
    loadingText: String,
    loading: Boolean,
    formValid: Boolean,
    email: String,
    password: String,
    onClick: (() -> Unit)? = null
) {
    BaseRetroButton(
        onClick = {
            if (onClick != null) {
                onClick()
            } else if (formValid) {
                authViewModel.login(email, password)
            }
        },
        enabled = enabled,
        modifier = modifier,
        containerColor = if (enabled) DarkButtonPurple else Muted.copy(alpha = 0.5f),
        showShadow = enabled,
        content = {
            if (loading) {
                Text(
                    text = loadingText,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (enabled) CardYellow else Black.copy(alpha = 0.5f),
                    fontSize = 15.5.sp
                )
            } else {
                Text(
                    text = text,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.5.sp,
                    color = if (enabled) CardYellow else Black
                )
            }
        }
    )
}

@Composable
fun CreateAccountButton(
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier,
    enabled: Boolean,
    text: String,
    loadingText: String,
    loading: Boolean,
    formValid: Boolean,
    email: String,
    password: String,
    confirmPassword: String,
    onClick: (() -> Unit)? = null
) {
    BaseRetroButton(
        onClick = {
            if (onClick != null) {
                onClick()
            } else if (formValid) {
                authViewModel.signup(email, password, confirmPassword)
            }
        },
        enabled = enabled,
        modifier = modifier,
        containerColor = if (enabled) DarkButtonPurple else Muted.copy(alpha = 0.5f),
        showShadow = enabled,
        content = {
            if (loading) {
                Text(
                    text = loadingText,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (enabled) CardYellow else Black.copy(alpha = 0.5f),
                    fontSize = 15.5.sp
                )
            } else {
                Text(
                    text = text,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.5.sp,
                    color = if (enabled) CardYellow else Black
                )
            }
        }
    )
}

@Composable
fun GoogleLoginButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String,
    loading: Boolean = false,
    loadingText: String = stringResource(R.string.loading)
) {
    Box(
        modifier = modifier
            .background(White, RoundedCornerShape(16.dp))
            .border(2.dp, Color(0xFF241436), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            Text(
                text = loadingText,
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                color = Black,
                fontSize = 14.5.sp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_google),
                    contentDescription = "Google Icon",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = text,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    color = Black,
                    fontSize = 14.5.sp
                )
            }
        }
    }
}

@Composable
fun SetupProfileButton(
    profileViewModel: ProfileSetupViewModel,
    error: Boolean = false,
    name: String,
    modifier: Modifier = Modifier,
    enabled: Boolean,
    text: String,
    loadingText: String,
    loading: Boolean,
) {
    var nameError = error
    BaseRetroButton(
        onClick = {
            if (name.isNotBlank()) {
                profileViewModel.saveProfile()
            } else {
                nameError = true
            }
        },
        enabled = enabled,
        modifier = modifier,
        containerColor = if (enabled) AccentRed else Muted.copy(alpha = 0.5f),
        showShadow = enabled,
        content = {
            if (loading) {
                Text(
                    text = loadingText,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (enabled) White else Black.copy(alpha = 0.5f),
                    fontSize = 15.5.sp
                )
            } else {
                Text(
                    text = text,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.5.sp,
                    color = if (enabled) White else Black
                )
            }
        }
    )
}

@Composable
fun RetroEditProfileButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: String,
    loadingText: String,
    loading: Boolean,
) {
BaseRetroButton(
    onClick = onClick,
    modifier = modifier,
    enabled =enabled,
    containerColor = if(enabled) AccentRed else Muted,
    showShadow = enabled,
    content = {
        Text(
            text = if(loading) loadingText else text,
            fontFamily = Nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.5.sp,
            color = if (enabled) White else Black.copy(alpha = 0.5f)
        )
    }
)
}