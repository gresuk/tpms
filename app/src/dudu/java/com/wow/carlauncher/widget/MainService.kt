package com.wow.carlauncher.widget

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.RemoteException
import android.util.Log
import androidx.core.content.ContextCompat
import com.tpms.app.data.repository.TpmsRepository
import com.tpms.app.integration.dudu.DuduLauncherAdapter
import com.tpms.app.service.TpmsMonitorService
import com.wow.dudu.commonBridge.DuduBridgeCallback
import com.wow.dudu.commonBridge.DuduBridgeInterface
import com.wow.dudu.commonBridge.warp.Response
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject

/** Replacement for the DUDU Extension's exported Binder service endpoint. */
@AndroidEntryPoint
class MainService : Service() {
    @Inject lateinit var repository: TpmsRepository

    private val bridgeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val launcherCallback = AtomicReference<DuduBridgeCallback?>(null)
    private var readingsJob: Job? = null
    private var statusJob: Job? = null

    private val bridge = object : DuduBridgeInterface.Stub() {
        override fun action(message: String): Response {
            val command = DuduLauncherAdapter.decodeIncoming(message)
            if (command?.commandId == DuduLauncherAdapter.CMD_EXTENDED_COMMAND &&
                command.payload.optInt("excmd", -1) == DuduLauncherAdapter.CMD_REREQUEST_TPMS_CONNECTION
            ) {
                bridgeScope.launch { publishSnapshot(repository.wheels.value) }
            }
            return Response.ok()
        }

        override fun setCallback(callback: DuduBridgeCallback) {
            launcherCallback.set(callback)
            bridgeScope.launch { publishSnapshot(repository.wheels.value) }
        }
    }

    override fun onCreate() {
        super.onCreate()
        startTpmsMonitor()
        // Keep the two Binder channels independent: tire updates must not resend the ready flag,
        // and state-only transitions must not resend all wheel measurements.
        readingsJob = bridgeScope.launch {
            repository.wheels.distinctUntilChanged().collect { wheels ->
                if (wheels.isNotEmpty()) {
                    sendToLauncher(DuduLauncherAdapter.encodeTirePressureInfo(wheels))
                }
            }
        }
        statusJob = bridgeScope.launch {
            repository.state
                .map { repository.connectionSnapshot().hasLiveSession }
                .distinctUntilChanged()
                .collect { ready -> sendToLauncher(DuduLauncherAdapter.encodeTirePressureState(ready)) }
        }
        Log.i(TAG, "DUDU Extension Binder endpoint started")
    }

    override fun onBind(intent: Intent?): IBinder = bridge

    override fun onUnbind(intent: Intent?): Boolean {
        // A bound launcher may disappear without destroying this service. Do not retain its Binder callback.
        launcherCallback.set(null)
        return false
    }

    override fun onDestroy() {
        readingsJob?.cancel()
        readingsJob = null
        statusJob?.cancel()
        statusJob = null
        launcherCallback.set(null)
        bridgeScope.cancel()
        super.onDestroy()
    }

    private fun startTpmsMonitor() {
        runCatching {
            ContextCompat.startForegroundService(this, Intent(this, TpmsMonitorService::class.java))
        }.onFailure { error ->
            Log.e(TAG, "Could not start TPMS monitor foreground service", error)
        }
    }

    private fun publishSnapshot(wheels: Map<String, com.tpms.app.domain.model.TireSensor>) {
        val ready = repository.connectionSnapshot().hasLiveSession
        sendToLauncher(DuduLauncherAdapter.encodeTirePressureState(ready))
        if (wheels.isNotEmpty()) {
            sendToLauncher(DuduLauncherAdapter.encodeTirePressureInfo(wheels))
        }
    }

    private fun sendToLauncher(message: String) {
        val callback = launcherCallback.get() ?: return
        try {
            val response = callback.notice(message)
            if (response.code != Response.CODE_OK) {
                Log.w(TAG, "DUDU callback returned code ${response.code} for message ${message.take(3)}")
            }
        } catch (error: RemoteException) {
            Log.w(TAG, "DUDU Launcher callback disconnected", error)
            launcherCallback.compareAndSet(callback, null)
        } catch (error: RuntimeException) {
            Log.e(TAG, "DUDU callback failed", error)
        }
    }

    companion object {
        private const val TAG = "DuduMainService"
    }
}