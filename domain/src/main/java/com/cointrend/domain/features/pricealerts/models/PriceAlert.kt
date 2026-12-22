package com.cointrend.domain.features.pricealerts.models

import com.cointrend.domain.models.Currency

/**
 * A price alert on a coin. The alert fires when the price rises to/above [upperThreshold]
 * or falls to/below [lowerThreshold]. At least one of the two thresholds is always set.
 */
data class PriceAlert(
    val coinId: String,
    val coinName: String,
    val coinSymbol: String,
    val coinImage: String,
    val currency: Currency, // Thresholds are only meaningful in the currency they were set in
    val upperThreshold: Double?,
    val lowerThreshold: Double?,
    val state: PriceAlertState = PriceAlertState.Normal
)

/**
 * Tracks which threshold, if any, has already been notified, so that the user is notified only once
 * per crossing and not at every check while the price stays beyond the threshold.
 */
enum class PriceAlertState {
    Normal,
    AboveTriggered,
    BelowTriggered
}

enum class PriceAlertDirection {
    Above,
    Below
}

data class PriceAlertTrigger(
    val alert: PriceAlert,
    val direction: PriceAlertDirection,
    val price: Double
)

data class PriceAlertEvaluation(
    val newState: PriceAlertState,
    val triggeredDirection: PriceAlertDirection?
)

enum class PriceAlertsCheckInterval(val minutes: Long) {
    Minutes15(15),
    Minutes30(30),
    Hour1(60),
    Hours3(180),
    Hours6(360)
}
