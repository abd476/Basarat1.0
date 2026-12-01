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
 * A flat bar (open == high == low == close) renders as a zero-height body with a zero-length
 * wick, so it is invisible on screen. PSX quotes report this whenever the session's OHLC is
 * not published, and the backend stores it as-is.
 */
val CandleEntry.hasRange: Boolean
    get() = high > low || open != close

/** Index of the newest bar that can actually be drawn as a candle, or -1 if none can. */
fun List<CandleEntry>.lastRangedIndex(): Int {
    for (index in indices.reversed()) {
        if (this[index].hasRange) return index
    }
    return -1
}
