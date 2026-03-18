package com.finfree.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val amount: Int,
    val category: String,
    val note: String,
    val date: String,
    val paymentMethod: String = "UPI",
    val source: String = "manual",
    val type: String = "expense",  // "expense" or "income"
    val createdAt: String,
    val isSynced: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String? = null
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val category: String,
    val emoji: String = "📦",
    val color: String = "#10B981",
    val amount: Int,
    val month: String,              // "2026-03" for monthly budgets
    val startDate: String = "",     // "yyyy-MM-dd" for custom period
    val endDate: String = "",       // "yyyy-MM-dd" for custom period
    val isCustomPeriod: Boolean = false,
    val isSynced: Boolean = false
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val icon: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val targetDate: String?,
    val deadlineMillis: Long = System.currentTimeMillis() + 31536000000L, // 1 year default
    val categoryId: String = "general",
    val status: String = "active",
    val turboMode: Boolean = false,
    val isSynced: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bills")
data class BillEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val emoji: String,
    val amount: Int,
    val dueDate: String,
    val isRecurring: Boolean,
    val isPaid: Boolean = false,
    val isSynced: Boolean = false
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val moduleId: String,
    val userId: String,
    val completed: Boolean = false,
    val quizScore: Int = 0,
    val xpEarned: Int = 0,
    val completedAt: String? = null,
    val isSynced: Boolean = false
)

/**
 * Stores each individual bank transaction parsed from SMS/notification.
 *
 * @property id Unique transaction ID (UUID).
 * @property amount Transaction amount in INR.
 * @property type "EXPENSE" or "INCOME".
 * @property bankName The bank this transaction belongs to (e.g., "HDFC Bank Limited").
 * @property rawMessage Original SMS text for debugging/review.
 * @property availableBalance Balance mentioned in the SMS, if any.
 * @property date Formatted date string: "dd MMM yyyy" (e.g., "01 Mar 2026").
 * @property time Formatted time string: "hh:mm a" (e.g., "10:30 PM").
 * @property createdAt ISO format timestamp: "2026-03-01T22:00:00".
 * @property source Always "sms_auto" for auto-captured transactions.
 */
@Entity(tableName = "bank_transactions")
data class BankTransactionEntity(
    @PrimaryKey val id: String,
    val amount: Double,
    val type: String,                   // "EXPENSE" or "INCOME"
    val bankName: String,
    val rawMessage: String,
    val availableBalance: Double? = null,
    val date: String,                   // "01 Mar 2026"
    val time: String = "",              // "10:30 PM"
    val createdAt: String,              // ISO: "2026-03-01T22:00:00"
    val source: String = "sms_auto"
)

/**
 * Stores the running balance and income/expense totals for a specific bank.
 * Updated atomically when a new transaction is processed.
 *
 * @property bankName Primary key — one balance entry per bank.
 * @property balance Current running balance.
 * @property totalIncome Cumulative income from all transactions.
 * @property totalExpense Cumulative expense from all transactions.
 * @property lastUpdated Epoch milliseconds of the last update.
 */
@Entity(tableName = "bank_balances")
data class BankBalanceEntity(
    @PrimaryKey val bankName: String,
    val balance: Double,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val lastUpdated: Long = System.currentTimeMillis()
)

// ==================== SHARED BUDGET ====================

/**
 * A shared budget between 2+ people.
 * - [ownerUserId]: Firebase UID of the creator
 * - [ownerPhone]: Phone number of the creator (for matching)
 */
@Entity(tableName = "shared_budgets")
data class SharedBudgetEntity(
    @PrimaryKey val id: String,
    val name: String,               // "Home Budget"
    val totalBudget: Int,           // 60000
    val month: String,              // "2026-03"
    val ownerUserId: String,        // Firebase UID
    val ownerPhone: String = "",    // "+919876543210"
    val createdAt: String
)

/**
 * A member in a shared budget.
 * - [status]: "owner" | "accepted" | "pending" | "rejected"
 * - [phone]: Used to match contacts and send invites
 * - [userId]: Firebase UID (filled after the invitee accepts)
 */
@Entity(tableName = "shared_members")
data class SharedMemberEntity(
    @PrimaryKey val id: String,
    val budgetId: String,
    val name: String,               // "Priya"
    val phone: String,              // "+919876543210"
    val userId: String = "",        // Firebase UID (if registered)
    val status: String = "pending", // owner | accepted | pending | rejected
    val isOwner: Boolean = false
)

/**
 * An expense logged against a shared budget by a specific member.
 */
@Entity(tableName = "shared_expenses")
data class SharedExpenseEntity(
    @PrimaryKey val id: String,
    val budgetId: String,
    val memberId: String,
    val memberName: String,         // denormalized for display
    val category: String,           // "Groceries"
    val amount: Int,
    val note: String = "",
    val date: String,               // "2026-03-02"
    val createdAt: String
)

/**
 * A spending category within a shared budget, with a limit.
 */
@Entity(tableName = "shared_categories")
data class SharedCategoryEntity(
    @PrimaryKey val id: String,
    val budgetId: String,
    val emoji: String,              // "🍽️"
    val name: String,               // "Groceries"
    val limitAmount: Int            // 8000
)

// ==================== DEBT TRACKING ====================

/**
 * A debt entry for tracking loans, credit cards, and money owed.
 *
 * @property type "owe" (you owe someone) or "owed" (someone owes you)
 * @property dueDate Next payment due date in "yyyy-MM-dd" format
 */
@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val emoji: String = "💳",
    val name: String,               // "Credit Card", "Education Loan"
    val personName: String = "",    // Person associated
    val totalAmount: Int,           // Total debt amount
    val paidAmount: Int = 0,        // Amount paid so far
    val interestRate: Double = 0.0, // APR %
    val emi: Int = 0,               // Monthly EMI
    val dueDate: String = "",       // "2026-03-05"
    val type: String = "owe",       // "owe" or "owed"
    val status: String = "active",  // "active", "paid"
    val createdAt: String,
    val isSynced: Boolean = false
)

// ==================== USER ACCOUNTS ====================

/**
 * A user's financial account (Bank, Wallet, Cash, etc.) setup by the user.
 */
@Entity(tableName = "user_accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val userId: String = "current_user",
    val name: String,               // "HDFC Personal"
    val type: String,               // "Bank", "Cash", "UPI", "Wallet", "Credit Card", Custom string
    val balance: Double,            // Current balance
    val icon: String,               // Emoji or icon identifier
    val color: String,              // Hex color string like "#FF4CAF50"
    val autoTracking: Boolean = false,
    val senderIds: String = "",     // Comma-separated sender IDs (e.g., AD-SBIBNK,VK-SBIBNK)
    val extraDetails: String = "{}",// JSON map of extra properties (Credit Limit, UPI ID, etc)
    val createdAt: String,
    val isSynced: Boolean = false,
    /** Last 4 digits of bank account number — used for SMS account matching (Level 4). */
    val accountLastFour: String = ""   // e.g. "2883" for account ending in 2883
)
