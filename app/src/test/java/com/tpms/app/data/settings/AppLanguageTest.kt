package com.tpms.app.data.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {

    @Test
    fun recognizesEveryBundledLanguage() {
        assertEquals(AppLanguage.UKRAINIAN, AppLanguage.fromTag("uk"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag("en-US"))
        assertEquals(AppLanguage.RUSSIAN, AppLanguage.fromTag("ru-RU"))
    }

    @Test
    fun unsupportedSystemLanguageFallsBackToEnglish() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.defaultForSystemLanguage("pl-PL"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.defaultForSystemLanguage("de-DE"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.defaultForSystemLanguage("ar"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.defaultForSystemLanguage(null))
    }

    @Test
    fun supportedSystemLanguagesKeepSystemDefault() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.defaultForSystemLanguage("uk-UA"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.defaultForSystemLanguage("en-US"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.defaultForSystemLanguage("ru-RU"))
    }

    @Test
    fun missingLanguagePreferenceMeansSystem() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag(null))
    }
}
