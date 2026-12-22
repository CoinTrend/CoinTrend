package com.cointrend.data.features.pricealerts

import com.cointrend.data.features.marketdata.CoinMarketDataLocalDataSource
import com.cointrend.domain.features.pricealerts.PriceAlertsRepository
import com.cointrend.domain.features.pricealerts.models.PriceAlert
import com.cointrend.domain.features.pricealerts.models.PriceAlertState
import com.cointrend.domain.models.CoinMarketData
import com.cointrend.domain.models.Currency
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PriceAlertsRepositoryImpl @Inject constructor(
    private val localSource: PriceAlertsLocalDataSource,
    private val remoteSource: PriceAlertsRemoteDataSource,
    private val marketDataLocalDataSource: CoinMarketDataLocalDataSource
) : PriceAlertsRepository {

    override fun getPriceAlertFlow(coinId: String): Flow<PriceAlert?> {
        return localSource.getPriceAlertFlow(coinId = coinId)
    }

    override suspend fun getPriceAlerts(): Result<List<PriceAlert>> {
        return Result.runCatching {
            localSource.getPriceAlerts()
        }
    }

    override suspend fun setPriceAlert(alert: PriceAlert): Result<Unit> {
        return Result.runCatching {
            localSource.insertPriceAlert(alert = alert)
        }
    }

    override suspend fun removePriceAlert(coinId: String): Result<Unit> {
        return Result.runCatching {
            localSource.deletePriceAlert(coinId = coinId)
        }
    }

    override suspend fun updatePriceAlertState(coinId: String, state: PriceAlertState): Result<Unit> {
        return Result.runCatching {
            localSource.updatePriceAlertState(coinId = coinId, state = state)
        }
    }

    override suspend fun refreshCoinsMarketDataAndGetPrices(
        coinIds: List<String>,
        currency: Currency
    ): Result<Map<String, Double>> {
        return Result.runCatching {
            val coinsMarketData = remoteSource.retrieveCoinsMarketData(
                coinIds = coinIds,
                currency = currency
            ).getOrElse { throw it }

            // The market data is stored in the database, which is the single source of truth of the coin detail,
            // so that the data shown when opening a coin is the one retrieved by the check.
            val retrievedCoinIds = coinsMarketData.keys.toList()
            marketDataLocalDataSource.insertCoinsMarketData(
                coinIdsList = retrievedCoinIds,
                coinsMarketData = retrievedCoinIds.map { coinsMarketData.getValue(it) }
            )

            coinsMarketData.mapNotNull { (coinId, marketData) ->
                marketData.price?.let { coinId to it }
            }.toMap()
        }
    }

}

interface PriceAlertsLocalDataSource {

    fun getPriceAlertFlow(coinId: String): Flow<PriceAlert?>
    suspend fun getPriceAlerts(): List<PriceAlert>
    suspend fun insertPriceAlert(alert: PriceAlert)
    suspend fun updatePriceAlertState(coinId: String, state: PriceAlertState)
    suspend fun deletePriceAlert(coinId: String)

}

interface PriceAlertsRemoteDataSource {

    suspend fun retrieveCoinsMarketData(coinIds: List<String>, currency: Currency): Result<Map<String, CoinMarketData>>

}
