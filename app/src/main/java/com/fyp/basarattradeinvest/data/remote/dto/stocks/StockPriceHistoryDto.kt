package com.fyp.basarattradeinvest.data.remote.dto.stocks

import com.google.gson.annotations.SerializedName

data class PriceHistoryResponseDto(
    @SerializedName("symbol") val symbol: String? = null,
    @SerializedName("range") val range: String? = null,
    @SerializedName("bars") val bars: List<PriceBarDto>? = null
)

data class PriceBarDto(
    @SerializedName("date") val date: String? = null,
    // Nullable so an absent or null field cannot land on a non-null default: Gson bypasses Kotlin
    // defaults for explicit nulls, which would throw on unbox at the chart boundary.
    @SerializedName("open") val open: Double? = null,
    @SerializedName("high") val high: Double? = null,
    @SerializedName("low") val low: Double? = null,
    @SerializedName("close") val close: Double? = null,
    @SerializedName("volume") val volume: Long = 0L
)
