package com.zaheer.loaneligibility.billing

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import com.android.billingclient.api.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BillingManager(private val context: Context) {
    
    companion object {
        private const val PREFS_NAME = "loan_eligibility_prefs"
        private const val KEY_IS_PRO = "is_pro"
        private const val PRO_ITEM_ID = "loan_pro_unlock"
    }
    
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    private val _isProUser = MutableStateFlow(prefs.getBoolean(KEY_IS_PRO, false))
    val isProUser: StateFlow<Boolean> = _isProUser.asStateFlow()
    
    private val _billingState = MutableStateFlow<BillingState>(BillingState.Idle)
    val billingState: StateFlow<BillingState> = _billingState.asStateFlow()
    
    private var billingClient: BillingClient? = null
    
    fun initialize() {
        billingClient = BillingClient.newBuilder(context)
            .setListener { billingResult, purchases ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
                    handlePurchases(purchases)
                }
            }
            .enablePendingPurchases()
            .build()
        
        startConnection()
    }
    
    private fun startConnection() {
        billingClient?.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _billingState.value = BillingState.Connected
                    queryPurchases()
                } else {
                    _billingState.value = BillingState.Error("Billing setup failed")
                }
            }
            
            override fun onBillingServiceDisconnected() {
                _billingState.value = BillingState.Disconnected
                // Try to reconnect
            }
        })
    }
    
    private fun queryPurchases() {
        billingClient?.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        ) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                handlePurchases(purchases)
            }
        }
    }
    
    private fun handlePurchases(purchases: List<Purchase>) {
        for (purchase in purchases) {
            if (purchase.products.contains(PRO_ITEM_ID) && purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                if (!purchase.isAcknowledged) {
                    acknowledgePurchase(purchase)
                }
                unlockProFeatures()
            }
        }
    }
    
    private fun acknowledgePurchase(purchase: Purchase) {
        val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        
        billingClient?.acknowledgePurchase(acknowledgePurchaseParams) { billingResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                unlockProFeatures()
            }
        }
    }
    
    fun launchPurchaseFlow(activity: Activity) {
        _billingState.value = BillingState.Loading
        
        val queryProductDetailsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRO_ITEM_ID)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            )
            .build()
        
        billingClient?.queryProductDetailsAsync(queryProductDetailsParams) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && productDetailsList.isNotEmpty()) {
                val productDetails = productDetailsList[0]
                
                val productDetailsParamsList = listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(productDetails)
                        .build()
                )
                
                val billingFlowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(productDetailsParamsList)
                    .build()
                
                val launchResult = billingClient?.launchBillingFlow(activity, billingFlowParams)
                
                if (launchResult?.responseCode != BillingClient.BillingResponseCode.OK) {
                    _billingState.value = BillingState.Error("Failed to launch purchase flow")
                }
            } else {
                _billingState.value = BillingState.Error("Product not available")
            }
        }
    }
    
    private fun unlockProFeatures() {
        prefs.edit().putBoolean(KEY_IS_PRO, true).apply()
        _isProUser.value = true
        _billingState.value = BillingState.PurchaseSuccess
    }
    
    fun endConnection() {
        billingClient?.endConnection()
    }
    
    sealed class BillingState {
        object Idle : BillingState()
        object Loading : BillingState()
        object Connected : BillingState()
        object Disconnected : BillingState()
        object PurchaseSuccess : BillingState()
        data class Error(val message: String) : BillingState()
    }
}
