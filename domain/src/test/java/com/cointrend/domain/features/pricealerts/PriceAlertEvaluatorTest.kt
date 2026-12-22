package com.cointrend.domain.features.pricealerts

import com.cointrend.domain.features.pricealerts.models.PriceAlert
import com.cointrend.domain.features.pricealerts.models.PriceAlertDirection
import com.cointrend.domain.features.pricealerts.models.PriceAlertState
import com.cointrend.domain.models.Currency
import org.junit.Test
import strikt.api.expectThat
import strikt.assertions.isEqualTo
import strikt.assertions.isNull

class PriceAlertEvaluatorTest {

    private fun alert(
        upper: Double? = 100.0,
        lower: Double? = 50.0,
        state: PriceAlertState = PriceAlertState.Normal
    ) = PriceAlert("bitcoin", "Bitcoin", "btc", "", Currency.USD, upper, lower, state)

    @Test
    fun `price inside the band does not trigger`() {
        val result = PriceAlertEvaluator.evaluate(alert(), 75.0)

        expectThat(result.triggeredDirection).isNull()
        expectThat(result.newState).isEqualTo(PriceAlertState.Normal)
    }

    @Test
    fun `price reaching the upper threshold triggers above`() {
        val result = PriceAlertEvaluator.evaluate(alert(), 100.0)

        expectThat(result.triggeredDirection).isEqualTo(PriceAlertDirection.Above)
        expectThat(result.newState).isEqualTo(PriceAlertState.AboveTriggered)
    }

    @Test
    fun `price reaching the lower threshold triggers below`() {
        val result = PriceAlertEvaluator.evaluate(alert(), 49.0)

        expectThat(result.triggeredDirection).isEqualTo(PriceAlertDirection.Below)
        expectThat(result.newState).isEqualTo(PriceAlertState.BelowTriggered)
    }

    @Test
    fun `already triggered threshold does not trigger again`() {
        val result = PriceAlertEvaluator.evaluate(alert(state = PriceAlertState.AboveTriggered), 150.0)

        expectThat(result.triggeredDirection).isNull()
        expectThat(result.newState).isEqualTo(PriceAlertState.AboveTriggered)
    }

    @Test
    fun `price slightly below the threshold keeps the alert disarmed (hysteresis)`() {
        val result = PriceAlertEvaluator.evaluate(alert(state = PriceAlertState.AboveTriggered), 99.5)

        expectThat(result.triggeredDirection).isNull()
        expectThat(result.newState).isEqualTo(PriceAlertState.AboveTriggered)
    }

    @Test
    fun `price back inside the band rearms the alert`() {
        val result = PriceAlertEvaluator.evaluate(alert(state = PriceAlertState.AboveTriggered), 90.0)

        expectThat(result.triggeredDirection).isNull()
        expectThat(result.newState).isEqualTo(PriceAlertState.Normal)
    }

    @Test
    fun `rearmed alert triggers again on the next crossing`() {
        val rearmed = PriceAlertEvaluator.evaluate(alert(state = PriceAlertState.AboveTriggered), 90.0)
        val result = PriceAlertEvaluator.evaluate(alert(state = rearmed.newState), 101.0)

        expectThat(result.triggeredDirection).isEqualTo(PriceAlertDirection.Above)
    }

    @Test
    fun `price jumping from above to below triggers below`() {
        val result = PriceAlertEvaluator.evaluate(alert(state = PriceAlertState.AboveTriggered), 40.0)

        expectThat(result.triggeredDirection).isEqualTo(PriceAlertDirection.Below)
        expectThat(result.newState).isEqualTo(PriceAlertState.BelowTriggered)
    }

    @Test
    fun `alert with only a lower threshold ignores high prices`() {
        val result = PriceAlertEvaluator.evaluate(alert(upper = null), 1_000_000.0)

        expectThat(result.triggeredDirection).isNull()
    }

}
