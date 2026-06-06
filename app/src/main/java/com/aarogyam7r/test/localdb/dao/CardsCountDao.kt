package com.aarogyam7r.test.localdb.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aarogyam7r.test.models.cards.CardsCount

@Dao
interface CardsCountDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cardsCount: CardsCount)

    @Query("SELECT * FROM cards_count WHERE 1")
    suspend fun getCardsCount(): List<CardsCount>
}