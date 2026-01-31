package com.zaheer.loaneligibility.model

data class LoanInput(
    val monthlyIncome: Double = 0.0,
    val existingEmis: Double = 0.0,
    val fixedExpenses: Double = 0.0,
    val creditScore: Int = 600,
    val desiredLoanAmount: Double = 0.0,
    val loanTenureMonths: Int = 12,
    val interestRate: Double = 10.0
)
