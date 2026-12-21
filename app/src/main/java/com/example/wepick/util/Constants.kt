package com.example.wepick.util

object GenreStep {
    const val DISLIKES = "dislikes"
    const val LIKES = "likes"
}

object Players {
    const val PLAYER_1 = "Player 1"
    const val PLAYER_2 = "Player 2"
}

object PartnerType {
    const val FRIEND = "friend"
    const val CHARACTER = "character"
}

object Language {
    const val UK = "uk"
    const val EN = "en"
    const val UA = "ua"
    const val RU = "ru"
    const val PL = "pl"
    const val DE = "de"
    const val ES = "es"
}

object Paging {
    const val MAX_PAGES = 20
    const val JIKAN_MAX_PAGES = 5
    const val JIKAN_DELAY_MS = 1000L
    const val BATCH_SIZE = 20
}

const val REGEX_LIST = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[a-z]{2,}$"

// Политика конфиденциальности (открывается из экрана "Помощь")
const val PRIVACY_POLICY_URL = "https://github.com/art1xee/wepick-android/blob/master/PRIVACY.md"
