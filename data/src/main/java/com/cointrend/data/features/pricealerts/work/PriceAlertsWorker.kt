package com.cointrend.data.features.pricealerts.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cointrend.domain.features.pricealerts.CheckPriceAlertsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber

@HiltWorker
class PriceAlertsWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val checkPriceAlertsUseCase: CheckPriceAlertsUseCase
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return checkPriceAlertsUseCase().fold(
            onSuccess = {
                Timber.d("PriceAlertsWorker check SUCCESS")
                Result.success()
            },
            onFailure = {
                Timber.e("PriceAlertsWorker check ERROR: $it")
                Result.retry() // Retried with exponential backoff
            }
        )
    }

}
