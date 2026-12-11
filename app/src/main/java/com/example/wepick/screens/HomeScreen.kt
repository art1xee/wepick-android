package com.example.wepick.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.wepick.R
import com.example.wepick.data.local.Character
import com.example.wepick.data.local.GenresData
import com.example.wepick.data.local.characterList
import com.example.wepick.data.model.ContentType
import com.example.wepick.domain.pickGenres
import com.example.wepick.navigation.ScreenNav
import com.example.wepick.ui.components.ContentTypeTile
import com.example.wepick.ui.components.DarkRetroButton
import com.example.wepick.ui.components.PlayerAvatar
import com.example.wepick.ui.components.hardShadow
import com.example.wepick.ui.theme.Anime
import com.example.wepick.ui.theme.Black
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.FieldBorder
import com.example.wepick.ui.theme.LavenderText
import com.example.wepick.ui.theme.LikeTeal
import com.example.wepick.ui.theme.Movie
import com.example.wepick.ui.theme.Muted
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.ui.theme.Series
import com.example.wepick.ui.theme.White
import com.example.wepick.util.Language
import com.example.wepick.util.PartnerType
import com.example.wepick.viewmodel.MainViewModel
import com.example.wepick.viewmodel.PlayerViewModel
import com.example.wepick.viewmodel.home.HomeUiState
import com.example.wepick.viewmodel.home.HomeViewModel


@Composable
fun HomeRoute(
    navController: NavController,
    mainViewModel: MainViewModel,
    playerVM: PlayerViewModel,
    viewModel: HomeViewModel = viewModel { HomeViewModel() }
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        state = state,
        onTypeClick = {
            viewModel.selectContentType(
                type = it
            )
        },
        onSearchClick = {
            // кнопка неактивна без типа, но на всякий случай выходим
            val type = state.selectedType ?: return@HomeScreen
            // передаём тип дальше: его читают Partner, Genres и Summary
            mainViewModel.setContentType(type)
            navController.navigate(ScreenNav.Partner.route)
        },
        onAvatarClick = {
            // так же, как пункт "Профиль" нижней панели
            navController.navigate(ScreenNav.ProfileSettingScreen.route) {
                popUpTo(ScreenNav.Home.route) { inclusive = false }
            }
        },
        onCharacterOfDayClick = {
            val type = state.selectedType ?: return@HomeScreen
            val character = state.characterOfDay ?: return@HomeScreen
            mainViewModel.setContentType(type)
            // то же, что делают Partner и CharacterPicker для бота
            mainViewModel.updatePartnerType(PartnerType.CHARACTER)
            playerVM.isPartnerFriend = false
            playerVM.selectCharacter(character.name)
            // сначала очищаем жанры, потом заполняем жанрами бота
            playerVM.prepareForGenres()
            playerVM.generateCharacterFullProfile(character = character, type = type)
            navController.navigate(ScreenNav.Genres.route)
        }
    )
}


@Composable
fun HomeScreen(
    state: HomeUiState,
    onTypeClick: (ContentType) -> Unit,
    onSearchClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onCharacterOfDayClick: () -> Unit,
) {
    val hasType = state.selectedType != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Приветствие: аватарка и имя
        val openProfile = stringResource(R.string.home_open_profile)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClickLabel = openProfile, role = Role.Button, onClick = onAvatarClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlayerAvatar(
                name = state.userName,
                photoUrl = state.userPhotoUrl,
                imageRes = null,
                letterBackground = CardYellow,
                size = 44.dp,
            )
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = stringResource(R.string.home_greeting),
                    fontFamily = PressStart2P,
                    fontSize = 11.sp,
                    color = LavenderText
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = state.userName,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = stringResource(R.string.home_logo_description),
            modifier = Modifier
                .size(170.dp)
                .align(Alignment.CenterHorizontally)
        )

        Text(
            text = stringResource(R.string.home_what_watch),
            fontFamily = PressStart2P,
            fontSize = 12.sp,
            color = LavenderText,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.height(10.dp))

        // Три плитки одной высоты: тип контента
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ContentTypeTile(
                iconRes = R.drawable.ic_type_movie,
                text = stringResource(R.string.selection_movie).uppercase(),
                typeColor = Movie,
                isSelected = state.selectedType == ContentType.Movie,
                onClick = { onTypeClick(ContentType.Movie) },
                modifier = Modifier.weight(1f)
            )
            ContentTypeTile(
                iconRes = R.drawable.ic_type_tv,
                text = stringResource(R.string.selection_series).uppercase(),
                typeColor = Series,
                isSelected = state.selectedType == ContentType.Tv,
                onClick = { onTypeClick(ContentType.Tv) },
                modifier = Modifier.weight(1f)
            )
            ContentTypeTile(
                iconRes = R.drawable.ic_type_anime,
                text = stringResource(R.string.selection_anime).uppercase(),
                typeColor = Anime,
                isSelected = state.selectedType == ContentType.Anime,
                onClick = { onTypeClick(ContentType.Anime) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(20.dp))

        DarkRetroButton(
            onClick = onSearchClick,
            text = stringResource(R.string.home_start),
            enabled = hasType,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        )

        // Подсказка всегда занимает место, чтобы контент не прыгал; при выбранном типе прозрачна и скрыта от TalkBack
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.home_hint),
            fontFamily = Nunito,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = if (hasType) Color.Transparent else LavenderText,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (hasType) Modifier.clearAndSetSemantics { } else Modifier)
        )

        // Персонаж дня показываем, только если он выбран
        state.characterOfDay?.let { character ->
            Spacer(Modifier.height(20.dp))
            CharacterOfDayCard(
                character = character,
                enabled = hasType,
                onClick = onCharacterOfDayClick,
                selectedType = state.selectedType
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

// Карточка "Персонаж дня": картинка, имя, три любимых жанра и кнопка "смотреть"
@Composable
private fun CharacterOfDayCard(
    character: Character,
    enabled: Boolean,
    onClick: () -> Unit,
    selectedType: ContentType?
) {
    val cardShape = RoundedCornerShape(22.dp)
    val imageShape = RoundedCornerShape(12.dp)
    // Язык берём так же, как экран Genres
    val lang = when (LocalConfiguration.current.locales[0].language) {
        Language.UK -> Language.UA
        Language.RU -> Language.RU
        else -> Language.EN
    }

    val genresNames = GenresData.GENRES[lang].orEmpty()

    val likes = if (selectedType == null) {
        localizedGenres(character.likes.take(3), lang)
    } else {
        pickGenres(character.likes, selectedType).map { index ->
            genresNames[index]
        }
    }.joinToString(", ")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkButtonPurple, cardShape)
            .border(2.dp, FieldBorder, cardShape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(character.imageRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(72.dp)
                .clip(imageShape)
                .border(2.dp, Black, imageShape)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.home_character_of_day),
                fontFamily = PressStart2P,
                fontSize = 10.sp,
                color = LavenderText
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = character.name,
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = likes,
                fontFamily = Nunito,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = LikeTeal,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(12.dp))
        val buttonShape = RoundedCornerShape(10.dp)
        val watchDescription = stringResource(R.string.home_watch_with, character.name)
        Box(
            modifier = Modifier
                .size(48.dp)
                .then(if (enabled) Modifier.hardShadow(offset = 2.dp, corner = 10.dp) else Modifier)
                .background(if (enabled) CardYellow else Muted, buttonShape)
                .border(2.dp, Black, buttonShape)
                .clip(buttonShape)
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                .semantics { contentDescription = watchDescription },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_play),
                contentDescription = null,
                tint = DarkButtonPurple,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// Названия жанров на текущем языке: ищем индекс по EN-названию
private fun localizedGenres(enNames: List<String>, lang: String): List<String> {
    val en = GenresData.GENRES[Language.EN].orEmpty()
    val localized = GenresData.GENRES[lang].orEmpty()
    return enNames.mapNotNull { name -> localized.getOrNull(en.indexOf(name)) }
}

@Preview(showBackground = true, backgroundColor = 0xFF5B1E86)
@Composable
private fun HomeScreenNoTypePreview() {
    HomeScreen(
        state = HomeUiState(userName = "Art1xee", characterOfDay = characterList.first()),
        onTypeClick = {},
        onSearchClick = {},
        onAvatarClick = {},
        onCharacterOfDayClick = {}
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF5B1E86)
@Composable
private fun HomeScreenMoviePreview() {
    HomeScreen(
        state = HomeUiState(
            userName = "Art1xee",
            selectedType = ContentType.Movie,
            characterOfDay = characterList.first()
        ),
        onTypeClick = {},
        onSearchClick = {},
        onAvatarClick = {},
        onCharacterOfDayClick = {}
    )
}
