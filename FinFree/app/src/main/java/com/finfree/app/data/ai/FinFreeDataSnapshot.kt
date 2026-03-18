package com.finfree.app.data.ai

import android.content.Context
import android.util.Log
import com.finfree.app.data.local.AppDatabase
import com.finfree.app.data.local.entity.AccountEntity
import com.finfree.app.data.local.entity.ExpenseEntity
import com.finfree.app.data.local.entity.GoalEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * FinFreeDataSnapshot
 *
 * Reads all user financial data from Room DB and saves it as a structured
 * JSON file: `finfree_data.json` in app's internal files directory.
 *
 * This JSON is then injected as context into every Gemini AI request so
 * the AI can answer personalized questions like:
 *   "Mera is month ka total kharcha kitna hua?"
 *   "Which category mein maine sabse zyada spend kiya?"
 *   "Mere goals ka status kya hai?"
 */
object FinFreeDataSnapshot {

    private const val TAG = "FinFreeDataSnapshot"
    const val FILE_NAME = "finfree_data.json"

    // ─── BUILD + SAVE ────────────────────────────────────────────────────────

    /**
     * Snapshot all user data from Room and write to finfree_data.json.
     * Call this whenever data changes (on expense save, account update, etc).
     */
    suspend fun save(context: Context, userId: String) = withContext(Dispatchers.IO) {
        try {
            val db = AppDatabase.getInstance(context)
            val today = LocalDate.now()
            val monthStart = today.withDayOfMonth(1).format(DateTimeFormatter.ISO_DATE)
            val monthEnd = today.format(DateTimeFormatter.ISO_DATE)
            val currentMonth = today.format(DateTimeFormatter.ofPattern("yyyy-MM"))

            // ── Fetch data ──
            val allExpenses = db.expenseDao().getExpensesByDateRangeSync(userId, "2020-01-01", today.format(DateTimeFormatter.ISO_DATE))
            val monthExpenses = allExpenses.filter { it.date >= monthStart && it.date <= monthEnd && it.type == "expense" }
            val monthIncome   = allExpenses.filter { it.date >= monthStart && it.date <= monthEnd && it.type == "income" }
            val accounts      = db.accountDao().getAllAccounts(userId).first()
            val goals         = db.goalDao().getGoalsSync(userId)
            val budgets       = db.budgetDao().getBudgetsSync(userId, currentMonth)
            val upcomingBills = db.recurringSubscriptionDao().getAllSubscriptions(userId).first()

            // ── Build JSON ──
            val root = JSONObject()
            root.put("generated_at", System.currentTimeMillis())
            root.put("user_id", userId)
            root.put("currency", "INR")

            // Summary
            val totalMonthExpense = monthExpenses.sumOf { it.amount }
            val totalMonthIncome  = monthIncome.sumOf { it.amount }
            val savings = totalMonthIncome - totalMonthExpense
            root.put("this_month_summary", JSONObject().apply {
                put("month", currentMonth)
                put("total_expense", totalMonthExpense)
                put("total_income", totalMonthIncome)
                put("savings", savings)
                put("savings_rate_percent", if (totalMonthIncome > 0) (savings * 100 / totalMonthIncome) else 0)
                put("transaction_count", monthExpenses.size + monthIncome.size)
            })

            // Category breakdown
            val categoryMap = monthExpenses.groupBy { it.category }
                .mapValues { (_, list) -> list.sumOf { exp -> exp.amount } }
                .toList().sortedByDescending { it.second }
            val categoryBreakdown = JSONArray()
            for ((cat, amt) in categoryMap) {
                categoryBreakdown.put(JSONObject().apply {
                    put("category", cat)
                    put("amount", amt)
                    put("percent", if (totalMonthExpense > 0) (amt * 100 / totalMonthExpense) else 0)
                })
            }
            root.put("category_breakdown_this_month", categoryBreakdown)

            // Recent transactions (last 20)
            val recentTxs = JSONArray()
            allExpenses.sortedByDescending { it.date }.take(20).forEach { e ->
                recentTxs.put(JSONObject().apply {
                    put("date", e.date)
                    put("type", e.type)
                    put("category", e.category)
                    put("amount", e.amount)
                    put("note", e.note)
                    put("payment_method", e.paymentMethod)
                })
            }
            root.put("recent_transactions", recentTxs)

            // Goals
            val goalsArray = JSONArray()
            goals.forEach { g ->
                goalsArray.put(JSONObject().apply {
                    put("name", g.name)
                    put("icon", g.icon)
                    put("target_amount", g.targetAmount)
                    put("current_amount", g.currentAmount)
                    put("progress_percent", if (g.targetAmount > 0) (g.currentAmount / g.targetAmount * 100).toInt() else 0)
                    put("target_date", g.targetDate ?: "not set")
                    put("status", g.status)
                })
            }
            root.put("goals", goalsArray)

            // Accounts
            val accountsArray = JSONArray()
            for (a in accounts) {
                accountsArray.put(JSONObject().apply {
                    put("name", a.name)
                    put("type", a.type)
                    put("balance", a.balance)
                    put("icon", a.icon)
                    put("auto_tracking", a.autoTracking)
                })
            }
            root.put("accounts", accountsArray)

            // Total net worth (sum of all account balances)
            root.put("total_net_worth", accounts.sumOf { it.balance })

            // Budgets
            val budgetsArray = JSONArray()
            budgets.forEach { b ->
                budgetsArray.put(JSONObject().apply {
                    put("category", b.category)
                    put("budget_amount", b.amount)
                    put("month", b.month)
                })
            }
            root.put("budgets", budgetsArray)

            // Subscriptions / Upcoming Bills
            val billsArray = JSONArray()
            for (b in upcomingBills) {
                billsArray.put(JSONObject().apply {
                    put("name", b.name)
                    put("amount", b.amount)
                    put("due_date_millis", b.dueDateMillis)
                    put("status", b.status)
                })
            }
            root.put("upcoming_bills", billsArray)

            // Monthly trend (last 6 months)
            val trend = JSONArray()
            for (i in 5 downTo 0) {
                val monthDate = today.minusMonths(i.toLong())
                val mKey = monthDate.format(DateTimeFormatter.ofPattern("yyyy-MM"))
                val mStart = monthDate.withDayOfMonth(1).format(DateTimeFormatter.ISO_DATE)
                val mEnd = monthDate.withDayOfMonth(monthDate.lengthOfMonth()).format(DateTimeFormatter.ISO_DATE)
                val mExpense = allExpenses.filter { it.date >= mStart && it.date <= mEnd && it.type == "expense" }.sumOf { it.amount }
                val mIncome  = allExpenses.filter { it.date >= mStart && it.date <= mEnd && it.type == "income" }.sumOf { it.amount }
                trend.put(JSONObject().apply {
                    put("month", mKey)
                    put("expense", mExpense)
                    put("income", mIncome)
                    put("savings", mIncome - mExpense)
                })
            }
            root.put("monthly_trend_6months", trend)

            // Write to file
            val file = File(context.filesDir, FILE_NAME)
            file.writeText(root.toString(2))
            Log.d(TAG, "✅ Snapshot saved: ${file.absolutePath} (${file.length()} bytes)")

        } catch (e: Exception) {
            Log.e(TAG, "❌ Snapshot save failed", e)
        }
    }

    // ─── READ ────────────────────────────────────────────────────────────────

    /**
     * Read the saved JSON snapshot as a formatted string for AI context injection.
     * Returns null if no snapshot exists yet.
     */
    fun readAsString(context: Context): String? {
        return try {
            val file = File(context.filesDir, FILE_NAME)
            if (!file.exists()) {
                Log.w(TAG, "No snapshot found at ${file.absolutePath}")
                return null
            }
            file.readText()
        } catch (e: Exception) {
            Log.e(TAG, "Snapshot read failed", e)
            null
        }
    }

    /**
     * Get a compact, human-readable summary for AI context (instead of raw JSON).
     * This is more token-efficient when injecting into Gemini prompt.
     */
    fun readAsSummary(context: Context): String {
        return try {
            val file = File(context.filesDir, FILE_NAME)
            if (!file.exists()) return "No financial data available yet."

            val json = JSONObject(file.readText())
            val summary = json.optJSONObject("this_month_summary")
            val netWorth = json.optDouble("total_net_worth", 0.0)
            val goals = json.optJSONArray("goals")
            val categories = json.optJSONArray("category_breakdown_this_month")
            val trend = json.optJSONArray("monthly_trend_6months")
            val accounts = json.optJSONArray("accounts")
            val bills = json.optJSONArray("upcoming_bills")

            buildString {
                // Month summary
                if (summary != null) {
                    appendLine("=== THIS MONTH (${summary.optString("month")}) ===")
                    appendLine("• Total Expense: ₹${summary.optInt("total_expense")}")
                    appendLine("• Total Income: ₹${summary.optInt("total_income")}")
                    appendLine("• Savings: ₹${summary.optInt("savings")} (${summary.optInt("savings_rate_percent")}%)")
                    appendLine("• Transactions: ${summary.optInt("transaction_count")}")
                }

                // Net worth
                appendLine("\n=== NET WORTH ===")
                appendLine("• Total: ₹${netWorth.toLong()}")

                // Accounts
                if (accounts != null && accounts.length() > 0) {
                    appendLine("\n=== ACCOUNTS ===")
                    for (i in 0 until accounts.length()) {
                        val a = accounts.getJSONObject(i)
                        appendLine("• ${a.optString("name")} (${a.optString("type")}): ₹${a.optDouble("balance").toLong()}")
                    }
                }

                // Category breakdown
                if (categories != null && categories.length() > 0) {
                    appendLine("\n=== CATEGORY BREAKDOWN (THIS MONTH) ===")
                    for (i in 0 until minOf(8, categories.length())) {
                        val c = categories.getJSONObject(i)
                        appendLine("• ${c.optString("category")}: ₹${c.optInt("amount")} (${c.optInt("percent")}%)")
                    }
                }

                // Goals
                if (goals != null && goals.length() > 0) {
                    appendLine("\n=== SAVINGS GOALS ===")
                    for (i in 0 until goals.length()) {
                        val g = goals.getJSONObject(i)
                        appendLine("• ${g.optString("name")}: ₹${g.optDouble("current_amount").toLong()} / ₹${g.optDouble("target_amount").toLong()} (${g.optInt("progress_percent")}%)")
                    }
                }

                // Upcoming bills
                if (bills != null && bills.length() > 0) {
                    appendLine("\n=== UPCOMING BILLS ===")
                    for (i in 0 until bills.length()) {
                        val b = bills.getJSONObject(i)
                        appendLine("• ${b.optString("name")}: ₹${b.optDouble("amount").toLong()} (status: ${b.optString("status")})")
                    }
                }

                // 6-month trend
                if (trend != null && trend.length() > 0) {
                    appendLine("\n=== 6-MONTH TREND ===")
                    for (i in 0 until trend.length()) {
                        val t = trend.getJSONObject(i)
                        appendLine("• ${t.optString("month")}: Expense ₹${t.optInt("expense")} | Income ₹${t.optInt("income")} | Savings ₹${t.optInt("savings")}")
                    }
                }
            }.trim()

        } catch (e: Exception) {
            Log.e(TAG, "Summary read failed", e)
            "Could not load financial data."
        }
    }
}
