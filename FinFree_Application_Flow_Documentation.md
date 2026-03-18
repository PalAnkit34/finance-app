# Application Flow Documentation
## FinFree - Financial Freedom App

**Version:** 1.0  
**Last Updated:** February 28, 2026  
**Related Documents:** financial_freedom_app_prd.md  
**Target Platform:** Mobile (Android Primary, iOS Secondary)

---

## Table of Contents

1. [Entry Points](#1-entry-points)
2. [Core User Flows](#2-core-user-flows)
3. [Navigation Map](#3-navigation-map)
4. [Screen Inventory](#4-screen-inventory)
5. [Decision Points](#5-decision-points)
6. [Error Handling](#6-error-handling)
7. [Responsive Behavior](#7-responsive-behavior)
8. [Animations & Transitions](#8-animations--transitions)
9. [Accessibility Guidelines](#9-accessibility-guidelines)
10. [Performance Benchmarks](#10-performance-benchmarks)
11. [Analytics & Event Tracking](#11-analytics--event-tracking)
12. [Localization & Internationalization](#12-localization--internationalization)

---

## 1. ENTRY POINTS

### 1.1 Direct App Launch

**Entry Point:** User taps app icon on mobile device home screen

**Flow:**
```
App Icon Tap
    ↓
Launch Screen (1-2 seconds)
    ↓
[Authentication Check]
    ↓
IF authenticated → Home Dashboard
IF not authenticated → Welcome Screen
```

**Handling:**
- Cold start: Shows launch screen with FinFree logo
- Warm start: Resumes from last active screen (if session valid)
- Session expired: Shows Welcome Screen with login prompt

---

### 1.2 Deep Links

#### 1.2.1 Push Notification Deep Links

**Scenarios:**

**Budget Alert Notification**
```
User taps notification: "⚠️ Food budget exceeded by ₹2,450"
    ↓
App opens → Authenticates (if needed)
    ↓
Navigate to: Expense Insights Screen
    ↓
Auto-filter: Food category, Current month
    ↓
Highlight: Budget status card (RED state)
```

**Goal Milestone Notification**
```
User taps notification: "🎉 You reached 50% of Laptop Goal!"
    ↓
App opens → Authenticates (if needed)
    ↓
Navigate to: Goal Detail Screen
    ↓
Show: Milestone celebration animation
    ↓
Display: Goal progress with confetti overlay
```

**Education Module Reminder**
```
User taps notification: "📚 Continue learning: Investment 101 module waiting"
    ↓
App opens → Authenticates (if needed)
    ↓
Navigate to: Education Library Screen
    ↓
Auto-scroll to: Specific module mentioned
    ↓
Highlight: Module card with pulsing border
```

**Bill Reminder**
```
User taps notification: "💡 Electricity bill due tomorrow - ₹1,500"
    ↓
App opens → Authenticates (if needed)
    ↓
Navigate to: Bill Calendar Screen
    ↓
Highlight: Specific bill with due date
    ↓
Show: "Mark as Paid" quick action button
```

#### 1.2.2 Email Deep Links

**Password Reset Link**
```
finFree://reset-password?token=abc123xyz
    ↓
App opens (no auth required)
    ↓
Navigate to: Reset Password Screen
    ↓
Pre-populate: Token in hidden field
    ↓
Show: New password input form
```

**Referral Link**
```
finFree://referral?code=SHRUTI24&source=email
    ↓
App opens (if installed) OR Redirect to Play Store (if not installed)
    ↓
IF not authenticated:
    Welcome Screen with pre-filled referral code
IF authenticated:
    Home Dashboard with toast: "Referral code applied!"
```

**Monthly Report Link**
```
finFree://report?month=2026-02&userId=user123
    ↓
App opens → Authenticate user
    ↓
Verify: userId matches authenticated user (security check)
    ↓
Navigate to: Monthly Report Screen (February 2026)
    ↓
Display: Full report with charts
```

#### 1.2.3 Web Browser Links (Future Web App)

**Share Link (Social Media)**
```
https://finfree.app/achievement/goal-completed/abc123
    ↓
IF app installed: Detect via Universal Links/App Links
    ↓
    Open app → Goal Detail Screen (read-only public view)
IF app not installed:
    ↓
    Web landing page with "Download App" CTA
```

---

### 1.3 OAuth / Social Login Entry

**Google Sign-In Flow**
```
User on Welcome Screen
    ↓
Taps: "Continue with Google"
    ↓
System: Launches Google OAuth screen (in-app browser)
    ↓
User: Selects Google account
    ↓
Google: Returns auth token to app
    ↓
App: Validates token with backend
    ↓
Backend: Creates/retrieves user account
    ↓
[Decision Point]
    ↓
IF new user → Onboarding Screen 1 (Name & Language)
IF existing user → Home Dashboard
```

**Apple Sign-In Flow (iOS Only)**
```
User on Welcome Screen
    ↓
Taps: "Continue with Apple"
    ↓
System: Shows Apple ID authentication prompt
    ↓
User: Authenticates via Face ID/Touch ID
    ↓
Apple: Returns secure token + optional email
    ↓
App: Validates with backend
    ↓
IF new user → Onboarding (may need to ask email if hidden)
IF existing user → Home Dashboard
```

---

### 1.4 Search Engine Entry (Future - Web App)

**Google Search → App Store Listing**
```
User searches: "best budget app India"
    ↓
Google: Shows Play Store listing for FinFree
    ↓
User: Taps listing
    ↓
Play Store: Opens app page
    ↓
User: Taps "Install"
    ↓
After installation: User launches → Welcome Screen
```

---

### 1.5 Marketing Campaign Entry

#### 1.5.1 Instagram/Facebook Ad

**Ad with App Install Campaign**
```
User scrolls Instagram
    ↓
Sees: FinFree ad with "Install Now" button
    ↓
Taps: Install Now
    ↓
Redirects to: Play Store (if Android) / App Store (if iOS)
    ↓
User installs app
    ↓
First launch: Welcome Screen
    ↓
Tracking: Campaign source stored (for analytics)
```

**Ad with Deep Link (for existing users)**
```
User sees: "Complete your February budget!" ad
    ↓
Taps: Ad
    ↓
Opens: FinFree app (if installed)
    ↓
Navigate to: Budget Creation Screen (February)
    ↓
Pre-populated: Suggested budget values
```

#### 1.5.2 Influencer Referral Code

**YouTube Video Description Link**
```
User clicks: "Download FinFree - Use code TECH50 for 1 month free premium"
    ↓
Link: finFree://download?ref=TECH50&influencer=techguru
    ↓
Redirects to: Play Store with campaign parameter
    ↓
After install: Welcome Screen
    ↓
Onboarding: Automatically applies referral code TECH50
    ↓
Post-signup: Shows banner "🎁 1 month Premium unlocked via TECH50"
```

---

### 1.6 Widget Entry (Android Home Screen - Future)

**Expense Quick Add Widget**
```
User on home screen
    ↓
Widget shows: "Quick Add Expense" button
    ↓
User taps: Widget button
    ↓
Opens: FinFree app
    ↓
Navigate to: Expense Entry Screen (bottom sheet)
    ↓
Pre-focused: Amount input field
    ↓
User adds expense → Saves → Returns to home screen
```

**Budget Summary Widget**
```
Widget displays: "Food: ₹5,200/₹8,000" with progress bar
    ↓
User taps: Widget
    ↓
Opens: FinFree app
    ↓
Navigate to: Expense Insights Screen
    ↓
Auto-filter: Food category
```

---

## 2. CORE USER FLOWS

### 2.1 User Onboarding & Registration

#### FLOW 2.1: Complete User Onboarding

**Trigger:** New user opens app for first time

---

**HAPPY PATH:**

**Screen 1: Welcome Screen**
- **Page Name:** `WelcomeScreen`
- **Route:** `/welcome`
- **UI Elements:**
  - App Hero Illustration (Lottie `welcome_hero.json`)
  - Tagline: "Your Journey to Financial Freedom Starts Here"
  - 3 benefit cards (carousel):
    1. "Track Money Easily" with illustration
    2. "Learn Finance Basics" with illustration
    3. "Achieve Your Goals" with illustration
  - Primary CTA: "Get Started" button (green, bottom)
  - Secondary CTA: "Already have account? Login" (text link, gray)
  - Language selector: EN | हिन्दी (top-right)

- **User Actions:**
  1. User views carousel (auto-advances every 3 seconds)
  2. User taps "Get Started" button

- **System Response:**
  - Button shows loading spinner (0.5s)
  - Navigate to Onboarding Screen 1

- **Success Criteria:**
  - Navigation completed within 1 second
  - No app crash or freeze

---

**Screen 2: Onboarding - Name & Language**
- **Page Name:** `OnboardingScreen1`
- **Route:** `/onboarding/step-1`
- **UI Elements:**
  - Progress indicator: "1 of 5" (top)
  - Progress bar: 20% filled (green)
  - Header: "Let's start simple!"
  - Subheader: "What should we call you?"
  - Input field: "Enter your name" (text input, max 50 chars)
  - Language toggle: "Preferred Language"
    - Options: "English", "हिन्दी", "Both" (pill buttons)
  - Primary CTA: "Continue" button (bottom, enabled only if name entered)
  - Back button: Arrow icon (top-left)

- **User Actions:**
  1. User taps name input field → Keyboard appears
  2. User types name: "Shruti"
  3. User selects language: "Both" (English + Hindi)
  4. User taps "Continue"

- **Validation Rules:**
  ```javascript
  IF name.length < 2 THEN
      Show inline error: "Name must be at least 2 characters"
      Disable "Continue" button
  IF name.length > 50 THEN
      Show inline error: "Name too long (max 50 characters)"
      Disable "Continue" button
  IF name contains special chars (!@#$%^&*) THEN
      Show inline error: "Please use only letters and spaces"
      Disable "Continue" button
  IF name is valid AND language selected THEN
      Enable "Continue" button
  ```

- **System Response:**
  - Save name and language preference to local state
  - Navigate to Onboarding Screen 2
  - Animate transition: Slide left (300ms ease-out)

- **Success Criteria:**
  - Name and language saved locally
  - Progress bar updates to 40%

---

**Screen 3: Onboarding - Monthly Income**
- **Page Name:** `OnboardingScreen2`
- **Route:** `/onboarding/step-2`
- **UI Elements:**
  - Progress indicator: "2 of 5" (top)
  - Progress bar: 40% filled
  - Header: "What's your monthly take-home salary?"
  - Subheader: "Don't worry, this is private and helps us give better suggestions"
  - Income range buttons (4 options, pill style):
    1. "₹20K - ₹30K"
    2. "₹30K - ₹50K"
    3. "₹50K - ₹75K"
    4. "₹75K+" → Opens input for exact amount
  - Optional: "I prefer not to say" (skip option, small text link)
  - Primary CTA: "Continue" (enabled after selection)
  - Back button

- **User Actions:**
  1. User taps "₹30K - ₹50K" button
  2. Button highlights (green border)
  3. User taps "Continue"

- **Validation Rules:**
  ```javascript
  IF user selects "₹75K+" THEN
      Show additional input: "Enter exact amount"
      IF exactAmount < 75000 THEN
          Show error: "Amount must be ₹75,000 or more"
      IF exactAmount > 10000000 THEN
          Show error: "Amount seems unusually high. Please verify."
  IF user taps "I prefer not to say" THEN
      Set incomeRange = "not_provided"
      Still allow progression (no blocking)
  ```

- **System Response:**
  - Save income range to local state
  - Calculate suggested budget using 50-30-20 rule:
    ```javascript
    midpoint = (30000 + 50000) / 2 = 40000
    needs = 40000 * 0.50 = 20000 (50%)
    wants = 40000 * 0.30 = 12000 (30%)
    savings = 40000 * 0.20 = 8000 (20%)
    ```
  - Navigate to Onboarding Screen 3

- **Success Criteria:**
  - Income data saved
  - Budget suggestions pre-calculated

---

**Screen 4: Onboarding - Expense Categories**
- **Page Name:** `OnboardingScreen3`
- **Route:** `/onboarding/step-3`
- **UI Elements:**
  - Progress indicator: "3 of 5"
  - Progress bar: 60% filled
  - Header: "What do you spend money on?"
  - Subheader: "Select all that apply (you can add more later)"
  - Category grid (3 columns):
    - Each category: Icon + Name
    - 12 default categories:
      1. 🍕 Food
      2. 🛍️ Shopping
      3. 🚗 Transport
      4. 💡 Bills
      5. 🎬 Entertainment
      6. 💊 Health
      7. 📚 Education
      8. 💳 EMI
      9. 📱 Subscriptions
      10. 🛒 Groceries
      11. 💇 Personal Care
      12. 📦 Other
  - Selection state: Unselected (gray), Selected (green border + checkmark)
  - Primary CTA: "Continue" (enabled after ≥1 selection)
  - Back button

- **User Actions:**
  1. User taps: Food, Shopping, Transport, Bills, Entertainment (5 categories)
  2. Each tap toggles selection state (visual feedback)
  3. User taps "Continue"

- **Validation Rules:**
  ```javascript
  IF selectedCategories.length < 1 THEN
      Show inline message: "Select at least 1 category to continue"
      Disable "Continue" button
  IF selectedCategories.length >= 1 THEN
      Enable "Continue" button
  // No maximum limit in onboarding
  ```

- **System Response:**
  - Save selected categories to local state
  - Mark unselected categories as "inactive" (can be enabled later)
  - Navigate to Onboarding Screen 4

- **Success Criteria:**
  - Selected categories saved (minimum 1)
  - User can proceed regardless of number selected

---

**Screen 5: Onboarding - Financial Goal**
- **Page Name:** `OnboardingScreen4`
- **Route:** `/onboarding/step-4`
- **UI Elements:**
  - Progress indicator: "4 of 5"
  - Progress bar: 80% filled
  - Header: "What's one thing you're saving for?"
  - Subheader: "Setting a goal keeps you motivated!"
  - Quick goal buttons (common goals):
    1. "🚨 Emergency Fund"
    2. "💻 Gadget"
    3. "✈️ Vacation"
    4. "💍 Wedding"
    5. "🎓 Education"
    6. "🏠 Home Down Payment"
    7. "✍️ Custom Goal" (opens text input)
  - Secondary option: "Skip for now" (text link, gray)
  - After selection: Expandable section
    - "How much do you need?" input field (currency, ₹)
    - "When do you need it?" date picker (optional)
  - Primary CTA: "Continue" (enabled after goal selected)
  - Back button

- **User Actions:**

  **Option A: Select pre-defined goal**
  1. User taps "💻 Gadget"
  2. Expandable section slides down (animation: 300ms)
  3. User enters amount: "50000"
  4. User optionally selects date: "6 months from now"
  5. User taps "Continue"

  **Option B: Custom goal**
  1. User taps "✍️ Custom Goal"
  2. Text input appears: "What are you saving for?"
  3. User types: "New Bike"
  4. User enters amount: "80000"
  5. User taps "Continue"

  **Option C: Skip**
  1. User taps "Skip for now"
  2. System proceeds to next screen (no goal set)

- **Validation Rules:**
  ```javascript
  IF goalAmount < 1000 THEN
      Show error: "Goal amount should be at least ₹1,000"
  IF goalAmount > 50000000 THEN
      Show error: "Amount seems too high. Please verify."
  IF customGoalName.length < 3 THEN
      Show error: "Goal name must be at least 3 characters"
  IF customGoalName.length > 50 THEN
      Show error: "Goal name too long (max 50 characters)"
  IF targetDate < today THEN
      Show error: "Target date must be in the future"
  IF targetDate > 5 years from today THEN
      Show warning: "Long-term goal! Consider breaking into smaller milestones"
  // Skipping is always allowed (no validation)
  ```

- **System Response:**
  - Save goal data to local state: name, amount, targetDate (optional)
  - Calculate required monthly savings:
    ```javascript
    IF targetDate provided THEN
        monthsToGoal = calculateMonths(today, targetDate)
        requiredMonthlySavings = goalAmount / monthsToGoal
    ELSE
        requiredMonthlySavings = null (user will set pace later)
    ```
  - Navigate to Onboarding Screen 5

- **Success Criteria:**
  - Goal saved (or explicitly skipped)
  - User can progress with or without goal

---

**Screen 6: Onboarding - Account Creation**
- **Page Name:** `OnboardingScreen5`
- **Route:** `/onboarding/step-5`
- **UI Elements:**
  - Progress indicator: "5 of 5"
  - Progress bar: 100% filled
  - Header: "Almost done!"
  - Subheader: "Create your account to save your data securely"
  - Phone number input:
    - Country code selector: "+91 🇮🇳" (default India, dropdown for others)
    - Input field: "Enter mobile number" (numeric, 10 digits)
  - Alternative options:
    - Divider: "OR"
    - "Continue with Google" button (white with Google logo)
    - "Continue with Apple" button (black with Apple logo, iOS only)
  - Terms checkbox: "I agree to Terms of Service and Privacy Policy"
  - Primary CTA: "Send OTP" button (enabled after valid phone + checkbox)
  - Back button

- **User Actions:**
  1. User taps phone input field → Numeric keyboard appears
  2. User enters: "9876543210"
  3. User checks terms checkbox
  4. User taps "Send OTP"

- **Validation Rules:**
  ```javascript
  IF phoneNumber.length !== 10 THEN
      Show inline error: "Phone number must be 10 digits"
      Disable "Send OTP" button
  IF phoneNumber starts with 0,1,2,3,4,5 THEN
      Show error: "Invalid mobile number format"
  IF termsAgreed === false THEN
      Disable "Send OTP" button
      Show message: "Please agree to terms to continue"
  IF phoneNumber is valid AND termsAgreed THEN
      Enable "Send OTP" button
  ```

- **System Response:**
  1. Button shows loading spinner
  2. API call: POST /api/auth/send-otp
     ```json
     {
       "countryCode": "+91",
       "phoneNumber": "9876543210",
       "purpose": "registration"
     }
     ```
  3. Backend: Generates 6-digit OTP, sends via SMS
  4. Frontend: Receives success response
  5. Navigate to OTP Verification Screen
  6. Start 30-second countdown timer

- **Success Criteria:**
  - OTP sent successfully (API returns 200)
  - User receives SMS within 30 seconds
  - Timer starts counting down from 30

---

**Screen 7: OTP Verification**
- **Page Name:** `OTPVerificationScreen`
- **Route:** `/onboarding/verify-otp`
- **UI Elements:**
  - Header: "Enter verification code"
  - Subheader: "We sent a code to +91 9876543210" (editable link: "Change number")
  - OTP input: 6 boxes (auto-focus first box)
  - Timer: "Resend OTP in 0:28" (counts down)
  - "Resend OTP" button (disabled until timer reaches 0:00)
  - Primary CTA: "Verify" button (enabled after 6 digits entered)
  - Back button

- **User Actions:**
  1. User receives SMS: "Your FinFree OTP is 123456. Valid for 10 minutes."
  2. User enters OTP: "1" "2" "3" "4" "5" "6"
     - Auto-advances to next box after each digit
  3. After 6th digit: Auto-triggers verification (no need to tap "Verify")

- **Validation Rules:**
  ```javascript
  IF otp.length < 6 THEN
      Disable "Verify" button
  IF otp.length === 6 THEN
      Auto-trigger verification
  IF otpExpired (>10 minutes from SMS) THEN
      Show error: "OTP expired. Please request a new one."
      Enable "Resend OTP" button
  ```

- **System Response:**
  1. Show loading spinner overlay
  2. API call: POST /api/auth/verify-otp
     ```json
     {
       "phoneNumber": "+919876543210",
       "otp": "123456",
       "onboardingData": {
         "name": "Shruti",
         "language": "both",
         "incomeRange": "30k-50k",
         "categories": ["food", "shopping", "transport", "bills", "entertainment"],
         "goal": {
           "name": "Gadget",
           "amount": 50000,
           "targetDate": "2026-08-28"
         }
       }
     }
     ```
  3. Backend validates OTP:
     - IF valid: Create user account, return auth token
     - IF invalid: Return error

  4. **IF OTP valid:**
     - Save auth token to secure storage (Keychain/Keystore)
     - Navigate to Welcome Completion Screen
     - Track event: "Onboarding_Completed"

  5. **IF OTP invalid:**
     - Show error state (see ERROR STATES below)

- **Success Criteria:**
  - OTP verified successfully
  - User account created in database
  - Auth token stored locally
  - User ready for main app experience

---

**Screen 8: Welcome Completion (Success)**
- **Page Name:** `OnboardingCompleteScreen`
- **Route:** `/onboarding/complete`
- **UI Elements:**
  - Success animation: Lottie `onboarding_success.json` celebration (plays once)
  - Header: "Welcome Shruti! 🎉"
  - Personalized message: "You're on your way to saving ₹50,000"
  - Next steps card:
    - "Log your first expense to see where your money goes"
    - Icon: 📝
  - Primary CTA: "Log Expense" button (green)
  - Secondary CTA: "Explore App" button (outline, gray)

- **User Actions:**
  1. User views success animation (auto-plays)
  2. User taps "Log Expense"

- **System Response:**
  - Save onboarding completion flag: `onboardingCompleted: true`
  - Navigate to Expense Entry Screen (bottom sheet modal)
  - Highlight amount input field
  - Show tooltip: "Enter the amount you spent"

- **Success Criteria:**
  - Onboarding marked complete
  - User directed to first action (expense logging)
  - All onboarding data saved to backend

---

**ERROR STATES:**

**E1: Network Error During Phone Submission**
- **Trigger:** User taps "Send OTP" but no internet connection
- **Display:** Toast notification (bottom): "⚠️ No internet connection. Please check your network."
- **Recovery Actions:**
  1. User connects to internet
  2. User taps "Send OTP" again
  3. Flow resumes normally

**E2: Phone Number Already Registered**
- **Trigger:** Backend returns error: "Phone number already exists"
- **Display:** Inline error below phone input: "This number is already registered. Please login instead."
- **Recovery Actions:**
  1. User taps "Go to Login"
  2. Navigate to Login Screen with phone pre-filled

**E3: OTP Not Received (User Report)**
- **Trigger:** User waits >60 seconds, no SMS received
- **Display:** "Resend OTP" button enabled. "Try different number" text link.
- **Recovery Actions:**
  1. User taps "Resend OTP"
  2. User can retry up to 3 times
  3. After 3 attempts: "Having trouble? Contact Support" button

**E4: Invalid OTP Entered**
- **Trigger:** User enters wrong OTP, backend returns error
- **Display:**
  - All 6 OTP boxes shake animation (300ms)
  - OTP boxes turn red border
  - Error message: "Invalid code. Please try again."
  - Remaining attempts shown: "2 attempts remaining"
- **Recovery Actions:**
  1. User enters correct OTP → Proceeds normally
  2. After 3 failed attempts: Disable OTP entry for 5 minutes

**E5: Server Error (500) During Registration**
- **Trigger:** Backend server error during account creation
- **Display:**
  - Full-screen error overlay: "Oops! Something went wrong"
  - "Try Again" button + "Contact Support" text link
- **Recovery Actions:**
  1. User taps "Try Again" → System retries API call
  2. If fails again → Suggest contacting support with error ID

**E6: Session Timeout During Onboarding**
- **Trigger:** User leaves app on onboarding screen for >30 minutes
- **Display:** Modal: "Your session has expired for security. Please start again."
- **Recovery Actions:**
  1. Clear local onboarding state
  2. Navigate back to Welcome Screen

---

**EDGE CASES:**

**EC1: User Abandons Onboarding Mid-Way**
- **Scenario:** User exits app at Onboarding Screen 3 (categories)
- **Handling:**
  - Save progress locally: `onboardingStep: 3`, `partialData: {name, language, incomeRange}`
  - When user reopens app:
    ```javascript
    IF onboardingCompleted === false THEN
        IF onboardingStep exists THEN
            Show: "Continue where you left off" banner on Welcome Screen
            CTA: "Resume" button
            On tap: Navigate to saved onboardingStep
        ELSE
            Show: Normal "Get Started" flow
    ```

**EC2: User Taps Back Button During Onboarding**
- **Screens 2-5 (Onboarding Steps):** Back button visible; navigate to previous screen; data retained
- **Screen 6 (OTP Verification):** Back button shows "Change number" instead

**EC3: User Changes Language Mid-Onboarding**
- **Handling:** Language selector available in top-right of all onboarding screens; all UI text updates immediately; no data loss

**EC4: User Tries to Skip All Onboarding Steps**
- **Handling:** Only Screen 4 (Goal) has skip option; Screens 1-3 required; Screen 5 required for account creation

**EC5: Concurrent OAuth and Phone Registration**
- **Handling:** Warn user: "Switching login method will reset your progress. Continue?"

**EC6: User Enters Unrealistic Income (₹10 Crore/month)**
- **Handling:** Show confirmation dialog: "Is your monthly income really ₹10,00,00,000?" — flag account for manual review if confirmed

---

### 2.2 User Login

#### FLOW 2.2: Returning User Login

**Trigger:** Existing user opens app OR session expired

---

**HAPPY PATH:**

**Screen 1: Login Screen**
- **Page Name:** `LoginScreen`
- **Route:** `/login`
- **UI Elements:**
  - App logo (top)
  - Header: "Welcome back!"
  - Phone number input (+91 🇮🇳 dropdown)
  - Primary CTA: "Continue" button
  - Divider: "OR"
  - "Continue with Google" button
  - "Continue with Apple" button (iOS only)
  - Footer: "New to FinFree? Sign Up" (text link)

- **Validation Rules:**
  ```javascript
  IF phoneNumber.length !== 10 THEN
      Show error: "Enter valid 10-digit mobile number"
      Disable "Continue" button
  IF phoneNumber valid THEN
      Enable "Continue" button
  ```

- **System Response:**
  1. API call: POST /api/auth/login/send-otp
  2. Backend checks: IF phone exists → send OTP ELSE return "not_found"
  3. IF user exists: Navigate to OTP screen, start 30-second timer
  4. IF user not found: Show error state

---

**Screen 2: OTP Verification (Login)**
- **Page Name:** `LoginOTPScreen`
- **Route:** `/login/verify-otp`
- **UI Elements:**
  - Header: "Enter code to login"
  - 6-digit OTP input, Timer, "Verify & Login" button

- **System Response:**
  1. API call: POST /api/auth/login/verify-otp
  2. IF valid: Return auth token → Save → Navigate to Home Dashboard
  3. IF invalid: Show error

---

**ERROR STATES:**

**E1: Phone Number Not Found**
- Display: "Phone number not registered. Please sign up first."
- Recovery: Tap "Sign Up" → Navigate to Welcome Screen with phone pre-filled

**E2: Too Many OTP Requests**
- Display: "Too many attempts. Please try again after 1 hour."
- Recovery: Wait for cooldown OR contact support

**E3: Account Locked (Security)**
- Display: "Your account has been temporarily locked for security."
- Recovery: "Unlock via email" button OR contact support

---

**EDGE CASES:**

**EC1: User Forgets Which Login Method Used**
- Backend checks if phone linked to Google account
- Message: "This number is linked to Google. Please login with Google."

**EC2: User Session Expires While Using App**
- Redirect to Login Screen with message: "Your session expired. Please login again for security."
- Phone number pre-filled

---

### 2.3 Expense Tracking Flow

#### FLOW 2.3.1: Manual Expense Entry

**Trigger:** User taps "Add Expense" FAB (Floating Action Button) from any screen

---

**HAPPY PATH:**

**Screen: Expense Entry (Bottom Sheet)**
- **Page Name:** `ExpenseEntrySheet`
- **Route:** `/expense/add` (modal overlay)
- **Form fields:**
  1. **Amount input:** Numeric keyboard, ₹ prefix, 32px font size
  2. **Category selector:** Horizontal scrollable pills (active user categories)
  3. **Note (optional):** Text input, max 100 characters
  4. **Date picker:** Default Today, past 30 days selectable
  5. **Payment method:** Cash, Card, UPI, Bank Transfer, Other (default: UPI)
- Primary CTA: "Save" button (enabled only if amount >0)

- **Validation Rules:**
  ```javascript
  IF amount === 0 OR amount === null THEN
      Disable "Save" button
      Show hint: "Enter amount to continue"
  IF amount < 0 THEN
      Show error: "Amount cannot be negative"
  IF amount > 1000000 THEN
      Show confirmation: "Are you sure you spent ₹10,00,000?"
  IF category not selected THEN
      Auto-select "Other" category
  IF note.length > 100 THEN
      Show counter: "85/100" and prevent additional typing
  ```

- **System Response:**
  1. API call: POST /api/expenses
     ```json
     {
       "userId": "user123",
       "amount": 250,
       "category": "food",
       "note": "Lunch at Subway",
       "date": "2026-02-28",
       "paymentMethod": "upi",
       "createdAt": "2026-02-28T13:45:00Z"
     }
     ```
  2. Backend saves expense → Updates monthly totals → Checks budget thresholds
  3. Frontend: Success animation → Dismiss sheet → Update dashboard → Toast: "Expense added ✓"
  4. IF budget threshold reached (80%): Alert notification sent

---

**ERROR STATES:**

**E1: Network Error During Save**
- Toast: "⚠️ No internet. Expense saved offline and will sync when connected."
- Expense appears with "sync pending" indicator

**E2: Server Error (500)**
- Error toast: "Failed to save. Please try again."
- "Retry" button + "Save to Device Only" option

**E3: Duplicate Detection**
- Warning modal: "Duplicate expense detected. You already added ₹250 for Food today at 1:40 PM. Add anyway?"
- "Yes, Add" | "Cancel"

---

**EDGE CASES:**

**EC1: User Taps Cancel After Entering Data**
- IF amount > 0 AND not saved → "Discard expense?" | "Keep Editing" | "Discard"

**EC2: User Drags Sheet Down to Dismiss**
- IF data entered → Same as Cancel (show confirmation)

**EC3: User Switches Apps Mid-Entry**
- Data preserved; when user returns, sheet still open with data intact; auto-save draft (cleared after 24 hours)

**EC4: User Edits Past Date Expense**
- Allow past 30 days only; IF date = last month → warning shown

---

#### FLOW 2.3.2: Automatic SMS-Based Expense Capture

**Trigger:** User receives bank SMS notification about a transaction

---

**HAPPY PATH:**

**Background Process:**
- Prerequisites: SMS read permission granted (READ_SMS on Android)

**Step 1: SMS Received**
```
Rs 450.00 debited from A/c XX1234 on 28-Feb-26 
for UPI/SWIGGY/123456. Avl Bal: Rs 12,350.50 - HDFC Bank
```

**Step 2: SMS Parser Detects Transaction**
```javascript
IF SMS contains keywords: "debited", "credited", "spent", "withdrawn" THEN
    Extract: amount, merchant, date, bank
IF transaction type = "debit" → Proceed to categorization
IF transaction type = "credit" → Log as income
```

**Step 3: Auto-Categorization**
```javascript
merchantMappings = {
    "SWIGGY": "food", "ZOMATO": "food",
    "UBER": "transport", "OLA": "transport",
    "AMAZON": "shopping", "FLIPKART": "shopping",
    "NETFLIX": "subscriptions", "HOTSTAR": "subscriptions"
}
IF merchant in merchantMappings → use mapping
ELSE → Use NLP/ML model for unknown merchants
```

**Step 4: Create Expense + Notify User**
- API call: POST /api/expenses/auto-capture (with `source: "sms"`, `autoDetected: true`)
- Push notification: "Expense tracked: ₹450 - Food" with actions: "View" | "Edit Category"

**Success Criteria:**
- Expense captured within 1 minute of SMS receipt
- Category accuracy ≥85%

---

**ERROR STATES:**

**E1: SMS Permission Denied** → Auto-capture disabled; banner: "Enable SMS auto-capture for effortless tracking"

**E2: Failed to Parse SMS** → Silent log; backend team reviews weekly

**E3: Duplicate SMS Processing** → Check `smsId` already processed; skip if duplicate

**E4: Wrong Category Auto-Assigned** → User edits; system learns correction for future

---

**EDGE CASES:**

**EC1: Multiple Transactions in Quick Succession** → Batch notification: "5 new expenses tracked"

**EC2: SMS Received While Offline** → Queued locally; processed on reconnection

**EC3: User Already Manually Logged Same Transaction** → Duplicate detection algorithm (±₹10 tolerance, 15-min window); "Possible duplicate found" notification

**EC4: Income SMS Detected** → Create income entry; Notification: "Income tracked: ₹50,000 - Salary"

---

#### FLOW 2.3.3: Edit Existing Expense

**Trigger:** User taps an expense in the expense list

**HAPPY PATH:**

**Screen: Expense Detail (Bottom Sheet)**
- Pre-populated form with all expense fields
- "Added via SMS" badge if auto-captured
- Action buttons: "Save Changes" (green) | "Delete" (red text)

**System Response (on Save):**
- API call: PUT /api/expenses/{expenseId}
- Dashboard recalculates affected category budgets
- Toast: "Expense updated ✓"

**Delete Flow:**
- Confirmation dialog: "Delete this expense? This cannot be undone."
- API call: DELETE /api/expenses/{expenseId} (soft-delete)
- Undo snackbar: "Expense deleted. Undo" (5-second timer)
- Permanent deletion confirmed after 30-day data retention period

---

### 2.4 Budget Creation & Management

#### FLOW 2.4.1: First-Time Budget Setup

**Trigger:** User completes onboarding and sees "Set My Budget" CTA on dashboard

**Screen: Budget Setup**
- **Route:** `/budget/setup`
- Suggested amounts based on 50-30-20 rule from income
- Sliders for each category (₹0 - ₹40,000 range)
- Total allocation bar: Green if within income, Red if exceeds
- "Save Budget" button (disabled if total > income)

**Validation Rules:**
```javascript
IF totalBudget > monthlyIncome THEN
    Show warning: "Budget exceeds income by ₹{difference}. Adjust categories."
    Disable "Save Budget" button
IF totalBudget < monthlyIncome * 0.5 THEN
    Show tip: "Consider increasing Savings category."
```

**System Response:**
- API call: POST /api/budgets
- Success: Trophy icon with confetti
- Achievement unlocked: "Budget Creator" badge
- Navigate to Home Dashboard

---

#### FLOW 2.4.2: Budget Monitoring & Alerts

**Budget Check Decision Flow:**
```javascript
ON expense_added:
    percentageUsed = (currentMonthExpenses / categoryBudget) * 100

    IF percentageUsed >= 80 AND < 100 THEN
        // 80% threshold alert
        sendNotification("⚠️ Budget Alert: Food — 82% used")
        updateCategoryStatus("warning") // Yellow bar

    ELSE IF percentageUsed >= 100 THEN
        // Budget exceeded
        sendNotification("🚨 Budget Exceeded: Food — over by ₹2,450")
        updateCategoryStatus("exceeded") // Red bar
        decreaseHealthScore(5)

    // Check overall monthly budget
    IF overallPercentage >= 90 THEN
        sendNotification("💡 You've used 92% of monthly budget with 5 days left")
```

---

### 2.5 Goal Setting & Tracking Flow

#### FLOW 2.5.1: Create New Financial Goal

**Trigger:** User taps "Add Goal" button on Goals screen

**Screen: Goal Creation (3-step form)**
- **Route:** `/goals/create`

**Step 1: Goal Details**
- Quick goal pills: Emergency Fund, Vacation, Gadget, Wedding, Home, Education, Custom
- Goal icon selector grid

**Step 2: Target Amount**
- Amount input (₹ prefix)
- Optional category link

**Step 3: Timeline**
- Options: Pick Date | In X Months | No Deadline
- Auto-calculation: "Save ₹8,333/month for 6 months"

**Validation Rules:**
```javascript
IF targetAmount < 1000 THEN Show warning: "Minimum goal amount is ₹1,000"
IF targetDate < today THEN Show error: "Target date must be in the future"
IF requiredMonthlySavings > user.budget.savings * 2 THEN
    Show warning: "This requires 2x your savings budget. Adjust or extend timeline?"
```

**System Response:**
- API call: POST /api/goals
- Success: Goal card with fade-in + slide-up animation
- Navigate to Goal Detail Screen

---

#### FLOW 2.5.2: Contribute to Goal

**Trigger:** User taps "Add Money" button on goal card

**Screen: Add Contribution (Bottom Sheet)**
- Quick amount buttons: ₹1,000 | ₹2,500 | ₹5,000 | Custom
- Source selector: From Savings Category | From Other Income | External Transfer
- "Helper: Remaining to goal: ₹25,500"

**System Response:**
- API call: POST /api/goals/{goalId}/contributions
- Progress bar animates to new value (smooth 1s transition)
- Current amount count-up animation
- Check and trigger milestone celebrations

**Milestone Celebration Logic:**
```javascript
milestones = [25, 50, 75, 100]

FOR EACH milestone:
    IF previousPercentage < milestone AND newPercentage >= milestone THEN
        triggerCelebration(milestone)
        awardBadge(milestone)
        increaseHealthScore(5)  // +20 for 100%

        IF milestone === 100 THEN
            showFullScreenAnimation("fireworks")
            generateAchievementCertificate()
            awardBadge("Goal Master")
            increaseHealthScore(20)
```

---

**EDGE CASES:**

**EC1: User Contributes More Than Remaining Amount**
- Warning: "You're contributing ₹10,000 but only need ₹5,000 to reach goal."
- Options: "Yes, Add ₹10,000" | "Add Only ₹5,000" | "Cancel"

**EC2: User Withdraws Money from Goal**
- Warning modal with confirmation
- Track withdrawal in history
- Note: "Consider this only for emergencies"

---

## 3. NAVIGATION MAP

### 3.1 Primary Navigation (Bottom Tab Bar)

```
┌─────────────────────────────────────────────┐
│  [Home]  [Expenses]  [+]  [Goals]  [Learn]  │
└─────────────────────────────────────────────┘
```

| Tab | Route | Icon | Description |
|-----|-------|------|-------------|
| Home | `/home` | 🏠 | Central dashboard (default) |
| Expenses | `/expenses` | 💸 | Expense list & budget |
| Quick Add FAB | Modal | ➕ | Opens Expense Entry Sheet |
| Goals | `/goals` | 🎯 | Goals overview |
| Learn | `/learn` | 📚 | Education library |

---

### 3.2 Full App Navigation Hierarchy

```
App Root
│
├── [UNAUTHENTICATED ROUTES]
│   ├── Welcome Screen (/welcome)
│   │   ├── Login Screen (/login)
│   │   │   └── OTP Verification (/login/verify-otp)
│   │   └── Onboarding Flow (/onboarding)
│   │       ├── Step 1: Name & Language (/onboarding/step-1)
│   │       ├── Step 2: Income (/onboarding/step-2)
│   │       ├── Step 3: Categories (/onboarding/step-3)
│   │       ├── Step 4: Goal (/onboarding/step-4)
│   │       ├── Step 5: Account Creation (/onboarding/step-5)
│   │       └── OTP Verification (/onboarding/verify-otp)
│   └── Password Reset (/reset-password)
│
├── [AUTHENTICATED ROUTES]
│   │
│   ├── 🏠 HOME TAB (/home)
│   │   ├── Home Dashboard (default)
│   │   ├── → Profile Settings (/profile)
│   │   │   ├── Edit Profile
│   │   │   ├── Language Settings
│   │   │   ├── Notification Preferences
│   │   │   ├── Security Settings (Biometric, Change Password)
│   │   │   ├── Data & Privacy (Export, Delete Account)
│   │   │   └── Subscription & Billing (Premium)
│   │   ├── → Financial Health Detail (/health-score)
│   │   └── → Notifications Center (/notifications)
│   │
│   ├── 💸 EXPENSES TAB (/expenses)
│   │   ├── Expense List (default)
│   │   ├── → Expense Detail (/expenses/{id}) [Edit / Delete]
│   │   ├── → Budget Overview (/budget)
│   │   │   ├── Monthly Budget View
│   │   │   ├── Edit Budget (/budget/edit)
│   │   │   └── Budget History (/budget/history)
│   │   └── → Insights & Reports (/expenses/insights)
│   │       ├── Monthly Report, Category Analysis, Spending Trends
│   │       └── Export Report (PDF/CSV)
│   │
│   ├── ➕ QUICK ADD (Modal)
│   │   └── Expense Entry Sheet
│   │
│   ├── 🎯 GOALS TAB (/goals)
│   │   ├── Goals Overview (default)
│   │   ├── → Goal Detail (/goals/{id})
│   │   │   ├── Add Contribution
│   │   │   ├── Withdraw from Goal
│   │   │   ├── Edit Goal
│   │   │   └── Share Achievement
│   │   ├── → Goal Creation (/goals/create)
│   │   ├── → Turbo Mode (/goals/{id}/turbo)
│   │   └── → Savings Challenges (/challenges) [P1]
│   │
│   ├── 📚 LEARN TAB (/learn)
│   │   ├── Education Library (default)
│   │   ├── → Module Detail (/learn/module/{id})
│   │   │   ├── Content, Video, Quiz
│   │   │   └── Mark as Complete
│   │   ├── → My Progress (/learn/progress)
│   │   └── → Quiz Results (/learn/quiz/{moduleId}/results)
│   │
│   └── [ADDITIONAL SCREENS]
│       ├── Bills & Reminders (/bills)
│       │   ├── Calendar View, Add Bill, Mark as Paid
│       │   └── Subscription Tracker
│       ├── Emergency Fund Planner (/emergency-fund) [P1]
│       ├── Debt Tracker (/debt) [P1]
│       │   └── Debt Detail: Payoff Calculator, Snowball/Avalanche Strategy
│       ├── AI Financial Coach (/ai-coach) [P2]
│       ├── Bank Integration (/bank-accounts) [P2]
│       ├── Credit Score (/credit-score) [P2]
│       ├── Financial News (/news) [P2]
│       ├── Tax Dashboard (/tax) [P2]
│       ├── Shared Budget (/shared-budget) [P1]
│       ├── Achievements & Badges (/achievements)
│       ├── Referral Program (/referrals)
│       ├── Help & Support (/support)
│       └── About (/about)
```

---

### 3.3 Authentication Gates

```javascript
FUNCTION checkRouteAccess(route, userAuthStatus):

    publicRoutes = ["/welcome", "/login", "/onboarding/*", "/reset-password"]

    IF route IN publicRoutes THEN
        IF userAuthStatus === "authenticated" THEN
            REDIRECT to: "/home"
        ELSE
            ALLOW access

    ELSE IF route IN authenticatedRoutes THEN
        IF userAuthStatus === "authenticated" THEN
            ALLOW access
        ELSE
            REDIRECT to: "/login"
            SAVE intended route for post-login redirect
```

**Session Persistence:**
- Auth token stored in: Keychain (iOS) / Keystore (Android)
- Token expiry: 30 days (rolling refresh)
- Biometric authentication: Optional (Face ID / Fingerprint)
- Biometric fails 3x → Fallback to OTP login

---

## 4. SCREEN INVENTORY

### 4.1 Unauthenticated Screens

| Screen ID | Name | Route | Purpose |
|-----------|------|-------|---------|
| S1 | Welcome Screen | `/welcome` | First impression, signup/login entry |
| S2 | Login Screen | `/login` | Authenticate existing users |
| S3-S7 | Onboarding Steps 1–5 | `/onboarding/step-1` to `/step-5` | Collect personalization data |
| S8 | OTP Verification | `/onboarding/verify-otp` | Verify phone number |
| S9 | Onboarding Complete | `/onboarding/complete` | Success confirmation |
| S10 | Password Reset | `/reset-password` | Reset account credentials |

---

### 4.2 Authenticated Screens (Main App)

#### S11: Home Dashboard
- **Route:** `/home`
- **Key Sections:**
  - Greeting + Profile icon + Notification bell
  - Financial Health Score card (score, grade, trend)
  - Quick Stats grid (2×2): Spent, Remaining, Goals, Savings
  - Top Action Card (dynamic suggestions)
  - Category Budget Bars (scrollable, color-coded)
  - Recent Expenses (last 5)
  - Floating Action Button (➕)

- **State Variants:**
  - Loading → Skeleton screens
  - New User Empty State → "Log your first expense" CTA
  - Budget Not Set → "Set Your Budget" card
  - Goal Achieved → Celebration banner

---

#### S12: Expense List Screen
- **Route:** `/expenses`
- **Key UI:**
  - Month selector with total
  - Expenses grouped by date
  - Swipe left → Delete | Swipe right → Edit
  - Filter modal (category, amount, payment, date range)

- **State Variants:**
  - Loading → Skeleton rows
  - Empty State → "No expenses yet this month"
  - Filtered → Filter chips with (×) to clear

---

#### S13: Expense Detail / Edit Sheet
- **Route:** `/expenses/{id}` (bottom sheet modal)
- Pre-populated form (Amount, Category, Note, Date, Payment)
- "Added via SMS" badge if auto-captured
- "Save Changes" (green) | "Delete" (red)
- Unsaved changes → Confirm before close

---

#### S14: Budget Overview Screen
- **Route:** `/budget`
- Overall budget summary (large progress circle)
- Category breakdown list with colored progress bars
- Status indicators: On Track | Warning | Exceeded
- "Add Category" button

---

#### S15: Budget Edit Screen
- **Route:** `/budget/edit`
- Sliders for each category (real-time total calculation)
- Total bar: Green ≤ income | Red > income
- "Save Budget" disabled if total exceeds income

---

#### S16: Insights & Reports Screen
- **Route:** `/expenses/insights`
- Monthly Summary Card (income vs expenses, net savings)
- Category Distribution (interactive pie chart)
- Spending Trend (line graph, daily/weekly)
- Top Merchants list
- Auto-generated Insights
- Export Report (PDF/CSV)

---

#### S17: Goals Overview Screen
- **Route:** `/goals`
- Active Goals (nearest deadline first): Progress bar, current/target, status
- Achieved Goals (collapsible, default collapsed)
- Empty State → "Set your first goal!" CTA
- Long-press goal → Quick menu (Edit, Delete, Share)

---

#### S18: Goal Detail Screen
- **Route:** `/goals/{id}`
- Large circular progress indicator
- "Add Money" (green) | "Withdraw" (outline) | "Activate Turbo Mode" (orange)
- Contribution history timeline with milestone badges
- Projection graph (current pace vs target pace)

- **State Variants:**
  - Just Created → "Add your first contribution!" prompt
  - Milestone Reached → Celebration animation
  - Goal Achieved → Full confetti + "GOAL ACHIEVED! 🏆" banner

---

#### S19: Goal Creation Screen
- **Route:** `/goals/create`
- 3-step form: Goal Name + Icon → Target Amount → Timeline
- "Step X of 3" progress indicator
- Monthly savings auto-calculation on Step 3

---

#### S20: Education Library Screen
- **Route:** `/learn`
- Learning Tracks (tabs): Budgeting | Saving | Debt | Investment | Tax
- Module cards: Status (Completed ✅ | In Progress 📖 | Locked 🔒)
- "Recommended for You" section
- Search modules by keyword

---

#### S21: Module Detail Screen
- **Route:** `/learn/module/{id}`
- Text content + illustrations + optional 2-min video
- Key Takeaways box (highlighted)
- "Take Quiz" button (required to unlock Next Module)
- Bookmark icon

- **State Variants:**
  - Quiz Not Taken → "Next Module" disabled
  - Quiz Passed → Module marked ✅, next unlocked
  - Quiz Failed → "Retake Quiz" button

---

#### S22: Quiz Screen
- **Route:** `/learn/quiz/{moduleId}`
- "Question X of 3" counter
- 4 multiple-choice options (A, B, C, D)
- "Next" enabled only after selection
- Auto-submit after Q3

---

#### S23: Quiz Results Screen
- **Route:** `/learn/quiz/{moduleId}/results`
- Score: "2 / 3 Correct" + percentage
- Passed (≥2/3): "✅ Quiz Passed!" + confetti
- Failed (<2/3): "📚 Keep Learning!" + Retake button
- Question review with explanations for wrong answers

---

#### S24: My Learning Progress Screen
- **Route:** `/learn/progress`
- Overall stats: Modules completed, Time spent, Streak 🔥
- Badges earned (visual grid)
- Track-by-track progress bars
- "Continue Learning" recommended next module

---

#### S25: Profile & Settings Screen
- **Route:** `/profile`
- Account: Phone, Email, Change Password
- Preferences: Language, Currency, Theme (Light/Dark/Auto)
- Notifications toggles per type
- Security: Biometric login, 2FA (Premium)
- Data & Privacy: Export data, Delete account
- Subscription: Free/Premium status, Upgrade CTA
- Support: FAQs, Contact, Report Bug, Rate App
- Logout button (bottom, red text)

---

### 4.3 Modal / Sheet Components

| ID | Name | Purpose |
|----|------|---------|
| S26 | Expense Entry Sheet | Quick expense logging from any screen |
| S27 | Contribution Sheet | Add money to financial goal |
| S28 | Withdrawal Sheet | Remove money from goal (with warning) |
| S29 | Filter Modal | Filter expense list by multiple criteria |
| S30 | Premium Paywall Modal | Upsell premium features |
| S31 | Confirmation Dialog | Generic confirm/cancel actions |
| S32 | Milestone Celebration Overlay | Full-screen milestone animation |

---

## 5. DECISION POINTS

### 5.1 Authentication & Authorization Decisions

```javascript
// D1: Initial App Launch Decision
ON app_launch:
    authToken = getStoredToken()

    IF authToken exists THEN
        IF tokenIsValid AND notExpired THEN
            NAVIGATE TO: Home Dashboard
        ELSE IF tokenExpired THEN
            TRY refreshToken():
                IF success → NAVIGATE TO: Home Dashboard
                ELSE → CLEAR token → NAVIGATE TO: Login Screen
    ELSE
        IF onboardingCompleted flag exists THEN
            NAVIGATE TO: Welcome Screen
            SHOW banner: "Continue where you left off"
        ELSE
            NAVIGATE TO: Welcome Screen


// D2: Protected Route Access Decision
FUNCTION checkProtectedRouteAccess(requestedRoute):
    IF user.isAuthenticated === false THEN
        SAVE requestedRoute to postLoginRedirect
        NAVIGATE TO: Login Screen
        RETURN blocked

    IF requestedRoute requires_premium AND user.isPremium === false THEN
        SHOW modal: Premium Paywall
        RETURN blocked

    IF requestedRoute requires_onboarding AND user.onboardingCompleted === false THEN
        NAVIGATE TO: last incomplete onboarding step
        RETURN blocked

    RETURN allowed


// D3: Social Login vs Phone Login Decision
ON login_method_selected:
    IF method === "google" OR "apple" THEN
        LAUNCH OAuth flow
        ON success:
            CHECK backend: user_exists_with_email
            IF exists → FETCH data → SAVE token → NAVIGATE TO: Home Dashboard
            ELSE → NAVIGATE TO: Onboarding Step 1 (pre-filled name + email)

    ELSE IF method === "phone" THEN
        ON phone_submitted:
            CHECK backend: user_exists_with_phone
            IF exists → SEND otp_for_login → OTP Screen
            ELSE → SHOW error: "Phone not registered" + "Sign Up" button
```

---

### 5.2 Expense Tracking Decisions

```javascript
// D4: SMS Auto-Capture Decision
ON sms_received(smsContent, sender):
    IF app.hasSMSPermission === false THEN RETURN
    IF sender NOT IN knownBankSenders THEN RETURN

    parsedData = parseSMS(smsContent)

    IF parsedData.type === "debit" THEN
        // Duplicate check
        IF smsHash already processed THEN RETURN

        category = categorizeMerchant(parsedData.merchant)
        createExpense({ ...parsedData, source: "sms", autoDetected: true })
        sendNotification("Expense tracked: ₹{amount} - {category}")

    ELSE IF parsedData.type === "credit" THEN
        createIncomeEntry({ ...parsedData })
        sendNotification("Income tracked: ₹{amount}")


// D5: Expense Categorization Decision
FUNCTION categorizeMerchant(merchantName):
    // Step 1: Exact merchant mapping
    IF merchantKey IN merchantMappings THEN RETURN mapping

    // Step 2: Keyword matching
    FOR EACH category, keywords IN keywordMap:
        IF merchantName.contains(keyword) THEN RETURN category

    // Step 3: User's historical corrections
    IF userCorrection exists THEN RETURN userCorrection

    // Step 4: ML model prediction
    IF mlModel.predict.confidence > 0.70 THEN RETURN prediction

    // Step 5: Default fallback
    RETURN "other"


// D6: Budget Alert Decision
ON expense_added(expenseId):
    percentageUsed = (categoryExpenses / categoryBudget) * 100

    IF percentageUsed >= 80 AND < 100 THEN
        IF not notified today THEN
            sendNotification("⚠️ Budget Alert: {category} — {percentage}% used")
            updateCategoryStatus("warning")

    ELSE IF percentageUsed >= 100 THEN
        overspendAmount = categoryExpenses - categoryBudget
        sendNotification("🚨 Budget Exceeded: {category} — over by ₹{overspendAmount}")
        updateCategoryStatus("exceeded")
        decreaseHealthScore(5)

    // Overall budget check
    overallPercentage = (totalMonthExpenses / totalBudget) * 100
    IF overallPercentage >= 90 THEN
        sendNotification("💡 You've used {percentage}% of monthly budget")
```

---

### 5.3 Goal Management Decisions

```javascript
// D7: Goal Progress Tracking Decision
ON contribution_added(goalId, contributionAmount):
    goal.currentAmount += contributionAmount
    newPercentage = (goal.currentAmount / goal.targetAmount) * 100

    FOR EACH milestone IN [25, 50, 75, 100]:
        IF previousPercentage < milestone AND newPercentage >= milestone THEN
            triggerMilestoneCelebration(milestone)
            awardBadge(milestone)
            increaseHealthScore(milestone === 100 ? 20 : 5)

            IF milestone === 100 THEN
                goal.status = "achieved"
                generateAchievementCertificate()
                showModal("GOAL ACHIEVED! 🏆")


// D8: Goal Status Evaluation Decision
FUNCTION evaluateGoalStatus(goalId):
    IF goal.targetDate === null THEN RETURN "flexible"

    daysRemaining = calculateDays(today, goal.targetDate)
    IF daysRemaining < 0 THEN
        RETURN goal.currentAmount >= goal.targetAmount ? "achieved_late" : "missed_deadline"

    requiredMonthlySavings = amountRemaining / monthsRemaining
    avgMonthlySavings = average of last 3 months contributions

    IF avgMonthlySavings >= required * 1.1 THEN RETURN "ahead_of_schedule"
    ELSE IF avgMonthlySavings >= required * 0.9 THEN RETURN "on_track"
    ELSE IF avgMonthlySavings >= required * 0.7 THEN RETURN "slightly_behind"
    ELSE RETURN "significantly_behind"


// D9: Goal Deadline Extension Decision
ON user_requests_deadline_extension(goalId, newTargetDate):
    IF newTargetDate <= today THEN SHOW error
    IF newTargetDate <= oldTargetDate THEN SHOW error

    newRequiredMonthlySavings = amountRemaining / newMonthsToGoal

    showConfirmation({
        message: "Moving deadline from {old} to {new}",
        details: ["Additional time: {months} months", "New monthly savings: ₹{amount}"]
    })

    IF user_confirms THEN
        goal.targetDate = newTargetDate
        goal.requiredMonthlySavings = newRequiredMonthlySavings
        saveGoal(goal)


// D10: Turbo Mode Activation Decision
ON user_activates_turbo_mode(goalId):
    suggestions = []
    FOR EACH discretionary_category IN ["food", "shopping", "entertainment"]:
        potentialSavings = currentBudget * 0.30  // 30% reduction
        suggestions.push(newBudget, potentialSavings)

    IF totalPotentialSavings >= requiredMonthlySavings THEN
        showTurboPlan(suggestions)
        ON user_accepts:
            applyNewBudgets(suggestions)
            goal.turboMode = true
            scheduleDailyTurboReminders(goalId)
            SHOW "Turbo Mode Activated! 🚀"
    ELSE
        SHOW warning: "Consider extending deadline or reducing target."
```

---

### 5.4 Financial Health Score Decisions

```javascript
// D11: Financial Health Score Calculation
FUNCTION calculateFinancialHealthScore(userId):

    // Component weights
    scores = {
        savingsRate:      0,  // 30% weight
        budgetAdherence:  0,  // 25% weight
        emergencyFund:    0,  // 20% weight
        goalsProgress:    0,  // 15% weight
        debtRatio:        0   // 10% weight
    }

    // 1. Savings Rate (30%)
    savingsRate = (monthlyIncome - monthlyExpenses) / monthlyIncome * 100
    scores.savingsRate = savingsRate >= 30 ? 100 : savingsRate >= 20 ? 80 :
                         savingsRate >= 10 ? 60 : savingsRate >= 5 ? 40 : 20

    // 2. Budget Adherence (25%)
    adherencePercentage = (categoriesWithinBudget / totalCategories) * 100
    scores.budgetAdherence = adherencePercentage

    // 3. Emergency Fund (20%)
    monthsCovered = currentEmergencyFund / avgMonthlyExpenses
    scores.emergencyFund = monthsCovered >= 6 ? 100 : monthsCovered >= 3 ? 80 :
                           monthsCovered >= 1 ? 60 : monthsCovered >= 0.5 ? 40 : 20

    // 4. Goals Progress (15%)
    scores.goalsProgress = avgGoalProgress across activeGoals

    // 5. Debt-to-Income (10%)
    debtRatio = (totalMonthlyEMI / monthlyIncome) * 100
    scores.debtRatio = debtRatio <= 10 ? 100 : debtRatio <= 30 ? 80 :
                       debtRatio <= 50 ? 60 : 30

    // Weighted total
    finalScore = ROUND(
        scores.savingsRate * 0.30 +
        scores.budgetAdherence * 0.25 +
        scores.emergencyFund * 0.20 +
        scores.goalsProgress * 0.15 +
        scores.debtRatio * 0.10
    )

    grade = finalScore >= 80 ? "A" : finalScore >= 60 ? "B" :
            finalScore >= 40 ? "C" : "D"

    saveHealthScore({ score: finalScore, grade, breakdown: scores })
    RETURN finalScore
```

---

### 5.5 Premium Feature Gating Decisions

```javascript
// D13: Premium Feature Access Decision
FUNCTION checkPremiumAccess(featureName):

    premiumFeatures = [
        "unlimited_goals",      // Free: 5 goals max
        "bank_integration",     // Free: manual only
        "credit_score_weekly",  // Free: monthly check
        "advanced_reports",     // Free: basic only
        "export_csv",           // Free: PDF only
        "ai_coach",             // Free: 10 queries/month
        "tax_dashboard",        // Premium exclusive
        "investment_tracking"   // Premium exclusive
    ]

    IF featureName IN premiumFeatures THEN
        IF user.isPremium AND subscription valid THEN RETURN "allowed"
        ELSE IF subscription expired THEN SHOW "Renew Premium" modal
        ELSE SHOW Paywall({
            pricing: "₹149/month or ₹1,499/year (Save 17%)",
            trialCTA: "Try Free for 7 Days"
        })
    ELSE
        RETURN "allowed"  // Free feature


// D14: Free Tier Limitations Decision
IF action === "create_goal" AND user.isNotPremium AND activeGoals >= 5 THEN
    SHOW: "Free users can have max 5 active goals. Upgrade for unlimited."

IF action === "export_report" AND format === "csv" AND user.isNotPremium THEN
    SHOW: "CSV export is Premium. Free users can export as PDF."
    OFFER: "Export as PDF" (free action)

IF action === "ai_coach_query" AND user.isNotPremium AND queriesThisMonth >= 10 THEN
    SHOW: "You've used all 10 free AI Coach queries this month."
```

---

## 6. ERROR HANDLING

### 6.1 Network Errors

#### E1: No Internet Connection

**Display:** Persistent orange banner at top — "You're offline. Changes will sync when connected."

```javascript
ON network_disconnected:
    offlineMode = true
    showPersistentBanner("You're offline")

    // Disable internet-required features:
    // - Dashboard refresh (show cached data)
    // - AI Coach
    // - Financial news

    // Enable offline-capable features:
    // - Manual expense entry (queue for sync)
    // - View cached expenses / budget / education modules

ON network_reconnected:
    hideBanner()
    showToast("Back online! Syncing your data... ✅")
    syncPendingActions()
    refreshDashboard()
    offlineMode = false
```

---

#### E2: Slow Network / Timeout

**Display:** Dialog after 30s — "This is taking longer than usual" with "Cancel" | "Keep Waiting" options

```javascript
WHILE retryCount < 3:
    TRY fetch(endpoint, timeout=30s)
    CATCH TimeoutError:
        retryCount++
        IF retryCount < 3 THEN
            showDialog("Retry or Cancel?")
            await sleep(2s)
        ELSE
            showError("Request Timed Out. Check your connection.")
```

---

### 6.2 API Errors

#### E3: Server Error (500)
- Display: Full-screen overlay — "Oops! Something went wrong" + Error ID
- Log to Sentry with: endpoint, userId, timestamp, statusCode
- Actions: "Try Again" | "Contact Support" (pre-filled error ID)
- Auto-dismiss after 30s if user doesn't act

#### E4: Bad Request (400) - Validation Error
- Single field error → Inline error below field + shake animation + focus field
- Multiple errors → Modal dialog with bulleted list

#### E5: Unauthorized (401) - Session Expired
- Clear auth token
- Save current route for post-login redirect
- Show modal: "Session Expired. Please login again." (non-dismissible)
- Auto-redirect to `/login` after 5 seconds

---

### 6.3 Form Validation Errors

#### E6: Invalid Phone Number
```javascript
ON phone_input_changed:
    IF cleaned.length < 10 THEN showError("Enter 10-digit number")
    IF cleaned.length > 10 THEN trim + showError("Must be 10 digits")
    IF starts with 0,1,2,3,4,5 THEN showError("Invalid mobile format")
    ELSE clearError() + enableSubmitButton()
```

#### E7: Budget Exceeds Income
```javascript
ON budget_value_changed:
    IF totalBudget > monthlyIncome THEN
        showWarningBanner("Budget exceeds income by ₹{difference}")
        showSuggestions(top 3 categories, recommend 20% reduction each)
        disableButton("saveBudget")
        setTotalBarColor("red")
    ELSE
        hideWarningBanner()
        enableButton("saveBudget")
        setTotalBarColor("green")
```

---

### 6.4 User-Facing Error Message Guidelines

| Technical Error | User-Friendly Message |
|---|---|
| HTTP 500 Internal Server Error | "Oops! Something went wrong on our end. Please try again in a moment." |
| Phone number already exists | "This number is already registered. Please login instead." |
| OTP expired | "Your code expired (valid for 10 minutes). Request a new one?" |
| Rate limit exceeded | "You're doing that too often. Please wait a minute and try again." |
| Network timeout | "Request is taking longer than usual. Check your connection?" |
| Invalid JSON payload | "There was a problem processing your request. Please try again." |
| File size exceeds limit | "Photo is too large (max 5MB). Try a smaller image." |

> **Guidelines:** Be Human (avoid jargon) → Be Specific → Be Actionable → Be Encouraging (don't blame user)

---

### 6.5 Crash Recovery

```javascript
ON app_launch_after_crash:
    IF lastCrashWasWithin5Minutes THEN
        // Repeated crash — safe mode
        enableSafeMode()
        showDialog("App Recovered from Crash — Running in safe mode", "Continue | Report Problem")
    ELSE
        // Single crash — proceed normally
        navigateTo("/home")
        sendCrashReportSilently()
```

---

## 7. RESPONSIVE BEHAVIOR

### 7.1 Mobile (Primary Platform)

**Screen Sizes:**

| Size | Dimensions | Example Devices |
|------|-----------|-----------------|
| Small | 320×568 dp | iPhone SE |
| Medium | 375–414 × 667–896 dp | iPhone 11, Pixel 5 |
| Large | 428×926 dp+ | iPhone 14 Pro Max, Samsung S22 Ultra |

**Core Interaction Principles:**
- Touch targets: Minimum 44×44 dp (WCAG compliant)
- Spacing between tappable elements: ≥8 dp
- Swipe back: iOS standard gesture supported
- Navigation: Bottom tab bar (no hamburger menu)
- Modals: Bottom sheets for transient actions

---

### 7.2 Tablet (Future Support)

**Layout Adaptations:**

**Home Dashboard (Tablet Landscape):**
```
┌─────────────────────────────────────────────────┐
│  Header                                         │
├────────────────────┬────────────────────────────┤
│  Health Score      │  Quick Stats (4-card row)  │
├────────────────────┴────────────────────────────┤
│  Category Budget Bars (Grid — 2 columns)        │
├─────────────────────┬───────────────────────────┤
│  Recent Expenses    │  Upcoming Bills            │
└─────────────────────┴───────────────────────────┘
```

**Tablet-Specific Features:**
- Split-screen Master-Detail layout (expense list + detail side by side)
- Landscape mode supported
- Keyboard shortcuts: Cmd+N (New expense), Cmd+B (Budget), Cmd+G (Goals)

---

### 7.3 Desktop / Web (Future)

**Layout:**
```
┌──────┬────────────────────────────────────────────────┐
│ Side │  Header Bar (Logo, Search, Profile, Notif)     │
│ Nav  ├────────────────────────────────────────────────┤
│      │  Health Score │  Quick Stats (4-card row)      │
│ 🏠   ├────────────────────────────────────────────────┤
│ 💸   │  Category Budget Bars (3-column grid)          │
│ 🎯   ├──────────────────────┬─────────────────────────┤
│ 📚   │  Recent Expenses     │  Insights Chart          │
│ ⚙️   └──────────────────────┴─────────────────────────┘
└──────┘
Sidebar: 240px fixed | Content: flexible (max 1600px centered)
```

**Desktop-Specific Features:**
- Persistent left sidebar
- Hover tooltips and hover states
- Keyboard shortcuts panel (? to view all)
- Drag-and-drop receipt upload
- Multi-tab support

---

### 7.4 Screen Size Breakpoints

| Breakpoint | Range | Layout |
|---|---|---|
| XS (iPhone SE) | max-width: 374px | Single col, 14px base font |
| SM (Standard Phone) | 375–413px | Single col, 16px, 44px buttons |
| MD (Large Phone) | 414–767px | Single col, 48px buttons |
| LG (Tablet Portrait) | 768–1023px | 2-column, sidebar hidden |
| XL (Tablet Landscape) | 1024–1439px | 3-column, sidebar shown |
| Desktop | 1440px+ | 3-column wide, max-width 1600px |

---

### 7.5 Orientation Changes

```javascript
ON orientation_changed:
    IF device.isTablet THEN
        IF landscape → enableSplitScreen() → showMasterDetailLayout()
        IF portrait → disableSplitScreen() → showSingleColumnLayout()

    ELSE IF device.isPhone THEN
        IF screen === "insights_report" AND landscape THEN
            expandChart()
            hideBottomNav()
        IF portrait THEN
            restoreChartSize()
            showBottomNav()
```

---

## 8. ANIMATIONS & TRANSITIONS

### 8.1 Screen Transitions

#### T1: Navigate Between Screens (Push)
- **Animation:** Slide Left
- **Duration:** 300ms
- **Easing:** `cubic-bezier(0.4, 0.0, 0.2, 1)`
- Current screen slides out left (opacity → 0.5); new screen slides in from right

#### T2: Navigate Back (Pop)
- **Animation:** Slide Right
- **Duration:** 300ms
- **Easing:** Same as Push
- Current screen slides out right; previous screen restores from left

---

### 8.2 Modal / Sheet Transitions

#### T3: Bottom Sheet Slide Up
- **Duration:** 350ms
- **Easing:** Spring with bounce (`spring(1, 80, 10, 0)`)
- Scrim overlay fades in (opacity 0 → 0.4) simultaneously
- Drag-to-dismiss: threshold 100px downward OR velocity >500

```javascript
dismissBottomSheet():
    animateSheet({ transform: "translateY(100%)", duration: 300, easing: "easeIn" })
    hideScrim({ opacity: 0, duration: 300 })
    setTimeout(() => removeSheet(), 300)
```

---

### 8.3 Loading States

#### T4: Button Loading Spinner
```
Default → Loading (spinner rotates) → Success (checkmark scale 0→1) → Reset
Duration: 200ms | 500ms | 300ms | 200ms
```

#### T5: Skeleton Loading (Shimmer Effect)
```css
.skeleton {
    background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
    background-size: 200% 100%;
    animation: shimmer 1.5s infinite;
}
@keyframes shimmer {
    0% { background-position: 200% 0; }
    100% { background-position: -200% 0; }
}
```

---

### 8.4 Success Animations

#### T6: Confetti Celebration (Goal milestone, onboarding complete)
- 80 confetti particles, random colors and sizes
- Fall from top with gravity + horizontal drift
- 1–2 full rotations while falling
- Fade out after 3.5 seconds
- Auto-dismiss overlay

#### T7: Checkmark Success
1. Green circle scales in (0 → 1, 200ms, easeOut)
2. Checkmark SVG path draws (strokeDashoffset 50 → 0, 300ms, easeInOut, delay 200ms)
3. Pulse animation: scale 1 → 1.1 → 1 (200ms, delay 500ms)

---

### 8.5 Micro-interactions

#### T8: Button Press Feedback
```
Touch Down: scale 1 → 0.95 | 100ms | easeOut
Touch Up:   scale 0.95 → 1 | 100ms | easeOut
```

#### T9: Swipe to Delete Expense
```javascript
enableSwipeToDelete(expenseRow):
    gestureStartX = 0

    ON touch_start(e):
        gestureStartX = e.touches[0].clientX

    ON touch_move(e):
        deltaX = gestureStartX - e.touches[0].clientX
        IF deltaX > 0 THEN
            translateRow(-deltaX)
            revealDeleteButton(deltaX / threshold * 100 %) // Reveal as user swipes

    ON touch_end(e):
        finalDelta = gestureStartX - e.changedTouches[0].clientX

        IF finalDelta > 80 THEN
            // Threshold crossed — delete action
            triggerHapticFeedback("light")
            animateRowSlideOut()
            confirmDelete(expenseRow)
        ELSE
            // Below threshold — snap back
            animateSnapBack(expenseRow)

FUNCTION animateRowSlideOut(row):
    animate(row, {
        transform: "translateX(-100%)",
        opacity: 0,
        duration: 250,
        easing: "easeIn"
    })
    setTimeout(() => removeRow(row), 250)

FUNCTION animateSnapBack(row):
    animate(row, {
        transform: "translateX(0)",
        duration: 200,
        easing: "spring"
    })
```

#### T10: Budget Bar Fill Animation
```javascript
// Triggered when dashboard loads or expense is added
ON budget_bar_render(category, percentageUsed):

    bar = getBudgetBar(category)

    // Determine bar color based on usage
    IF percentageUsed < 70 THEN color = "#22c55e"      // Green
    ELSE IF percentageUsed < 90 THEN color = "#f59e0b"  // Yellow
    ELSE IF percentageUsed < 100 THEN color = "#ef4444" // Red
    ELSE color = "#991b1b"                              // Dark Red (exceeded)

    // Animate bar fill from 0 to target
    animate(bar, {
        width: "0%" → "{percentageUsed}%",
        backgroundColor: color,
        duration: 800,
        easing: "easeOut",
        delay: 200 // Stagger per category
    })

    // If exceeded, add pulsing glow
    IF percentageUsed >= 100 THEN
        addPulseEffect(bar, {
            boxShadow: "0 0 8px rgba(153, 27, 27, 0.6)",
            repeatInterval: 2000
        })
```

#### T11: Number Count-Up Animation
```javascript
// Used for: monthly spend total, goal progress amount, health score
FUNCTION animateNumberCountUp(element, fromValue, toValue, duration=800):

    startTime = null
    diff = toValue - fromValue

    FUNCTION step(timestamp):
        IF !startTime THEN startTime = timestamp
        progress = Math.min((timestamp - startTime) / duration, 1)

        // Ease out cubic for natural deceleration
        eased = 1 - Math.pow(1 - progress, 3)
        currentValue = ROUND(fromValue + (diff * eased))

        element.textContent = formatCurrency(currentValue)

        IF progress < 1 THEN requestAnimationFrame(step)

    requestAnimationFrame(step)
```

---

## 9. ACCESSIBILITY GUIDELINES

### 9.1 Visual Accessibility

**Color Contrast:**
- All text must meet WCAG AA standard (minimum 4.5:1 ratio for normal text, 3:1 for large text)
- Budget bar colors (green/yellow/red) supplemented with text labels — never color alone
- Dark mode fully supported; all color values defined in both light/dark tokens

**Text Size:**
- Minimum body text: 14sp
- Minimum touch target labels: 12sp
- User can increase text size via system accessibility settings (app responds to Dynamic Type on iOS, Accessibility Font Size on Android)

**Icons:**
- All icons accompanied by text labels OR accessible `contentDescription`
- Tab bar icons always show both icon + label

---

### 9.2 Screen Reader Support

**Android (TalkBack) & iOS (VoiceOver):**

```javascript
// All interactive elements must have meaningful labels
<Button
    contentDescription="Add new expense"  // Android
    accessibilityLabel="Add new expense"  // iOS
    accessibilityHint="Opens the expense entry form"
/>

// Progress bars
<ProgressBar
    accessibilityLabel="Food budget: 82% used. ₹8,200 of ₹10,000 spent."
    role="progressbar"
    aria-valuenow={82}
    aria-valuemin={0}
    aria-valuemax={100}
/>

// Goal progress
<CircularProgress
    accessibilityLabel="Laptop goal: 59% complete. ₹29,500 of ₹50,000 saved."
/>
```

**Announcement on Dynamic Changes:**
```javascript
// Announce budget alerts to screen readers
ON budget_exceeded:
    announceForAccessibility("Alert: Food budget exceeded by ₹2,450")

// Announce expense saved
ON expense_saved:
    announceForAccessibility("Expense of ₹250 for Food saved successfully")
```

---

### 9.3 Motor Accessibility

**Touch Targets:**
- Minimum size: 44×44 dp (WCAG 2.5.5)
- FAB (Add Expense): 56×56 dp for easy reach
- Swipe actions supplemented by tap-to-access menu (long press)

**Gesture Alternatives:**
- All swipe gestures (delete, dismiss) have button alternatives
- Swipe-to-delete: also accessible via "..." menu → Delete
- Bottom sheet drag-to-dismiss: also accessible via close button (×)

**Timeout Extensions:**
- OTP timer: Users with accessibility needs can request 2× timer duration in settings
- Auto-dismiss toasts: 5 seconds (default), adjustable to 10 seconds in accessibility settings

---

### 9.4 Cognitive Accessibility

- Clear, simple language (Flesch-Kincaid Grade Level ≤ 8)
- Progress indicators on all multi-step flows
- Undo actions available for all destructive operations
- Confirmation dialogs for irreversible actions (delete, account deletion)
- Consistent navigation patterns throughout app
- Inline help text on complex financial concepts (e.g., "What is the 50-30-20 rule?" tooltip)

---

## 10. PERFORMANCE BENCHMARKS

### 10.1 App Launch Targets

| Metric | Target | Measurement |
|--------|--------|-------------|
| Cold Start Time | <2 seconds | App icon tap → First meaningful paint |
| Warm Start Time | <500ms | Background → Foreground restore |
| Time to Interactive | <3 seconds | Dashboard fully interactive |
| Splash Screen Duration | 1–1.5 seconds | Fixed, no user wait beyond this |

---

### 10.2 Screen Load Targets

| Screen | Target Load Time | Notes |
|--------|-----------------|-------|
| Home Dashboard | <1.5s | Skeleton shown until data loads |
| Expense List | <1s | First 20 items; paginate beyond 50 |
| Budget Overview | <1s | Cached; refresh in background |
| Insights / Reports | <2s | Chart generation may take longer |
| Education Module | <1s | Text content; video lazy-loaded |
| Goal Detail | <500ms | Progress data lightweight |

---

### 10.3 API Response Targets

| API Endpoint | Target Response Time |
|---|---|
| POST /api/expenses | <500ms |
| GET /api/dashboard | <800ms |
| POST /api/auth/verify-otp | <1s |
| GET /api/goals | <500ms |
| GET /api/expenses/insights | <1.5s |
| POST /api/budgets | <500ms |

---

### 10.4 Offline Capability

| Feature | Offline Support |
|---------|----------------|
| View expenses (cached) | ✅ Yes |
| Add expense (queued sync) | ✅ Yes |
| View budget (cached) | ✅ Yes |
| View goals (cached) | ✅ Yes |
| View education modules (pre-loaded) | ✅ Yes |
| Dashboard refresh | ❌ No (shows last cached) |
| AI Coach | ❌ No |
| Financial news | ❌ No |
| Bank sync | ❌ No |

**Sync Queue Management:**
```javascript
// Pending actions stored in local DB with retry logic
pendingAction = {
    id: uuid(),
    endpoint: "/api/expenses",
    method: "POST",
    data: expenseData,
    createdAt: timestamp,
    retryCount: 0,
    maxRetries: 5,
    status: "pending"  // pending | syncing | synced | failed
}

// Retry with exponential backoff
retryDelays = [5s, 30s, 2min, 10min, 30min]
```

---

### 10.5 Image & Asset Optimization

- All category icons: SVG format (scalable, small file size)
- User profile photos: Compressed to max 500KB before upload
- Education module illustrations: WebP format (50% smaller than PNG)
- Lazy loading: All images below the fold loaded on scroll
- CDN: All static assets served via CDN (target latency <50ms)

---

## 11. ANALYTICS & EVENT TRACKING

### 11.1 Core Events

**Onboarding Events:**
```javascript
trackEvent("Onboarding_Started")
trackEvent("Onboarding_Step_Completed", { step: 1, name: "Name_Language" })
trackEvent("Onboarding_Step_Completed", { step: 2, name: "Income" })
trackEvent("Onboarding_Step_Completed", { step: 3, name: "Categories" })
trackEvent("Onboarding_Step_Completed", { step: 4, name: "Goal" })
trackEvent("Onboarding_Step_Completed", { step: 5, name: "Account_Creation" })
trackEvent("Onboarding_Completed", { timeToComplete: seconds, authMethod: "phone/google/apple" })
trackEvent("Onboarding_Abandoned", { lastStep: 3, reason: "app_closed" })
```

**Expense Events:**
```javascript
trackEvent("Expense_Added", {
    method: "manual" | "sms_auto",
    category: "food",
    amount_range: "200-500",  // Bucketed for privacy
    paymentMethod: "upi"
})
trackEvent("Expense_Edited", { field_changed: "category" })
trackEvent("Expense_Deleted", { method: "swipe" | "button" })
trackEvent("Expense_Undo_Deletion")
```

**Budget Events:**
```javascript
trackEvent("Budget_Created", { categories_count: 7 })
trackEvent("Budget_Updated", { categories_changed: 2 })
trackEvent("Budget_Alert_Viewed", { category: "food", percentage: 82 })
trackEvent("Budget_Exceeded", { category: "food", overspend_amount_range: "1k-5k" })
```

**Goal Events:**
```javascript
trackEvent("Goal_Created", { type: "gadget", has_deadline: true })
trackEvent("Goal_Contribution_Added", { amount_range: "1k-5k", source: "savings" })
trackEvent("Goal_Milestone_Reached", { milestone: 50 })
trackEvent("Goal_Completed", { months_taken: 6 })
trackEvent("Goal_Achievement_Shared", { platform: "whatsapp" })
trackEvent("Turbo_Mode_Activated")
```

**Education Events:**
```javascript
trackEvent("Module_Opened", { moduleId: "budgeting-101-3", track: "budgeting" })
trackEvent("Module_Completed", { moduleId, timeSpent: seconds })
trackEvent("Quiz_Taken", { moduleId, score: "2/3", passed: true, attempt: 1 })
trackEvent("Learning_Streak", { streak_days: 5 })
trackEvent("Badge_Earned", { badge: "Quiz_Master" })
```

**Premium Events:**
```javascript
trackEvent("Paywall_Shown", { feature: "unlimited_goals", source: "goal_creation" })
trackEvent("Premium_Trial_Started", { source: "paywall" })
trackEvent("Premium_Subscribed", { plan: "monthly" | "annual", amount: 149 | 1499 })
trackEvent("Premium_Cancelled", { reason: "too_expensive" | "not_useful" | "other" })
```

---

### 11.2 User Properties

```javascript
setUserProperties({
    user_id: anonymized_hash,
    registration_method: "phone" | "google" | "apple",
    income_range: "30k-50k",  // From onboarding
    plan: "free" | "premium",
    onboarding_completed: true,
    days_since_registration: 14,
    active_goals_count: 2,
    learning_modules_completed: 5,
    app_version: "1.0.0",
    platform: "android" | "ios",
    has_sms_permission: true
})
```

---

### 11.3 Funnel Tracking

**Onboarding Funnel:**
```
Welcome Screen → Step 1 → Step 2 → Step 3 → Step 4 → Step 5 → OTP → Complete
Track drop-off % at each step → Identify bottlenecks
```

**Budget Creation Funnel:**
```
Dashboard (Set Budget CTA seen) → Budget Setup → Budget Saved
```

**Premium Conversion Funnel:**
```
Paywall Shown → Trial Started → Trial Converted → Paid Subscriber → Renewal
```

---

## 12. LOCALIZATION & INTERNATIONALIZATION

### 12.1 Supported Languages (v1.0)

| Language | Code | Status |
|----------|------|--------|
| English | `en` | ✅ Primary |
| Hindi | `hi` | ✅ Primary |
| English + Hindi (Mixed) | `both` | ✅ Supported |

**Planned (v1.5+):** Tamil (`ta`), Telugu (`te`), Marathi (`mr`), Bengali (`bn`), Gujarati (`gu`)

---

### 12.2 String Management

```javascript
// All user-facing strings in translation files
// en.json
{
    "welcome.title": "Your Journey to Financial Freedom Starts Here",
    "onboarding.name.label": "What should we call you?",
    "expense.save.success": "Expense added ✓",
    "budget.alert.80": "You've used {{percentage}}% of your {{category}} budget",
    "goal.milestone.50": "Halfway There! 🎉 You've saved {{amount}} — 50% complete!"
}

// hi.json
{
    "welcome.title": "यहाँ से शुरू होती है आपकी Financial Freedom की यात्रा",
    "onboarding.name.label": "हम आपको किस नाम से बुलाएँ?",
    "expense.save.success": "खर्च जोड़ा गया ✓",
    "budget.alert.80": "आपने {{category}} बजट का {{percentage}}% उपयोग कर लिया है",
    "goal.milestone.50": "आधा रास्ता पार! 🎉 आपने ₹{{amount}} बचाए — 50% पूरा!"
}
```

---

### 12.3 Currency Formatting

```javascript
FUNCTION formatCurrency(amount, locale="en-IN"):
    IF amount >= 10000000 THEN
        RETURN "₹" + (amount / 10000000).toFixed(1) + " Cr"  // ₹1.5 Cr
    ELSE IF amount >= 100000 THEN
        RETURN "₹" + (amount / 100000).toFixed(1) + " L"     // ₹2.5 L
    ELSE IF amount >= 1000 THEN
        RETURN "₹" + (amount / 1000).toFixed(1) + "K"        // ₹40K
    ELSE
        RETURN "₹" + amount.toLocaleString("en-IN")           // ₹450

// Indian number formatting (2-2-3 grouping)
// 10,00,000 NOT 1,000,000
Intl.NumberFormat("en-IN", { style: "currency", currency: "INR" })
```

---

### 12.4 Date & Time Formatting

```javascript
// Date display formats
SHORT_DATE: "28 Feb"              // Used in expense rows
MEDIUM_DATE: "28 Feb 2026"        // Used in expense detail
LONG_DATE: "Saturday, 28 Feb 2026" // Used in reports
RELATIVE_DATE: "Today", "Yesterday", "3 days ago"  // Used in expense list headers

// Time formats (12-hour for India)
TIME: "1:45 PM"

// Month formats
MONTH_YEAR: "February 2026"       // Budget headers
SHORT_MONTH: "Feb '26"            // Chart labels
```

---

### 12.5 Right-to-Left (RTL) Support

- Not required for v1.0 (all supported languages are LTR)
- Architecture prepared for RTL: All layout uses `start/end` instead of `left/right`
- Flutter: `TextDirection.ltr` set globally; can override per locale in future

---

### 12.6 Locale-Specific Behavior

| Behavior | India (Default) |
|---|---|
| Currency symbol | ₹ (INR) |
| Default country code | +91 |
| Phone number format | 10 digits, starts with 6-9 |
| Date format | DD MMM YYYY |
| Week starts on | Monday |
| Income display | Lakhs (₹2.5L), Crores (₹1.5 Cr) |
| UPI payment option | Always shown (primary) |
| GST reference | Included in billing section |

---

## Document Changelog

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0 | 28 Feb 2026 | Product Team | Initial complete documentation |

---

*End of Application Flow Documentation — FinFree v1.0*
