package com.example.wepick.domain

// Допустимая длина ника (после очистки)
const val MIN_USERNAME_LENGTH = 3
const val MAX_USERNAME_LENGTH = 20

// Проверяет ник: ничего не меняет, только отвечает "подходит / не подходит".
// 1. Убираем пробелы по краям и @ в начале.
// 2. Длина от MIN_USERNAME_LENGTH до MAX_USERNAME_LENGTH.
// 3. Каждый символ - латинская буква, цифра или _.
fun isUsernameValid(username: String): Boolean {
    val clean = username.trim().removePrefix("@")
    if (clean.length !in MIN_USERNAME_LENGTH..MAX_USERNAME_LENGTH) return false
    return clean.all { char ->
        char in 'a'..'z' || char in 'A'..'Z' || char in '0'..'9' || char == '_'
    }
}
