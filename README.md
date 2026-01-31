# Loan Eligibility & Approval Planner – India

A comprehensive Android application for calculating loan eligibility and approval probability in India, built with modern Android development practices.

## Features

### Core Functionality
- **Loan Eligibility Calculator**: Input your financial details and get instant eligibility assessment
- **EMI Calculation**: Calculates monthly EMI using standard financial formulas
- **Debt-to-Income Ratio**: Analyzes your DTI to assess repayment capacity
- **Risk Classification**: Categorizes loans as Safe, Moderate, High Risk, or Likely Rejected
- **Approval Probability**: Provides a score out of 100 based on multiple factors
- **Maximum Safe Loan**: Suggests the maximum loan amount you can safely take
- **Financial Tips**: Personalized improvement suggestions

### Pro Features (In-App Purchase)
- **Compare Scenarios**: Side-by-side comparison of different loan scenarios
- **Save Borrowers**: Store multiple borrower profiles locally
- **PDF Reports**: Generate and export detailed loan analysis reports

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material 3
- **Architecture**: MVVM (Model-View-ViewModel)
- **State Management**: StateFlow
- **Navigation**: Navigation Compose
- **Billing**: Google Play Billing 7.0.0
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

## Project Structure

```
app/
├── src/main/
│   ├── java/com/zaheer/loaneligibility/
│   │   ├── billing/
│   │   │   └── BillingManager.kt          # Google Play Billing integration
│   │   ├── model/
│   │   │   ├── LoanInput.kt               # Input data model
│   │   │   └── LoanResult.kt              # Result data model
│   │   ├── ui/
│   │   │   ├── screen/
│   │   │   │   ├── InputScreen.kt         # Input form screen
│   │   │   │   └── ResultScreen.kt        # Results display screen
│   │   │   └── theme/
│   │   │       ├── Color.kt               # App colors
│   │   │       ├── Theme.kt               # Material theme
│   │   │       └── Type.kt                # Typography
│   │   ├── util/
│   │   │   └── LoanCalculator.kt          # Core calculation logic
│   │   ├── viewmodel/
│   │   │   └── LoanViewModel.kt           # State management
│   │   ├── MainActivity.kt                # Single activity entry point
│   │   └── Screen.kt                      # Navigation routes
│   └── res/
│       ├── values/
│       │   ├── colors.xml
│       │   ├── strings.xml
│       │   └── themes.xml
│       └── AndroidManifest.xml
├── build.gradle                            # App-level Gradle (Groovy)
└── proguard-rules.pro
```

## Building the Project

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 8 or higher
- Android SDK with API level 34

### Setup Instructions

1. **Clone the repository**
   ```bash
   git clone https://github.com/zaheerabbas7892034214-ai/Loan-Eligibility-Approval-Planner-India.git
   cd Loan-Eligibility-Approval-Planner-India
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an Existing Project"
   - Navigate to the cloned repository
   - Wait for Gradle sync to complete

3. **Configure Google Play Billing (Optional)**
   - For testing in-app purchases, configure your app in Google Play Console
   - Replace the product ID `loan_pro_unlock` with your configured product
   - Test using Google Play's test accounts

4. **Build and Run**
   ```bash
   ./gradlew assembleDebug
   ```
   Or use the "Run" button in Android Studio

## Usage

### Input Screen
1. Enter your monthly net income
2. Add any existing EMIs
3. Specify fixed monthly expenses
4. Set your credit score using the slider (300-900)
5. Enter desired loan amount
6. Specify loan tenure in months
7. Set the interest rate
8. Tap "Calculate Eligibility"

### Result Screen
View comprehensive analysis including:
- Monthly EMI amount
- Debt-to-Income ratio
- Disposable income
- Risk classification
- Approval probability score
- Recommended maximum loan amount
- Personalized financial tips

### Pro Features
Tap on any locked pro feature to initiate the purchase flow through Google Play Billing.

## Calculation Methodology

### EMI Formula
```
EMI = [P × r × (1 + r)^n] / [(1 + r)^n - 1]
```
Where:
- P = Principal loan amount
- r = Monthly interest rate (annual rate / 12 / 100)
- n = Loan tenure in months

### Risk Classification
Based on:
- Credit Score
- Debt-to-Income Ratio
- Disposable Income

### Approval Probability
Calculated using weighted scoring:
- Credit Score: 0-40 points
- DTI Ratio: 0-30 points
- Disposable Income: 0-20 points
- Income Stability: 0-10 points

## Design Philosophy

The app follows a clean, professional corporate design suitable for financial applications:
- **Minimal Color Palette**: Focused on blue tones for trust and professionalism
- **Clear Typography**: Easy-to-read fonts with proper hierarchy
- **Card-Based Layout**: Information organized in digestible chunks
- **Material 3**: Modern Android design guidelines

## Testing

The app includes comprehensive validation:
- Input field validation
- Edge case handling in calculations
- Billing state management
- Navigation flow testing

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Contact

For questions or support, please open an issue on GitHub.

## Disclaimer

This application provides estimates based on general lending criteria. Actual loan approval depends on multiple factors and lender-specific policies. Users should consult with financial advisors and lending institutions for accurate information.
