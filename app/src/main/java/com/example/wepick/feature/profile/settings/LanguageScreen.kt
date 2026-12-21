package com.example.wepick.feature.profile.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.wepick.R
import com.example.wepick.feature.pick.MainViewModel
import com.example.wepick.feature.profile.GroupLabel
import com.example.wepick.feature.profile.RowDivider
import com.example.wepick.feature.profile.darkPanel
import com.example.wepick.ui.components.ScreenHeader
import com.example.wepick.ui.theme.Black
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.LavenderText
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.PressStart2P
import com.example.wepick.ui.theme.RadioBorder
import com.example.wepick.ui.theme.RowTileBg
import com.example.wepick.ui.theme.White
import com.example.wepick.util.Language

// Размеры по макету Language
private val LanguageRowHeight = 64.dp
private val CodeTileSize = 40.dp
private val MarkSize = 28.dp

// Язык: код для экрана, код для сохранения и название на самом языке
private data class LanguageOption(val label: String, val code: String, val name: String)

private val languageOptions = listOf(
    LanguageOption("EN", Language.EN, "English"),
    LanguageOption("UA", Language.UK, "Українська"),
    LanguageOption("RU", Language.RU, "Русский")
)

@Composable
fun LanguageScreen(
    navController: NavController,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val currentLang by viewModel.currentLanguage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ScreenHeader(
            title = stringResource(R.string.language_screen_label).uppercase(),
            onBack = { navController.popBackStack() }
        )

        GroupLabel(stringResource(R.string.language_group_label))

        // selectableGroup: TalkBack понимает, что это один выбор из трёх
        Column(modifier = Modifier.darkPanel().selectableGroup()) {
            languageOptions.forEachIndexed { index, option ->
                if (index > 0) RowDivider()
                LanguageRow(
                    option = option,
                    selected = currentLang == option.code,
                    // Язык меняем только если он другой (смена пересоздаёт activity)
                    onSelect = {
                        if (currentLang != option.code) viewModel.setLanguage(option.code, context)
                    }
                )
            }
        }

        // Язык применяется сразу (recreate), а TMDB получает язык при следующем подборе
        Text(
            text = stringResource(R.string.language_hint),
            fontFamily = Nunito,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = LavenderText,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun LanguageRow(option: LanguageOption, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(LanguageRowHeight)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Код языка в квадрате: у выбранного жёлтый
        Box(
            modifier = Modifier
                .size(CodeTileSize)
                .background(if (selected) CardYellow else RowTileBg, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = option.label,
                fontFamily = PressStart2P,
                fontSize = 10.sp,
                color = if (selected) DarkButtonPurple else White
            )
        }
        Text(
            text = option.name,
            fontFamily = Nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp,
            color = if (selected) CardYellow else White,
            modifier = Modifier.weight(1f)
        )
        // Справа: жёлтая галочка у выбранного, пустой квадрат у остальных
        if (selected) {
            Box(
                modifier = Modifier
                    .size(MarkSize)
                    .background(CardYellow, RoundedCornerShape(8.dp))
                    .border(2.dp, Black, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = DarkButtonPurple,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(MarkSize)
                    .border(2.dp, RadioBorder, RoundedCornerShape(8.dp))
            )
        }
    }
}
