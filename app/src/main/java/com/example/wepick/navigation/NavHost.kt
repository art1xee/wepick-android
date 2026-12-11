package com.example.wepick.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.wepick.feature.auth.AuthTransitionScreen
import com.example.wepick.feature.auth.AuthViewModel
import com.example.wepick.feature.auth.SplashScreen
import com.example.wepick.feature.auth.forgotpassword.ForgotPasswordScreen
import com.example.wepick.feature.auth.login.LoginScreen
import com.example.wepick.feature.auth.profilesetup.ProfileSetup
import com.example.wepick.feature.auth.profilesetup.ProfileSetupViewModel
import com.example.wepick.feature.auth.signup.SignUpScreen
import com.example.wepick.feature.favorite.FavoriteRoute
import com.example.wepick.feature.favorite.FavoriteViewModel
import com.example.wepick.feature.home.HomeRoute
import com.example.wepick.feature.pick.CharacterPickerScreen
import com.example.wepick.feature.pick.ContentViewModel
import com.example.wepick.feature.pick.FriendNameScreen
import com.example.wepick.feature.pick.GenresScreen
import com.example.wepick.feature.pick.MainViewModel
import com.example.wepick.feature.pick.MatchScreen
import com.example.wepick.feature.pick.PartnerScreen
import com.example.wepick.feature.pick.PlayerViewModel
import com.example.wepick.feature.pick.SummaryScreen
import com.example.wepick.feature.profile.DeleteAccountScreen
import com.example.wepick.feature.profile.HelpScreen
import com.example.wepick.feature.profile.PersonalDataScreen
import com.example.wepick.feature.profile.ProfileSettingScreen
import com.example.wepick.feature.profile.ProfileSettingViewModel
import com.example.wepick.feature.profile.SecurityScreen
import com.example.wepick.feature.profile.edit.ProfileEditScreen
import com.example.wepick.feature.profile.settings.AppSettingScreen
import com.example.wepick.feature.profile.settings.LanguageScreen
import com.example.wepick.feature.profile.settings.NotificationScreen
import com.example.wepick.feature.profile.settings.PrivacyScreen


@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: MainViewModel,
    playerVM: PlayerViewModel,
    contentVM: ContentViewModel,
    favoriteVM: FavoriteViewModel,
    authViewModel: AuthViewModel,
    profileViewModel: ProfileSetupViewModel,
    profileSettingViewModel: ProfileSettingViewModel,
) {
    NavHost(
        navController = navController,
        startDestination = ScreenNav.Splash.route
    ) {
        composable(ScreenNav.Splash.route) {
            SplashScreen(navController, authViewModel)
        }
        composable(ScreenNav.PersonalData.route) {
            PersonalDataScreen(
                navController,
                viewModel,
                modifier = Modifier,
                playerVM,
                profileViewModel
            )
        }
        composable(ScreenNav.LanguagePicker.route) {
            LanguageScreen(
                navController,
                viewModel,
            )
        }
        composable(ScreenNav.Notification.route) {
            NotificationScreen(
                navController,
                profileSettingViewModel
            )
        }
        composable(ScreenNav.Privacy.route) {
            PrivacyScreen(
                navController,
                profileSettingViewModel
            )
        }
        composable(ScreenNav.AppSetting.route) {
            AppSettingScreen(
                navController,
                modifier = Modifier,
            )
        }
        composable(ScreenNav.Help.route) {
            HelpScreen(
                navController,
            )

        }
        composable(ScreenNav.Security.route) {
            SecurityScreen(
                navController,
                profileSettingViewModel,
            )
        }

        composable(ScreenNav.DeleteAccount.route) {
            DeleteAccountScreen(
                navController,
                viewModel,
                playerVM,
                profileViewModel,
            )
        }
        composable(ScreenNav.Favorite.route) {
            FavoriteRoute(favoriteVM, modifier = Modifier)
        }
        composable(ScreenNav.ProfileSetup.route) {
            ProfileSetup(navController, profileViewModel, modifier = Modifier)
        }
        composable(ScreenNav.Home.route) {
            HomeRoute(navController, viewModel, playerVM)
        }
        composable(ScreenNav.ProfileSettingScreen.route) {
            ProfileSettingScreen(
                navController,
                profileSettingViewModel,
            )
        }

        composable(ScreenNav.ProfileEdit.route) {
            ProfileEditScreen(navController, profileViewModel, modifier = Modifier)
        }
        composable(ScreenNav.SignUp.route) {
            SignUpScreen(navController, modifier = Modifier, authViewModel)
        }
        composable(ScreenNav.Login.route) {
            LoginScreen(navController, modifier = Modifier, playerVM, authViewModel)
        }
        composable(ScreenNav.ForgotPassword.route) {
            ForgotPasswordScreen(
                navController,
                playerVM,
                authViewModel
            )

        }
        composable(ScreenNav.Partner.route) {
            PartnerScreen(navController, viewModel, playerVM, modifier = Modifier)
        }
        composable(ScreenNav.FriendName.route) {
            FriendNameScreen(navController, viewModel, playerVM, modifier = Modifier)
        }

        composable(ScreenNav.CharacterPicker.route) {
            CharacterPickerScreen(navController, viewModel, playerVM, modifier = Modifier)
        }

        composable(ScreenNav.Genres.route) {
            GenresScreen(navController, viewModel, playerVM, modifier = Modifier)
        }
        composable(ScreenNav.Summary.route) {
            SummaryScreen(navController, viewModel, modifier = Modifier, playerVM, contentVM)
        }
        composable(ScreenNav.Match.route) {
            MatchScreen(navController, viewModel, modifier = Modifier, playerVM, contentVM, favoriteVM)
        }
    }
    authViewModel.transitionState?.let { state ->
        AuthTransitionScreen(state)
    }
    profileViewModel.transitionState?.let { state ->
        AuthTransitionScreen(state)
    }
}

