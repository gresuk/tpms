package com.tpms.app.integration.dudu

import com.tpms.app.domain.model.TireSensor
import org.json.JSONObject
import kotlin.math.roundToInt

/**
 * Wire-format adapter for the DUDU Extension Binder bridge.
 * The extension prefixes JSON with a decimal command id; pressure is expressed in bar.
 */
object DuduLauncherAdapter {
    const val CMD_TIRE_PRESSURE_INFO = 202
    const val CMD_TIRE_PRESSURE_STATE = 203
    const val CMD_EXTENDED_COMMAND = 103
    const val CMD_REREQUEST_TPMS_CONNECTION = 100

    data class IncomingCommand(val commandId: Int, val payload: JSONObject)

    fun encodeTirePressureState(ready: Boolean): String =
        CMD_TIRE_PRESSURE_STATE.toString() + JSONObject().put("ready", ready).toString()

    /** DUDU positions: lF/rF/lB/rB = left/right front and left/right rear. */
    fun encodeTirePressureInfo(wheels: Map<String, TireSensor>): String {
        val payload = JSONObject()
        putWheel(payload, "lF", wheels["FL"])
        putWheel(payload, "rF", wheels["FR"])
        putWheel(payload, "lB", wheels["RL"])
        putWheel(payload, "rB", wheels["RR"])
        return CMD_TIRE_PRESSURE_INFO.toString() + payload.toString()
    }

    fun decodeIncoming(message: String?): IncomingCommand? {
        if (message.isNullOrBlank()) return null
        val jsonStart = message.indexOf('{')
        if (jsonStart <= 0) return null
        val commandId = message.substring(0, jsonStart).toIntOrNull() ?: return null
        val payload = runCatching { JSONObject(message.substring(jsonStart)) }.getOrNull() ?: return null
        return IncomingCommand(commandId, payload)
    }

    private fun putWheel(payload: JSONObject, prefix: String, sensor: TireSensor?) {
        if (sensor == null) return
        payload.put("${prefix}Temp", sensor.temperatureCelsius.roundToInt())
        payload.put("${prefix}TirePressure", sensor.pressureKpa / 100f)
    }
}