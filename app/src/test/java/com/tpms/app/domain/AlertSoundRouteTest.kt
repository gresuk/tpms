package com.tpms.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlertSoundRouteTest {

    @Test
    fun soundIsOffByDefaultOnEveryDevice() {
        assertEquals(AlertSoundRoute.SILENT, AlertSoundRoute.effective(null))
    }

    @Test
    fun userChoiceWins() {
        assertEquals(AlertSoundRoute.NAVIGATION, AlertSoundRoute.effective(AlertSoundRoute.NAVIGATION))
        assertEquals(AlertSoundRoute.ALARM, AlertSoundRoute.effective(AlertSoundRoute.ALARM))
    }

    @Test
    fun silentChoiceIsPreservedAndCanBeRestored() {
        assertEquals(AlertSoundRoute.SILENT, AlertSoundRoute.effective(AlertSoundRoute.SILENT))
        assertEquals(AlertSoundRoute.SILENT, AlertSoundRoute.effective(AlertSoundRoute.SILENT))
        assertEquals(AlertSoundRoute.SILENT, AlertSoundRoute.fromName("SILENT"))
    }

    @Test
    fun unknownNameIsNoChoice() {
        assertNull(AlertSoundRoute.fromName("LOUD"))
        assertNull(AlertSoundRoute.fromName(null))
        assertEquals(AlertSoundRoute.MEDIA, AlertSoundRoute.fromName("MEDIA"))
    }
}
