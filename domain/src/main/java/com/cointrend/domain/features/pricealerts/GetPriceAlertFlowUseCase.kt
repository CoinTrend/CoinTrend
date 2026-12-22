package com.cointrend.domain.features.pricealerts

import com.cointrend.domain.features.pricealerts.models.PriceAlert
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPriceAlertFlowUseCase @Inject constructor(
    private val repository: PriceAlertsRepository
) {

    operator fun invoke(coinId: String): Flow<PriceAlert?> = repository.getPriceAlertFlow(coinId)

}
