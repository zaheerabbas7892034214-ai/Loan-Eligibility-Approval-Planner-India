# Developer Quick Reference

## Quick Start

```bash
# Clone the repository
git clone <repository-url>
cd Loan-Eligibility-Approval-Planner-India

# Build the project
./gradlew assembleDebug

# Run on device/emulator
./gradlew installDebug
```

## Project Checklist

### ✅ Implemented Features
- [x] Complete Android Studio project structure
- [x] Kotlin with Jetpack Compose + Material 3
- [x] MVVM architecture with StateFlow
- [x] Single Activity with Navigation Compose
- [x] Input screen with all 7 required fields
- [x] Credit score slider (300-900)
- [x] Comprehensive input validation
- [x] Result screen with all 7 outputs
- [x] EMI calculation (standard formula)
- [x] Debt-to-Income ratio calculation
- [x] Disposable income calculation
- [x] Risk classification (4 levels)
- [x] Approval probability scoring (0-100)
- [x] Maximum safe loan recommendation
- [x] Financial improvement tips
- [x] Pro features UI (locked state)
- [x] Google Play Billing integration
- [x] SharedPreferences for Pro unlock persistence
- [x] Professional corporate design
- [x] Groovy build.gradle (NOT Kotlin DSL)

### 📝 To Complete (Optional Enhancements)
- [ ] Implement full scenario comparison logic
- [ ] Add Room database for borrower profiles
- [ ] Integrate PDF generation library
- [ ] Add unit tests for calculations
- [ ] Add UI tests for screens
- [ ] Add animations and transitions
- [ ] Add app icon assets (currently placeholder)
- [ ] Configure Google Play Console for billing testing

## Key Files Quick Reference

### Main Entry Point
- `MainActivity.kt` - Single activity, initializes billing and navigation

### ViewModels
- `LoanViewModel.kt` - State management for input/result screens

### UI Screens
- `InputScreen.kt` - Form with 7 input fields
- `ResultScreen.kt` - Display calculations and pro features

### Business Logic
- `LoanCalculator.kt` - All calculation formulas and logic

### Billing
- `BillingManager.kt` - Google Play Billing integration

### Models
- `LoanInput.kt` - Input data class
- `LoanResult.kt` - Result data class with RiskClassification enum

### Theme
- `Color.kt` - Color definitions
- `Theme.kt` - Material 3 theme setup
- `Type.kt` - Typography definitions

## Important Constants

### Package
```kotlin
com.zaheer.loaneligibility
```

### Billing Product ID
```kotlin
"loan_pro_unlock"
```

### SharedPreferences Key
```kotlin
"is_pro"
```

### Credit Score Range
```kotlin
300..900
```

### Risk Classification Thresholds
- **LIKELY_REJECTED**: Credit < 550 OR DTI > 60% OR Disposable < 0
- **HIGH_RISK**: Credit < 650 OR DTI > 50% OR Disposable < ₹5,000
- **MODERATE**: Credit < 750 OR DTI > 40%
- **SAFE**: All other cases

### Approval Probability Scoring
- Credit Score: 0-40 points
- DTI Ratio: 0-30 points
- Disposable Income: 0-20 points
- Income Stability: 0-10 points

## Common Tasks

### Add a New Input Field
1. Update `LoanInput.kt` data class
2. Add field in `InputScreen.kt`
3. Add update method in `LoanViewModel.kt`
4. Update validation logic if needed
5. Update calculator logic in `LoanCalculator.kt`

### Modify Calculation Logic
1. Update methods in `LoanCalculator.kt`
2. Test with various inputs
3. Update financial tips if needed

### Add a New Pro Feature
1. Add UI in `ResultScreen.kt`
2. Wrap in `ProFeatureCard` with lock overlay
3. Check `isProUser` state before enabling
4. Implement actual feature logic

### Customize Colors
1. Edit `Color.kt` for color definitions
2. Edit `colors.xml` for XML resources
3. Update theme in `Theme.kt`

### Add Strings
1. Edit `app/src/main/res/values/strings.xml`
2. Reference with `stringResource(R.string.your_string)`

## Testing Billing

### Setup Google Play Console
1. Create app in Google Play Console
2. Create in-app product with ID `loan_pro_unlock`
3. Set price and description
4. Add license testers

### Test Billing Flow
1. Use a test account
2. Build release APK signed with release key
3. Upload to internal test track
4. Install from Play Store
5. Test purchase flow

### Debug Billing Issues
- Check `BillingState` in logs
- Verify product ID matches
- Ensure billing permission in manifest
- Check Google Play Services on device

## Build Variants

### Debug Build
```bash
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

### Release Build
```bash
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release-unsigned.apk
```

## Dependencies

All dependencies are in `app/build.gradle`:
- Kotlin 1.9.20
- Compose BOM 2023.10.01
- Material 3
- Navigation Compose 2.7.6
- Lifecycle 2.7.0
- Billing 7.0.0

## Gradle Tasks

```bash
# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Install on device
./gradlew installDebug

# Run tests
./gradlew test

# Lint check
./gradlew lint
```

## Common Issues & Solutions

### Issue: Gradle sync fails
**Solution**: Check Android SDK is installed, update Gradle if needed

### Issue: Compose preview not showing
**Solution**: Build project first, then preview should work

### Issue: Billing not working
**Solution**: 
- Ensure app is signed with release key
- Product must be published in Google Play Console
- Use test account from license testing

### Issue: Navigation not working
**Solution**: Check Screen routes match in NavHost

### Issue: StateFlow not updating UI
**Solution**: Ensure using `collectAsState()` in composable

## Code Style

- Use Kotlin naming conventions
- Follow Material Design guidelines
- Keep composables small and focused
- Use preview annotations for composables
- Document complex business logic
- Use meaningful variable names

## Resources

- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Material 3 Guidelines](https://m3.material.io/)
- [Google Play Billing](https://developer.android.com/google/play/billing)
- [Navigation Compose](https://developer.android.com/jetpack/compose/navigation)

## Contact & Support

For issues or questions:
1. Check existing documentation
2. Review code comments
3. Open a GitHub issue
4. Contact the development team
