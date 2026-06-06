package com.aarogyam7r.test.localdb.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.aarogyam7r.test.models.cards.Card

@Dao
interface CardsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: Card)

    @Update
    suspend fun update(card: Card)

    @Query("SELECT * FROM cards WHERE 1")
    suspend fun getAllCards(): List<Card>

    @Query("SELECT * FROM cards ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getCards(offset: Int, limit: Int): List<Card>

    @Query("DELETE FROM cards WHERE created_at = :id")
    suspend fun deleteCardById(id: Long)

    @Query("DELETE FROM cards")
    suspend fun deleteAllCards()

    @Query("SELECT COUNT(*) FROM cards")
    suspend fun getTotalCount(): Int

    @Query("SELECT * FROM cards WHERE id_proof_value = :idProofId")
    suspend fun getCardByIdProof(idProofId: String): Card?

    @Query("SELECT COUNT(*) FROM cards WHERE issue_date != :todayDate")
    suspend fun getPreviousCardsCount(todayDate: String): Int
}