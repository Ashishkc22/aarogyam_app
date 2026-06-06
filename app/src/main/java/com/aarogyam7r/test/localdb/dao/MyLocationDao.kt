package com.aarogyam7r.test.localdb.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.aarogyam7r.test.models.address.MyLocation
import com.aarogyam7r.test.models.cards.Card

@Dao
interface MyLocationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(myLocation: MyLocation)

    @Update
    suspend fun update(myLocation: MyLocation)

    @Query("SELECT * FROM my_location WHERE id = 1")
    suspend fun getMyLocation(): MyLocation?
}