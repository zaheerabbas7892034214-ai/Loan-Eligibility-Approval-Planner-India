# Project Summary: Loan Eligibility & Approval Planner - India

## Overview
This is a complete, production-grade Android Studio project for calculating loan eligibility and approval probability in India.

## Package Structure
**Package Name:** `com.zaheer.loaneligibility`

## Key Features Implemented

### 1. Core Calculation Engine (`util/LoanCalculator.kt`)
- EMI calculation using standard formula: `EMI = [P × r × (1 + r)^n] / [(1 + r)^n - 1]`
- Debt-to-Income (DTI) ratio calculation
- Risk classification (Safe, Moderate, High Risk, Likely Rejected)
- Approval probability scoring (0-100)
- Maximum safe loan amount recommendation
- Financial improvement tips generation

### 2. Input Screen (`ui/screen/InputScreen.kt`)
Fields:
- Monthly Net Income (₹)
- Existing EMIs (₹)
- Fixed Monthly Expenses (₹)
- Credit Score (300-900 slider)
- Desired Loan Amount (₹)
- Loan Tenure (months)
- Interest Rate (%)

Features:
- Real-time validation
- Error messages for invalid inputs
- Material 3 design with professional corporate styling

### 3. Result Screen (`ui/screen/ResultScreen.kt`)
Displays:
- Monthly EMI
- Debt-to-Income Ratio (%)
- Disposable Income
- Risk Classification (color-coded)
- Approval Probability Score (with progress bar)
- Maximum Safe Loan Amount
- Financial Improvement Tips (bullet list)

Pro Features (Locked):
- Compare Different Scenarios
- Save Multiple Borrowers
- Generate PDF Reports

### 4. MVVM Architecture
- **ViewModel** (`viewmodel/LoanViewModel.kt`): Manages state with StateFlow
- **Models** (`model/`):
  - `LoanInput.kt`: Input data class
  - `LoanResult.kt`: Result data class with RiskClassification enum
- **Views**: Composable functions for UI

### 5. Navigation
- Single Activity architecture (`MainActivity.kt`)
- Navigation Compose for screen transitions
- Two main screens: Input and Result

### 6. Billing Integration (`billing/BillingManager.kt`)
- Google Play Billing 7.0.0
- In-app purchase for 'loan_pro_unlock'
- SharedPreferences for persistent unlock state
- BillingState management with StateFlow
- Auto-reconnection on disconnect

### 7. Professional UI/UX
**Theme** (`ui/theme/`):
- Clean corporate colors (Blue primary, Gray secondary)
- Material 3 components
- Professional typography
- Risk-based color coding (Green=Safe, Orange=Moderate, Red=High Risk/Rejected)

## Technical Specifications

### Technology Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Architecture**: MVVM (Model-View-ViewModel)
- **State Management**: StateFlow
- **Navigation**: Navigation Compose
- **Billing**: Google Play Billing 7.0.0
- **Build System**: Gradle (Groovy DSL)

### SDK Requirements
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Compile SDK**: 34

### Dependencies
```gradle
// Core Android
androidx.core:core-ktx:1.12.0
androidx.lifecycle:lifecycle-runtime-ktx:2.7.0
androidx.activity:activity-compose:1.8.2

// Compose
androidx.compose:compose-bom:2023.10.01
androidx.compose.material3:material3

// Navigation
androidx.navigation:navigation-compose:2.7.6

// ViewModel
androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0

// Billing
com.android.billingclient:billing-ktx:7.0.0
```

## File Structure
```
app/
├── build.gradle                                    # App-level build configuration (Groovy)
├── proguard-rules.pro                             # ProGuard rules
├── src/main/
│   ├── AndroidManifest.xml                        # App manifest with permissions
│   ├── java/com/zaheer/loaneligibility/
│   │   ├── MainActivity.kt                        # Single activity entry point
│   │   ├── Screen.kt                              # Navigation routes
│   │   ├── billing/
│   │   │   └── BillingManager.kt                  # Google Play Billing
│   │   ├── model/
│   │   │   ├── LoanInput.kt                       # Input data model
│   │   │   └── LoanResult.kt                      # Result data model
│   │   ├── ui/
│   │   │   ├── screen/
│   │   │   │   ├── InputScreen.kt                 # Input form
│   │   │   │   └── ResultScreen.kt                # Results display
│   │   │   └── theme/
│   │   │       ├── Color.kt                       # Color definitions
│   │   │       ├── Theme.kt                       # Material theme
│   │   │       └── Type.kt                        # Typography
│   │   ├── util/
│   │   │   └── LoanCalculator.kt                  # Calculation engine
│   │   └── viewmodel/
│   │       └── LoanViewModel.kt                   # State management
│   └── res/
│       ├── mipmap-*/                              # App icons
│       └── values/
│           ├── colors.xml                         # Color resources
│           ├── strings.xml                        # String resources
│           └── themes.xml                         # Theme definitions
```

## Calculation Methodology

### EMI Formula
```
EMI = [P × r × (1 + r)^n] / [(1 + r)^n - 1]
```
Where:
- P = Principal loan amount
- r = Monthly interest rate
- n = Tenure in months

### Risk Classification Logic
- **LIKELY_REJECTED**: Credit Score < 550 OR DTI > 60% OR Disposable Income < 0
- **HIGH_RISK**: Credit Score < 650 OR DTI > 50% OR Disposable Income < ₹5,000
- **MODERATE**: Credit Score < 750 OR DTI > 40%
- **SAFE**: All other cases

### Approval Probability Scoring
- Credit Score contribution: 0-40 points
- DTI ratio contribution: 0-30 points
- Disposable income ratio: 0-20 points
- Income stability: 0-10 points
- **Total**: 0-100 points

## Build Instructions

1. **Prerequisites**:
   - Android Studio Hedgehog (2023.1.1) or later
   - JDK 8 or higher
   - Android SDK with API 34

2. **Clone and Open**:
   ```bash
   git clone <repository-url>
   cd Loan-Eligibility-Approval-Planner-India
   ```
   Open the project in Android Studio

3. **Sync Gradle**:
   Wait for Gradle sync to complete

4. **Build**:
   ```bash
   ./gradlew assembleDebug
   ```

5. **Run**:
   Click "Run" in Android Studio or use:
   ```bash
   ./gradlew installDebug
   ```

## Testing Billing (Optional)
To test in-app purchases:
1. Configure the app in Google Play Console
2. Create an in-app product with ID: `loan_pro_unlock`
3. Add test accounts in Google Play Console
4. Build and install the app on a device with the test account

## Future Enhancements
The Pro features UI is implemented but locked. To complete Pro features:
1. Implement scenario comparison logic
2. Add local database for borrower profiles
3. Integrate PDF generation library
4. Connect to BillingManager unlock state

## Notes
- All calculations are performed locally on device
- No network calls except for billing
- Data is not persisted (except Pro unlock status)
- App follows Material Design 3 guidelines
- Minimal and professional corporate design
- All strings are localized in `strings.xml`
