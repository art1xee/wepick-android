package com.example.wepick.util

// Название языка для строки "Язык" в профиле.
// Пишем на самом языке, а не переводим: человек узнает свой язык,
// даже если интерфейс сейчас на чужом. Поэтому strings.xml не нужен
fun languageName(code: String): String = when (code) {
    Language.UK -> "Українська"
    Language.RU -> "Русский"
    Language.EN -> "English"
    // PL / ES / DE на будущее: чтобы язык заработал, нужны values-xx/ и пункт на экране языка
    Language.PL -> "Polski"
    Language.ES -> "Español"
    Language.DE -> "Deutsch"
    // Неизвестный код: английский, как и по умолчанию в LocaleSettings.getLanguage
    else -> "English"
}
