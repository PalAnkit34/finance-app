package com.finfree.app.presentation.screens.news

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.remote.NewsApiService
import com.finfree.app.data.remote.NewsArticle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NewsCategory(
    val label: String,
    val apiValue: String?  // null = all categories
)

@HiltViewModel
class NewsViewModel @Inject constructor() : ViewModel() {

    val categories = listOf(
        NewsCategory("All", null),
        NewsCategory("Business", "business"),
        NewsCategory("Technology", "technology"),
        NewsCategory("Health", "health"),
        NewsCategory("Science", "science"),
        NewsCategory("Sports", "sports"),
        NewsCategory("Entertainment", "entertainment")
    )

    var articles by mutableStateOf<List<NewsArticle>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    var selectedCategoryIndex by mutableStateOf(0)
        private set

    var isRefreshing by mutableStateOf(false)
        private set

    init {
        loadNews()
    }

    fun selectCategory(index: Int) {
        if (index == selectedCategoryIndex) return
        selectedCategoryIndex = index
        loadNews()
    }

    fun refresh() {
        isRefreshing = true
        loadNews()
    }

    private fun loadNews() {
        viewModelScope.launch {
            if (!isRefreshing) isLoading = true
            error = null

            val category = categories[selectedCategoryIndex].apiValue

            NewsApiService.fetchTopHeadlines(category = category)
                .onSuccess { response ->
                    articles = response.articles
                    error = null
                }
                .onFailure { e ->
                    error = e.message ?: "Failed to load news"
                }

            isLoading = false
            isRefreshing = false
        }
    }
}
