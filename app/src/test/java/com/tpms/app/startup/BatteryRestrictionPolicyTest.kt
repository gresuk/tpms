package com.tpms.app.startup

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BatteryRestrictionPolicyTest {
    @Test
    fun unrestrictedBackgroundStateOverridesStaleOptimizationAllowlistFlag() {
        assertTrue(BatteryRestrictionPolicy.isUnrestricted(false, false))
    }

    @Test
    fun explicitBackgroundRestrictionRemainsWarningEvenWhenOptimizationAllowlistIsSet() {
        assertFalse(BatteryRestrictionPolicy.isUnrestricted(true, true))
    }

    @Test
    fun fallsBackToPowerManagerWhenBackgroundStateCannotBeRead() {
        assertTrue(BatteryRestrictionPolicy.isUnrestricted(null, true))
        assertFalse(BatteryRestrictionPolicy.isUnrestricted(null, false))
    }
}