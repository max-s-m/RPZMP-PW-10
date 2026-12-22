package com.example.pw10.data.model

import com.google.gson.annotations.SerializedName

/**
 * Складна вкладена JSON-модель для парсингу через Gson.
 */
data class StationSummaryResponse(
    @SerializedName("station_id") val stationId: Int,
    @SerializedName("station_name") val stationName: String,
    @SerializedName("transformer") val transformer: TransformerMetaDto,
    @SerializedName("total_load_mw") val totalLoadMw: Double
)

data class TransformerMetaDto(
    @SerializedName("model") val model: String,
    @SerializedName("oil_temp_c") val oilTempC: Int
)

data class FeederTelemetryDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("power_mw") val powerMw: Double,
    @SerializedName("voltage_kv") val voltageKv: Double,
    @SerializedName("status") val status: String
)