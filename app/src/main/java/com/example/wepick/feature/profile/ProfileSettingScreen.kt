package com.example.wepick.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wepick.R
import com.example.wepick.data.model.UserProfile
import com.example.wepick.feature.profile.components.ActionConfirmDialog
import com.example.wepick.navigation.ScreenNav
import com.example.wepick.ui.components.PixelTitle
import com.example.wepick.ui.components.PlayerAvatar
import com.example.wepick.ui.components.hardShadow
import com.example.wepick.ui.theme.Black
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.LavenderText
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.ui.theme.RowTileBg
import com.example.wepick.ui.theme.SoftRed
import com.example.wepick.ui.theme.SwitchOffTrack
import com.example.wepick.ui.theme.White
import com.example.wepick.util.LocaleSettings
import com.example.wepick.util.languageName

// Размеры по макету профиля
private val ScreenPadding = 16.dp
private val SectionSpacing = 10.dp
private val GroupCorner = 16.dp
private val GroupShadow = 3.dp
private val BorderWidth = 2.dp
private val RowMinHeight = 50.dp
private val RowTileSize = 32.dp
private val RowIconSize = 20.dp
private val MinTouchSize = 48.dp
private val AvatarSize = 56.dp
private val ChevronSize = 18.dp

// Route: берёт ViewModel, следит за состоянием и переходами; рисует stateless ProfileScreen
@Composable
fun ProfileRoute(
    navController: NavController,
    profileSettingViewModel: ProfileSettingViewModel
) {
    val uiState by profileSettingViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        profileSettingViewModel.loadUserProfile()
    }

    // После выхода или удаления аккаунта чистим весь стек и идём на вход.
    // Флаг - одноразовое событие: после перехода гасим его во ViewModel,
    // иначе после нового входа экран прочитает старый true и снова уйдёт на Login
    val leaveToLogin = uiState.isSignedOut || uiState.isDeletedAccount
    LaunchedEffect(leaveToLogin) {
        if (leaveToLogin) {
            navController.navigate(ScreenNav.Login.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
            profileSettingViewModel.onNavigationHandled()
        }
    }

    ProfileScreen(
        profile = uiState.userProfile,
        languageLabel = languageName(LocaleSettings.getLanguage(context)),
        onEditClick = { navController.navigate(ScreenNav.ProfileEdit.route) },
        onPersonalDataClick = { navController.navigate(ScreenNav.PersonalData.route) },
        onSecurityClick = { navController.navigate(ScreenNav.Security.route) },
        onLanguageClick = { navController.navigate(ScreenNav.LanguagePicker.route) },
        onPushChanged = profileSettingViewModel::onPushEnabledChanged,
        onEmailChanged = profileSettingViewModel::onEmailEnabledChanged,
        onPrivacyChanged = profileSettingViewModel::onPrivacyChanged,
        onHelpClick = { navController.navigate(ScreenNav.Help.route) },
        onSignOutConfirm = profileSettingViewModel::signOut,
        onDeleteConfirm = profileSettingViewModel::deleteAccount
    )
}

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    languageLabel: String,
    onEditClick: () -> Unit,
    onPersonalDataClick: () -> Unit,
    onSecurityClick: () -> Unit,
    onLanguageClick: () -> Unit,
    onPushChanged: (Boolean) -> Unit,
    onEmailChanged: (Boolean) -> Unit,
    onPrivacyChanged: (Boolean) -> Unit,
    onHelpClick: () -> Unit,
    onSignOutConfirm: () -> Unit,
    onDeleteConfirm: () -> Unit
) {
    // Диалоги переживают поворот экрана
    var showSignOutDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ScreenPadding)
            .padding(top = 8.dp, bottom = ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(SectionSpacing)
    ) {
        PixelTitle(
            text = stringResource(R.string.profile_setting_label).uppercase(),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { heading() }
        )

        ProfileHeader(
            name = profile?.name.orEmpty(),
            userName = profile?.userName.orEmpty(),
            photoUrl = profile?.photoUrl,
            onEditClick = onEditClick
        )

        GroupLabel(stringResource(R.string.profile_group_account))
        Group {
            NavRow(
                icon = Icons.Default.Person,
                title = stringResource(R.string.profile_setting_personal_data_title),
                subtitle = stringResource(R.string.profile_setting_personal_data_subtitle),
                onClick = onPersonalDataClick
            )
            RowDivider()
            NavRow(
                icon = Icons.Default.Shield,
                title = stringResource(R.string.profile_setting_security_title),
                subtitle = stringResource(R.string.profile_setting_security_subtitle),
                onClick = onSecurityClick
            )
        }

        GroupLabel(stringResource(R.string.profile_group_app))
        Group {
            NavRow(
                icon = Icons.Default.Language,
                title = stringResource(R.string.language_screen_label),
                value = languageLabel,
                onClick = onLanguageClick
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Default.Notifications,
                title = stringResource(R.string.settings_push),
                checked = profile?.pushEnabled ?: false,
                onCheckedChange = onPushChanged
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Default.Email,
                title = stringResource(R.string.settings_email),
                checked = profile?.emailEnabled ?: false,
                onCheckedChange = onEmailChanged
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Default.Lock,
                title = stringResource(R.string.settings_privacy),
                checked = profile?.isPrivate ?: false,
                onCheckedChange = onPrivacyChanged
            )
        }

        GroupLabel(stringResource(R.string.profile_group_support))
        Group {
            NavRow(
                icon = Icons.AutoMirrored.Filled.Help,
                title = stringResource(R.string.profile_setting_help_title),
                onClick = onHelpClick
            )
        }

        SignOutButton(onClick = { showSignOutDialog = true })
        DeleteLink(onClick = { showDeleteDialog = true })
    }

    if (showSignOutDialog) {
        ActionConfirmDialog(
            title = stringResource(R.string.profile_setting_sign_out),
            text = stringResource(R.string.profile_setting_sign_out_alert),
            confirmText = stringResource(R.string.profile_setting_sign_out_confirm),
            onConfirm = {
                showSignOutDialog = false
                onSignOutConfirm()
            },
            onDismiss = { showSignOutDialog = false }
        )
    }

    if (showDeleteDialog) {
        ActionConfirmDialog(
            title = stringResource(R.string.profile_setting_delete_account),
            text = stringResource(R.string.profile_setting_delete_account_alert),
            confirmText = stringResource(R.string.profile_setting_delete_account_confirm),
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                onDeleteConfirm()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

// Общая "тёмная плашка с рамкой и жёсткой тенью" для шапки и групп
private fun Modifier.darkPanel(): Modifier {
    val shape = RoundedCornerShape(GroupCorner)
    return this
        .fillMaxWidth()
        .hardShadow(GroupShadow, GroupCorner)
        .clip(shape)
        .background(DarkButtonPurple)
        .border(BorderWidth, Black, shape)
}

// Шапка: аватарка, имя, ник и кнопка "изменить"
@Composable
private fun ProfileHeader(
    name: String,
    userName: String,
    photoUrl: String?,
    onEditClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .darkPanel()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PlayerAvatar(
            name = name,
            photoUrl = photoUrl,
            imageRes = null,
            size = AvatarSize
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
                color = White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // Ник показываем только если он заполнен
            if (userName.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "@$userName",
                    fontFamily = PressStart2P,
                    fontSize = 8.sp,
                    color = CardYellow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        // Зона нажатия 48dp
        val editShape = RoundedCornerShape(12.dp)
        Box(
            modifier = Modifier
                .size(MinTouchSize)
                .clip(editShape)
                .background(CardYellow)
                .border(BorderWidth, Black, editShape)
                .clickable(role = Role.Button, onClick = onEditClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = stringResource(R.string.profile_edit_description),
                tint = DarkButtonPurple,
                modifier = Modifier.size(RowIconSize)
            )
        }
    }
}

// Заголовок группы: для TalkBack это heading
@Composable
private fun GroupLabel(text: String) {
    Text(
        text = text,
        fontFamily = PressStart2P,
        fontSize = 8.sp,
        color = LavenderText,
        modifier = Modifier
            .padding(start = 4.dp, top = 2.dp)
            .semantics { heading() }
    )
}

@Composable
private fun Group(content: @Composable () -> Unit) {
    Column(modifier = Modifier.darkPanel()) { content() }
}

@Composable
private fun RowDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(BorderWidth)
            .background(RowTileBg)
    )
}

// Основа строки: плитка с иконкой, текст, а справа то, что передали в trailing
@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    modifier: Modifier,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (subtitle != null) MinTouchSize + 6.dp else RowMinHeight)
            .padding(start = 14.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(RowTileSize)
                .clip(RoundedCornerShape(10.dp))
                .background(RowTileBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CardYellow,
                modifier = Modifier.size(RowIconSize)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = White
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = LavenderText
                )
            }
        }
        trailing()
    }
}

// Строка-переход: стрелка справа, по желанию значение (например, название языка)
@Composable
private fun NavRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    value: String? = null
) {
    SettingRow(
        icon = icon,
        title = title,
        subtitle = subtitle,
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick)
    ) {
        if (value != null) {
            Text(
                text = value,
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = CardYellow
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = LavenderText,
            modifier = Modifier.size(ChevronSize)
        )
    }
}

// Строка с переключателем: нажимается вся строка, сам Switch только рисует состояние
@Composable
private fun SwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    SettingRow(
        icon = icon,
        title = title,
        subtitle = null,
        modifier = Modifier.toggleable(
            value = checked,
            role = Role.Switch,
            onValueChange = onCheckedChange
        )
    ) {
        Switch(
            checked = checked,
            // null: нажатие обрабатывает toggleable у строки, иначе TalkBack увидит два переключателя
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DarkButtonPurple,
                checkedTrackColor = CardYellow,
                checkedBorderColor = Black,
                uncheckedThumbColor = LavenderText,
                uncheckedTrackColor = SwitchOffTrack,
                uncheckedBorderColor = Black
            )
        )
    }
}

// "Выйти": контурная кнопка в красной рамке
@Composable
private fun SignOutButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .padding(top = 4.dp)
            .fillMaxWidth()
            .height(MinTouchSize)
            .clip(shape)
            .border(BorderWidth, SoftRed, shape)
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
            contentDescription = null,
            tint = SoftRed,
            modifier = Modifier.size(RowIconSize)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.profile_sign_out_button).uppercase(),
            fontFamily = PressStart2P,
            fontSize = 11.sp,
            color = SoftRed
        )
    }
}

// "Удалить аккаунт": маленькая ссылка, чтобы её не нажать случайно
@Composable
private fun DeleteLink(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = MinTouchSize)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.profile_setting_delete_account),
            fontFamily = Nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            color = SoftRed,
            textDecoration = TextDecoration.Underline
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF3A1259, heightDp = 844)
@Composable
private fun ProfileScreenPreview() {
    ProfileScreen(
        profile = UserProfile(
            name = "Максим",
            userName = "art1xee",
            pushEnabled = true
        ),
        languageLabel = "Русский",
        onEditClick = {},
        onPersonalDataClick = {},
        onSecurityClick = {},
        onLanguageClick = {},
        onPushChanged = {},
        onEmailChanged = {},
        onPrivacyChanged = {},
        onHelpClick = {},
        onSignOutConfirm = {},
        onDeleteConfirm = {}
    )
}
