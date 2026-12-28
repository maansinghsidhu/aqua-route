package com.northfield.aquaroute.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.northfield.aquaroute.data.local.AquaRoutePreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class BillingSku(
    val productId: String,
    val productType: String,
    val fallbackPriceLabel: String,
) {
    MONTHLY("aquaroute_pro_monthly", BillingClient.ProductType.SUBS, "$4.99/mo"),
    YEARLY("aquaroute_pro_yearly", BillingClient.ProductType.SUBS, "$34.99/yr"),
    LIFETIME("aquaroute_pro_lifetime", BillingClient.ProductType.INAPP, "$59.99"),
}

data class BillingUiState(
    val isConnecting: Boolean = false,
    val isPlayStoreAvailable: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val isEntitledPro: Boolean = false,
    val pricesBySku: Map<String, String> = BillingSku.entries.associate { it.productId to it.fallbackPriceLabel },
    val statusMessage: String? = null,
)

class PlayBillingManager(
    context: Context,
    private val preferences: AquaRoutePreferences,
) : PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val productDetailsCache = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient by lazy {
        val pendingParams = PendingPurchasesParams.newBuilder()
            .enableOneTimeProducts()
            .enablePrepaidPlans()
            .build()
        BillingClient.newBuilder(appContext)
            .setListener(this)
            .enablePendingPurchases(pendingParams)
            .build()
    }

    fun startAndRefresh() {
        if (billingClient.isReady) {
            scope.launch {
                queryProducts()
                refreshPurchases()
            }
            return
        }
        _state.update { it.copy(isConnecting = true) }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            _state.update { it.copy(isConnecting = false, isPlayStoreAvailable = true) }
                            scope.launch {
                                queryProducts()
                                refreshPurchases()
                            }
                        } else {
                            _state.update {
                                it.copy(
                                    isConnecting = false,
                                    isPlayStoreAvailable = false,
                                    statusMessage = billingResult.debugMessage.ifBlank { null },
                                )
                            }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isConnecting = false, isPlayStoreAvailable = false) }
                    }
                },
            )
        }.onFailure {
            _state.update { it.copy(isConnecting = false, isPlayStoreAvailable = false) }
        }
    }

    suspend fun refreshPurchases() {
        if (!billingClient.isReady) return
        val subsResult = withContext(Dispatchers.IO) {
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build(),
            )
        }
        val inAppResult = withContext(Dispatchers.IO) {
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build(),
            )
        }
        val allPurchases = subsResult.purchasesList + inAppResult.purchasesList
        reconcilePurchases(allPurchases)
    }

    fun launchPurchase(
        activity: Activity,
        sku: BillingSku,
    ): Boolean {
        if (!billingClient.isReady) {
            _state.update { it.copy(statusMessage = "Play Billing unavailable offline — use QA Pro Preview to test.") }
            return false
        }
        val details = productDetailsCache[sku.productId]
        if (details == null) {
            _state.update { it.copy(statusMessage = "Product catalog loading; try again in a moment.") }
            scope.launch { queryProducts() }
            return false
        }
        val builder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (sku.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _state.update { it.copy(statusMessage = "No active subscription offer found.") }
                return false
            }
            builder.setOfferToken(offerToken)
        } else {
            val offerToken = details.oneTimePurchaseOfferDetails?.offerToken
            if (!offerToken.isNullOrBlank()) {
                builder.setOfferToken(offerToken)
            }
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(builder.build()))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                scope.launch {
                    reconcilePurchases(purchases.orEmpty())
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase cancelled.") }
            }
            else -> {
                _state.update {
                    val msg = billingResult.debugMessage.ifBlank {
                        "Billing error (${billingResult.responseCode})"
                    }
                    it.copy(statusMessage = msg)
                }
            }
        }
    }

    suspend fun reconcilePurchases(purchases: List<Purchase>) {
        val validIds = BillingSku.entries.map { it.productId }.toSet()
        var hasPurchased = false
        var hasPending = false

        for (purchase in purchases) {
            val matchesSku = purchase.products.any { it in validIds }
            if (!matchesSku) continue
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    hasPurchased = true
                    if (!purchase.isAcknowledged && billingClient.isReady) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        withContext(Dispatchers.IO) {
                            billingClient.acknowledgePurchase(ackParams)
                        }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    hasPending = true
                }
                else -> Unit
            }
        }

        preferences.setBillingEntitledPro(hasPurchased)
        _state.update {
            it.copy(
                isEntitledPro = hasPurchased,
                hasPendingPurchase = hasPending,
                statusMessage = when {
                    hasPurchased -> "AquaRoute Pro active"
                    hasPending -> "Purchase pending Play Store confirmation"
                    else -> it.statusMessage
                },
            )
        }
    }

    private suspend fun queryProducts() {
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                BillingSku.entries
                    .filter { it.productType == BillingClient.ProductType.SUBS }
                    .map {
                        QueryProductDetailsParams.Product.newBuilder()
                            .setProductId(it.productId)
                            .setProductType(BillingClient.ProductType.SUBS)
                            .build()
                    },
            )
            .build()
        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                BillingSku.entries
                    .filter { it.productType == BillingClient.ProductType.INAPP }
                    .map {
                        QueryProductDetailsParams.Product.newBuilder()
                            .setProductId(it.productId)
                            .setProductType(BillingClient.ProductType.INAPP)
                            .build()
                    },
            )
            .build()

        val subsResult = withContext(Dispatchers.IO) { billingClient.queryProductDetails(subsParams) }
        val inAppResult = withContext(Dispatchers.IO) { billingClient.queryProductDetails(inAppParams) }

        val combined = (subsResult.productDetailsList.orEmpty()) + (inAppResult.productDetailsList.orEmpty())
        val updatedPrices = _state.value.pricesBySku.toMutableMap()
        for (details in combined) {
            productDetailsCache[details.productId] = details
            val price = if (details.productType == BillingClient.ProductType.SUBS) {
                details.subscriptionOfferDetails?.firstOrNull()?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice
            } else {
                details.oneTimePurchaseOfferDetails?.formattedPrice
            }
            if (!price.isNullOrBlank()) {
                updatedPrices[details.productId] = price
            }
        }
        _state.update { it.copy(pricesBySku = updatedPrices) }
    }
}
