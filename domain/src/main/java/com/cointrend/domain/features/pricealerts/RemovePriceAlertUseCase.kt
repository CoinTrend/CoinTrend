package com.cointrend.domain.features.pricealerts

import javax.inject.Inject

class RemovePriceAlertUseCase @Inject constructor(
    private val repository: PriceAlertsRepository,
    private val scheduler: PriceAlertsScheduler
) {

    suspend operator fun invoke(coinId: String): Result<Unit> {
        return repository.removePriceAlert(coinId).onSuccess {
            // No background work is kept when there is nothing to watch.
            if (repository.getPriceAlerts().getOrNull()?.isEmpty() == true) {
                scheduler.cancel()
            }
        }
    }

}
