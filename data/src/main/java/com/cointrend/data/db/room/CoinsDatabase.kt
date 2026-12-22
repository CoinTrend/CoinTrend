package com.cointrend.data.db.room

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import com.cointrend.data.db.room.models.CoinMarketDataEntity
import com.cointrend.data.features.favouritecoins.local.FavouriteCoinsDao
import com.cointrend.data.features.favouritecoins.local.models.FavouriteCoinEntity
import com.cointrend.data.features.marketdata.local.CoinsMarketDataDao
import com.cointrend.data.features.pricealerts.local.PriceAlertsDao
import com.cointrend.data.features.pricealerts.local.models.PriceAlertEntity
import com.cointrend.data.features.settings.local.SettingsDao
import com.cointrend.data.features.settings.local.models.SettingsEntity
import com.cointrend.data.features.topcoins.local.TopCoinsDao
import com.cointrend.data.features.topcoins.local.models.TopCoinEntity
import com.cointrend.data.features.trendingcoins.local.TrendingCoinsDao
import com.cointrend.data.features.trendingcoins.local.models.TrendingCoinEntity

@Database(
    entities = [
        TopCoinEntity::class,
        CoinMarketDataEntity::class,
        TrendingCoinEntity::class,
        FavouriteCoinEntity::class,
        SettingsEntity::class,
        PriceAlertEntity::class
    ],
    version = 5,
    exportSchema = true,
    autoMigrations = [
        AutoMigration (from = 1, to = 2),
        AutoMigration (from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5)
    ]
)
abstract class CoinsDatabase : RoomDatabase() {

    abstract fun topCoinsDao(): TopCoinsDao
    abstract fun coinsMarketDataDao(): CoinsMarketDataDao
    abstract fun trendingCoinsDao(): TrendingCoinsDao
    abstract fun favouriteCoinsDao(): FavouriteCoinsDao
    abstract fun settingsDao(): SettingsDao
    abstract fun priceAlertsDao(): PriceAlertsDao

}