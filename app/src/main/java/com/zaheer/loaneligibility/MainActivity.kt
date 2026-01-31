package com.zaheer.loaneligibility

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.zaheer.loaneligibility.billing.BillingManager
import com.zaheer.loaneligibility.ui.screen.InputScreen
import com.zaheer.loaneligibility.ui.screen.ResultScreen
import com.zaheer.loaneligibility.ui.theme.LoanEligibilityTheme
import com.zaheer.loaneligibility.viewmodel.LoanViewModel

class MainActivity : ComponentActivity() {
    
    private val loanViewModel: LoanViewModel by viewModels()
    private lateinit var billingManager: BillingManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize billing manager
        billingManager = BillingManager(applicationContext)
        billingManager.initialize()
        
        setContent {
            LoanEligibilityTheme {
                val navController = rememberNavController()
                
                NavHost(
                    navController = navController,
                    startDestination = Screen.Input.route
                ) {
                    composable(Screen.Input.route) {
                        InputScreen(
                            viewModel = loanViewModel,
                            onNavigateToResult = {
                                navController.navigate(Screen.Result.route)
                            }
                        )
                    }
                    
                    composable(Screen.Result.route) {
                        ResultScreen(
                            viewModel = loanViewModel,
                            billingManager = billingManager,
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
    
    override fun onDestroy() {
        billingManager.endConnection()
        super.onDestroy()
    }
}
