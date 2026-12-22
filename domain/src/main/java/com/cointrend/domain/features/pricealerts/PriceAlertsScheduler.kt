package com.cointrend.domain.features.pricealerts

import com.cointrend.domain.features.pricealerts.models.PriceAlertsCheckInterval

// Schedules the periodic background check of the price alerts
interface PriceAlertsScheduler {

    fun schedule(interval: PriceAlertsCheckInterval)
    fun cancel()

}
