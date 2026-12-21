package com.example.wepick.navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.wepick.R
import com.example.wepick.ui.theme.Black
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.DarkButtonPurple
import com.example.wepick.ui.theme.DeepPurple
import com.example.wepick.ui.theme.LavenderText
import com.example.wepick.ui.theme.MidPurple
import com.example.wepick.ui.theme.Nunito

@Composable
fun MainScaffold(
    navController: NavController,
    content: @Composable (Modifier) -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val focusManager = LocalFocusManager.current

    val screensWithBottomBar = listOf(
        ScreenNav.Home.route,
        ScreenNav.ProfileSettingScreen.route,
        ScreenNav.Favorite.route
        // TODO profile screen
        // TODO Game screen
        // TODO favourite screen
        // etc.
    )
    val shouldShowBottomBar = currentRoute in screensWithBottomBar

    Scaffold(
        bottomBar = {
            if (shouldShowBottomBar) {
                BottomAppBar(
                    // Одна группа выбора для TalkBack: "вкладка N из 3"
                    modifier = Modifier.selectableGroup(),
                    containerColor = Color.Transparent,
                    contentColor = CardYellow
                ) {

                    // Home bottom bar
                    val homeSelected = currentRoute == ScreenNav.Home.route
                    IconsBottomBar(
                        navController = navController,
                        isInclusive = false,
                        navRoute = ScreenNav.Home,
                        backRoute = ScreenNav.Home,
                        modifier = Modifier.weight(1f),
                        iconRes = if (homeSelected) R.drawable.ic_nav_home_filled else R.drawable.ic_nav_home_outline,
                        label = stringResource(R.string.nav_home),
                        selected = homeSelected,
                    )

                    // Favorite bottom bar
                    val favSelected = currentRoute == ScreenNav.Favorite.route
                    IconsBottomBar(
                        navController = navController,
                        isInclusive = false,
                        navRoute = ScreenNav.Favorite,
                        backRoute = ScreenNav.Home,
                        modifier = Modifier.weight(1f),
                        iconRes = if (favSelected) R.drawable.ic_nav_fav_filled else R.drawable.ic_nav_fav_outline,
                        label = stringResource(R.string.favorite_title),
                        selected = favSelected,
                    )

                    // Profile bottom bar
                    val profileSelected = currentRoute == ScreenNav.ProfileSettingScreen.route
                    IconsBottomBar(
                        navController = navController,
                        navRoute = ScreenNav.ProfileSettingScreen,
                        backRoute = ScreenNav.Home,
                        modifier = Modifier.weight(1f),
                        iconRes = if (profileSelected) R.drawable.ic_nav_profile_filled else R.drawable.ic_nav_profile_outline,
                        label = stringResource(R.string.nav_profile),
                        selected = profileSelected,
                        isInclusive = false
                    )

                }
            }
        },
        containerColor = Color.Transparent // Keep our custom background visible
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(MidPurple, DeepPurple)
                    )
                )
        ) {
            // Apply padding only to the main content
            Box(
                modifier = Modifier
                    .padding(paddingValues)
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = {
                            focusManager.clearFocus()
                        })
                    }
            ) {
                content(Modifier.fillMaxSize())
            }
        }
    }
}


// Размеры пункта: плашка 52x44, иконка 36dp (клетка пикселя = 3dp)
private val NavPlateWidth = 52.dp
private val NavPlateHeight = 44.dp
private val NavShadowOffset = 2.dp

@Composable
fun IconsBottomBar(
    navController: NavController,
    navRoute: ScreenNav,
    backRoute: ScreenNav,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int,
    label: String,
    selected: Boolean,
    isInclusive: Boolean, // it's mean that this screen gonna be the main point of program after the login/signup
) {
    val plateShape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = {
                    navController.navigate(navRoute.route) {// the route where user gonna be after press the bottom bar button
                        launchSingleTop = true
                        popUpTo(backRoute.route) {
                            inclusive =
                                isInclusive // if the screen 'inclusive' the value MUST be "TRUE" in other situations use "FALSE"
                        }
                    }
                }
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Плашка есть только у выбранного пункта, у остальных пустое место того же размера
        Box(
            modifier = Modifier.size(NavPlateWidth, NavPlateHeight),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                // Жёсткая тень: чёрная копия плашки со сдвигом
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(NavShadowOffset, NavShadowOffset)
                        .background(Black, plateShape)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(CardYellow, plateShape)
                        .border(2.dp, Black, plateShape)
                )
            }
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null, // название читает подпись ниже
                modifier = Modifier.size(36.dp),
                tint = if (selected) DarkButtonPurple else LavenderText,
            )
        }
        Text(
            text = label,
            color = if (selected) CardYellow else LavenderText,
            fontFamily = Nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            lineHeight = 12.sp,
            maxLines = 1,
        )
    }
}
