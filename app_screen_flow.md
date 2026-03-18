# FinFree App - Complete Screen List, Flow & Groups

## 📋 Total Screens: 48 Screen Files + 5 Additional Composables = 53 Screens/Components

---

## Master Screen List

| # | Screen Name | File | Route | Category |
|---|-------------|------|-------|----------|
| 1 | Welcome Screen | [WelcomeScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/auth/WelcomeScreen.kt) | `welcome` | Auth |
| 2 | Login Screen | [LoginScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/auth/LoginScreen.kt) | `login` | Auth |
| 3 | Onboarding Step 1 (Name) | `OnboardingStep1` (in auth) | `onboarding/step1` | Auth |
| 4 | Currency Selection | [CurrencySelectionScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/auth/CurrencySelectionScreen.kt) | `onboarding/currency` | Auth |
| 5 | Onboarding Step 2 | `OnboardingStep2` (in auth) | `onboarding/step2` | Auth |
| 6 | Onboarding Step 3 | `OnboardingStep3` (in auth) | `onboarding/step3` | Auth |
| 7 | Onboarding Step 4 | `OnboardingStep4` (in auth) | `onboarding/step4` | Auth |
| 8 | Terms of Service | [TermsOfServiceScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/auth/TermsOfServiceScreen.kt) | `onboarding/terms` | Auth |
| 9 | Onboarding Step 5 (SignUp) | `OnboardingStep5` (in auth) | `onboarding/step5` | Auth |
| 10 | OTP Verification | [OTPVerificationScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/auth/OTPVerificationScreen.kt) | `otp-verify/{phone}` | Auth |
| 11 | Onboarding Complete | [OnboardingCompleteScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/auth/OnboardingCompleteScreen.kt) | `onboarding/complete/{name}` | Auth |
| 12 | Permissions | [PermissionsScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/auth/PermissionsScreen.kt) | `permissions` | Auth |
| 13 | Home Dashboard | `HomeDashboard` (in home) | `main/home` | Main Tab |
| 14 | Expense List | [ExpenseListScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/expenses/ExpenseListScreen.kt) | `main/expenses` | Main Tab |
| 15 | Goals Overview | [GoalsOverviewScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/goals/GoalsOverviewScreen.kt) | `main/goals` | Main Tab |
| 16 | Education Library | [EducationLibraryScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/learn/EducationLibraryScreen.kt) | `main/learn` | Main Tab |
| 17 | Accounts | [AccountsScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/accounts/AccountsScreen.kt) | `main/accounts` | Main Tab |
| 18 | Reports | [ReportsScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/reports/ReportsScreen.kt) | `main/reports` | Main Tab |
| 19 | Search | [SearchScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/search/SearchScreen.kt) | `main/search` | Main Tab |
| 20 | Budget Overview | [BudgetOverviewScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/budget/BudgetOverviewScreen.kt) | `budget/overview` | Budget |
| 21 | Budget Edit | [BudgetEditScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/budget/BudgetEditScreen.kt) | `budget/edit` | Budget |
| 22 | Goal Detail | [GoalDetailScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/goals/GoalDetailScreen.kt) | `goal/{goalId}` | Goals |
| 23 | Goal Create | [GoalCreateScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/goals/GoalCreateScreen.kt) | `goal/create` | Goals |
| 24 | Goal Contribution | `GoalContributionSheet` | `goal/contribute/{goalId}` | Goals |
| 25 | Lesson Detail | [LessonDetailScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/learn/LessonDetailScreen.kt) | `lesson/{moduleId}` | Learn |
| 26 | Quiz | [QuizScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/learn/QuizScreen.kt) | `quiz/{moduleId}` | Learn |
| 27 | Quiz Results | [QuizResultsScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/learn/QuizResultsScreen.kt) | `quiz/results/{...}` | Learn |
| 28 | Learning Progress | [LearningProgressScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/learn/LearningProgressScreen.kt) | `learn/progress` | Learn |
| 29 | Insights | [InsightsScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/insights/InsightsScreen.kt) | `insights` | Analytics |
| 30 | Financial Health | [FinancialHealthScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/home/FinancialHealthScreen.kt) | `health` | Analytics |
| 31 | Bill Calendar | [BillCalendarScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/bills/BillCalendarScreen.kt) | `bills` | Bills |
| 32 | Bill Add/Edit | [BillAddEditScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/bills/BillAddEditScreen.kt) | `bill/add` | Bills |
| 33 | Profile Settings | [ProfileSettingsScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/profile/ProfileSettingsScreen.kt) | `profile` | Profile |
| 34 | Bank Selection (Auto Expense) | [BankSelectionScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/expenses/BankSelectionScreen.kt) | `auto_expense` | Expenses |
| 35 | Expense Entry Sheet | `ExpenseEntrySheet` | (overlay) | Expenses |
| 36 | Income Entry Sheet | `IncomeEntrySheet` | (overlay) | Expenses |
| 37 | Edit Expense Sheet | `EditExpenseSheet` | (overlay) | Expenses |
| 38 | AI Coach Chat | [AICoachChatScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/ai/AICoachChatScreen.kt) | `ai/coach` | AI |
| 39 | AI Smart Insights | [AISmartInsightsScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/ai/AISmartInsightsScreen.kt) | `ai/insights` | AI |
| 40 | Credit Score | [CreditScoreScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/credit/CreditScoreScreen.kt) | `credit/score` | Credit |
| 41 | Credit Score History | [CreditScoreHistoryScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/credit/CreditScoreHistoryScreen.kt) | `credit/history` | Credit |
| 42 | Tax Planning | [TaxPlanningScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/tax/TaxPlanningScreen.kt) | `tax/planning` | Tax |
| 43 | Tax Savings Strategies | [TaxSavingsStrategiesScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/tax/TaxSavingsStrategiesScreen.kt) | `tax/strategies` | Tax |
| 44 | Bank Account Linking | [BankAccountLinkingScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/banking/BankAccountLinkingScreen.kt) | `bank/linking` | Banking |
| 45 | Financial News | [FinancialNewsScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/news/FinancialNewsScreen.kt) | `news` | News |
| 46 | Savings Challenges | [SavingsChallengesScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/challenges/SavingsChallengesScreen.kt) | `challenges` | Challenges |
| 47 | Create Challenge | [CreateChallengeScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/challenges/CreateChallengeScreen.kt) | `challenges/create` | Challenges |
| 48 | Challenge Detail | [ChallengeDetailScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/challenges/ChallengeDetailScreen.kt) | `challenges/detail/{id}` | Challenges |
| 49 | Challenge Leaderboard | [ChallengeLeaderboardScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/challenges/ChallengeLeaderboardScreen.kt) | `challenges/leaderboard` | Challenges |
| 50 | Achievements | [AchievementsScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/challenges/AchievementsScreen.kt) | `achievements` | Challenges |
| 51 | Emergency Fund | [EmergencyFundScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/emergency/EmergencyFundScreen.kt) | `emergency` | Emergency |
| 52 | Debt Tracker | [DebtTrackerScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/debt/DebtTrackerScreen.kt) | `debt` | Debt |
| 53 | Debt Payoff Strategy | [DebtPayoffStrategyScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/debt/DebtPayoffStrategyScreen.kt) | `debt/strategy` | Debt |
| 54 | Shared Budget | [SharedBudgetScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/shared/SharedBudgetScreen.kt) | `shared-budget` | Social |
| 55 | Investment Education | [InvestmentEducationScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/invest/InvestmentEducationScreen.kt) | `invest/education` | Invest |
| 56 | Pin Setup | [SecurityScreens.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/security/SecurityScreens.kt) (PinSetup) | `security/pin-setup` | Security |
| 57 | Export Data | [ExportScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/export/ExportScreen.kt) | `export` | Settings |
| 58 | Theme Settings | [ThemeScreen.kt](file:///c:/Users/pc/Desktop/project/finance%20app/FinFree/app/src/main/java/com/finfree/app/presentation/screens/settings/ThemeScreen.kt) | `settings/theme` | Settings |

---

## 🗺️ Full App Navigation Flow

```mermaid
flowchart TD
    subgraph AUTH["🔐 Auth & Onboarding Flow"]
        A1[Welcome] -->|Login| A2[Login]
        A1 -->|Sign Up| A3[Onboarding Step 1<br/>Name & DOB]
        A2 -->|OTP| A10[OTP Verification]
        A2 -->|Success| HOME
        A3 --> A4[Currency Selection]
        A4 --> A5[Onboarding Step 2<br/>Income Setup]
        A5 --> A6[Onboarding Step 3<br/>Expense Categories]
        A6 --> A7[Onboarding Step 4<br/>Goals Setup]
        A7 --> A8[Terms of Service]
        A8 --> A9[Onboarding Step 5<br/>Account Creation]
        A9 -->|Phone| A10
        A9 -->|Google| A11[Onboarding Complete]
        A10 --> A11
        A11 --> A12[Permissions]
        A12 --> HOME
    end

    subgraph MAIN["🏠 Main App - Bottom Navigation"]
        HOME[Home Dashboard]
        EXP[Expense List]
        GOALS[Goals Overview]
        LEARN[Education Library]
        ACCT[Accounts]
        RPT[Reports]
        SRCH[Search]
    end

    subgraph HOME_SUB["📊 Home Sub-screens"]
        HOME --> H1[Profile Settings]
        HOME --> H2[Auto Expense / Bank Selection]
        HOME --> H3[Budget Overview]
        HOME --> H4[Insights]
        HOME --> H5[Financial Health]
        HOME --> H6[Bills Calendar]
        H3 --> H3a[Budget Edit]
        H6 --> H6a[Bill Add/Edit]
        H1 -->|Routes| PIN[Pin Setup]
        H1 -->|Routes| EXP_DATA[Export Data]
        H1 -->|Routes| THEME[Theme Settings]
    end

    subgraph EXP_SUB["💰 Expense Features"]
        EXP --> E1[Expense Entry Sheet]
        EXP --> E2[Income Entry Sheet]
        EXP --> E3[Edit Expense Sheet]
    end

    subgraph GOALS_SUB["🎯 Goals Sub-screens"]
        GOALS --> G1[Goal Create]
        GOALS --> G2[Goal Detail]
        G2 --> G3[Goal Contribution]
    end

    subgraph LEARN_SUB["📚 Learn Sub-screens"]
        LEARN --> L1[Lesson Detail]
        L1 --> L2[Quiz]
        L2 --> L3[Quiz Results]
        LEARN --> L4[Learning Progress]
    end

    subgraph AI_FEATURES["🤖 AI Features"]
        AI1[AI Coach Chat]
        AI2[AI Smart Insights]
    end

    subgraph CREDIT_TAX["💳 Credit & Tax"]
        CR1[Credit Score] --> CR2[Credit History]
        TX1[Tax Planning] --> TX2[Tax Strategies]
    end

    subgraph CHALLENGES["🏆 Challenges & Social"]
        CH1[Savings Challenges] --> CH2[Create Challenge]
        CH1 --> CH3[Challenge Detail]
        CH1 --> CH4[Leaderboard]
        CH1 --> CH5[Achievements]
        CH3 --> CH4
    end

    subgraph FINANCE_TOOLS["🔧 Finance Tools"]
        BL[Bank Account Linking]
        NEWS[Financial News]
        EMG[Emergency Fund]
        DT[Debt Tracker]
        DPS[Debt Payoff Strategy]
        SB[Shared Budget]
        INV[Investment Education]
    end
```

---

## 📦 Screen Groups (6 per group)

### Group 1: Auth - Welcome & Onboarding Start
| # | Screen | File Path |
|---|--------|-----------|
| 1 | Welcome Screen | `auth/WelcomeScreen.kt` |
| 2 | Login Screen | `auth/LoginScreen.kt` |
| 3 | Onboarding Step 1 | `auth/` (inline composable) |
| 4 | Currency Selection | `auth/CurrencySelectionScreen.kt` |
| 5 | Onboarding Step 2 | `auth/` (inline composable) |
| 6 | Onboarding Step 3 | `auth/` (inline composable) |

---

### Group 2: Auth - Onboarding Completion
| # | Screen | File Path |
|---|--------|-----------|
| 7 | Onboarding Step 4 | `auth/` (inline composable) |
| 8 | Terms of Service | `auth/TermsOfServiceScreen.kt` |
| 9 | Onboarding Step 5 | `auth/` (inline composable) |
| 10 | OTP Verification | `auth/OTPVerificationScreen.kt` |
| 11 | Onboarding Complete | `auth/OnboardingCompleteScreen.kt` |
| 12 | Permissions | `auth/PermissionsScreen.kt` |

---

### Group 3: Main Tabs & Home Features
| # | Screen | File Path |
|---|--------|-----------|
| 13 | Home Dashboard | `home/HomeDashboard` |
| 14 | Expense List | `expenses/ExpenseListScreen.kt` |
| 15 | Profile Settings | `profile/ProfileSettingsScreen.kt` |
| 16 | Bank Selection (Auto) | `expenses/BankSelectionScreen.kt` |
| 17 | Financial Health | `home/FinancialHealthScreen.kt` |
| 18 | Insights | `insights/InsightsScreen.kt` |

---

### Group 4: Budget, Bills & Expense Sheets
| # | Screen | File Path |
|---|--------|-----------|
| 19 | Budget Overview | `budget/BudgetOverviewScreen.kt` |
| 20 | Budget Edit | `budget/BudgetEditScreen.kt` |
| 21 | Bill Calendar | `bills/BillCalendarScreen.kt` |
| 22 | Bill Add/Edit | `bills/BillAddEditScreen.kt` |
| 23 | Expense Entry Sheet | `expenses/ExpenseEntrySheet` |
| 24 | Income Entry Sheet | `expenses/IncomeEntrySheet` |

---

### Group 5: Goals & Learning
| # | Screen | File Path |
|---|--------|-----------|
| 25 | Goals Overview | `goals/GoalsOverviewScreen.kt` |
| 26 | Goal Create | `goals/GoalCreateScreen.kt` |
| 27 | Goal Detail | `goals/GoalDetailScreen.kt` |
| 28 | Goal Contribution | `goals/GoalContributionSheet` |
| 29 | Education Library | `learn/EducationLibraryScreen.kt` |
| 30 | Lesson Detail | `learn/LessonDetailScreen.kt` |

---

### Group 6: Learning Completion & AI
| # | Screen | File Path |
|---|--------|-----------|
| 31 | Quiz | `learn/QuizScreen.kt` |
| 32 | Quiz Results | `learn/QuizResultsScreen.kt` |
| 33 | Learning Progress | `learn/LearningProgressScreen.kt` |
| 34 | AI Coach Chat | `ai/AICoachChatScreen.kt` |
| 35 | AI Smart Insights | `ai/AISmartInsightsScreen.kt` |
| 36 | Edit Expense Sheet | `expenses/EditExpenseSheet` |

---

### Group 7: Credit, Tax & Banking
| # | Screen | File Path |
|---|--------|-----------|
| 37 | Credit Score | `credit/CreditScoreScreen.kt` |
| 38 | Credit History | `credit/CreditScoreHistoryScreen.kt` |
| 39 | Tax Planning | `tax/TaxPlanningScreen.kt` |
| 40 | Tax Strategies | `tax/TaxSavingsStrategiesScreen.kt` |
| 41 | Bank Account Linking | `banking/BankAccountLinkingScreen.kt` |
| 42 | Financial News | `news/FinancialNewsScreen.kt` |

---

### Group 8: Challenges, Debt & Settings
| # | Screen | File Path |
|---|--------|-----------|
| 43 | Savings Challenges | `challenges/SavingsChallengesScreen.kt` |
| 44 | Create Challenge | `challenges/CreateChallengeScreen.kt` |
| 45 | Challenge Detail | `challenges/ChallengeDetailScreen.kt` |
| 46 | Challenge Leaderboard | `challenges/ChallengeLeaderboardScreen.kt` |
| 47 | Achievements | `challenges/AchievementsScreen.kt` |
| 48 | Debt Tracker | `debt/DebtTrackerScreen.kt` |

---

### Group 9: Remaining Screens
| # | Screen | File Path |
|---|--------|-----------|
| 49 | Debt Payoff Strategy | `debt/DebtPayoffStrategyScreen.kt` |
| 50 | Emergency Fund | `emergency/EmergencyFundScreen.kt` |
| 51 | Shared Budget | `shared/SharedBudgetScreen.kt` |
| 52 | Investment Education | `invest/InvestmentEducationScreen.kt` |
| 53 | Accounts | `accounts/AccountsScreen.kt` |
| 54 | Reports | `reports/ReportsScreen.kt` |
| 55 | Search | `search/SearchScreen.kt` |
| 56 | Pin Setup | `security/SecurityScreens.kt` |
| 57 | Export Data | `export/ExportScreen.kt` |
| 58 | Theme Settings | `settings/ThemeScreen.kt` |

---

## 🔄 How to Work Group-wise

1. **Pick a Group** (e.g., Group 1)
2. **Tell me which screen** in that group needs changes (e.g., "Group 1, Screen 4 - Currency Selection")
3. **I will review that screen first**, then you tell me what to change
4. **I make the changes**, verify, and move to the next screen

> **Ready to start! Bolo konsa group aur konsa screen pehle change karna hai?** 🚀
