package com.example.wepick.util

import org.junit.Assert.assertEquals
import org.junit.Test

// Тесты languageName: код языка из настроек -> название на самом языке
class LanguageNameTest {

    // Помощник: Act + Assert в одном месте.
    // expected пишем в тесте руками, а не через languageName, иначе тест сравнит функцию с ней же самой
    private fun languageTest(language: String, expected: String) {
        val name = languageName(language)
        assertEquals(expected, name)
    }

    @Test
    fun ua_languageTest() {
        languageTest(Language.UK, "Українська")
    }

    @Test
    fun ru_languageTest() {
        languageTest(Language.RU, "Русский")
    }

    @Test
    fun en_languageTest() {
        languageTest(Language.EN, "English")
    }

    @Test
    // Кода нет в when: ветка else, по умолчанию английский
    fun unknown_languageTest() {
        languageTest("xx", "English")
    }
}