package com.finfree.app.domain.model

import java.time.LocalDate
import java.time.LocalDateTime

data class Expense(
    val id: String = "",
    val userId: String = "",
    val amount: Int = 0,
    val category: String = "",
    val note: String = "",
    val date: LocalDate = LocalDate.now(),
    val paymentMethod: String = "UPI",
    val source: String = "manual", // manual | sms_auto
    val createdAt: LocalDateTime = LocalDateTime.now()
)

data class Budget(
    val id: String = "",
    val userId: String = "",
    val category: String = "",
    val amount: Int = 0,
    val month: String = "" // "2026-02"
)

data class Goal(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val icon: String = "🎯",
    val targetAmount: Int = 0,
    val currentAmount: Int = 0,
    val targetDate: LocalDate? = null,
    val status: String = "active", // active | achieved | paused
    val turboMode: Boolean = false
)

data class GoalContribution(
    val id: String = "",
    val goalId: String = "",
    val amount: Int = 0,
    val source: String = "savings",
    val createdAt: LocalDateTime = LocalDateTime.now()
)

data class UserProfile(
    val id: String = "",
    val firebaseUid: String = "",
    val name: String = "",
    val language: String = "English",
    val incomeRange: String = "",
    val onboardingCompleted: Boolean = false
)

data class HealthScore(
    val score: Int = 0,
    val grade: String = "C",
    val budgetAdherence: Int = 0,
    val savingsRate: Int = 0,
    val goalProgress: Int = 0,
    val expenseConsistency: Int = 0,
    val learningProgress: Int = 0
)

data class RecurringSubscription(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val amount: Int = 0,
    val type: String = "digital", // digital | essential
    val dueDate: LocalDate = LocalDate.now(),
    val isAutoPayEnabled: Boolean = false,
    val status: String = "pending", // pending | paid
    val payeeVpa: String = "", // UPI VPA for intent
    val transactionNote: String = "",
    val lastPaidDate: LocalDate? = null,
    val createdAt: LocalDateTime = LocalDateTime.now()
)
