package com.cointrend.data.features.pricealerts.local

import com.cointrend.data.features.pricealerts.PriceAlertsLocalDataSource
import com.cointrend.data.mappers.RoomDataMapper
import com.cointrend.domain.features.pricealerts.models.PriceAlert
import com.cointrend.domain.features.pricealerts.models.PriceAlertState
import com.github.davidepanidev.kotlinextensions.utils.dispatchers.DispatcherProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class RoomPriceAlertsLocalDataSource @Inject constructor(
    private val dao: PriceAlertsDao,
    private val mapper: RoomDataMapper,
    private val dispatchers: DispatcherProvider
) : PriceAlertsLocalDataSource {

    override fun getPriceAlertFlow(coinId: String): Flow<PriceAlert?> {
        return dao.getPriceAlertFlow(coinId = coinId)
            .flowOn(dispatchers.io)
            .map {
                it?.let { entity -> mapper.mapPriceAlert(entity) }
            }
    }

    override suspend fun getPriceAlerts(): List<PriceAlert> {
        return withContext(dispatchers.io) {
            dao.getPriceAlerts()
        }.map {
            mapper.mapPriceAlert(it)
        }
    }

    override suspend fun insertPriceAlert(alert: PriceAlert) {
        val mappedAlert = mapper.mapPriceAlertEntity(alert)

        withContext(dispatchers.io) {
            dao.insertPriceAlert(alert = mappedAlert)
        }
    }

    override suspend fun updatePriceAlertState(coinId: String, state: PriceAlertState) {
        withContext(dispatchers.io) {
            dao.updatePriceAlertState(coinId = coinId, state = state)
        }
    }

    override suspend fun deletePriceAlert(coinId: String) {
        withContext(dispatchers.io) {
            dao.deletePriceAlert(coinId = coinId)
        }
    }

}
