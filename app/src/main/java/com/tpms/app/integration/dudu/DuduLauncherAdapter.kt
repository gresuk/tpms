package com.tpms.app.integration.dudu

import android.content.Context
import android.util.Log
import com.tpms.app.domain.model.TireSensor

/**
 * Output boundary for DUDU Launcher / DUDU Extension.
 *
 * IMPORTANT: DUDU's private extension contract is not yet verified. This adapter deliberately
 * does not guess broadcast actions, package names, extras or content-provider URIs. It keeps
 * transport isolated until the schema is captured from a working DUDU TPMS bridge.
 */
class DuduLauncherAdapter(
    @Suppress("unused") private val context: Context
) {
    data class WheelReading(
        val slot: String,
        val sensorId: String,
        val pressureKpa: Float,
        val temperatureCelsius: Float,
        val batteryPercent: Int?,
        val timestamp: Long
    )

    data class Snapshot(
        val wheels: List<WheelReading>,
        val capturedAtMs: Long
    )

    @Volatile
    var lastSnapshot: Snapshot? = null
        private set

    fun publish(wheels: Map<String, TireSensor>) {
        val snapshot = Snapshot(
            wheels = SLOT_ORDER.mapNotNull { slot ->
                wheels[slot]?.let { sensor ->
                    WheelReading(
                        slot = slot,
                        sensorId = sensor.id,
                        pressureKpa = sensor.pressureKpa,
                        temperatureCelsius = sensor.temperatureCelsius,
                        batteryPercent = sensor.batteryPercent,
                        timestamp = sensor.timestamp
                    )
                }
            },
            capturedAtMs = System.currentTimeMillis()
        )
        lastSnapshot = snapshot
        Log.d(TAG, "Prepared ${snapshot.wheels.size} wheel readings; DUDU OEM transport not configured")
    }

    companion object {
        private const val TAG = "DuduLauncher"
        private val SLOT_ORDER = listOf("FL", "FR", "RL", "RR", "SP")
    }
}