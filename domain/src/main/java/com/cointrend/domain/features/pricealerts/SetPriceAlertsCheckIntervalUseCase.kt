package com.cointrend.domain.features.pricealerts

import com.cointrend.domain.features.pricealerts.models.PriceAlertsCheckInterval
import com.cointrend.domain.features.settings.SettingsRepository
import javax.inject.Inject

class SetPriceAlertsCheckIntervalUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val priceAlertsRepository: PriceAlertsRepository,
    private val scheduler: PriceAlertsScheduler
) {

    suspend operator fun invoke(interval: PriceAlertsCheckInterval): Result<Unit> {
        return settingsRepository.setPriceAlertsCheckInterval(interval).onSuccess {
            if (priceAlertsRepository.getPriceAlerts().getOrNull()?.isNotEmpty() == true) {
                scheduler.schedule(interval)
            }
        }
    }

}