package com.cointrend.presentation.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.cointrend.domain.features.pricealerts.PriceAlertNotifier
import com.cointrend.domain.features.pricealerts.models.PriceAlertDirection
import com.cointrend.domain.features.pricealerts.models.PriceAlertTrigger
import com.cointrend.presentation.MainActivity
import com.cointrend.presentation.R
import com.cointrend.presentation.mappers.UiMapper
import com.github.davidepanidev.kotlinextensions.utils.dispatchers.DispatcherProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class AndroidPriceAlertNotifier @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val dispatchers: DispatcherProvider,
    private val mapper: UiMapper
) : PriceAlertNotifier {

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override suspend fun notify(trigger: PriceAlertTrigger) {
        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) return

        createChannel()

        val alert = trigger.alert
        val intent = CoinDetailDeepLink.putCoin(
            intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            id = alert.coinId,
            name = alert.coinName,
            symbol = alert.coinSymbol,
            image = alert.coinImage
        )
        val pendingIntent = PendingIntent.getActivity(
            context,
            alert.coinId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val verb = when (trigger.direction) {
            PriceAlertDirection.Above -> "Rose above"
            PriceAlertDirection.Below -> "Fell below"
        }
        val threshold = when (trigger.direction) {
            PriceAlertDirection.Above -> alert.upperThreshold
            PriceAlertDirection.Below -> alert.lowerThreshold
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setLargeIcon(getCoinIcon(alert.coinImage))
            .setContentTitle("${alert.coinName} (${alert.coinSymbol.uppercase()})")
            .setContentText("$verb ${threshold?.let { mapper.mapPrice(it) }.orEmpty()}. Now ${mapper.mapPrice(trigger.price)}")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(alert.coinId, NOTIFICATION_ID, notification)
    }

    // The coin icon, shown next to the notification text. The notification is shown without it
    // if the icon cannot be loaded in time.
    private suspend fun getCoinIcon(imageUrl: String): Bitmap? {
        if (imageUrl.isBlank()) return null

        val width = context.resources.getDimensionPixelSize(android.R.dimen.notification_large_icon_width)
        val height = context.resources.getDimensionPixelSize(android.R.dimen.notification_large_icon_height)

        return withContext(dispatchers.io) {
            try {
                Glide.with(context)
                    .asBitmap()
                    .load(imageUrl)
                    .circleCrop()
                    .submit(width, height)
                    .get(COIN_ICON_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            } catch (e: Exception) {
                Timber.e("Cannot load the coin icon of the price alert notification: $e")
                null
            }
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Price alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications when a coin price crosses the thresholds you set"
            }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private companion object {
        const val CHANNEL_ID = "price_alerts"
        const val NOTIFICATION_ID = 1
        const val COIN_ICON_TIMEOUT_SECONDS = 10L
    }

}
