package com.example.pw10.data.remote

import com.example.pw10.data.model.FeederTelemetryDto
import com.example.pw10.data.model.StationSummaryResponse
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.io.IOException

interface SubstationApiService {
    @GET("api/substation/summary")
    suspend fun getStationSummary(): StationSummaryResponse

    @GET("api/substation/feeders")
    suspend fun getFeeders(): List<FeederTelemetryDto>
}

/**
 * OkHttp Interceptor, що повертає валідні JSON-відповіді для демонстрації Retrofit + Gson
 * та дозволяє моделювати збої мережі для перевірки логіки retry і кешу.
 */
class MockRestInterceptor : Interceptor {
    @Volatile var remainingFailuresToSimulate: Int = 0
    @Volatile var alwaysFail: Boolean = false

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (alwaysFail || remainingFailuresToSimulate > 0) {
            if (remainingFailuresToSimulate > 0) remainingFailuresToSimulate--
            throw IOException("Тимчасова помилка мережі (timeout)")
        }

        val json = when (request.url.encodedPath) {
            "/api/substation/summary" -> """
                {
                  "station_id": 17,
                  "station_name": "Підстанція АУ-17",
                  "transformer": { "model": "ТДТН-40000/110", "oil_temp_c": 58 },
                  "total_load_mw": 34.6
                }
            """.trimIndent()
            "/api/substation/feeders" -> """
                [
                  {"id": 1, "name": "Фідер 10 кВ Північ", "power_mw": 14.2, "voltage_kv": 10.3, "status": "OK"},
                  {"id": 2, "name": "Фідер 10 кВ Завод", "power_mw": 12.8, "voltage_kv": 10.1, "status": "HIGH"},
                  {"id": 3, "name": "Фідер 10 кВ Резерв", "power_mw": 7.6, "voltage_kv": 10.4, "status": "OK"}
                ]
            """.trimIndent()
            else -> "{}"
        }

        return Response.Builder()
            .code(200)
            .message("OK")
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .body(json.toResponseBody("application/json".toMediaType()))
            .build()
    }
}

object SubstationRetrofitClient {
    val mockInterceptor = MockRestInterceptor()

    private val client = OkHttpClient.Builder()
        .addInterceptor(mockInterceptor)
        .build()

    val api: SubstationApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://mock.substation17.local/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SubstationApiService::class.java)
    }
}