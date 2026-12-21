package com.example.wepick.navigation

import androidx.navigation.NavController

// Выход из подбора на Home: экраны подбора убираются из стека
fun NavController.exitToHome() {
    navigate(ScreenNav.Home.route) {
        // inclusive = true: старый Home тоже убираем, чтобы не было двух Home в стеке
        popUpTo(ScreenNav.Home.route) {
            inclusive = true
        }
    }
}

// Закрытие экрана подбора крестиком: защита от двойного нажатия + выход + сброс состояния
fun NavController.exitPick(fromRoute: String, reset: () -> Unit) {
    // Выходим, только если мы ещё на этом экране
    if (currentDestination?.route == fromRoute) {
        exitToHome()
        reset()
    }
}
