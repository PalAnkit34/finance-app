package com.finfree.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * SplitExpenseEntity — Parent record for a split expense.
 *
 * Created when a user chooses to split an expense with friends.
 * Links to the original expense via [expenseId].
 */
@Entity(tableName = "split_expenses")
data class SplitExpenseEntity(
    @PrimaryKey val id: String,
    /** ID of the original expense in the expenses table */
    val expenseId: String,
    /** Firebase UID of the user who created the split */
    val creatorId: String,
    /** Creator's display name for notifications */
    val creatorName: String = "",
    /** Total amount being split */
    val totalAmount: Int,
    /** Category of the expense */
    val category: String,
    /** Optional note */
    val note: String = "",
    /** "equal" or "custom" */
    val splitType: String = "equal",
    /** Number of participants (including creator) */
    val participantCount: Int = 2,
    /** Overall status: "active", "settled", "cancelled" */
    val status: String = "active",
    val createdAt: String,
    val isSynced: Boolean = false
)

/**
 * SplitParticipantEntity — Each participant's share in a split expense.
 *
 * Status flow:
 * pending → accepted → settled
 *         → rejected
 */
@Entity(tableName = "split_participants")
data class SplitParticipantEntity(
    @PrimaryKey val id: String,
    /** FK to split_expenses.id */
    val splitExpenseId: String,
    /** Participant's phone number (for matching & notifications) */
    val phone: String,
    /** Display name from contacts */
    val name: String,
    /** Firebase UID if registered on FinFree (empty = not registered) */
    val userId: String = "",
    /** This participant's share amount */
    val amount: Int,
    /** "pending" | "accepted" | "rejected" | "settled" */
    val status: String = "pending",
    /** Is this the creator/payer? */
    val isPayer: Boolean = false,
    val isSynced: Boolean = false
)
