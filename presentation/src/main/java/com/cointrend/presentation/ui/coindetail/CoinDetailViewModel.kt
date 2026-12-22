package com.cointrend.presentation.ui.coindetail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cointrend.domain.features.favouritecoins.AddFavouriteCoinUseCase
import com.cointrend.domain.features.favouritecoins.GetFavouriteCoinsIdsUseCase
import com.cointrend.domain.features.favouritecoins.RemoveFavouriteCoinUseCase
import com.cointrend.domain.features.marketchart.GetMarketChartDataUseCase
import com.cointrend.domain.features.pricealerts.GetPriceAlertFlowUseCase
import com.cointrend.domain.features.pricealerts.RemovePriceAlertUseCase
import com.cointrend.domain.features.pricealerts.SetPriceAlertUseCase
import com.cointrend.domain.features.pricealerts.models.PriceAlert
import com.cointrend.domain.features.marketdata.GetCoinMarketDataFlowUseCase
import com.cointrend.domain.features.marketdata.models.CoinMarketDataInputParams
import com.cointrend.domain.features.settings.models.GlobalSettingsConfiguration
import com.cointrend.domain.models.CoinMarketData
import com.cointrend.presentation.mappers.UiMapper
import com.cointrend.presentation.models.COIN_DETAIL_PARAMETER
import com.cointrend.presentation.models.CoinDetailState
import com.cointrend.presentation.models.CoinMarketChartState
import com.cointrend.presentation.models.CoinMarketDataState
import com.cointrend.presentation.models.CoinMarketUiData
import com.cointrend.presentation.models.CoinUiItem
import com.cointrend.presentation.models.MarketChartTimeRangeUi
import com.github.davidepanidev.kotlinextensions.utils.dispatchers.DispatcherProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.haan.resultat.Resultat
import fr.haan.resultat.onFailure
import fr.haan.resultat.onLoading
import fr.haan.resultat.onSuccess
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class CoinDetailViewModel @Inject constructor(
    private val settingsConfiguration: GlobalSettingsConfiguration,
    private val getCoinMarketDataFlowUseCase: GetCoinMarketDataFlowUseCase,
    private val getMarketChartDataUseCase: GetMarketChartDataUseCase,
    private val getFavouriteCoinsIdsUseCase: GetFavouriteCoinsIdsUseCase,
    private val addFavouriteCoinUseCase: AddFavouriteCoinUseCase,
    private val removeFavouriteCoinUseCase: RemoveFavouriteCoinUseCase,
    private val getPriceAlertFlowUseCase: GetPriceAlertFlowUseCase,
    private val setPriceAlertUseCase: SetPriceAlertUseCase,
    private val removePriceAlertUseCase: RemovePriceAlertUseCase,
    private val mapper: UiMapper,
    private val savedStateHandle: SavedStateHandle,
    private val dispatcherProvider: DispatcherProvider
) : ViewModel() {

    private val coinDetailMainUiData: CoinUiItem
        get() = savedStateHandle[COIN_DETAIL_PARAMETER]
            ?: throw RuntimeException("CoinDetailViewModel must be provided with $COIN_DETAIL_PARAMETER parameter.")

    var state by mutableStateOf(
        CoinDetailState(
            coinMarketDataState = CoinMarketDataState.Success(
                data = CoinMarketUiData(
                    price = "",
                    marketDataList = persistentListOf()
                )
            ),
            coinMarketChartState = CoinMarketChartState.Loading,
            isMarketChartVisible = false,
            marketChartTimeRangeOptions = MarketChartTimeRangeUi.entries.toImmutableList(),
            marketChartTimeRangeSelected = MarketChartTimeRangeUi.entries.first(),
            isFavourite = false
        )
    )
    private set

    var priceAlert by mutableStateOf<PriceAlert?>(null)
        private set

    var isPriceAlertDialogVisible by mutableStateOf(false)
        private set

    var priceAlertErrorMessage by mutableStateOf<String?>(null)
        private set

    // An alert set in another currency is not checked, so it is not considered active.
    val isPriceAlertActive: Boolean
        get() = priceAlert?.currency == settingsConfiguration.getCurrency()

    val currencyCode: String
        get() = settingsConfiguration.getCurrency().name

    private var getMatketChartJob: Job? = null


    init {
        checkIfCoinIsFavourite()
        getCoinMarketData()

        getPriceAlertFlowUseCase(coinDetailMainUiData.id)
            .onEach { priceAlert = it }
            .catch { Timber.e("Cannot retrieve coin price alert: $it") }
            .launchIn(viewModelScope)

        val defaultTimeRange = settingsConfiguration.getDefaultTimeRange()
        state = state.copy(
            marketChartTimeRangeSelected = MarketChartTimeRangeUi.entries.first { it.timeRange == defaultTimeRange }
        )

        getMarketChartData()
    }

    private fun getCoinMarketData() {
        getCoinMarketDataFlowUseCase(
            inputParams = CoinMarketDataInputParams(
                coinId = coinDetailMainUiData.id
            )
        ).onEach {
            handleGetCoinMarketDataState(it)
        }.catch {
            handleGetCoinMarketDataState(Resultat.failure(it))
        }.launchIn(viewModelScope)
    }

    private fun handleGetCoinMarketDataState(result: Resultat<CoinMarketData>) {
        var newState: CoinMarketDataState = state.coinMarketDataState

        result.onSuccess {
            val uiData = mapper.mapCoinMarketUiData(it)

            newState = CoinMarketDataState.Success(uiData)
        }.onFailure {
            newState = CoinMarketDataState.Error(message = mapper.mapErrorToUiMessage(it))
        }.onLoading {
            newState = CoinMarketDataState.Loading
        }

        state = state.copy(
            coinMarketDataState = newState
        )
    }

    fun onTimeRangeSelected(marketChartTimeRangeUi: MarketChartTimeRangeUi) {
        if (marketChartTimeRangeUi != state.marketChartTimeRangeSelected) {
            state = state.copy(
                marketChartTimeRangeSelected = marketChartTimeRangeUi
            )
            getMarketChartData()
        }
    }

    private fun getMarketChartData() {
        val timeRange = state.marketChartTimeRangeSelected.timeRange

        // Old job to cancel to avoid illegal concurrent states
        val oldJob = getMatketChartJob

        getMatketChartJob = viewModelScope.launch {
            oldJob?.cancelAndJoin()

            val loadingJob = async {
                delay(250)
                state = state.copy(
                    coinMarketChartState = CoinMarketChartState.Loading
                )
            }

            val getDataJob = async {
                getMarketChartDataUseCase(
                    coinId = coinDetailMainUiData.id,
                    timeRange = timeRange
                )
            }

            val result = getDataJob.await()
            loadingJob.cancelAndJoin()

            var newState = state.coinMarketChartState

            result.onSuccess {
                newState = CoinMarketChartState.Success(
                    data = withContext(dispatcherProvider.default) {
                        mapper.mapMarketChartUiData(it)
                    }
                )
            }.onFailure {
                newState = CoinMarketChartState.Error(message = mapper.mapErrorToUiMessage(it))
            }

            delay(200L)
            state = state.copy(
                coinMarketChartState = newState
            )

            getMatketChartJob = null
        }
    }

    fun showMarketChart() {
        if (!state.isMarketChartVisible) {
            state = state.copy(
                isMarketChartVisible = true
            )
        }
    }

    fun onMarketChartErrorRetry() {
        onErrorRetry()
    }

    fun onMarketDataErrorRetry() {
        onErrorRetry()
    }

    private fun onErrorRetry() {
        if (state.coinMarketChartState is CoinMarketChartState.Error) {
            getMarketChartData()
        }

        if (state.coinMarketDataState is CoinMarketDataState.Error) {
            getCoinMarketData()
        }
    }

    fun onFavouriteButtonClick() {
        viewModelScope.launch {
            if (state.isFavourite) {
                removeFavouriteCoinUseCase(
                    coinId = coinDetailMainUiData.id
                )
            } else {
                addFavouriteCoinUseCase(
                    coin = mapper.mapCoin(coinUiItem = coinDetailMainUiData)
                )
            }

            checkIfCoinIsFavourite()
        }

    }

    fun onPriceAlertButtonClick() {
        priceAlertErrorMessage = null
        isPriceAlertDialogVisible = true
    }

    fun onPriceAlertDialogDismiss() {
        isPriceAlertDialogVisible = false
    }

    fun onPriceAlertSave(upperThresholdText: String, lowerThresholdText: String) {
        val upper = parseThreshold(upperThresholdText).getOrElse {
            priceAlertErrorMessage = "Enter valid numbers."
            return
        }
        val lower = parseThreshold(lowerThresholdText).getOrElse {
            priceAlertErrorMessage = "Enter valid numbers."
            return
        }

        val coin = coinDetailMainUiData

        viewModelScope.launch {
            setPriceAlertUseCase(
                alert = PriceAlert(
                    coinId = coin.id,
                    coinName = coin.name,
                    coinSymbol = coin.symbol,
                    coinImage = coin.imageUrl,
                    // Thresholds are always set in the current currency.
                    currency = settingsConfiguration.getCurrency(),
                    upperThreshold = upper,
                    lowerThreshold = lower
                )
            ).onSuccess {
                priceAlertErrorMessage = null
                isPriceAlertDialogVisible = false
            }.onFailure {
                Timber.e("Cannot save price alert: $it")
                priceAlertErrorMessage = if (it is IllegalArgumentException) {
                    it.message
                } else {
                    "Cannot save the alert. Please try again."
                }
            }
        }
    }

    fun onPriceAlertRemove() {
        viewModelScope.launch {
            removePriceAlertUseCase(coinDetailMainUiData.id).onSuccess {
                isPriceAlertDialogVisible = false
            }.onFailure {
                Timber.e("Cannot remove price alert: $it")
                priceAlertErrorMessage = "Cannot remove the alert. Please try again."
            }
        }
    }

    // A blank text is a valid empty threshold (null). A text that is not a number is a failure.
    private fun parseThreshold(text: String): Result<Double?> {
        val trimmed = text.trim().replace(',', '.')

        if (trimmed.isEmpty()) return Result.success(null)

        val value = trimmed.toDoubleOrNull()?.takeIf { it.isFinite() }
        return if (value != null) Result.success(value) else Result.failure(NumberFormatException(text))
    }

    private fun checkIfCoinIsFavourite() {
        viewModelScope.launch {
            getFavouriteCoinsIdsUseCase().onSuccess {
                val isFavourite = it.contains(coinDetailMainUiData.id)

                state = state.copy(
                    isFavourite = isFavourite
                )
            }.onFailure {
                Timber.e("Cannot retrieve coin favourite state: $it")
            }
        }
    }

}
