package com.zaheer.loaneligibility.util

import com.zaheer.loaneligibility.model.LoanInput
import com.zaheer.loaneligibility.model.LoanResult
import com.zaheer.loaneligibility.model.RiskClassification
import kotlin.math.pow

object LoanCalculator {
    
    /**
     * Calculate EMI using the standard formula:
     * EMI = [P × r × (1 + r)^n] / [(1 + r)^n - 1]
     * where P = principal, r = monthly interest rate, n = tenure in months
     */
    fun calculateEmi(principal: Double, annualRate: Double, tenureMonths: Int): Double {
        if (principal <= 0 || tenureMonths <= 0) return 0.0
        
        val monthlyRate = annualRate / (12 * 100)
        if (monthlyRate == 0.0) return principal / tenureMonths
        
        val factor = (1 + monthlyRate).pow(tenureMonths)
        return (principal * monthlyRate * factor) / (factor - 1)
    }
    
    /**
     * Calculate comprehensive loan eligibility report
     */
    fun calculateLoanEligibility(input: LoanInput): LoanResult {
        // Calculate monthly EMI for the desired loan
        val monthlyEmi = calculateEmi(
            input.desiredLoanAmount,
            input.interestRate,
            input.loanTenureMonths
        )
        
        // Calculate total EMIs (existing + new loan EMI)
        val totalEmis = input.existingEmis + monthlyEmi
        
        // Calculate Debt-to-Income Ratio
        val dti = if (input.monthlyIncome > 0) {
            (totalEmis / input.monthlyIncome) * 100
        } else {
            100.0
        }
        
        // Calculate disposable income
        val disposableIncome = input.monthlyIncome - totalEmis - input.fixedExpenses
        
        // Determine risk classification
        val riskClassification = determineRiskClassification(dti, input.creditScore, disposableIncome)
        
        // Calculate approval probability
        val approvalProbability = calculateApprovalProbability(
            input.creditScore,
            dti,
            disposableIncome,
            input.monthlyIncome
        )
        
        // Calculate maximum safe loan amount (keeping DTI under 40%)
        val maxSafeLoanAmount = calculateMaxSafeLoanAmount(input)
        
        // Generate financial tips
        val financialTips = generateFinancialTips(input, dti, disposableIncome)
        
        return LoanResult(
            monthlyEmi = monthlyEmi,
            debtToIncomeRatio = dti,
            disposableIncome = disposableIncome,
            riskClassification = riskClassification,
            approvalProbability = approvalProbability,
            maxSafeLoanAmount = maxSafeLoanAmount,
            financialTips = financialTips
        )
    }
    
    private fun determineRiskClassification(
        dti: Double,
        creditScore: Int,
        disposableIncome: Double
    ): RiskClassification {
        return when {
            creditScore < 550 || dti > 60 || disposableIncome < 0 -> RiskClassification.LIKELY_REJECTED
            creditScore < 650 || dti > 50 || disposableIncome < 5000 -> RiskClassification.HIGH_RISK
            creditScore < 750 || dti > 40 -> RiskClassification.MODERATE
            else -> RiskClassification.SAFE
        }
    }
    
    private fun calculateApprovalProbability(
        creditScore: Int,
        dti: Double,
        disposableIncome: Double,
        monthlyIncome: Double
    ): Int {
        var score = 0
        
        // Credit score contribution (0-40 points)
        score += when {
            creditScore >= 800 -> 40
            creditScore >= 750 -> 35
            creditScore >= 700 -> 30
            creditScore >= 650 -> 20
            creditScore >= 600 -> 10
            else -> 0
        }
        
        // DTI contribution (0-30 points)
        score += when {
            dti <= 30 -> 30
            dti <= 40 -> 25
            dti <= 50 -> 15
            dti <= 60 -> 5
            else -> 0
        }
        
        // Disposable income contribution (0-20 points)
        val disposableRatio = if (monthlyIncome > 0) disposableIncome / monthlyIncome else 0.0
        score += when {
            disposableRatio >= 0.3 -> 20
            disposableRatio >= 0.2 -> 15
            disposableRatio >= 0.1 -> 10
            disposableRatio >= 0 -> 5
            else -> 0
        }
        
        // Income stability (0-10 points)
        score += when {
            monthlyIncome >= 100000 -> 10
            monthlyIncome >= 50000 -> 8
            monthlyIncome >= 30000 -> 5
            else -> 2
        }
        
        return score.coerceIn(0, 100)
    }
    
    private fun calculateMaxSafeLoanAmount(input: LoanInput): Double {
        // Target DTI of 40% for safe lending
        val targetDti = 40.0
        val maxTotalEmi = (input.monthlyIncome * targetDti) / 100
        val maxNewEmi = maxTotalEmi - input.existingEmis
        
        if (maxNewEmi <= 0) return 0.0
        
        // Calculate principal that results in maxNewEmi
        val monthlyRate = input.interestRate / (12 * 100)
        if (monthlyRate == 0.0) return maxNewEmi * input.loanTenureMonths
        
        val factor = (1 + monthlyRate).pow(input.loanTenureMonths)
        return (maxNewEmi * (factor - 1)) / (monthlyRate * factor)
    }
    
    private fun generateFinancialTips(
        input: LoanInput,
        dti: Double,
        disposableIncome: Double
    ): List<String> {
        val tips = mutableListOf<String>()
        
        if (dti > 40) {
            tips.add("Your DTI ratio is high. Consider reducing existing debts to improve your eligibility.")
        }
        
        if (input.creditScore < 700) {
            tips.add("Work on improving your credit score for better loan terms and approval chances.")
        }
        
        if (disposableIncome < 10000) {
            tips.add("Low disposable income detected. Consider reducing fixed expenses or increasing income.")
        }
        
        if (input.existingEmis > input.monthlyIncome * 0.3) {
            tips.add("Consider reducing existing debts before taking a new loan.")
        }
        
        if (input.loanTenureMonths < 24 && dti > 35) {
            tips.add("Consider a longer tenure to reduce monthly EMI burden.")
        }
        
        if (tips.isEmpty()) {
            tips.add("Your financial profile looks healthy. Maintain good credit behavior for future loans.")
            tips.add("Consider building an emergency fund equivalent to 6 months of expenses.")
        }
        
        return tips
    }
}
