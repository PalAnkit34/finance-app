package com.finfree.app.data.repository

import com.finfree.app.data.local.dao.RecurringSubscriptionDao
import com.finfree.app.data.local.entity.RecurringSubscriptionEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecurringSubscriptionRepository @Inject constructor(
    private val subscriptionDao: RecurringSubscriptionDao
) {
    fun getAllSubscriptions(userId: String): Flow<List<RecurringSubscriptionEntity>> {
        return subscriptionDao.getAllSubscriptions(userId)
    }

    fun getDigitalSubscriptions(userId: String): Flow<List<RecurringSubscriptionEntity>> {
        return subscriptionDao.getDigitalSubscriptions(userId)
    }

    fun getEssentialBills(userId: String): Flow<List<RecurringSubscriptionEntity>> {
        return subscriptionDao.getEssentialBills(userId)
    }

    suspend fun getUpcomingPendingBills(startMillis: Long, endMillis: Long): List<RecurringSubscriptionEntity> {
        return subscriptionDao.getUpcomingPendingBills(startMillis, endMillis)
    }

    suspend fun getSubscriptionById(id: String): RecurringSubscriptionEntity? {
        return subscriptionDao.getSubscriptionById(id)
    }

    suspend fun insertOrUpdateSubscription(subscription: RecurringSubscriptionEntity) {
        subscriptionDao.insertSubscription(subscription)
    }

    suspend fun markAsPaid(id: String, paymentTimeMillis: Long) {
        val sub = subscriptionDao.getSubscriptionById(id)
        if (sub != null) {
            subscriptionDao.insertSubscription(sub.copy(status = "paid", lastPaidDateMillis = paymentTimeMillis))
        }
    }

    suspend fun deleteSubscription(id: String) {
        subscriptionDao.deleteSubscription(id)
    }

    /**
     * Creates a new recurring subscription entry from a UPI AutoPay mandate SMS.
     * Called by SmsBroadcastReceiver when a MANDATE-type SMS is detected.
     *
     * @param name Display name e.g. "AutoPay: google clo"
     * @param amount Mandate amount in INR
     * @param note Human-readable note extracted from the SMS
     * @param userId Current user ID
     */
    suspend fun addMandateEntry(
        name: String,
        amount: Int,
        note: String,
        userId: String
    ) {
        val now = System.currentTimeMillis()
        val entity = RecurringSubscriptionEntity(
            id = java.util.UUID.randomUUID().toString(),
            userId = userId,
            name = name,
            amount = amount,
            type = "essential",          // treat mandates as essential bills
            dueDateMillis = now,          // due immediately / already triggered
            isAutoPayEnabled = true,      // it IS an auto-pay by definition
            status = "pending",
            payeeVpa = "",
            transactionNote = note,
            lastPaidDateMillis = null,
            createdAtMillis = now
        )
        subscriptionDao.insertSubscription(entity)
    }
}
