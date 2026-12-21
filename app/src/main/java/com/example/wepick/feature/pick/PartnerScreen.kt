package com.example.wepick.feature.pick

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.wepick.R
import com.example.wepick.feature.auth.components.FormTextFields
import com.example.wepick.navigation.ScreenNav
import com.example.wepick.ui.components.DarkRetroButton
import com.example.wepick.ui.components.ScreenHeader
import com.example.wepick.ui.components.hardShadow
import com.example.wepick.ui.theme.Black
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.InkSoft
import com.example.wepick.ui.theme.LavenderText
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.ui.theme.SoftLavender
import com.example.wepick.ui.theme.White
import com.example.wepick.util.PartnerType

// Размеры сегмента переключателя ДРУГ / ПЕРСОНАЖ
private val SEGMENT_HEIGHT = 56.dp
private val SEGMENT_CORNER = 14.dp
private val SEGMENT_SHADOW_OFFSET = 4.dp
private const val SEGMENT_INACTIVE_ALPHA = 0.7f // невыбранный сегмент чуть бледнее

// Route: берёт ViewModel и отвечает за навигацию, весь вид живёт в PartnerScreen
@Composable
fun PartnerRoute(
    navController: NavController,
    viewModel: MainViewModel,
    playerVM: PlayerViewModel,
) {
    PartnerScreen(
        partnerType = viewModel.partnerType,
        initialFriendName = playerVM.friendName,
        onPartnerSelected = { viewModel.updatePartnerType(it) },
        onFriendNext = { name ->
            // Защита от двойного нажатия: переходим, только если мы ещё на Partner
            if (navController.currentDestination?.route == ScreenNav.Partner.route) {
                playerVM.isPartnerFriend = true
                playerVM.updateFriendName(name)
                playerVM.prepareForGenres()
                navController.navigate(ScreenNav.Genres.route)
            }
        },
        onCharacterNext = {
            // Та же защита для перехода к выбору персонажа
            if (navController.currentDestination?.route == ScreenNav.Partner.route) {
                playerVM.isPartnerFriend = false
                navController.navigate(ScreenNav.CharacterPicker.route)
            }
        },
        onBack = { navController.popBackStack() },
    )
}

// Stateless-экран: переключатель ДРУГ / ПЕРСОНАЖ и под ним то, что нужно для выбранного
@Composable
fun PartnerScreen(
    partnerType: String,
    initialFriendName: String,
    onPartnerSelected: (String) -> Unit,
    onFriendNext: (String) -> Unit,
    onCharacterNext: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Введённое имя переживает поворот экрана
    var friendName by rememberSaveable { mutableStateOf(initialFriendName) }
    val isFriend = partnerType == PartnerType.FRIEND
    val isCharacter = partnerType == PartnerType.CHARACTER
    val canGoNextFriend = friendName.isNotBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .imePadding()
    ) {
        // Прокручивается всё, кроме кнопки внизу
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            ScreenHeader(
                title = stringResource(R.string.partner_title),
                onBack = onBack,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Переключатель из двух сегментов (радио-группа)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PartnerSegment(
                    text = stringResource(R.string.partner_friend),
                    isSelected = isFriend,
                    onClick = { onPartnerSelected(PartnerType.FRIEND) },
                    modifier = Modifier.weight(1f)
                )
                PartnerSegment(
                    text = stringResource(R.string.partner_character),
                    isSelected = isCharacter,
                    onClick = { onPartnerSelected(PartnerType.CHARACTER) },
                    modifier = Modifier.weight(1f)
                )
            }

            Column(modifier = Modifier.padding(top = 24.dp)) {
                when {
                    isFriend -> FormTextFields(
                        value = friendName,
                        onValueChanged = { friendName = it.take(PlayerViewModel.MAX_FRIEND_NAME) },
                        text = stringResource(R.string.partner_friend_name),
                        textField = stringResource(R.string.partner_friend_name_hint),
                        singleLine = true,
                        supportingText = {
                            Text(
                                text = "${friendName.length}/${PlayerViewModel.MAX_FRIEND_NAME}",
                                fontFamily = Nunito,
                                fontWeight = FontWeight.Bold,
                                color = InkSoft,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { if (canGoNextFriend) onFriendNext(friendName) }
                        )
                    )

                    isCharacter -> HintText(stringResource(R.string.partner_character_hint))
                    else -> HintText(stringResource(R.string.partner_pick_hint))
                }
            }
        }

        // Кнопка закреплена внизу и не прячется под клавиатурой
        DarkRetroButton(
            onClick = when {
                isFriend -> {
                    { onFriendNext(friendName) }
                }

                isCharacter -> onCharacterNext
                else -> {
                    {}
                }
            },
            text = stringResource(
                if (isCharacter) R.string.partner_choose_button else R.string.partner_next
            ),
            enabled = when {
                isFriend -> canGoNextFriend
                isCharacter -> true
                else -> false
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        )
    }
}

// Подсказка светлым текстом на фоне экрана
@Composable
private fun HintText(text: String) {
    Text(
        text = text,
        fontFamily = Nunito,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = SoftLavender,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
}

// Один сегмент переключателя: тёмный, выбранный подсвечен жёлтой рамкой
@Composable
private fun PartnerSegment(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(SEGMENT_CORNER)
    Box(
        modifier = modifier
            .height(SEGMENT_HEIGHT)
            .hardShadow(offset = SEGMENT_SHADOW_OFFSET, corner = SEGMENT_CORNER)
            .clip(shape)
            .background(
                if (isSelected) DarkButtonPurple else DarkButtonPurple.copy(alpha = SEGMENT_INACTIVE_ALPHA),
                shape
            )
            .border(if (isSelected) 3.dp else 2.dp, if (isSelected) CardYellow else Black, shape)
            .selectable(
                selected = isSelected,
                onClick = onClick,
                role = Role.RadioButton,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = PressStart2P,
            fontSize = 11.sp,
            maxLines = 1,
            softWrap = false,
            color = if (isSelected) White else LavenderText,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF2A1B4D)
@Composable
private fun PartnerScreenFriendPreview() {
    PartnerScreen(
        partnerType = PartnerType.FRIEND,
        initialFriendName = "Anya",
        onPartnerSelected = {},
        onFriendNext = {},
        onCharacterNext = {},
        onBack = {},
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF2A1B4D)
@Composable
private fun PartnerScreenCharacterPreview() {
    PartnerScreen(
        partnerType = PartnerType.CHARACTER,
        initialFriendName = "",
        onPartnerSelected = {},
        onFriendNext = {},
        onCharacterNext = {},
        onBack = {},
    )
}
