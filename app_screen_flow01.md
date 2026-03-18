# FinFree — Complete App Screen Flow Map

> **42 Screens** across **25 modules** | Grouped by feature area (≤6 per group)

---

## Group 1: 🔐 Onboarding & Authentication (10 screens)

```mermaid
graph TD
    A[WelcomeScreen] -->|Login| B[LoginScreen]
    A -->|Get Started| C[OnboardingStep1]
    B -->|Phone OTP| D[OTPVerificationScreen]
    B -->|Email/Google| E[MainHome]
    C --> F[CurrencySelection]
    F --> G[OnboardingStep2]
    G --> H[OnboardingStep3]
    H --> I[OnboardingStep4]
    I --> J[OnboardingStep5]
    J -->|Phone| D
    J -->|Google/Email| K[OnboardingComplete]
    D --> K
    K --> L[PermissionsScreen]
    L --> E
```

| # | Screen | Route | Description |
|---|--------|-------|-------------|
| 1 | **WelcomeScreen** | `welcome` | App landing page with logo, tagline, "Login" and "Get Started" buttons. Entry point for new & returning users. |
| 2 | **LoginScreen** | [login](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/data/notifications/NotificationHelper.kt#20-32) | Phone/Email/Google sign-in. Phone tab → Firebase OTP, Email tab → sign-in/sign-up toggle, Google OAuth button. |
| 3 | **OnboardingStep1** | `onboarding/step1` | User enters their name. First step of the 6-step onboarding wizard. |
| 4 | **CurrencySelectionScreen** | `onboarding/currency` | User picks their primary currency (₹, $, €, etc.). Searchable grid of world currencies. |
| 5 | **OnboardingStep2** | `onboarding/step2` | User selects monthly income range. Helps app personalize budgets & saving goals. |
| 6 | **OnboardingStep3** | `onboarding/step3` | User picks spending categories they want to track (Food, Transport, Shopping, etc.). |

---

## Group 2: 🔐 Onboarding Continued + Permissions (4 screens)

| # | Screen | Route | Description |
|---|--------|-------|-------------|
| 7 | **OnboardingStep4** | `onboarding/step4` | User sets their financial goals (Save more, Track expenses, Build emergency fund). |
| 8 | **OnboardingStep5** | `onboarding/step5` | Account creation — phone number input + email/Google sign-up options. Triggers Firebase Phone Auth → navigates to OTP. |
| 9 | **OTPVerificationScreen** | `otp-verify/{phone}/{verificationId}` | 6-digit OTP input with auto-focus. Uses Firebase [verifyCode()](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/data/auth/FirebasePhoneAuthService.kt#113-139). Has resend timer (30s cooldown). Auto-verify supported. |
| 10 | **OnboardingCompleteScreen** | `onboarding/complete/{name}` | Success celebration screen with Lottie animation. Shows "Welcome, {name}!" and proceeds to permissions. |
| 11 | **PermissionsScreen** | `permissions` | Requests SMS, Notification, and Location permissions with explanations of why each is needed. |
| 12 | **TermsOfServiceScreen** | `onboarding/terms` | Legal terms — Privacy, Data Usage, SMS access disclaimer, Third-party services (Firebase, Supabase). |

---

## Group 3: 🏠 Main Tabs — Home & Expenses (6 screens)

```mermaid
graph LR
    H[Home] --- E[Expenses]
    H --- A[Accounts]
    H --- R[Reports]
    H --- S[Search]
```

| # | Screen | Route | Description |
|---|--------|-------|-------------|
| 13 | **HomeDashboard** | `main/home` | Main dashboard — Total balance, daily summary cards (income/expense), quick action buttons, recent transactions, budget progress, financial tips. Bottom nav bar. |
| 14 | **ExpenseListScreen** | `main/expenses` | Full expense/income history with filters (period, category, type). Tap entry → Edit sheet. Swipe delete. FAB → add new expense. |
| 15 | **ExpenseEntrySheet** | *(Bottom Sheet)* | Quick expense entry — amount, category picker (emoji grid), note, payment method. Auto-saves to Room DB. |
| 16 | **IncomeEntrySheet** | *(Bottom Sheet)* | Quick income entry — amount, source category (Salary, Freelance, Gift, etc.), note, payment method. |
| 17 | **EditExpenseSheet** | *(Bottom Sheet)* | Edit/Delete existing expense or income. Pre-fills all fields. Can switch between expense/income type. |
| 18 | **BankSelectionScreen** | `auto_expense` | SMS Auto-Tracking setup — lists all banks with toggle switches. Maps bank sender IDs to auto-detect transactions from SMS. |

---

## Group 4: 💰 Accounts & Banking (6 screens)

| # | Screen | Route | Description |
|---|--------|-------|-------------|
| 19 | **AccountsScreen** | `main/accounts` | Card carousel (HorizontalPager) showing all linked accounts as swipeable cards. Eye toggle to hide/show balance. Card flip → recent transactions. Empty state with Lottie if no accounts. |
| 20 | **AddAccountScreen** | `accounts/add` | Dynamic form — select account type first (Bank, Cash, UPI, Wallet, Credit Card, Other), then type-specific fields appear. Saves to Room `user_accounts` table. |
| 21 | **BankAccountLinkingScreen** | `bank/linking` | Manual bank account linking UI — select bank from list, enter account details, verify. Shows bank logos from `assets/logos/`. |
| 22 | **AccountsViewModel** | *(ViewModel)* | Loads all accounts from Room via `AccountDao.getAllAccounts()`, maps [AccountEntity](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/data/local/entity/Entities.kt#213-228) → [BankCard](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/expenses/BankSelectionScreen.kt#548-641) for carousel, computes `totalBalance`. |
| 23 | **AddAccountViewModel** | *(ViewModel)* | Manages dynamic form state — account name, type, balance, icon, color, extra details (JSON). Handles validation and save-to-Room. |
| 24 | **AutoExpenseViewModel** | *(ViewModel)* | Manages SMS auto-tracking state — selected banks, sender IDs mapping, toggle states. |

---

## Group 5: 🎯 Goals & Savings (6 screens)

| # | Screen | Route | Description |
|---|--------|-------|-------------|
| 25 | **GoalsOverviewScreen** | `main/goals` | Grid/List of all savings goals with progress bars, target amounts, deadlines. FAB → create new goal. Tap goal → detail screen. |
| 26 | **GoalCreateScreen** | `goal/create` | Create new savings goal — name, emoji icon, target amount, target date. Saves via `DataSaveViewModel`. |
| 27 | **GoalDetailScreen** | `goal/{goalId}` | Single goal detail — progress ring, contribution history, days remaining, add money button. Can edit/delete goal. |
| 28 | **GoalContributionSheet** | `goal/contribute/{goalId}` | Add money to a goal — amount input, note, payment method. Updates goal's `currentAmount` in Room. |
| 29 | **SavingsChallengesScreen** | `challenges` | Gamified saving challenges — No Spend Week, 52-Week Challenge, etc. Shows active/completed challenges with progress. |
| 30 | **CreateChallengeScreen** | `challenges/create` | Create custom savings challenge — name, type, target, duration, frequency. |

---

## Group 6: 📊 Budget, Bills & Reports (6 screens)

| # | Screen | Route | Description |
|---|--------|-------|-------------|
| 31 | **ChallengeDetailScreen** | `challenges/detail/{challengeId}` | Single challenge view — daily/weekly progress tracking, streak counter, leaderboard position. |
| 32 | **BudgetOverviewScreen** | `budget/overview` | Monthly budget summary — category-wise spending vs budget limits, pie chart, overspending alerts. |
| 33 | **BudgetEditScreen** | `budget/edit` | Set/edit budget limits per category — Food, Transport, Shopping, etc. Slider or manual input per category. |
| 34 | **BillCalendarScreen** | `bills` | Calendar view of upcoming bills/subscriptions. Due date markers, paid/unpaid status, total upcoming amount. |
| 35 | **BillAddEditScreen** | `bill/add` | Add/edit bill — name, emoji, amount, due date, recurring toggle. |
| 36 | **ReportsScreen** | `main/reports` | Advanced financial reports — income vs expense trends, category breakdowns, monthly/weekly comparisons, charts & graphs. Bottom nav tab. |

---

## Group 7: 👤 Profile, Settings & Utilities (6 screens)

| # | Screen | Route | Description |
|---|--------|-------|-------------|
| 37 | **SearchScreen** | `main/search` | Global search across expenses, income, goals, bills. Real-time filtering with search bar. Bottom nav tab. |
| 38 | **ProfileSettingsScreen** | `profile` | User profile — avatar, name, email, currency, cloud sync toggle, linked accounts summary. Navigation to sub-settings. |
| 39 | **ThemeScreen** | `settings/theme` | Theme customization — dark/light mode, accent color picker, font size. |
| 40 | **SecurityScreens (PinSetup)** | `security/pin-setup` | Set 4-digit app lock PIN. Confirm PIN flow. Saves encrypted PIN via [SecurityPreferences](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/di/DatabaseModule.kt#89-94). |
| 41 | **ExportScreen** | `export` | Export financial data — CSV/PDF format, date range selector, email/share options. |
| 42 | **SharedBudgetScreen** | `shared-budget` | Collaborative budget — invite family/friends, shared expense tracking, split bills. |

---

## Group 8: 📚 Education & Learning (2 screens)

| # | Screen | Route | Description |
|---|--------|-------|-------------|
| 43 | **EducationLibraryScreen** | `main/learn` | Financial literacy modules — Budgeting 101, Investing Basics, Tax Planning, etc. Module cards with progress indicators. |
| 44 | **LessonDetailScreen** | `lesson/{moduleId}` | Individual lesson content — rich text, tips, key takeaways. Quiz integration placeholder. |

---

## Navigation Architecture

```mermaid
graph TD
    subgraph "Bottom Nav Bar"
        HOME[🏠 Home]
        ACCOUNTS[📱 Accounts]
        FAB((➕))
        REPORTS[📊 Reports]
        SEARCH[🔍 Search]
    end

    FAB -->|Expense| EXPENSE_SHEET[ExpenseEntrySheet]
    FAB -->|Income| INCOME_SHEET[IncomeEntrySheet]

    HOME --> PROFILE[Profile]
    HOME --> BUDGET[Budget]
    HOME --> BILLS[Bills]
    HOME --> GOALS[Goals]
    HOME --> LEARN[Learn]
    HOME --> CHALLENGES[Challenges]
    HOME --> AUTO_EXP[Auto Tracking]

    ACCOUNTS --> ADD_ACC[Add Account]
    ACCOUNTS --> BANK_LINK[Bank Linking]

    GOALS --> GOAL_CREATE[Create Goal]
    GOALS --> GOAL_DETAIL[Goal Detail]
    GOAL_DETAIL --> CONTRIBUTE[Add Contribution]

    PROFILE --> THEME[Theme]
    PROFILE --> SECURITY[PIN Setup]
    PROFILE --> EXPORT[Export]
    PROFILE --> SHARED[Shared Budget]
```

---

## Tech Stack Summary

| Layer | Technology |
|-------|-----------|
| **UI** | Jetpack Compose + Material 3 |
| **Navigation** | Compose Navigation (NavHost) |
| **State** | ViewModel + StateFlow + Hilt DI |
| **Database** | Room (SQLite) — 10+ entity tables |
| **Auth** | Firebase Auth (Phone, Email, Google) |
| **Animation** | Lottie + Compose animations |
| **Background** | WorkManager (notifications, tips) |
| **SMS** | SmsRetriever + BankNotificationListener |
