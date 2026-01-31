package com.zaheer.loaneligibility.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zaheer.loaneligibility.viewmodel.LoanViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputScreen(
    viewModel: LoanViewModel,
    onNavigateToResult: () -> Unit
) {
    val loanInput by viewModel.loanInput.collectAsState()
    val validationErrors by viewModel.validationErrors.collectAsState()
    
    var monthlyIncome by remember { mutableStateOf("") }
    var existingEmis by remember { mutableStateOf("") }
    var fixedExpenses by remember { mutableStateOf("") }
    var creditScore by remember { mutableStateOf(loanInput.creditScore.toFloat()) }
    var desiredLoanAmount by remember { mutableStateOf("") }
    var loanTenure by remember { mutableStateOf("") }
    var interestRate by remember { mutableStateOf("") }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Loan Eligibility Calculator") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Enter Your Financial Details",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            // Monthly Income
            OutlinedTextField(
                value = monthlyIncome,
                onValueChange = {
                    monthlyIncome = it
                    viewModel.updateMonthlyIncome(it)
                },
                label = { Text("Monthly Net Income (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = validationErrors.containsKey("monthlyIncome"),
                supportingText = {
                    if (validationErrors.containsKey("monthlyIncome")) {
                        Text(validationErrors["monthlyIncome"] ?: "")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Existing EMIs
            OutlinedTextField(
                value = existingEmis,
                onValueChange = {
                    existingEmis = it
                    viewModel.updateExistingEmis(it)
                },
                label = { Text("Existing EMIs (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            
            // Fixed Expenses
            OutlinedTextField(
                value = fixedExpenses,
                onValueChange = {
                    fixedExpenses = it
                    viewModel.updateFixedExpenses(it)
                },
                label = { Text("Fixed Monthly Expenses (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            
            // Credit Score Slider
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Credit Score: ${creditScore.roundToInt()}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Slider(
                        value = creditScore,
                        onValueChange = {
                            creditScore = it
                            viewModel.updateCreditScore(it.roundToInt())
                        },
                        valueRange = 300f..900f,
                        steps = 59,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("300", style = MaterialTheme.typography.bodySmall)
                        Text("900", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            
            // Desired Loan Amount
            OutlinedTextField(
                value = desiredLoanAmount,
                onValueChange = {
                    desiredLoanAmount = it
                    viewModel.updateDesiredLoanAmount(it)
                },
                label = { Text("Desired Loan Amount (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = validationErrors.containsKey("desiredLoanAmount"),
                supportingText = {
                    if (validationErrors.containsKey("desiredLoanAmount")) {
                        Text(validationErrors["desiredLoanAmount"] ?: "")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Loan Tenure
            OutlinedTextField(
                value = loanTenure,
                onValueChange = {
                    loanTenure = it
                    viewModel.updateLoanTenure(it)
                },
                label = { Text("Loan Tenure (Months)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = validationErrors.containsKey("loanTenureMonths"),
                supportingText = {
                    if (validationErrors.containsKey("loanTenureMonths")) {
                        Text(validationErrors["loanTenureMonths"] ?: "")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Interest Rate
            OutlinedTextField(
                value = interestRate,
                onValueChange = {
                    interestRate = it
                    viewModel.updateInterestRate(it)
                },
                label = { Text("Interest Rate (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = validationErrors.containsKey("interestRate"),
                supportingText = {
                    if (validationErrors.containsKey("interestRate")) {
                        Text(validationErrors["interestRate"] ?: "")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Calculate Button
            Button(
                onClick = {
                    if (viewModel.calculateEligibility()) {
                        onNavigateToResult()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = "Calculate Eligibility",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
