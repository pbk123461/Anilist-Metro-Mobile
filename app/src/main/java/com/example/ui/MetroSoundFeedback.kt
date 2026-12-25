package com.example.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.SystemClock
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import android.view.View
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.example.data.local.HapticsMode
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight procedural Metro/Zune dashboard UI sound synthesizer.
 * Reuses cached static AudioTrack buffers on a single background thread
 * so taps never allocate native audio tracks or stall UI frames.
 */
private object MetroAudioSynth {
  private const val SAMPLE_RATE = 22050
  private val audioExecutor = Executors.newSingleThreadExecutor { runnable ->
    Thread(runnable, "metro-audio").apply {
      isDaemon = true
      priority = Thread.NORM_PRIORITY - 1
    }
  }
  private val trackCache = HashMap<Int, AudioTrack>()

  val tapSamples: ShortArray by lazy { synthTone(startHz = 980.0, endHz = 620.0, durationMs = 28, volume = 0.20, decay = 8.0) }
  val pivotSamples: ShortArray by lazy { synthTwoTone(firstHz = 520.0, secondHz = 740.0, durationMs = 46, volume = 0.16) }
  val confirmSamples: ShortArray by lazy { synthTwoTone(firstHz = 587.33, secondHz = 880.0, durationMs = 78, volume = 0.22) }
  val backSamples: ShortArray by lazy { synthTone(startHz = 640.0, endHz = 360.0, durationMs = 40, volume = 0.17, decay = 7.0) }
  val openSamples: ShortArray by lazy { synthTwoTone(firstHz = 440.0, secondHz = 659.25, durationMs = 64, volume = 0.18) }
  val stepUpSamples: ShortArray by lazy { synthTone(startHz = 660.0, endHz = 920.0, durationMs = 28, volume = 0.18, decay = 7.0) }
  val stepDownSamples: ShortArray by lazy { synthTone(startHz = 620.0, endHz = 420.0, durationMs = 28, volume = 0.16, decay = 7.0) }

  private fun synthTone(
    startHz: Double,
    endHz: Double,
    durationMs: Int,
    volume: Double,
    decay: Double,
  ): ShortArray {
    val count = (SAMPLE_RATE * durationMs) / 1000
    val pcm = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / count
      val freq = startHz + (endHz - startHz) * t
      phase += 2.0 * PI * freq / SAMPLE_RATE
      val attack = (i / (SAMPLE_RATE * 0.003)).coerceAtMost(1.0)
      val env = attack * exp(-decay * t)
      val wave = sin(phase) * 0.8 + sin(phase * 2.0) * 0.2
      pcm[i] = (wave * env * volume * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return pcm
  }

  private fun synthTwoTone(
    firstHz: Double,
    secondHz: Double,
    durationMs: Int,
    volume: Double,
  ): ShortArray {
    val count = (SAMPLE_RATE * durationMs) / 1000
    val pcm = ShortArray(count)
    val split = (count * 0.42).toInt()
    var phase = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / count
      val freq = if (i < split) firstHz else secondHz
      phase += 2.0 * PI * freq / SAMPLE_RATE
      val attack = (i / (SAMPLE_RATE * 0.004)).coerceAtMost(1.0)
      val env = attack * exp(-4.8 * t)
      val wave = sin(phase) * 0.78 + sin(phase * 2.0) * 0.16 + sin(phase * 3.0) * 0.06
      pcm[i] = (wave * env * volume * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return pcm
  }

  fun play(soundId: Int, samples: ShortArray) {
    audioExecutor.execute {
      runCatching {
        val track = trackCache.getOrPut(soundId) {
          AudioTrack.Builder()
            .setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
            )
            .setAudioFormat(
              AudioFormat.Builder()
                .setSampleRate(SAMPLE_RATE)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build(),
            )
            .setBufferSizeInBytes(samples.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
            .also { created ->
              created.write(samples, 0, samples.size)
            }
        }
        if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
          track.stop()
        }
        track.reloadStaticData()
        track.play()
      }
    }
  }
}

private enum class MetroHapticKind(
  val normalDurationMs: Long,
  val normalAmplitude: Int,
  val fullDurationMs: Long,
  val fullAmplitude: Int,
  val viewConstant: Int,
) {
  SCROLL(
    normalDurationMs = 0L,
    normalAmplitude = 0,
    fullDurationMs = 10L,
    fullAmplitude = 110,
    viewConstant = HapticFeedbackConstants.CLOCK_TICK,
  ),
  PRESS(
    normalDurationMs = 6L,
    normalAmplitude = 62,
    fullDurationMs = 12L,
    fullAmplitude = 130,
    viewConstant = HapticFeedbackConstants.CLOCK_TICK,
  ),
  TICK(
    normalDurationMs = 8L,
    normalAmplitude = 95,
    fullDurationMs = 16L,
    fullAmplitude = 165,
    viewConstant = HapticFeedbackConstants.CLOCK_TICK,
  ),
  CLICK(
    normalDurationMs = 12L,
    normalAmplitude = 140,
    fullDurationMs = 22L,
    fullAmplitude = 205,
    viewConstant = HapticFeedbackConstants.VIRTUAL_KEY,
  ),
  STEP_UP(
    normalDurationMs = 14L,
    normalAmplitude = 175,
    fullDurationMs = 24L,
    fullAmplitude = 220,
    viewConstant = HapticFeedbackConstants.CONTEXT_CLICK,
  ),
  STEP_DOWN(
    normalDurationMs = 9L,
    normalAmplitude = 110,
    fullDurationMs = 16L,
    fullAmplitude = 145,
    viewConstant = HapticFeedbackConstants.CLOCK_TICK,
  ),
  CONFIRM(
    normalDurationMs = 20L,
    normalAmplitude = 210,
    fullDurationMs = 32L,
    fullAmplitude = 245,
    viewConstant = HapticFeedbackConstants.LONG_PRESS,
  ),
  DESTRUCTIVE(
    normalDurationMs = 0L,
    normalAmplitude = 180,
    fullDurationMs = 0L,
    fullAmplitude = 235,
    viewConstant = HapticFeedbackConstants.REJECT,
  ),
}

private object MetroHapticDispatcher {
  val executor = Executors.newSingleThreadExecutor { runnable ->
    Thread(runnable, "metro-haptics").apply {
      isDaemon = true
      priority = Thread.NORM_PRIORITY - 1
    }
  }
}

@Immutable
class MetroFeedbackController(
  private val context: Context,
  private val view: View,
  private val soundEnabled: Boolean,
  val hapticsMode: HapticsMode,
) {
  val isScrollHapticsEnabled: Boolean
    get() = hapticsMode == HapticsMode.FULL

  private val vibrator: Vibrator? by lazy {
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        mgr?.defaultVibrator
      } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
      }
    }.getOrNull()
  }

  private val hasVibratorMotor: Boolean by lazy {
    runCatching { vibrator?.hasVibrator() == true }.getOrDefault(false)
  }

  private val hasAmpControl: Boolean by lazy {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      runCatching { vibrator?.hasAmplitudeControl() == true }.getOrDefault(false)
    } else {
      false
    }
  }

  private val touchVibrationAttributes: VibrationAttributes? by lazy {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH)
    } else {
      null
    }
  }

  private val touchAudioAttributes: AudioAttributes by lazy {
    AudioAttributes.Builder()
      .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
      .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
      .build()
  }

  @RequiresApi(Build.VERSION_CODES.O)
  private fun vibrateEffect(v: Vibrator, effect: VibrationEffect) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val attrs = touchVibrationAttributes
      if (attrs != null) {
        v.vibrate(effect, attrs)
      } else {
        v.vibrate(effect)
      }
    } else {
      @Suppress("DEPRECATION")
      v.vibrate(effect, touchAudioAttributes)
    }
  }

  private fun pulse(kind: MetroHapticKind, modeOverride: HapticsMode? = null) {
    val activeMode = modeOverride ?: hapticsMode
    if (activeMode == HapticsMode.OFF) return
    val isFull = activeMode == HapticsMode.FULL

    if (kind == MetroHapticKind.SCROLL && !isFull) return

    val durationMs = if (isFull) kind.fullDurationMs else kind.normalDurationMs
    val amplitude = if (isFull) kind.fullAmplitude else kind.normalAmplitude

    val v = vibrator
    if (v != null && hasVibratorMotor) {
      // Dispatch off the main thread so Binder IPC to VibratorService never drops UI frames.
      MetroHapticDispatcher.executor.execute {
        runCatching {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = when (kind) {
              MetroHapticKind.DESTRUCTIVE -> {
                val timings = if (isFull) longArrayOf(0L, 22L, 38L, 30L) else longArrayOf(0L, 14L, 32L, 20L)
                if (hasAmpControl) {
                  val amps = if (isFull) intArrayOf(0, 195, 0, 245) else intArrayOf(0, 150, 0, 210)
                  VibrationEffect.createWaveform(timings, amps, -1)
                } else {
                  VibrationEffect.createWaveform(timings, -1)
                }
              }
              else -> VibrationEffect.createOneShot(
                durationMs.coerceAtLeast(1L),
                if (hasAmpControl) amplitude.coerceIn(1, 255) else VibrationEffect.DEFAULT_AMPLITUDE,
              )
            }
            vibrateEffect(v, effect)
          } else {
            @Suppress("DEPRECATION")
            if (kind == MetroHapticKind.DESTRUCTIVE) {
              v.vibrate(if (isFull) longArrayOf(0L, 22L, 38L, 30L) else longArrayOf(0L, 14L, 32L, 20L), -1)
            } else {
              v.vibrate(durationMs.coerceAtLeast(1L))
            }
          }
        }
      }
    } else {
      runCatching {
        val flags = if (isFull) {
          @Suppress("DEPRECATION")
          HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING or HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
        } else {
          HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
        }
        view.performHapticFeedback(kind.viewConstant, flags)
      }
    }
  }

  private var lastScrollTickMs: Long = 0L

  /** Play a single preview pulse when the user switches haptics modes in Settings. */
  fun previewMode(mode: HapticsMode) {
    if (mode != HapticsMode.OFF) {
      pulse(MetroHapticKind.CLICK, modeOverride = mode)
    }
  }

  /** Tactile detent tick while scrolling lists or swiping pages (FULL mode only). */
  fun scrollTick() {
    if (hapticsMode != HapticsMode.FULL) return
    val now = SystemClock.elapsedRealtime()
    if (now - lastScrollTickMs < 105L) return
    lastScrollTickMs = now
    pulse(MetroHapticKind.SCROLL)
  }

  /** Micro-detent on initial finger contact with a tile. */
  fun tilePressDown() {
    pulse(MetroHapticKind.PRESS)
  }

  /** Crisp click for tiles, rows, and primary buttons. */
  fun tileTap() {
    if (soundEnabled) MetroAudioSynth.play(0, MetroAudioSynth.tapSamples)
    pulse(MetroHapticKind.CLICK)
  }

  /** Light detent tick for pivot tabs, filter chips, and nav tabs. */
  fun pivotSwitch() {
    if (soundEnabled) MetroAudioSynth.play(1, MetroAudioSynth.pivotSamples)
    pulse(MetroHapticKind.TICK)
  }

  /** Opening a hub or detail sheet. */
  fun openHub() {
    if (soundEnabled) MetroAudioSynth.play(2, MetroAudioSynth.openSamples)
    pulse(MetroHapticKind.CLICK)
  }

  /** Distinct rising pulse for +1 episode/chapter. */
  fun stepUp() {
    if (soundEnabled) MetroAudioSynth.play(3, MetroAudioSynth.stepUpSamples)
    pulse(MetroHapticKind.STEP_UP)
  }

  /** Soft falling tick for -1 episode/chapter. */
  fun stepDown() {
    if (soundEnabled) MetroAudioSynth.play(4, MetroAudioSynth.stepDownSamples)
    pulse(MetroHapticKind.STEP_DOWN)
  }

  /** Crisp toggle feedback matching switch state. */
  fun toggle(enabled: Boolean) {
    if (soundEnabled) {
      if (enabled) MetroAudioSynth.play(3, MetroAudioSynth.stepUpSamples)
      else MetroAudioSynth.play(4, MetroAudioSynth.stepDownSamples)
    }
    pulse(if (enabled) MetroHapticKind.CLICK else MetroHapticKind.TICK)
  }

  /** Firm confirmation pulse for long-press menu, save, and sign-in. */
  fun confirm() {
    if (soundEnabled) MetroAudioSynth.play(5, MetroAudioSynth.confirmSamples)
    pulse(MetroHapticKind.CONFIRM)
  }

  /** Double-pulse tactile warning for hide, delete, clear, and sign-out. */
  fun destructive() {
    if (soundEnabled) MetroAudioSynth.play(6, MetroAudioSynth.backSamples)
    pulse(MetroHapticKind.DESTRUCTIVE)
  }

  /** Gentle pulse for back navigation. */
  fun back() {
    if (soundEnabled) {
      MetroAudioSynth.play(6, MetroAudioSynth.backSamples)
    } else {
      view.playSoundEffect(SoundEffectConstants.NAVIGATION_LEFT)
    }
    pulse(MetroHapticKind.TICK)
  }
}

val LocalMetroFeedback = staticCompositionLocalOf<MetroFeedbackController> {
  error("LocalMetroFeedback not provided")
}

@Composable
fun rememberMetroFeedback(
  soundEnabled: Boolean,
  hapticsMode: HapticsMode,
): MetroFeedbackController {
  val context = LocalContext.current
  val view = LocalView.current
  return remember(context, view, soundEnabled, hapticsMode) {
    MetroFeedbackController(context.applicationContext, view, soundEnabled, hapticsMode)
  }
}

/**
 * Emits gentle mechanical detent haptics as the user scrolls past list items (FULL haptics mode only).
 */
@Composable
fun MetroListScrollHaptics(state: androidx.compose.foundation.lazy.LazyListState) {
  val feedback = LocalMetroFeedback.current
  if (!feedback.isScrollHapticsEnabled) return
  LaunchedEffect(state, feedback) {
    var lastIndex = state.firstVisibleItemIndex
    snapshotFlow { state.firstVisibleItemIndex to state.isScrollInProgress }
      .collect { (idx, scrolling) ->
        if (scrolling && idx != lastIndex) {
          feedback.scrollTick()
        }
        lastIndex = idx
      }
  }
}

/**
 * Emits gentle mechanical detent haptics as the user scrolls past grid rows (FULL haptics mode only).
 */
@Composable
fun MetroGridScrollHaptics(state: androidx.compose.foundation.lazy.grid.LazyGridState) {
  val feedback = LocalMetroFeedback.current
  if (!feedback.isScrollHapticsEnabled) return
  LaunchedEffect(state, feedback) {
    var lastIndex = state.firstVisibleItemIndex
    snapshotFlow { state.firstVisibleItemIndex to state.isScrollInProgress }
      .collect { (idx, scrolling) ->
        if (scrolling && idx != lastIndex) {
          feedback.scrollTick()
        }
        lastIndex = idx
      }
  }
}

/**
 * Emits a crisp tick whenever a HorizontalPager settles on a new tab while scrolling (FULL haptics mode only).
 */
@Composable
fun MetroPagerScrollHaptics(state: androidx.compose.foundation.pager.PagerState) {
  val feedback = LocalMetroFeedback.current
  if (!feedback.isScrollHapticsEnabled) return
  LaunchedEffect(state, feedback) {
    var lastPage = state.currentPage
    snapshotFlow { state.currentPage }
      .collect { page ->
        if (page != lastPage) {
          feedback.scrollTick()
          lastPage = page
        }
      }
  }
}
