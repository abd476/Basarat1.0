package com.fyp.basarattradeinvest.domain.model.market

data class CandleEntry(
    val timestamp: Long,
    val open: Float,
    val high: Float,
    val low: Float,
    val close: Float,
    val volume: Long
)

/**
 * A bar is only drawable when its OHLC are real prices.
 *
 * Two upstream shapes make a candle lie about the market:
 * - `open == high == low == close`, which PSX reports while a session's range is unpublished and
 *   which renders as an invisible zero-height body.
 * - `open == high == low == 0` with a real close, which the backend's live-session blend appends for
 *   bars whose OHLC was never fetched. That body spans 0 to close, so it draws as an oversized
 *   candle and pulls an auto-scaled y-axis floor down to zero.
 */
val CandleEntry.hasRange: Boolean
    get() = open > 0f && high > 0f && low > 0f && close > 0f && (high > low || open != close)

/** Index of the newest bar that can actually be drawn as a candle, or -1 if none can. */
fun List<CandleEntry>.lastRangedIndex(): Int {
    for (index in indices.reversed()) {
        if (this[index].hasRange) return index
    }
    return -1
}

/**
 * Indices of the drawable bars, in order. Keeping the original index preserves alignment with the
 * volume sub-chart and the x-axis labels; a rejected bar simply leaves a gap.
 */
fun List<CandleEntry>.drawableIndices(): List<Int> =
    indices.filter { this[it].hasRange }

