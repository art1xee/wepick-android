package com.example.wepick.feature.pick

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.wepick.R
import com.example.wepick.data.local.Character
import com.example.wepick.data.local.GenresData
import com.example.wepick.data.local.characterList
import com.example.wepick.data.model.ContentType
import com.example.wepick.domain.genreNames
import com.example.wepick.domain.localizedGenres
import com.example.wepick.domain.pickGenres
import com.example.wepick.navigation.ScreenNav
import com.example.wepick.navigation.exitPick
import com.example.wepick.ui.components.DarkRetroButton
import com.example.wepick.ui.components.PlayerAvatar
import com.example.wepick.ui.components.ScreenHeader
import com.example.wepick.ui.components.hardShadow
import com.example.wepick.ui.theme.Black
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.DislikeContentColor
import com.example.wepick.ui.theme.FieldBorder
import com.example.wepick.ui.theme.LavenderText
import com.example.wepick.ui.theme.LikeTeal
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.ui.theme.White
import com.example.wepick.util.Language
import com.example.wepick.util.PartnerType

// Сетка персонажей и плитки
private const val GRID_COLUMNS = 3
private val GRID_SPACING = 12.dp
private val TILE_HEIGHT = 112.dp
private val TILE_CORNER = 14.dp
private val TILE_SHADOW_OFFSET = 3.dp
private val TILE_AVATAR_SIZE = 56.dp
private val TILE_BORDER_SELECTED = 3.dp
private val TILE_BORDER_DEFAULT = 2.dp
private const val TILE_NAME_MAX_LINES = 2

// Панель выбранного персонажа
private val PANEL_CORNER = 18.dp
private val PANEL_MIN_HEIGHT = 140.dp
private val PANEL_AVATAR_SIZE = 64.dp
private const val PANEL_GENRES_MAX_LINES = 2

// Route: берёт ViewModel и отвечает за навигацию, весь вид живёт в CharacterPickerScreen
@Composable
fun CharacterPickerRoute(
    navController: NavController,
    viewModel: MainViewModel,
    playerVM: PlayerViewModel,
    contentVM: ContentViewModel,
) {
    // Выбор переживает поворот экрана
    var selectedCharId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedType = viewModel.selectedContentType.value

    CharacterPickerScreen(
        characters = characterList,
        selectedType = selectedType,
        selectedCharId = selectedCharId,
        onSelect = { selectedCharId = it },
        onNext = {
            // Защита от двойного нажатия: переходим, только если мы ещё на CharacterPicker
            if (navController.currentDestination?.route == ScreenNav.CharacterPicker.route) {
                val char = characterList.find { it.id == selectedCharId }
                if (char != null && selectedType != null) {
                    viewModel.updatePartnerType(PartnerType.CHARACTER)
                    playerVM.selectCharacter(char.name)
                    // Сначала очищаем жанры, потом генерируем профиль бота,
                    // иначе prepareForGenres() сотрёт жанры персонажа
                    playerVM.prepareForGenres()
                    playerVM.generateCharacterFullProfile(character = char, type = selectedType)
                    navController.navigate(ScreenNav.Genres.route)
                }
            }
        },
        onBack = { navController.popBackStack() },
        onClose = {
            navController.exitPick(ScreenNav.CharacterPicker.route) {
                viewModel.resetAll(playerViewModel = playerVM, contentViewModel = contentVM)
            }
        },
    )
}

// Stateless-экран: сетка 3x3, под ней панель выбранного персонажа, кнопка внизу
@Composable
fun CharacterPickerScreen(
    characters: List<Character>,
    selectedType: ContentType?,
    selectedCharId: String?,
    onSelect: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null,
) {
    val selectedChar = characters.find { it.id == selectedCharId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        // Прокручивается всё, кроме кнопки внизу
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            ScreenHeader(
                title = stringResource(R.string.character_picker_title),
                onBack = onBack,
                onClose = onClose,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Сетка: ряды по 3 плитки через chunked + Row с weight(1f)
            Column(
                modifier = Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(GRID_SPACING)
            ) {
                characters.chunked(GRID_COLUMNS).forEach { rowItems ->
                    // IntrinsicSize.Min: все плитки ряда тянутся до самой высокой
                    Row(
                        modifier = Modifier.height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(GRID_SPACING)
                    ) {
                        rowItems.forEach { char ->
                            CharacterTile(
                                character = char,
                                isSelected = char.id == selectedCharId,
                                onClick = { onSelect(char.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        // Неполный ряд добиваем пустым местом, чтобы плитки были одной ширины
                        repeat(GRID_COLUMNS - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            CharacterPanel(
                character = selectedChar,
                selectedType = selectedType,
                modifier = Modifier.padding(top = 20.dp)
            )
        }

        DarkRetroButton(
            onClick = onNext,
            text = stringResource(R.string.partner_next),
            enabled = selectedChar != null && selectedType != null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        )
    }
}

// Плитка персонажа: тёмная, выбранная с жёлтой рамкой
@Composable
private fun CharacterTile(
    character: Character,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(TILE_CORNER)
    Column(
        modifier = modifier
            .fillMaxHeight()
            .heightIn(min = TILE_HEIGHT)
            .hardShadow(offset = TILE_SHADOW_OFFSET, corner = TILE_CORNER)
            .clip(shape)
            .background(DarkButtonPurple, shape)
            .border(
                if (isSelected) TILE_BORDER_SELECTED else TILE_BORDER_DEFAULT,
                if (isSelected) CardYellow else Black,
                shape
            )
            .selectable(
                selected = isSelected,
                onClick = onClick,
                role = Role.RadioButton,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            )
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        PlayerAvatar(
            name = character.name,
            photoUrl = null,
            imageRes = character.imageRes,
            size = TILE_AVATAR_SIZE
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = character.name,
            fontFamily = Nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            lineHeight = 15.sp,
            color = if (isSelected) White else LavenderText,
            textAlign = TextAlign.Center,
            maxLines = TILE_NAME_MAX_LINES,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// Панель выбранного: аватар, имя, любит / не любит, десятилетие.
// До выбора показывает подсказку, высота не прыгает
@Composable
private fun CharacterPanel(
    character: Character?,
    selectedType: ContentType?,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(PANEL_CORNER)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = PANEL_MIN_HEIGHT)
            .background(DarkButtonPurple, shape)
            .border(2.dp, FieldBorder, shape)
            .padding(16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (character == null) {
            Text(
                text = stringResource(R.string.character_picker_empty),
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = LavenderText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            // Язык берём так же, как экран Genres
            val lang = when (LocalConfiguration.current.locales[0].language) {
                Language.UK -> Language.UA
                Language.RU -> Language.RU
                else -> Language.EN
            }
            val genresNames = GenresData.GENRES[lang].orEmpty()
            // Без типа контента показываем первые 3, с типом - только поддерживаемые им
            val likes = genresFor(character.likes, selectedType, lang, genresNames)
            val dislikes = genresFor(character.dislikes, selectedType, lang, genresNames)

            Row(verticalAlignment = Alignment.Top) {
                PlayerAvatar(
                    name = character.name,
                    photoUrl = null,
                    imageRes = character.imageRes,
                    size = PANEL_AVATAR_SIZE
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = character.name,
                        fontFamily = Nunito,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    GenresLine(
                        label = stringResource(R.string.character_likes),
                        value = likes,
                        color = LikeTeal
                    )
                    GenresLine(
                        label = stringResource(R.string.character_dislikes),
                        value = dislikes,
                        color = DislikeContentColor
                    )
                    Text(
                        text = stringResource(R.string.decade_value, character.decade),
                        fontFamily = PressStart2P,
                        fontSize = 11.sp,
                        color = CardYellow,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

// Жанры персонажа строкой через запятую
private fun genresFor(
    names: List<String>,
    type: ContentType?,
    lang: String,
    genresNames: List<String>
): String {
    val list = if (type == null) {
        localizedGenres(names.take(3), lang)
    } else {
        genreNames(pickGenres(names, type), genresNames)
    }
    return list.joinToString(", ")
}

// Строка "Любит: ..." с цветной подписью
@Composable
private fun GenresLine(label: String, value: String, color: Color) {
    Column(modifier = Modifier.padding(top = 6.dp)) {
        Text(
            text = label,
            fontFamily = Nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            color = color
        )
        Text(
            text = value,
            fontFamily = Nunito,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = White,
            maxLines = PANEL_GENRES_MAX_LINES,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF2A1B4D)
@Composable
private fun CharacterPickerEmptyPreview() {
    CharacterPickerScreen(
        characters = characterList,
        selectedType = ContentType.Movie,
        selectedCharId = null,
        onSelect = {},
        onNext = {},
        onBack = {},
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF2A1B4D)
@Composable
private fun CharacterPickerSelectedPreview() {
    CharacterPickerScreen(
        characters = characterList,
        selectedType = ContentType.Movie,
        selectedCharId = characterList.first().id,
        onSelect = {},
        onNext = {},
        onBack = {},
    )
}
