package com.cointrend.data.features.pricealerts.work

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.cointrend.domain.features.pricealerts.PriceAlertsScheduler
import com.cointrend.domain.features.pricealerts.models.PriceAlertsCheckInterval
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class WorkManagerPriceAlertsScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context
) : PriceAlertsScheduler {

    override fun schedule(interval: PriceAlertsCheckInterval) {
        val request = PeriodicWorkRequestBuilder<PriceAlertsWorker>(interval.minutes, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    override fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    private companion object {
        const val WORK_NAME = "price_alerts_check"
    }

}
