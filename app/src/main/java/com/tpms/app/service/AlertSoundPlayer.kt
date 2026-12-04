package com.tpms.app.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.SoundPool
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.tpms.app.R
import com.tpms.app.data.settings.SettingsStore
import com.tpms.app.domain.AlertPresentation
import com.tpms.app.domain.AlertSoundRoute
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Plays the alert signals itself (wayfinder alerts 04): the notification channel's sound may stay
 * silent without the app knowing (stream at 0, rate limits, a silenced channel), so the alert
 * channel is silent and this player is the only sound.
 *
 * - Attention and fault banners use their own WAV signals from `res/raw`.
 * - The selected stream is used ([AlertSoundRoute]: alarm by default, media on Teyes); SILENT
 *   disables sound and releases any pending playback/focus without hiding visual alerts.
 * - Audio focus `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` is requested for each signal.
 * - A signal requested before its sound has loaded plays once loading completes.
 * - The SoundPool is retired after each signal to avoid retaining a possibly corrupted decoder
 *   state on head units with unreliable repeated SoundPool playback.
 *
 * Main thread only.
 */
@Singleton
class AlertSoundPlayer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsStore: SettingsStore
) {
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val handler = Handler(Looper.getMainLooper())

    private var pool: SoundPool? = null
    private var poolRoute: AlertSoundRoute? = null
    private val loaded = HashSet<Int>()
    private var faultId = 0
    private var attentionId = 0
    private var focus: AudioFocusRequest? = null
    private var focusRoute: AlertSoundRoute? = null
    private val releaseFocus = Runnable { abandonFocus() }
    private val releasePoolAfterPlayback = Runnable {
        if (pending == null) releasePool()
    }

    /** A signal waiting for its sound to load; the tone stands in if loading takes too long. */
    private var pending: AlertPresentation.Sound? = null
    private val pendingTimeout = Runnable {
        pending?.let {
            pending = null
            if (route() == AlertSoundRoute.SILENT) {
                release()
            } else {
                val currentRoute = poolRoute ?: route()
                requestFocus(currentRoute, durationMs(it))
                playTone(it, currentRoute)
                schedulePoolRelease(it)
            }
        }
    }

    /** The stream the signals go to now. */
    fun route(): AlertSoundRoute =
        AlertSoundRoute.effective(settingsStore.alertSoundRoute.value)

    /**
     * Plays [sound] once on [route] (the chosen one unless a test asks for another).
     */
    fun play(sound: AlertPresentation.Sound, route: AlertSoundRoute = route()): Boolean {
        if (route == AlertSoundRoute.SILENT) {
            Log.i(TAG, "sound disabled; keeping visual alert only")
            release()
            return false
        }
        val soundPool = ensurePool(route)
        val id = sampleId(sound)
        Log.i(TAG, "play $sound route=$route volume=${volumeOf(route)}/${maxVolumeOf(route)}")
        if (id != 0 && id !in loaded) {
            pending = sound
            handler.removeCallbacks(pendingTimeout)
            handler.postDelayed(pendingTimeout, LOAD_WAIT_MS)
            return true
        }
        requestFocus(route, durationMs(sound))
        val played = id != 0 && soundPool.play(id, 1f, 1f, 1, 0, 1f) != 0
        if (!played) Log.w(TAG, "SoundPool could not play $sound on $route")
        val result = played || playTone(sound, route)
        if (result) schedulePoolRelease(sound)
        return result
    }

    /** Loads the sounds ahead of the first alert, so it is not delayed by decoding. */
    fun prepare() {
        val currentRoute = route()
        if (currentRoute == AlertSoundRoute.SILENT) release() else ensurePool(currentRoute)
    }

    fun release() {
        handler.removeCallbacks(releaseFocus)
        handler.removeCallbacks(pendingTimeout)
        handler.removeCallbacks(releasePoolAfterPlayback)
        pending = null
        abandonFocus()
        releasePool()
    }

    private fun releasePool() {
        handler.removeCallbacks(releasePoolAfterPlayback)
        pool?.release()
        pool = null
        poolRoute = null
        loaded.clear()
        faultId = 0
        attentionId = 0
    }

    private fun sampleId(sound: AlertPresentation.Sound): Int =
        if (sound == AlertPresentation.Sound.FAULT) faultId else attentionId

    /** The pool for [route]; a changed route rebuilds it, since a pool's attributes are fixed. */
    private fun ensurePool(route: AlertSoundRoute): SoundPool {
        pool?.takeIf { poolRoute == route }?.let { return it }
        releasePool()
        return SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(attributes(route))
            .build()
            .also { created ->
                created.setOnLoadCompleteListener { soundPool, loadedSampleId, status ->
                    if (status != 0 || soundPool !== pool) return@setOnLoadCompleteListener
                    loaded += loadedSampleId
                    val waiting = pending
                    if (waiting != null && sampleId(waiting) == loadedSampleId) {
                        pending = null
                        handler.removeCallbacks(pendingTimeout)
                        requestFocus(route, durationMs(waiting))
                        val played = soundPool.play(loadedSampleId, 1f, 1f, 1, 0, 1f) != 0
                        if (!played) {
                            Log.w(TAG, "SoundPool could not play loaded $waiting sample on $route")
                            playTone(waiting, route)
                        }
                        schedulePoolRelease(waiting)
                    }
                }
                pool = created
                poolRoute = route
                faultId = created.load(context, R.raw.alert_fault, 1)
                attentionId = created.load(context, R.raw.alert_attention, 1)
            }
    }

    private fun schedulePoolRelease(sound: AlertPresentation.Sound) {
        handler.removeCallbacks(releasePoolAfterPlayback)
        handler.postDelayed(releasePoolAfterPlayback, durationMs(sound) + FOCUS_TAIL_MS)
    }

    private fun playTone(sound: AlertPresentation.Sound, route: AlertSoundRoute): Boolean = runCatching {
        val generator = ToneGenerator(stream(route), ToneGenerator.MAX_VOLUME)
        val tone = if (sound == AlertPresentation.Sound.FAULT) ToneGenerator.TONE_CDMA_HIGH_PBX_SSL else ToneGenerator.TONE_PROP_BEEP2
        generator.startTone(tone, durationMs(sound).toInt())
        handler.postDelayed({ generator.release() }, durationMs(sound) + 200)
    }.onFailure { Log.w(TAG, "tone failed on $route", it) }.isSuccess

    private fun requestFocus(route: AlertSoundRoute, holdMs: Long) {
        handler.removeCallbacks(releaseFocus)
        if (focusRoute != route) {
            abandonFocus()
            focus = null
        }
        val request = focus ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(attributes(route))
            .setOnAudioFocusChangeListener { }
            .build()
            .also { focus = it; focusRoute = route }
        runCatching { audioManager.requestAudioFocus(request) }
        handler.postDelayed(releaseFocus, holdMs + FOCUS_TAIL_MS)
    }

    private fun abandonFocus() {
        focus?.let { request -> runCatching { audioManager.abandonAudioFocusRequest(request) } }
        focus = null
        focusRoute = null
    }

    private fun volumeOf(route: AlertSoundRoute): Int = runCatching { audioManager.getStreamVolume(stream(route)) }.getOrDefault(-1)

    private fun maxVolumeOf(route: AlertSoundRoute): Int = runCatching { audioManager.getStreamMaxVolume(stream(route)) }.getOrDefault(-1)

    private fun durationMs(sound: AlertPresentation.Sound): Long =
        if (sound == AlertPresentation.Sound.FAULT) FAULT_MS else ATTENTION_MS

    companion object {
        private const val TAG = "AlertSound"
        private const val FAULT_MS = 750L
        private const val ATTENTION_MS = 1_150L
        private const val FOCUS_TAIL_MS = 300L
        private const val LOAD_WAIT_MS = 1_500L

        fun attributes(route: AlertSoundRoute): AudioAttributes = AudioAttributes.Builder()
            .setUsage(
                when (route) {
                    AlertSoundRoute.ALARM -> AudioAttributes.USAGE_ALARM
                    AlertSoundRoute.NAVIGATION -> AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE
                    AlertSoundRoute.MEDIA -> AudioAttributes.USAGE_MEDIA
                    AlertSoundRoute.SILENT -> error("Silent alert route has no audio attributes")
                }
            )
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        /** The volume stream of [route] (navigation guidance follows the media volume in AOSP). */
        fun stream(route: AlertSoundRoute): Int = when (route) {
            AlertSoundRoute.ALARM -> AudioManager.STREAM_ALARM
            AlertSoundRoute.NAVIGATION, AlertSoundRoute.MEDIA -> AudioManager.STREAM_MUSIC
            AlertSoundRoute.SILENT -> error("Silent alert route has no audio stream")
        }
    }
}
