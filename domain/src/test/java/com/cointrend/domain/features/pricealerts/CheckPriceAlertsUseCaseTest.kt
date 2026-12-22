package com.cointrend.domain.features.pricealerts

import com.cointrend.domain.features.pricealerts.models.PriceAlert
import com.cointrend.domain.features.pricealerts.models.PriceAlertDirection
import com.cointrend.domain.features.pricealerts.models.PriceAlertState
import com.cointrend.domain.models.Currency
import com.github.davidepanidev.kotlinextensions.utils.test.BaseCoroutineTestWithTestDispatcherProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.MockKAnnotations
import io.mockk.impl.annotations.MockK
import com.cointrend.domain.features.pricealerts.models.PriceAlertsCheckInterval
import com.cointrend.domain.features.settings.GetSettingsConfigurationFlowUseCase
import com.cointrend.domain.features.settings.models.SettingsConfiguration
import com.cointrend.domain.models.LaunchingPage
import com.cointrend.domain.models.Ordering
import com.cointrend.domain.models.TimeRange
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import strikt.api.expectThat
import strikt.assertions.isEqualTo
import strikt.assertions.isTrue

class CheckPriceAlertsUseCaseTest : BaseCoroutineTestWithTestDispatcherProvider(
    dispatcher = StandardTestDispatcher()
) {

    private lateinit var cut: CheckPriceAlertsUseCase

    @MockK(relaxed = true) private lateinit var repository: PriceAlertsRepository
    @MockK(relaxed = true) private lateinit var notifier: PriceAlertNotifier
    @MockK private lateinit var getSettings: GetSettingsConfigurationFlowUseCase

    private val btcUsd = PriceAlert("bitcoin", "Bitcoin", "btc", "", Currency.USD, 100.0, 50.0)
    private val ethEur = PriceAlert("ethereum", "Ethereum", "eth", "", Currency.EUR, 10.0, null)

    @Before
    fun setUp() {
        MockKAnnotations.init(this)

        every { getSettings() } returns flowOf(SettingsConfiguration(Currency.USD, Ordering.MarketCapDesc, TimeRange.Week, LaunchingPage.Market, PriceAlertsCheckInterval.Minutes15))
        cut = CheckPriceAlertsUseCase(repository, notifier, getSettings)
    }

    @Test
    fun `triggered alert updates its state and notifies`() = runTest {
        coEvery { repository.getPriceAlerts() } returns Result.success(listOf(btcUsd))
        coEvery { repository.refreshCoinsMarketDataAndGetPrices(listOf("bitcoin"), Currency.USD) } returns Result.success(mapOf("bitcoin" to 120.0))

        val result = cut()

        expectThat(result.isSuccess).isTrue()
        coVerify(exactly = 1) { repository.updatePriceAlertState("bitcoin", PriceAlertState.AboveTriggered) }
        coVerify(exactly = 1) {
            notifier.notify(match { it.alert == btcUsd && it.direction == PriceAlertDirection.Above && it.price == 120.0 })
        }
    }

    @Test
    fun `price inside the band does not notify nor update`() = runTest {
        coEvery { repository.getPriceAlerts() } returns Result.success(listOf(btcUsd))
        coEvery { repository.refreshCoinsMarketDataAndGetPrices(any(), any()) } returns Result.success(mapOf("bitcoin" to 75.0))

        cut()

        coVerify(exactly = 0) { repository.updatePriceAlertState(any(), any()) }
        coVerify(exactly = 0) { notifier.notify(any()) }
    }

    @Test
    fun `alerts set in another currency are ignored`() = runTest {
        coEvery { repository.getPriceAlerts() } returns Result.success(listOf(btcUsd, ethEur))
        coEvery { repository.refreshCoinsMarketDataAndGetPrices(listOf("bitcoin"), Currency.USD) } returns Result.success(mapOf("bitcoin" to 120.0))

        val result = cut()

        expectThat(result.isSuccess).isTrue()
        coVerify(exactly = 0) { repository.refreshCoinsMarketDataAndGetPrices(any(), Currency.EUR) }
        coVerify(exactly = 1) { notifier.notify(match { it.alert == btcUsd }) }
        coVerify(exactly = 0) { notifier.notify(match { it.alert == ethEur }) }
    }

    @Test
    fun `price retrieval failure is reported and nothing is notified`() = runTest {
        val error = RuntimeException("network")
        coEvery { repository.getPriceAlerts() } returns Result.success(listOf(btcUsd))
        coEvery { repository.refreshCoinsMarketDataAndGetPrices(any(), any()) } returns Result.failure(error)

        val result = cut()

        expectThat(result.exceptionOrNull()).isEqualTo(error)
        coVerify(exactly = 0) { notifier.notify(any()) }
    }

    @Test
    fun `no request is made when there are no alerts in the current currency`() = runTest {
        coEvery { repository.getPriceAlerts() } returns Result.success(listOf(ethEur))

        val result = cut()

        expectThat(result.isSuccess).isTrue()
        coVerify(exactly = 0) { repository.refreshCoinsMarketDataAndGetPrices(any(), any()) }
    }

    @Test
    fun `alert without available price is skipped`() = runTest {
        coEvery { repository.getPriceAlerts() } returns Result.success(listOf(btcUsd))
        coEvery { repository.refreshCoinsMarketDataAndGetPrices(any(), any()) } returns Result.success(emptyMap())

        val result = cut()

        expectThat(result.isSuccess).isTrue()
        coVerify(exactly = 0) { notifier.notify(any()) }
    }

}
