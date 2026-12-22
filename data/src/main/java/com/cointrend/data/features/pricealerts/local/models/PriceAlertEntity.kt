package com.cointrend.data.features.pricealerts.local.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.cointrend.domain.features.pricealerts.models.PriceAlertState
import com.cointrend.domain.models.Currency

@Entity(
    tableName = "price_alerts"
)
data class PriceAlertEntity(
    @PrimaryKey val coinId: String, // One alert per coin

    val coinName: String,
    val coinSymbol: String,
    val coinImage: String,
    val currency: Currency,
    val upperThreshold: Double?,
    val lowerThreshold: Double?,
    val state: PriceAlertState
)
