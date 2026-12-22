package com.cointrend.domain.features.pricealerts

import com.cointrend.domain.features.pricealerts.models.PriceAlert
import com.cointrend.domain.features.pricealerts.models.PriceAlertState
import com.cointrend.domain.models.Currency
import kotlinx.coroutines.flow.Flow

interface PriceAlertsRepository {

    fun getPriceAlertFlow(coinId: String): Flow<PriceAlert?>
    suspend fun getPriceAlerts(): Result<List<PriceAlert>>
    suspend fun setPriceAlert(alert: PriceAlert): Result<Unit>
    suspend fun removePriceAlert(coinId: String): Result<Unit>
    suspend fun updatePriceAlertState(coinId: String, state: PriceAlertState): Result<Unit>

    /**
     * Refreshes the stored market data of the coins, the same way it is done when the coin detail is opened,
     * and returns their current prices. Coins with unavailable price are missing from the map.
     */
    suspend fun refreshCoinsMarketDataAndGetPrices(coinIds: List<String>, currency: Currency): Result<Map<String, Double>>

}
