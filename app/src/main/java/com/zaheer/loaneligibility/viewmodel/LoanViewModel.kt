package com.zaheer.loaneligibility.viewmodel

import androidx.lifecycle.ViewModel
import com.zaheer.loaneligibility.model.LoanInput
import com.zaheer.loaneligibility.model.LoanResult
import com.zaheer.loaneligibility.util.LoanCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LoanViewModel : ViewModel() {
    
    private val _loanInput = MutableStateFlow(LoanInput())
    val loanInput: StateFlow<LoanInput> = _loanInput.asStateFlow()
    
    private val _loanResult = MutableStateFlow<LoanResult?>(null)
    val loanResult: StateFlow<LoanResult?> = _loanResult.asStateFlow()
    
    private val _validationErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val validationErrors: StateFlow<Map<String, String>> = _validationErrors.asStateFlow()
    
    fun updateMonthlyIncome(value: String) {
        val doubleValue = value.toDoubleOrNull() ?: 0.0
        _loanInput.value = _loanInput.value.copy(monthlyIncome = doubleValue)
    }
    
    fun updateExistingEmis(value: String) {
        val doubleValue = value.toDoubleOrNull() ?: 0.0
        _loanInput.value = _loanInput.value.copy(existingEmis = doubleValue)
    }
    
    fun updateFixedExpenses(value: String) {
        val doubleValue = value.toDoubleOrNull() ?: 0.0
        _loanInput.value = _loanInput.value.copy(fixedExpenses = doubleValue)
    }
    
    fun updateCreditScore(value: Int) {
        _loanInput.value = _loanInput.value.copy(creditScore = value)
    }
    
    fun updateDesiredLoanAmount(value: String) {
        val doubleValue = value.toDoubleOrNull() ?: 0.0
        _loanInput.value = _loanInput.value.copy(desiredLoanAmount = doubleValue)
    }
    
    fun updateLoanTenure(value: String) {
        val intValue = value.toIntOrNull() ?: 12
        _loanInput.value = _loanInput.value.copy(loanTenureMonths = intValue)
    }
    
    fun updateInterestRate(value: String) {
        val doubleValue = value.toDoubleOrNull() ?: 10.0
        _loanInput.value = _loanInput.value.copy(interestRate = doubleValue)
    }
    
    fun calculateEligibility(): Boolean {
        val errors = mutableMapOf<String, String>()
        
        with(_loanInput.value) {
            if (monthlyIncome <= 0) {
                errors["monthlyIncome"] = "Monthly income must be greater than 0"
            }
            if (desiredLoanAmount <= 0) {
                errors["desiredLoanAmount"] = "Loan amount must be greater than 0"
            }
            if (loanTenureMonths <= 0) {
                errors["loanTenureMonths"] = "Loan tenure must be greater than 0"
            }
            if (interestRate < 0 || interestRate > 50) {
                errors["interestRate"] = "Interest rate must be between 0 and 50"
            }
            if (creditScore < 300 || creditScore > 900) {
                errors["creditScore"] = "Credit score must be between 300 and 900"
            }
        }
        
        _validationErrors.value = errors
        
        if (errors.isEmpty()) {
            val result = LoanCalculator.calculateLoanEligibility(_loanInput.value)
            _loanResult.value = result
            return true
        }
        
        return false
    }
    
    fun resetCalculation() {
        _loanResult.value = null
        _validationErrors.value = emptyMap()
    }
}
