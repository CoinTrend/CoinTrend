package com.cointrend.domain.features.pricealerts

import com.cointrend.domain.features.pricealerts.models.PriceAlertTrigger
import com.cointrend.domain.features.settings.GetSettingsConfigurationFlowUseCase
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class CheckPriceAlertsUseCase @Inject constructor(
    private val repository: PriceAlertsRepository,
    private val notifier: PriceAlertNotifier,
    private val getSettingsConfigurationFlowUseCase: GetSettingsConfigurationFlowUseCase
) {

    /**
     * Checks only the alerts set in the current currency; alerts set in other currencies are ignored
     * (they are overridden when the user sets the alert again in the current currency).
     * Fails if the settings, the alerts or the prices cannot be retrieved, so that the caller can retry later.
     */
    suspend operator fun invoke(): Result<Unit> {
        // Collecting the settings also guarantees that the stored currency is the one in use
        // when the check runs in a freshly started process.
        val currency = try {
            getSettingsConfigurationFlowUseCase().first().currency
        } catch (e: Exception) {
            return Result.failure(e)
        }

        val alerts = repository.getPriceAlerts()
            .getOrElse { return Result.failure(it) }
            .filter { it.currency == currency }

        if (alerts.isEmpty()) return Result.success(Unit)

        val prices = repository.refreshCoinsMarketDataAndGetPrices(
            coinIds = alerts.map { it.coinId },
            currency = currency
        ).getOrElse { return Result.failure(it) }

        var firstError: Throwable? = null

        alerts.forEach { alert ->
            val price = prices[alert.coinId] ?: return@forEach
            val evaluation = PriceAlertEvaluator.evaluate(alert, price)

            if (evaluation.newState != alert.state) {
                // The state is persisted before notifying so that a failure never causes duplicate notifications.
                repository.updatePriceAlertState(alert.coinId, evaluation.newState).onFailure {
                    firstError = firstError ?: it
                    return@forEach
                }
            }

            evaluation.triggeredDirection?.let {
                notifier.notify(PriceAlertTrigger(alert = alert, direction = it, price = price))
            }
        }

        return firstError?.let { Result.failure(it) } ?: Result.success(Unit)
    }

}
