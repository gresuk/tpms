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
    fun unsupportedSystemLanguageUsesSystemModeAndBaseEnglishResources() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag("pl-PL"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag("de-DE"))
    }

    @Test
    fun missingLanguagePreferenceMeansSystem() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag(null))
    }
}
