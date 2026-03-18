package com.finfree.app.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class NewsApiResponse(
    val status: String,
    val totalResults: Int = 0,
    val articles: List<NewsArticle> = emptyList(),
    val code: String? = null,
    val message: String? = null
)

@Serializable
data class NewsArticle(
    val source: NewsSource = NewsSource(),
    val author: String? = null,
    val title: String = "",
    val description: String? = null,
    val url: String = "",
    val urlToImage: String? = null,
    val publishedAt: String = "",
    val content: String? = null
)

@Serializable
data class NewsSource(
    val id: String? = null,
    val name: String = ""
)
