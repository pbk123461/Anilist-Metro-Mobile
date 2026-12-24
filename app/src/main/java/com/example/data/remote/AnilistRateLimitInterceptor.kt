package com.example.data.remote

import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.max
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Thrown when AniList enforces a rate-limit cooldown longer than the short
 * transparent retry window, allowing the UI to display a clear countdown message.
 */
class AnilistRateLimitException(
  val retryAfterSeconds: Long,
  message: String = if (retryAfterSeconds > 0L) {
    "AniList rate limit reached. Try again in ${retryAfterSeconds}s."
  } else {
    "AniList rate limit reached. Please wait a moment and try again."
  },
) : IOException(message)

/**
 * OkHttp interceptor tailored for AniList's GraphQL API rate limits.
 *
 * - Smoothly paces outbound requests using `X-RateLimit-Remaining`.
 * - Tracks a shared cooldown window whenever HTTP 429 is returned so concurrent
 *   requests do not keep hammering AniList and extending the limit window.
 * - Transparently waits and retries once for brief cooldowns (<= 10 seconds),
 *   and fails fast with a friendly [AnilistRateLimitException] for longer blocks.
 */
class AnilistRateLimitInterceptor(
  private val baseMinSpacingMs: Long = 350L,
  private val maxAutoRetryWaitMs: Long = 10_000L,
) : Interceptor {
  private val pacingLock = Any()
  private val lastRequestAtMs = AtomicLong(0L)
  private val remainingQuota = AtomicInteger(Int.MAX_VALUE)
  private val resetAtEpochSec = AtomicLong(0L)
  private val cooldownUntilMs = AtomicLong(0L)

  override fun intercept(chain: Interceptor.Chain): Response {
    val request = chain.request()
    var attempt = 0

    while (true) {
      checkCooldownOrWait(attempt)
      applyRequestPacing()

      val response = chain.proceed(request)
      updateRateLimitHeaders(response)

      if (response.code != 429) {
        return response
      }

      val retryAfterSec = parseRetryAfterSeconds(response)
      val waitMs = (retryAfterSec * 1000L).coerceIn(2_000L, 65_000L)
      val untilMs = System.currentTimeMillis() + waitMs
      cooldownUntilMs.accumulateAndGet(untilMs) { cur, next -> max(cur, next) }
      response.close()

      if (attempt < 1 && waitMs <= maxAutoRetryWaitMs) {
        attempt++
        sleepSafely(waitMs)
        continue
      }

      throw AnilistRateLimitException(retryAfterSeconds = (waitMs + 999L) / 1000L)
    }
  }

  private fun checkCooldownOrWait(attempt: Int) {
    val now = System.currentTimeMillis()
    val cooldownEnd = cooldownUntilMs.get()
    val waitMs = cooldownEnd - now
    if (waitMs <= 0L) return

    if (attempt == 0 && waitMs <= maxAutoRetryWaitMs) {
      sleepSafely(waitMs)
    } else if (waitMs > maxAutoRetryWaitMs) {
      throw AnilistRateLimitException(retryAfterSeconds = (waitMs + 999L) / 1000L)
    }
  }

  private fun applyRequestPacing() {
    val sleepMs = synchronized(pacingLock) {
      val now = System.currentTimeMillis()
      val remaining = remainingQuota.get()
      val resetSec = resetAtEpochSec.get()
      val resetStillActive = resetSec > 0L && (now / 1000L) < resetSec

      val desiredSpacing = when {
        resetStillActive && remaining <= 2 -> 3_000L
        resetStillActive && remaining <= 5 -> 1_800L
        resetStillActive && remaining <= 12 -> 1_000L
        else -> baseMinSpacingMs
      }

      val earliestNext = lastRequestAtMs.get() + desiredSpacing
      val wait = (earliestNext - now).coerceAtLeast(0L)
      lastRequestAtMs.set(now + wait)
      wait
    }
    if (sleepMs > 0L) {
      sleepSafely(sleepMs)
    }
  }

  private fun updateRateLimitHeaders(response: Response) {
    response.header("X-RateLimit-Remaining")?.toIntOrNull()?.let { remaining ->
      remainingQuota.set(remaining)
    }
    response.header("X-RateLimit-Reset")?.toLongOrNull()?.let { reset ->
      resetAtEpochSec.set(reset)
    }
    if (response.code in 200..299 && remainingQuota.get() > 2) {
      // Clear expired cooldown once a request succeeds
      val now = System.currentTimeMillis()
      if (now >= cooldownUntilMs.get()) {
        cooldownUntilMs.set(0L)
      }
    }
  }

  private fun parseRetryAfterSeconds(response: Response): Long {
    response.header("Retry-After")?.trim()?.toLongOrNull()?.let { sec ->
      if (sec > 0L) return sec
    }
    val resetSec = response.header("X-RateLimit-Reset")?.toLongOrNull()
    if (resetSec != null && resetSec > 0L) {
      val nowSec = System.currentTimeMillis() / 1000L
      val delta = resetSec - nowSec
      if (delta > 0L) return delta
    }
    return 10L
  }

  private fun sleepSafely(ms: Long) {
    try {
      Thread.sleep(ms)
    } catch (_: InterruptedException) {
      Thread.currentThread().interrupt()
      throw IOException("Request cancelled while waiting for AniList rate limit.")
    }
  }
}
