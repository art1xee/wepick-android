package com.example.wepick.domain

import com.example.wepick.util.Language

// Язык приложения -> код языка для TMDB (формат "язык-СТРАНА" через дефис).
// Неизвестный язык -> английский: у TMDB на нём больше всего описаний
fun tmdbLanguage(appLanguage: String): String{
    return when(appLanguage){
        Language.UK, Language.UA -> "uk-UA"
        Language.RU -> "ru-RU"
        else -> "en-US"
    }
}