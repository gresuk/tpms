package com.tpms.app.domain

/**
 * Which Android audio stream carries the alert signals (drhaos, 2026-11-22: no sound on Teyes).
 *
 * FYT/Teyes routes sound through its MCU: the alarm stream may never reach the speakers there,
 * while the media stream always does when Android plays (research «alarm-sound», items 14–16).
 * - [ALARM] — alarm volume, passes "alarms only" DND; the default on phones and tablets.
 * - [NAVIGATION] — navigation guidance: FYT may mix it over the radio like a navigator's voice.
 * - [MEDIA] — media volume (the volume knob on a head unit).
 * - [SILENT] — the default: visual alerts remain active, but no alert sounds are played.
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
