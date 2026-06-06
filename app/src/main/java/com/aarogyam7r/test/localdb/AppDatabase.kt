package com.aarogyam7r.test.localdb

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.aarogyam7r.test.localdb.dao.CardsCountDao
import com.aarogyam7r.test.localdb.dao.CardsDao
import com.aarogyam7r.test.localdb.dao.MyLocationDao
import com.aarogyam7r.test.models.address.MyLocation
import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.models.cards.CardsCount

@Database(entities = [Card::class, CardsCount::class, MyLocation::class], version = 1)
@TypeConverters(DbConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardsDao(): CardsDao
    abstract fun cardsCountDao(): CardsCountDao
    abstract fun myLocationDao(): MyLocationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}