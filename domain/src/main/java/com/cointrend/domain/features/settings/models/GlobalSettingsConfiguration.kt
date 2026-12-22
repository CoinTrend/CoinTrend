package com.cointrend.domain.features.settings.models

import com.cointrend.domain.features.pricealerts.models.PriceAlertsCheckInterval
import com.cointrend.domain.models.Currency
import com.cointrend.domain.models.LaunchingPage
import com.cointrend.domain.models.Ordering
import com.cointrend.domain.models.TimeRange
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GlobalSettingsConfiguration @Inject constructor(
    internal var currency: Currency,
    internal var ordering: Ordering,
    internal var defaultTimeRange: TimeRange,
    internal var defaultLaunchingPage: LaunchingPage,
    internal var priceAlertsCheckInterval: PriceAlertsCheckInterval
) {

    fun getCurrency() = currency
    fun getOrdering() = ordering
    fun getDefaultTimeRange() = defaultTimeRange
    fun getDefaultLaunchingPage() = defaultLaunchingPage
    fun getPriceAlertsCheckInterval() = priceAlertsCheckInterval

}

fun GlobalSettingsConfiguration.toSettingsConfiguration(): SettingsConfiguration {
    return SettingsConfiguration(
        currency = getCurrency(),
        ordering = getOrdering(),
        defaultTimeRange = getDefaultTimeRange(),
        defaultLaunchingPage = getDefaultLaunchingPage(),
        priceAlertsCheckInterval = getPriceAlertsCheckInterval()
    )
}