package com.tradevision.ai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [TradeEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class TradeDatabase : RoomDatabase() {

    abstract fun tradeDao(): TradeDao

    companion object {
        fun create(context: Context): TradeDatabase = Room.databaseBuilder(
            context.applicationContext,
            TradeDatabase::class.java,
            "tradevision.db"
        )
            // v1 has no migrations yet; future versions should add real Migration objects.
            .fallbackToDestructiveMigration()
            .build()
    }
}
