package com.finfree.app.data.worker

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.finfree.app.data.auth.FirebaseAuthHelper
import com.finfree.app.data.repository.RecurringSubscriptionRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class UpcomingBillWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val subscriptionRepository: RecurringSubscriptionRepository,
    private val authHelper: FirebaseAuthHelper
) : CoroutineWorker(context, workerParams) {

    companion object {
        const val WORK_NAME = "UpcomingBillWorker"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val userId = authHelper.currentUser?.uid ?: return@withContext Result.success()
            
            val nowMillis = System.currentTimeMillis()
            val startMillis = nowMillis
            val endMillis = nowMillis + (24L * 60 * 60 * 1000) // Next 24 hours
            
            // 1. Get bills due in the next 24 hours
            val upcomingBills = subscriptionRepository.getUpcomingPendingBills(startMillis, endMillis)
            if (upcomingBills.isEmpty()) {
                return@withContext Result.success()
            }

            // 2. Scan SMS Inbox for last 48 hours for payments
            val twoDaysAgo = nowMillis - (48L * 60 * 60 * 1000)
            val smsList = getRecentSms(context, twoDaysAgo)

            // 3. Match bills against recent SMS
            for (bill in upcomingBills) {
                val billAmountStr = bill.amount.toString()
                
                val matchedSms = smsList.find { smsBody ->
                    // Basic heuristic: check if amount and name exist in the same SMS
                    val hasAmount = smsBody.contains(billAmountStr)
                    val hasName = smsBody.contains(bill.name, ignoreCase = true)
                    
                    val isDebit = smsBody.contains("debited", ignoreCase = true) || 
                                  smsBody.contains("spent", ignoreCase = true) || 
                                  smsBody.contains("paid", ignoreCase = true)
                                  
                    hasAmount && isDebit && (hasName || bill.name.length < 3)
                }

                if (matchedSms != null) {
                    // It was already paid! Mark it paid to avoid duplicate notification.
                    subscriptionRepository.markAsPaid(bill.id, nowMillis)
                    Log.d("UpcomingBillWorker", "Pre-check found payment for ${bill.name}. Marked as paid.")
                } else {
                    // Notification Logic would go here:
                    // LocalNotificationHelper.showNotification("Bill Reminder", "${bill.name} is due today!")
                }
            }

            Result.success()
        } catch (e: Exception) {
            Log.e("UpcomingBillWorker", "Error executing worker", e)
            Result.retry()
        }
    }
    
    // Safely queries SMS inbox if permission is granted
    private fun getRecentSms(context: Context, minTimeMillis: Long): List<String> {
        val result = mutableListOf<String>()
        try {
            val uri = Uri.parse("content://sms/inbox")
            val projection = arrayOf("body", "date")
            val selection = "date >= ?"
            val selectionArgs = arrayOf(minTimeMillis.toString())
            
            context.contentResolver.query(uri, projection, selection, selectionArgs, "date DESC")?.use { cursor ->
                val bodyIndex = cursor.getColumnIndex("body")
                while (cursor.moveToNext()) {
                    if (bodyIndex >= 0) {
                        result.add(cursor.getString(bodyIndex))
                    }
                }
            }
        } catch (e: SecurityException) {
            Log.w("UpcomingBillWorker", "Missing READ_SMS permission, cannot perform pre-check.")
        } catch (e: Exception) {
            Log.e("UpcomingBillWorker", "Error querying SMS", e)
        }
        return result
    }
}
