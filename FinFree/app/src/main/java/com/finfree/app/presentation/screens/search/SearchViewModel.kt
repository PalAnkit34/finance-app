package com.finfree.app.presentation.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finfree.app.data.local.dao.ExpenseDao
import com.finfree.app.data.local.entity.ExpenseEntity
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val expenseDao: ExpenseDao
) : ViewModel() {

    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val results: StateFlow<List<ExpenseEntity>> = _query
        .debounce(300L)
        .flatMapLatest { q ->
            if (userId.isEmpty()) flowOf(emptyList())
            else expenseDao.getExpenses(userId).map { all ->
                if (q.isBlank()) all.take(20)          // show recent 20 when no query
                else all.filter { tx ->
                    tx.category.contains(q, ignoreCase = true) ||
                    tx.note.orEmpty().contains(q, ignoreCase = true) ||
                    tx.amount.toString().contains(q) ||
                    tx.paymentMethod.orEmpty().contains(q, ignoreCase = true)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setQuery(q: String) { _query.value = q }
}
