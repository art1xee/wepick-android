package com.example.wepick.domain

import com.example.wepick.data.local.Character

fun characterOfDay(dayOfYear: Int, characters: List<Character>): Character? {
    if (characters.isEmpty()) return null
    val index = dayOfYear % characters.size
    return characters[index]
}