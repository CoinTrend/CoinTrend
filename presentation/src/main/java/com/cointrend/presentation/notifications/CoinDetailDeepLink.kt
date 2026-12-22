package com.cointrend.presentation.notifications

import android.content.Intent
import com.cointrend.presentation.mappers.UiMapper
import com.cointrend.presentation.models.CoinUiItem

/** Intent extras used to open the detail screen of a coin from outside the app (e.g. from a notification). */
object CoinDetailDeepLink {

    private const val EXTRA_COIN_ID = "com.cointrend.extra.COIN_ID"
    private const val EXTRA_COIN_NAME = "com.cointrend.extra.COIN_NAME"
    private const val EXTRA_COIN_SYMBOL = "com.cointrend.extra.COIN_SYMBOL"
    private const val EXTRA_COIN_IMAGE = "com.cointrend.extra.COIN_IMAGE"

    fun putCoin(intent: Intent, id: String, name: String, symbol: String, image: String): Intent {
        return intent.apply {
            putExtra(EXTRA_COIN_ID, id)
            putExtra(EXTRA_COIN_NAME, name)
            putExtra(EXTRA_COIN_SYMBOL, symbol)
            putExtra(EXTRA_COIN_IMAGE, image)
        }
    }

    fun getCoin(intent: Intent?): CoinUiItem? {
        val id = intent?.getStringExtra(EXTRA_COIN_ID) ?: return null

        return CoinUiItem(
            id = id,
            name = intent.getStringExtra(EXTRA_COIN_NAME).orEmpty(),
            symbol = intent.getStringExtra(EXTRA_COIN_SYMBOL).orEmpty(),
            imageUrl = intent.getStringExtra(EXTRA_COIN_IMAGE).orEmpty(),
            marketCapRank = UiMapper.NA
        )
    }

}
