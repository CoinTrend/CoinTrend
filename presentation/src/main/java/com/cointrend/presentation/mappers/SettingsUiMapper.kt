package com.cointrend.presentation.mappers

import com.cointrend.domain.models.Currency
import com.cointrend.domain.models.LaunchingPage
import com.cointrend.domain.models.TimeRange
import com.cointrend.presentation.BuildConfig
import com.cointrend.presentation.models.SettingsCurrencyUi
import com.cointrend.presentation.models.SettingsLaunchingPageUi
import com.cointrend.presentation.models.SettingsPriceChangePeriodUi
import timber.log.Timber
import javax.inject.Inject

class SettingsUiMapper @Inject constructor() {

    fun mapPriceChangePeriodUi(timeRange: TimeRange): SettingsPriceChangePeriodUi {
        return when(timeRange) {
            TimeRange.Day -> SettingsPriceChangePeriodUi.Day
            TimeRange.Week -> SettingsPriceChangePeriodUi.Week
            TimeRange.Month -> SettingsPriceChangePeriodUi.Month
            TimeRange.SixMonths -> SettingsPriceChangePeriodUi.SixMonths
            TimeRange.Year -> SettingsPriceChangePeriodUi.Year
            TimeRange.Max -> {
                if (BuildConfig.DEBUG) {
                    throw IllegalStateException("mapPriceChangePeriodUi ERROR: timeRange: $timeRange cannot be mapped to a SettingsPriceChangePeriodUi. This value should never be reached.")
                } else {
                    Timber.e("mapPriceChangePeriodUi ERROR: timeRange: $timeRange cannot be mapped to a SettingsPriceChangePeriodUi. Returning default value SettingsPriceChangePeriodUi.Year")
                    SettingsPriceChangePeriodUi.Year
                }
            }
        }
    }

    fun mapLaunchingPageUi(launchingPage: LaunchingPage): SettingsLaunchingPageUi {
        return when(launchingPage) {
            LaunchingPage.Market -> SettingsLaunchingPageUi.Market
            LaunchingPage.Favorites -> SettingsLaunchingPageUi.Favorites
        }
    }

    fun mapCurrencyUi(currency: Currency): SettingsCurrencyUi {
        return when(currency) {
            Currency.USD -> SettingsCurrencyUi.USD
            Currency.EUR -> SettingsCurrencyUi.EUR
            Currency.GBP -> SettingsCurrencyUi.GBP
            Currency.BTC -> SettingsCurrencyUi.BTC
        }
    }

}