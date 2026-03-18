package com.finfree.app.data.location

import android.util.Log
import io.ktor.client.*
import io.ktor.client.engine.android.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import org.json.JSONObject

/**
 * OlaMapsApiService — Calls Ola Krutrim Maps reverse geocoding REST API.
 *
 * Converts GPS coordinates (lat, lng) into a human-readable place name.
 * Uses the API key for authentication.
 */
object OlaMapsApiService {

    private const val TAG = "OlaMapsApi"

    private val client = HttpClient(Android) {
        engine {
            connectTimeout = 10_000
            socketTimeout = 10_000
        }
    }

    /**
     * Reverse geocode latitude/longitude to a place name.
     *
     * @return ReverseGeocodeResult with formatted address and components, or null on failure.
     */
    suspend fun reverseGeocode(lat: Double, lng: Double): ReverseGeocodeResult? {
        return try {
            val url = "${OlaMapsConfig.BASE_URL}${OlaMapsConfig.REVERSE_GEOCODE_ENDPOINT}" +
                    "?latlng=$lat,$lng&api_key=${OlaMapsConfig.API_KEY}"

            Log.d(TAG, "Reverse geocoding: $lat, $lng")
            val response: HttpResponse = client.get(url)
            val body = response.bodyAsText()

            Log.d(TAG, "Response: ${body.take(500)}")
            parseResponse(body)
        } catch (e: Exception) {
            Log.e(TAG, "Reverse geocode failed", e)
            null
        }
    }

    private fun parseResponse(body: String): ReverseGeocodeResult? {
        return try {
            val json = JSONObject(body)
            val status = json.optString("status", "")

            if (status != "ok") {
                Log.w(TAG, "API returned status: $status")
                return null
            }

            val results = json.optJSONArray("results")
            if (results == null || results.length() == 0) return null

            val firstResult = results.getJSONObject(0)
            val formattedAddress = firstResult.optString("formatted_address", "")

            // Extract address components
            var locality = ""
            var subLocality = ""
            var city = ""
            var state = ""
            var country = ""
            var postalCode = ""

            val components = firstResult.optJSONArray("address_components")
            if (components != null) {
                for (i in 0 until components.length()) {
                    val comp = components.getJSONObject(i)
                    val types = comp.optJSONArray("types")
                    val longName = comp.optString("long_name", "")

                    if (types != null) {
                        for (j in 0 until types.length()) {
                            when (types.getString(j)) {
                                "sublocality", "sublocality_level_1" -> subLocality = longName
                                "locality" -> locality = longName
                                "administrative_area_level_2" -> city = longName
                                "administrative_area_level_1" -> state = longName
                                "country" -> country = longName
                                "postal_code" -> postalCode = longName
                            }
                        }
                    }
                }
            }

            // Build short name: "SubLocality, City" or "Locality, City"
            val shortName = listOf(subLocality, locality, city)
                .filter { it.isNotBlank() }
                .distinct()
                .take(2)
                .joinToString(", ")

            ReverseGeocodeResult(
                formattedAddress = formattedAddress,
                shortName = shortName.ifBlank { formattedAddress.take(40) },
                locality = locality,
                subLocality = subLocality,
                city = city,
                state = state,
                country = country,
                postalCode = postalCode
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse response", e)
            null
        }
    }
}

/**
 * Reverse geocoding result from Ola Maps API.
 */
data class ReverseGeocodeResult(
    val formattedAddress: String,
    val shortName: String,
    val locality: String,
    val subLocality: String,
    val city: String,
    val state: String,
    val country: String,
    val postalCode: String
)
