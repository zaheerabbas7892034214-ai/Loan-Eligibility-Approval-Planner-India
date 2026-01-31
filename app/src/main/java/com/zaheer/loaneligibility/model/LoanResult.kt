package com.zaheer.loaneligibility.model

data class LoanResult(
    val monthlyEmi: Double,
    val debtToIncomeRatio: Double,
    val disposableIncome: Double,
    val riskClassification: RiskClassification,
    val approvalProbability: Int,
    val maxSafeLoanAmount: Double,
    val financialTips: List<String>
)

enum class RiskClassification {
    SAFE,
    MODERATE,
    HIGH_RISK,
    LIKELY_REJECTED
}
