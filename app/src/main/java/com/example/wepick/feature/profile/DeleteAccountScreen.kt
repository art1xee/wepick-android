package com.example.wepick.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.navigation.NavHostController
import com.example.wepick.feature.auth.profilesetup.ProfileSetupViewModel
import com.example.wepick.feature.pick.MainViewModel
import com.example.wepick.feature.pick.PlayerViewModel

@Composable
fun DeleteAccountScreen(
    navController: NavHostController,
    viewModel: MainViewModel,
    playerVM: PlayerViewModel,
    profileViewModel: ProfileSetupViewModel
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Delete Account")
    }
}