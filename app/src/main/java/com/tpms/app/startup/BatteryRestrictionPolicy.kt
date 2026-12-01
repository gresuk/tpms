package com.tpms.app.startup

/** Resolves the background restriction state across Android and automotive ROMs. */
object BatteryRestrictionPolicy {
    /**
     * When Android can report [ActivityManager.isBackgroundRestricted], that explicit
     * user-facing restriction state takes precedence over the battery-optimization allowlist.
     * Automotive ROMs sometimes keep those two signals out of sync.
     */
    fun isUnrestricted(
        backgroundRestricted: Boolean?,
        ignoringBatteryOptimizations: Boolean
    ): Boolean = backgroundRestricted?.not() ?: ignoringBatteryOptimizations
}