package com.cointrend.data.features.pricealerts.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cointrend.data.features.pricealerts.local.models.PriceAlertEntity
import com.cointrend.domain.features.pricealerts.models.PriceAlertState
import kotlinx.coroutines.flow.Flow

@Dao
abstract class PriceAlertsDao {

    @Query("SELECT * FROM price_alerts WHERE coinId = :coinId")
    abstract fun getPriceAlertFlow(coinId: String): Flow<PriceAlertEntity?>

    @Query("SELECT * FROM price_alerts")
    abstract suspend fun getPriceAlerts(): List<PriceAlertEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertPriceAlert(alert: PriceAlertEntity)

    @Query("UPDATE price_alerts SET state = :state WHERE coinId = :coinId")
    abstract suspend fun updatePriceAlertState(coinId: String, state: PriceAlertState)

    @Query("DELETE FROM price_alerts WHERE coinId = :coinId")
    abstract suspend fun deletePriceAlert(coinId: String)

}
