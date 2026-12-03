package com.tpms.app.domain

/**
/**
 * Which Android audio stream carries alert signals.
 *
 * - [ALARM] — alarm volume; passes "alarms only" DND.
 * - [NAVIGATION] — navigation guidance; some head units mix it like a navigator's voice.
 * - [MEDIA] — media volume (the volume knob on a head unit).
 * - [SILENT] — default for fresh installs: visual alerts remain active without alert sounds.
 */
 * - [SILENT] — suppress all alert sounds while keeping visual alerts active.
 */
enum class AlertSoundRoute {
    ALARM, NAVIGATION, MEDIA, SILENT;

    companion object {
        /** The stored choice, or SILENT for a new installation with no saved preference. */
        fun effective(stored: AlertSoundRoute?): AlertSoundRoute =
            stored ?: SILENT

        fun fromName(name: String?): AlertSoundRoute? = entries.firstOrNull { it.name == name }
    }
}
