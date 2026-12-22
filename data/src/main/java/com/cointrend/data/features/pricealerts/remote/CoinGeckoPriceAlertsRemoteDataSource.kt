package com.cointrend.data.features.pricealerts.remote

import com.cointrend.data.api.coingecko.CoinGeckoApiService
import com.cointrend.data.features.pricealerts.PriceAlertsRemoteDataSource
import com.cointrend.data.mappers.CoinGeckoDataMapper
import com.cointrend.domain.features.settings.models.GlobalSettingsConfiguration
import com.cointrend.domain.models.CoinMarketData
import com.cointrend.domain.models.Currency
import com.github.davidepanidev.kotlinextensions.utils.dispatchers.DispatcherProvider
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CoinGeckoPriceAlertsRemoteDataSource @Inject constructor(
    private val coinGeckoApiService: CoinGeckoApiService,
    private val mapper: CoinGeckoDataMapper,
    private val dispatchers: DispatcherProvider,
    private val settingsConfiguration: GlobalSettingsConfiguration
) : PriceAlertsRemoteDataSource {

    override suspend fun retrieveCoinsMarketData(
        coinIds: List<String>,
        currency: Currency
    ): Result<Map<String, CoinMarketData>> {
        return Result.runCatching {
            val timeRange = settingsConfiguration.getDefaultTimeRange()
            val marketData = mutableMapOf<String, CoinMarketData>()

            // The market data of up to MAX_COINS_PER_REQUEST coins is retrieved with a single request
            // (one page of results), so that the number of requests is minimal.
            coinIds.distinct().chunked(MAX_COINS_PER_REQUEST).forEach { ids ->
                val coinsMarkets = withContext(dispatchers.io) {
                    coinGeckoApiService.getCoinsMarkets(
                        currency = mapper.mapCurrencyToCoinGeckoApiValue(currency),
                        numCoinsPerPage = MAX_COINS_PER_REQUEST,
                        includeSparkline7dData = mapper.mapTimeRangeToIncludeSparkline7dData(timeRange = timeRange),
                        priceChangePercentageIntervals = mapper.mapTimeRangeToPriceChangeCoinGeckoApiValue(timeRange = timeRange),
                        coinIds = ids.joinToString(",")
                    )
                }

                // Coins missing from the response (e.g. no longer listed) are skipped instead of failing all the others.
                mapper.mapCoinsWithMarketDataList(coinsMarkets).forEach { coin ->
                    coin.marketData?.let { marketData[coin.id] = it }
                }
            }

            marketData
        }
    }

    private companion object {
        const val MAX_COINS_PER_REQUEST = 250 // Maximum value of per_page supported by the CoinGecko API
    }

}
