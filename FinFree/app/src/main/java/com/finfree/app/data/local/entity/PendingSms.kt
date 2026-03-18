package com.finfree.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * PendingSms — Room entity for SMS messages that couldn't be auto-parsed.
 *
 * These are SMS messages that:
 * - Passed the financial keyword filter
 * - Matched a tracked account
 * - But failed regex parsing (BankSmsParser returned null)
 *
 * Use cases:
 * - Queue for future AI-based parsing (Firebase Gemini)
 * - Manual review by user
 * - Pattern learning for new SMS formats
 */
@Entity(tableName = "pending_sms")
data class PendingSms(
    @PrimaryKey val id: String,
    /** SMS sender address (e.g., "VM-HDFCBK" or "+919999999") */
    val senderId: String,
    /** Full SMS message body */
    val messageBody: String,
    /** Epoch millis when SMS was received */
    val receivedAt: Long,
    /** Amount extracted by regex (if partial parse succeeded) */
    val parsedAmount: Double? = null,
    /** Transaction type hint from keywords */
    val parsedIsDebit: Boolean? = null,
    /** Matched account name, if any */
    val matchedAccountName: String? = null,
    /** Processing status */
    val status: String = "PENDING" // PENDING, APPROVED, REJECTED, AUTO_PROCESSED
)
