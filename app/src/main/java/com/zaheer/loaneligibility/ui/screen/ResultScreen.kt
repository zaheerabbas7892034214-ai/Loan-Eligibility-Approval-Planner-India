package com.zaheer.loaneligibility.ui.screen

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zaheer.loaneligibility.billing.BillingManager
import com.zaheer.loaneligibility.model.RiskClassification
import com.zaheer.loaneligibility.ui.theme.*
import com.zaheer.loaneligibility.viewmodel.LoanViewModel
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    viewModel: LoanViewModel,
    billingManager: BillingManager,
    onNavigateBack: () -> Unit
) {
    val loanResult by viewModel.loanResult.collectAsState()
    val isProUser by billingManager.isProUser.collectAsState()
    val billingState by billingManager.billingState.collectAsState()
    val context = LocalContext.current
    
    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = 0
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Eligibility Report") },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.resetCalculation()
                        onNavigateBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        loanResult?.let { result ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // EMI Card
                ResultCard(
                    title = "Monthly EMI",
                    value = currencyFormatter.format(result.monthlyEmi),
                    backgroundColor = MaterialTheme.colorScheme.primaryContainer
                )
                
                // DTI Ratio Card
                ResultCard(
                    title = "Debt-to-Income Ratio",
                    value = String.format("%.2f%%", result.debtToIncomeRatio),
                    backgroundColor = MaterialTheme.colorScheme.secondaryContainer
                )
                
                // Disposable Income Card
                ResultCard(
                    title = "Disposable Income",
                    value = currencyFormatter.format(result.disposableIncome),
                    subtitle = "After EMIs and expenses",
                    backgroundColor = MaterialTheme.colorScheme.tertiaryContainer
                )
                
                // Risk Classification Card
                val riskColor = when (result.riskClassification) {
                    RiskClassification.SAFE -> RiskSafe
                    RiskClassification.MODERATE -> RiskModerate
                    RiskClassification.HIGH_RISK -> RiskHigh
                    RiskClassification.LIKELY_REJECTED -> RiskRejected
                }
                
                val riskText = when (result.riskClassification) {
                    RiskClassification.SAFE -> "Safe"
                    RiskClassification.MODERATE -> "Moderate"
                    RiskClassification.HIGH_RISK -> "High Risk"
                    RiskClassification.LIKELY_REJECTED -> "Likely Rejected"
                }
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = riskColor.copy(alpha = 0.1f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Risk Classification",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = riskText,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = riskColor
                        )
                    }
                }
                
                // Approval Probability Card
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Approval Probability",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "${result.approvalProbability}",
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = " / 100",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextSecondary,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = result.approvalProbability / 100f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = when {
                                result.approvalProbability >= 70 -> RiskSafe
                                result.approvalProbability >= 50 -> RiskModerate
                                else -> RiskHigh
                            }
                        )
                    }
                }
                
                // Maximum Safe Loan Amount
                ResultCard(
                    title = "Maximum Safe Loan Amount",
                    value = currencyFormatter.format(result.maxSafeLoanAmount),
                    subtitle = "Based on 40% DTI ratio"
                )
                
                // Financial Tips
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Financial Improvement Tips",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        result.financialTips.forEach { tip ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = "• ",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = tip,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
                
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                
                // Pro Features Section
                Text(
                    text = "Pro Features",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                
                // Compare Scenarios
                ProFeatureCard(
                    title = "Compare Different Scenarios",
                    description = "Alter loan amounts, tenures, and rates for advanced comparisons",
                    isLocked = !isProUser,
                    onClick = {
                        if (!isProUser) {
                            billingManager.launchPurchaseFlow(context as Activity)
                        }
                    }
                )
                
                // Save Borrowers
                ProFeatureCard(
                    title = "Save Multiple Borrowers",
                    description = "Store profiles and retrieve prior analyses",
                    isLocked = !isProUser,
                    onClick = {
                        if (!isProUser) {
                            billingManager.launchPurchaseFlow(context as Activity)
                        }
                    }
                )
                
                // Generate PDF
                ProFeatureCard(
                    title = "Generate PDF Report",
                    description = "Export loan calculations, risks and outputs",
                    isLocked = !isProUser,
                    onClick = {
                        if (!isProUser) {
                            billingManager.launchPurchaseFlow(context as Activity)
                        }
                    }
                )
                
                // Show Pro unlock message if purchase was successful
                if (billingState is BillingManager.BillingState.PurchaseSuccess) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = ProAccent.copy(alpha = 0.2f)
                        )
                    ) {
                        Text(
                            text = "🎉 Pro Features Unlocked!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                
                // Calculate New Button
                Button(
                    onClick = {
                        viewModel.resetCalculation()
                        onNavigateBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = "Calculate New Scenario",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultCard(
    title: String,
    value: String,
    subtitle: String? = null,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold
            )
            subtitle?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProFeatureCard(
    title: String,
    description: String,
    isLocked: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isLocked) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Box {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (isLocked) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked",
                            tint = ProAccent
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                if (isLocked) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Unlock Pro to access this feature",
                        style = MaterialTheme.typography.labelLarge,
                        color = ProAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (isLocked) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(ProOverlay)
                )
            }
        }
    }
}
