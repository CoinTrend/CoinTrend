package com.cointrend.domain.features.pricealerts

import com.cointrend.domain.features.pricealerts.models.PriceAlert
import com.cointrend.domain.features.pricealerts.models.PriceAlertDirection
import com.cointrend.domain.features.pricealerts.models.PriceAlertEvaluation
import com.cointrend.domain.features.pricealerts.models.PriceAlertState

/**
 * Edge-triggered evaluation of a [PriceAlert] against the current price.
 *
 * - A threshold fires once when crossed.
 * - It is re-armed only when the price moves back inside the band by at least [REARM_HYSTERESIS],
 *   to avoid repeated notifications when the price oscillates around a threshold.
 */
object PriceAlertEvaluator {

    const val REARM_HYSTERESIS = 0.01

    fun evaluate(alert: PriceAlert, price: Double): PriceAlertEvaluation {
        val upper = alert.upperThreshold
        val lower = alert.lowerThreshold
        var state = alert.state

        if (state == PriceAlertState.AboveTriggered && (upper == null || price < upper * (1 - REARM_HYSTERESIS))) {
            state = PriceAlertState.Normal
        }
        if (state == PriceAlertState.BelowTriggered && (lower == null || price > lower * (1 + REARM_HYSTERESIS))) {
            state = PriceAlertState.Normal
        }

        return when {
            upper != null && price >= upper && state != PriceAlertState.AboveTriggered ->
                PriceAlertEvaluation(PriceAlertState.AboveTriggered, PriceAlertDirection.Above)

            lower != null && price <= lower && state != PriceAlertState.BelowTriggered ->
                PriceAlertEvaluation(PriceAlertState.BelowTriggered, PriceAlertDirection.Below)

            else -> PriceAlertEvaluation(state, null)
        }
    }

}
