# Architecture & Flow Diagram

## Application Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         MainActivity                            │
│                    (Single Activity)                            │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │                  Navigation Compose                       │  │
│  │  ┌────────────────┐          ┌────────────────┐          │  │
│  │  │  InputScreen   │ -------> │ ResultScreen   │          │  │
│  │  │                │          │                │          │  │
│  │  └────────────────┘          └────────────────┘          │  │
│  └───────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                           │
                           │ uses
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│                       LoanViewModel                             │
│                    (StateFlow Management)                       │
│  • loanInput: StateFlow<LoanInput>                             │
│  • loanResult: StateFlow<LoanResult?>                          │
│  • validationErrors: StateFlow<Map<String, String>>            │
│                                                                 │
│  Methods:                                                       │
│  • updateMonthlyIncome(), updateExistingEmis(), etc.           │
│  • calculateEligibility() -> Boolean                           │
│  • resetCalculation()                                          │
└─────────────────────────────────────────────────────────────────┘
                           │
                           │ uses
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│                      LoanCalculator                             │
│                   (Business Logic)                              │
│                                                                 │
│  Core Methods:                                                  │
│  • calculateEmi(principal, rate, tenure) -> Double             │
│  • calculateLoanEligibility(input) -> LoanResult               │
│                                                                 │
│  Private Methods:                                               │
│  • determineRiskClassification() -> RiskClassification         │
│  • calculateApprovalProbability() -> Int (0-100)               │
│  • calculateMaxSafeLoanAmount() -> Double                      │
│  • generateFinancialTips() -> List<String>                     │
└─────────────────────────────────────────────────────────────────┘
                           │
                           │ produces
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│                       Data Models                               │
│                                                                 │
│  LoanInput:                      LoanResult:                   │
│  • monthlyIncome                 • monthlyEmi                  │
│  • existingEmis                  • debtToIncomeRatio           │
│  • fixedExpenses                 • disposableIncome            │
│  • creditScore                   • riskClassification          │
│  • desiredLoanAmount             • approvalProbability         │
│  • loanTenureMonths              • maxSafeLoanAmount           │
│  • interestRate                  • financialTips               │
└─────────────────────────────────────────────────────────────────┘

## Billing Integration

┌─────────────────────────────────────────────────────────────────┐
│                      BillingManager                             │
│                                                                 │
│  StateFlow Properties:                                          │
│  • isProUser: StateFlow<Boolean>                               │
│  • billingState: StateFlow<BillingState>                       │
│                                                                 │
│  Methods:                                                       │
│  • initialize() - Setup billing client                         │
│  • launchPurchaseFlow(activity) - Start purchase              │
│  • queryPurchases() - Check existing purchases                │
│  • unlockProFeatures() - Persist to SharedPreferences         │
│                                                                 │
│  Persistence:                                                   │
│  SharedPreferences key "is_pro" = true/false                   │
└─────────────────────────────────────────────────────────────────┘
                           │
                           │ connects to
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│              Google Play Billing Service                        │
│              Product ID: loan_pro_unlock                        │
└─────────────────────────────────────────────────────────────────┘

## User Flow

┌──────────────┐
│  App Launch  │
└──────┬───────┘
       │
       ▼
┌──────────────────────────┐
│    Input Screen          │
│  • Enter financial data  │
│  • Validate inputs       │
│  • Adjust credit slider  │
└──────┬───────────────────┘
       │ [Calculate Button]
       ▼
┌──────────────────────────┐
│  LoanViewModel           │
│  • Validate all fields   │
│  • Call LoanCalculator   │
│  • Update result state   │
└──────┬───────────────────┘
       │ [If Valid]
       ▼
┌──────────────────────────────────────┐
│    Result Screen                     │
│  • Display all calculations          │
│  • Show risk classification          │
│  • Display financial tips            │
│  • Show locked Pro features          │
│    ┌─────────────────────────┐       │
│    │ [Unlock Pro] Button     │       │
│    └───────┬─────────────────┘       │
│            │                          │
└────────────┼──────────────────────────┘
             │ [If not Pro]
             ▼
┌──────────────────────────────────────┐
│   BillingManager                     │
│  • Launch purchase flow              │
│  • Handle purchase result            │
│  • Persist unlock state              │
│  • Update isProUser StateFlow        │
└──────────────────────────────────────┘

## Calculation Flow

Input Values
     │
     ▼
┌─────────────────────┐
│  Calculate EMI      │
│  Formula: EMI =     │
│  [P×r×(1+r)^n]/     │
│  [(1+r)^n-1]        │
└─────┬───────────────┘
      │
      ▼
┌─────────────────────┐
│ Calculate DTI       │
│ DTI = (Total EMIs / │
│  Monthly Income)×100│
└─────┬───────────────┘
      │
      ▼
┌─────────────────────┐
│ Calculate           │
│ Disposable Income   │
│ Income - EMIs -     │
│ Expenses            │
└─────┬───────────────┘
      │
      ▼
┌─────────────────────┐
│ Determine Risk      │
│ Classification      │
│ Based on DTI,       │
│ Credit Score, etc.  │
└─────┬───────────────┘
      │
      ▼
┌─────────────────────┐
│ Calculate Approval  │
│ Probability (0-100) │
│ Weighted scoring    │
└─────┬───────────────┘
      │
      ▼
┌─────────────────────┐
│ Calculate Max Safe  │
│ Loan (40% DTI cap)  │
└─────┬───────────────┘
      │
      ▼
┌─────────────────────┐
│ Generate Financial  │
│ Tips based on data  │
└─────┬───────────────┘
      │
      ▼
   LoanResult
   (Complete)

## Theme & Styling

Material 3 Design System
     │
     ├─ Colors
     │   ├─ Primary: Blue (#1565C0)
     │   ├─ Secondary: Gray (#455A64)
     │   ├─ Background: Light (#FAFAFA)
     │   └─ Risk Colors:
     │       ├─ Safe: Green (#2E7D32)
     │       ├─ Moderate: Orange (#F57C00)
     │       ├─ High: Red (#D32F2F)
     │       └─ Rejected: Dark Red (#B71C1C)
     │
     ├─ Typography
     │   ├─ Display: Bold, 28-32sp
     │   ├─ Title: SemiBold, 18-22sp
     │   └─ Body: Regular, 14-16sp
     │
     └─ Components
         ├─ Cards with elevation
         ├─ Outlined text fields
         ├─ Material buttons
         ├─ Sliders with labels
         └─ Linear progress indicators
