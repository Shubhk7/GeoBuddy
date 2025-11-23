package com.geobuddy.geobuddy.data

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Minimal Firebase Realtime Database REST client for GeoBuddy.
 * Uses endpoints:
 *   PUT https://<baseUrl>/buses/{busId}.json
 *   GET https://<baseUrl>/buses.json
 */
class FirebaseRepository(
    private val baseUrl: String,
    private val authToken: String? = null
) {
    private val client = OkHttpClient.Builder()
        .callTimeout(10, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder().build()
    private val payloadAdapter = moshi.adapter(BusLocationPayload::class.java)

    suspend fun setBusLocation(busId: String, lat: Double, lng: Double) {
        val url = "$baseUrl/buses/${escape(busId)}.json${authQuery()}"
        val payload = BusLocationPayload(latitude = lat, longitude = lng, updatedAt = System.currentTimeMillis())
        val json = payloadAdapter.toJson(payload)
        val body = json.toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())
        val request = Request.Builder().url(url).put(body).build()

        withContext(Dispatchers.IO) {
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) throw IOException("Upload failed: ${resp.code}")
            }
        }
    }

    suspend fun fetchAllBuses(): Map<String, BusLocationPayload> {
        val url = "$baseUrl/buses.json${authQuery()}"
        val request = Request.Builder().url(url).get().build()
        return withContext(Dispatchers.IO) {
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) throw IOException("Fetch failed: ${resp.code}")
                val body = resp.body?.string().orEmpty()
                val type = Types.newParameterizedType(Map::class.java, String::class.java, BusLocationPayload::class.java)
                val adapter = moshi.adapter<Map<String, BusLocationPayload>>(type)
                adapter.fromJson(body) ?: emptyMap()
            }
        }
    }

    private fun authQuery(): String = if (!authToken.isNullOrBlank()) "?auth=$authToken" else ""
    private fun escape(s: String) = s.replace("/", "_")

    @JsonClass(generateAdapter = true)
    data class BusLocationPayload(
        val lat: Double,
        val lng: Double,
        val updatedAt: String
    )

//    @JsonClass(generateAdapter = true)
//    data class BusLocationPayload(
//        val latitude: Double = 0.0,
//        val longitude: Double = 0.0,
//        val updatedAt: Long = 0L
//    )
}
