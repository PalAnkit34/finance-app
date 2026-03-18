package com.finfree.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recurring_subscriptions")
data class RecurringSubscriptionEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val name: String,
    val amount: Int,
    val type: String, // digital | essential
    val dueDateMillis: Long,
    val isAutoPayEnabled: Boolean,
    val status: String, // pending | paid
    val payeeVpa: String,
    val transactionNote: String,
    val lastPaidDateMillis: Long?,
    val createdAtMillis: Long
)
