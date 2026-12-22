package com.cointrend.presentation.di

import com.cointrend.domain.features.pricealerts.PriceAlertNotifier
import com.cointrend.presentation.notifications.AndroidPriceAlertNotifier
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationsModule {

    @Binds
    abstract fun bindPriceAlertNotifier(androidPriceAlertNotifier: AndroidPriceAlertNotifier): PriceAlertNotifier

}
