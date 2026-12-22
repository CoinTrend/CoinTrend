package com.cointrend.domain.features.pricealerts

import com.cointrend.domain.exceptions.InvalidPriceAlertException
import com.cointrend.domain.features.pricealerts.models.PriceAlert
import com.cointrend.domain.features.pricealerts.models.PriceAlertState
import com.cointrend.domain.features.settings.GetSettingsConfigurationFlowUseCase
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class SetPriceAlertUseCase @Inject constructor(
    private val repository: PriceAlertsRepository,
    private val scheduler: PriceAlertsScheduler,
    private val getSettingsConfigurationFlowUseCase: GetSettingsConfigurationFlowUseCase
) {

    /** Creates or replaces the alert of the coin. The alert state is reset so that it is armed. */
    suspend operator fun invoke(alert: PriceAlert): Result<Unit> {
        val upper = alert.upperThreshold
        val lower = alert.lowerThreshold

        when {
            upper == null && lower == null ->
                return Result.failure(InvalidPriceAlertException("At least one threshold must be set."))
            (upper != null && !(upper > 0)) || (lower != null && !(lower > 0)) ->
                return Result.failure(InvalidPriceAlertException("Thresholds must be positive."))
            upper != null && lower != null && lower >= upper ->
                return Result.failure(InvalidPriceAlertException("The lower threshold must be below the upper one."))
        }

        return repository.setPriceAlert(alert.copy(state = PriceAlertState.Normal)).onSuccess {
            scheduler.schedule(getSettingsConfigurationFlowUseCase().first().priceAlertsCheckInterval)
        }
    }

}
