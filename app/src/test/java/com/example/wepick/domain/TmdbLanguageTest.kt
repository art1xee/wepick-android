package com.example.wepick.domain

import com.example.wepick.util.Language
import org.junit.Assert.assertEquals
import org.junit.Test

class TmdbLanguageTest {
    @Test
    fun ukrainian_bothCodesGiveUkUa() {
    assertEquals("uk-UA",tmdbLanguage(Language.UK))
    assertEquals("uk-UA",tmdbLanguage(Language.UA))
    }
    @Test
    fun russian_givesRuRu() {
        assertEquals("ru-RU", tmdbLanguage(Language.RU))
    }

    @Test
    fun unknownLanguage_fallsBackToEnglish() {
        // Языка нет в when (например, польский) -> английский
        assertEquals("en-US", tmdbLanguage(Language.PL))
    }
}