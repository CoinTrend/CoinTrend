package com.cointrend.domain.features.pricealerts

import com.cointrend.domain.features.pricealerts.models.PriceAlertTrigger

// Shows the user a notification when a price alert is triggered
interface PriceAlertNotifier {

    suspend fun notify(trigger: PriceAlertTrigger)

}
