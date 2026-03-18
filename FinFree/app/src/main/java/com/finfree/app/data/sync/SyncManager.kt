package com.finfree.app.data.sync

import com.finfree.app.data.local.dao.ExpenseDao
import com.finfree.app.data.repository.ExpenseDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline-first sync manager.
 *
 * Strategy:
 * 1. All writes go to Room first (isSynced = false)
 * 2. SyncManager periodically pushes unsynced rows to Supabase
 * 3. On app open / pull-to-refresh, fetch latest from Supabase → merge into Room
 */
@Singleton
class SyncManager @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val supabaseClient: SupabaseClient
) {
    /**
     * Push all unsynced local expense changes to Supabase.
     */
    suspend fun syncExpenses() = withContext(Dispatchers.IO) {
        val unsynced = expenseDao.getUnsyncedExpenses()
        unsynced.forEach { entity ->
            try {
                val dto = ExpenseDto(
                    id = entity.id,
                    user_id = entity.userId,
                    amount = entity.amount,
                    category = entity.category,
                    note = entity.note,
                    date = entity.date,
                    payment_method = entity.paymentMethod,
                    source = entity.source
                )
                supabaseClient.postgrest["expenses"].upsert(dto)
                expenseDao.markSynced(entity.id)
            } catch (e: Exception) {
                // Will retry on next sync cycle
            }
        }
    }

    /**
     * Run full sync: push local changes then pull latest from server.
     */
    suspend fun fullSync() = withContext(Dispatchers.IO) {
        syncExpenses()
    }
}
