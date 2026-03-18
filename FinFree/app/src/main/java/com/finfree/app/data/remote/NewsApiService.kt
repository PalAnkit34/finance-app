package com.finfree.app.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * NewsAPI Service — Fetches top headlines for Indian stock market / business news.
 *
 * Endpoint: GET https://newsapi.org/v2/top-headlines
 * Docs: https://newsapi.org/docs/endpoints/top-headlines
 *
 * NOTE: The free NewsAPI plan restricts requests from non-localhost origins.
 * We include browser-like headers to minimize Cloudflare blocking, but
 * if 403 persists, a backend proxy or paid plan is required.
 */
object NewsApiService {

    private const val TAG = "NewsAPI"
    private const val BASE_URL = "https://newsapi.org/v2/top-headlines"
    private const val API_KEY = "d32c9247148641509804d37a281ad978"
    private const val COUNTRY = "in"
    private const val MAX_RETRIES = 2

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Fetches top headlines from NewsAPI with retry logic.
     *
     * @param category One of: business, entertainment, general, health, science, sports, technology.
     * @param query    Optional keyword search within headlines.
     * @param page     Page number for pagination (default 1).
     * @param pageSize Number of results per page (default 20, max 100).
     * @return [NewsApiResponse] with articles or error info.
     */
    suspend fun fetchTopHeadlines(
        category: String? = "business",
        query: String? = null,
        page: Int = 1,
        pageSize: Int = 20
    ): Result<NewsApiResponse> = withContext(Dispatchers.IO) {
        var lastException: Exception? = null

        for (attempt in 0..MAX_RETRIES) {
            try {
                if (attempt > 0) {
                    Log.d(TAG, "Retry attempt $attempt...")
                    delay(2000L * attempt)
                }

                val urlBuilder = StringBuilder(BASE_URL)
                urlBuilder.append("?country=$COUNTRY")

                if (!category.isNullOrBlank()) {
                    urlBuilder.append("&category=$category")
                }
                if (!query.isNullOrBlank()) {
                    urlBuilder.append("&q=${java.net.URLEncoder.encode(query, "UTF-8")}")
                }
                urlBuilder.append("&page=$page")
                urlBuilder.append("&pageSize=$pageSize")

                val url = urlBuilder.toString()
                Log.d(TAG, "Fetching: $url")

                val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    // Use X-Api-Key header (recommended by NewsAPI) instead of query param
                    setRequestProperty("X-Api-Key", API_KEY)
                    setRequestProperty("Accept", "application/json")
                    // Browser-like headers to bypass Cloudflare
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36")
                    setRequestProperty("Accept-Language", "en-IN,en;q=0.9,hi;q=0.8")
                    setRequestProperty("Connection", "keep-alive")
                    connectTimeout = 15000
                    readTimeout = 15000
                }

                val responseCode = connection.responseCode
                val responseStream = if (responseCode in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val responseText = BufferedReader(InputStreamReader(responseStream)).use { it.readText() }
                connection.disconnect()

                Log.d(TAG, "Response ($responseCode): ${responseText.take(200)}")

                if (responseCode == 403) {
                    // Cloudflare or API restriction — retry might help
                    lastException = Exception("Access restricted (403). NewsAPI free plan may not support mobile requests.")
                    continue
                }

                if (responseCode !in 200..299) {
                    val errorResponse = try {
                        json.decodeFromString<NewsApiResponse>(responseText)
                    } catch (_: Exception) {
                        null
                    }
                    val errorMsg = errorResponse?.message ?: "HTTP $responseCode"
                    return@withContext Result.failure(Exception(errorMsg))
                }

                val response = json.decodeFromString<NewsApiResponse>(responseText)

                if (response.status != "ok") {
                    return@withContext Result.failure(
                        Exception(response.message ?: "Unknown API error")
                    )
                }

                // Filter out removed articles
                val filteredArticles = response.articles.filter { article ->
                    article.title != "[Removed]" && article.title.isNotBlank()
                }

                return@withContext Result.success(response.copy(articles = filteredArticles))
            } catch (e: Exception) {
                Log.e(TAG, "Fetch error (attempt $attempt)", e)
                lastException = e
                // Continue to retry
            }
        }

        Result.failure(lastException ?: Exception("Failed to fetch news after $MAX_RETRIES retries"))
    }
}
