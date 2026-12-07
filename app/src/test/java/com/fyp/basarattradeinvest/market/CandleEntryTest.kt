package com.fyp.basarattradeinvest.market

import com.fyp.basarattradeinvest.data.mapper.StocksDtoMapper
import com.fyp.basarattradeinvest.data.remote.dto.stocks.PriceBarDto
import com.fyp.basarattradeinvest.data.remote.dto.stocks.PriceHistoryResponseDto
import com.fyp.basarattradeinvest.domain.model.market.CandleEntry
import com.fyp.basarattradeinvest.domain.model.market.drawableIndices
import com.fyp.basarattradeinvest.domain.model.market.hasRange
import com.fyp.basarattradeinvest.domain.model.market.lastRangedIndex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CandleEntryTest {

    private fun bar(open: Double, high: Double, low: Double, close: Double) = CandleEntry(
        timestamp = 0L, open = open.toFloat(), high = high.toFloat(),
        low = low.toFloat(), close = close.toFloat(), volume = 1000L
    )

    @Test
    fun testZeroOhlcBarIsNotDrawable() {
        // Live-session bars the backend appends before the daily range exists.
        assertFalse(bar(0.0, 0.0, 0.0, 116.63).hasRange)
    }

    @Test
    fun testFlatBarIsNotDrawable() {
        assertFalse(bar(117f.toDouble(), 117.0, 117.0, 117.0).hasRange)
    }

    @Test
    fun testRangedBarIsDrawable() {
        assertTrue(bar(117.0, 119.49, 116.0, 118.84).hasRange)
    }

    @Test
    fun testDrawableIndicesKeepsOriginalPositions() {
        val candles = listOf(
            bar(10.0, 12.0, 9.0, 11.0),
            bar(11.0, 13.0, 10.0, 12.0),
            bar(0.0, 0.0, 0.0, 12.5)
        )

        assertEquals(listOf(0, 1), candles.drawableIndices())
        assertEquals(1, candles.lastRangedIndex())
    }

    @Test
    fun testAllBarsZeroLeavesNothingToPlot() {
        val candles = listOf(bar(0.0, 0.0, 0.0, 12.0), bar(0.0, 0.0, 0.0, 12.4))

        assertEquals(emptyList<Int>(), candles.drawableIndices())
        assertEquals(-1, candles.lastRangedIndex())
    }

    @Test
    fun testMapperKeepsNullPricesAsNonDrawable() {
        val dto = PriceHistoryResponseDto(
            symbol = "SYS",
            range = "1M",
            bars = listOf(
                PriceBarDto(date = "2026-12-03", open = 117.0, high = 119.49, low = 116.0, close = 118.84, volume = 1L),
                PriceBarDto(date = "2026-12-04", open = null, high = null, low = null, close = 117.99, volume = 1L)
            )
        )

        val candles = StocksDtoMapper.mapPriceHistoryToCandles(dto)

        assertEquals(2, candles.size)
        assertEquals(listOf(0), candles.drawableIndices())
    }
}
