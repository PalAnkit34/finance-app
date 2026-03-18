package com.finfree.app.data.repository

import com.finfree.app.domain.model.Expense
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class ExpenseDto(
    val id: String? = null,
    val user_id: String = "",
    val amount: Int = 0,
    val category: String = "",
    val note: String = "",
    val date: String = "",
    val payment_method: String = "UPI",
    val source: String = "manual",
    val created_at: String? = null
)

@Singleton
class ExpenseRepository @Inject constructor(
    private val supabaseClient: SupabaseClient
) {
    suspend fun getExpenses(userId: String): List<ExpenseDto> {
        return supabaseClient.postgrest["expenses"]
            .select {
                filter {
                    eq("user_id", userId)
                }
            }
            .decodeList<ExpenseDto>()
    }

    suspend fun addExpense(expense: ExpenseDto): ExpenseDto {
        return supabaseClient.postgrest["expenses"]
            .insert(expense)
            .decodeSingle<ExpenseDto>()
    }

    suspend fun updateExpense(expense: ExpenseDto) {
        supabaseClient.postgrest["expenses"]
            .update(expense) {
                filter {
                    eq("id", expense.id ?: "")
                }
            }
    }

    suspend fun deleteExpense(id: String) {
        supabaseClient.postgrest["expenses"]
            .delete {
                filter {
                    eq("id", id)
                }
            }
    }
}
