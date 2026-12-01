package com.tpms.app.integration.dudu

import com.tpms.app.domain.model.TireSensor
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DuduLauncherAdapterTest {
    private fun sensor(id: String, pressureKpa: Float, temperature: Float) = TireSensor(
        id = id, label = id, pressureKpa = pressureKpa, temperatureCelsius = temperature,
        batteryPercent = 80, alertType = null, timestamp = 1L
    )

    @Test
    fun pressureInfoMapsWheelPositionsAndConvertsKpaToBar() {
        val encoded = DuduLauncherAdapter.encodeTirePressureInfo(
            mapOf(
                "FL" to sensor("fl", 207f, 26.4f),
                "FR" to sensor("fr", 218f, 27.6f),
                "RL" to sensor("rl", 220f, 24.2f),
                "RR" to sensor("rr", 205f, 25.1f)
            )
        )
        assertEquals("202", encoded.takeWhile { it.isDigit() })
        val json = JSONObject(encoded.substring(3))
        assertEquals(2.07, json.getDouble("lFTirePressure"), 0.001)
        assertEquals(27, json.getInt("rFTemp"))
        assertEquals(2.05, json.getDouble("rBTirePressure"), 0.001)
    }

    @Test
    fun stateMessageUsesDuduCommandAndReadyFlag() {
        val encoded = DuduLauncherAdapter.encodeTirePressureState(true)
        assertEquals("203", encoded.take(3))
        assertEquals(true, JSONObject(encoded.substring(3)).getBoolean("ready"))
    }

    @Test
    fun incomingExtendedTpmsReconnectCommandIsDecoded() {
        val command = DuduLauncherAdapter.decodeIncoming("103{\"excmd\":100}")
        assertNotNull(command)
        assertEquals(103, command!!.commandId)
        assertEquals(100, command.payload.getInt("excmd"))
    }

    @Test
    fun malformedIncomingMessageIsIgnored() {
        assertNull(DuduLauncherAdapter.decodeIncoming("not-a-command"))
    }
}