package com.mymock.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedLocationDao {

    @Query(
        """
        SELECT * FROM saved_locations
        WHERE (:query = '' OR name LIKE '%' || :query || '%' OR address LIKE '%' || :query || '%')
        ORDER BY isPinned DESC, pinOrder ASC, updatedAt DESC
        """
    )
    fun observeLocations(query: String = ""): Flow<List<SavedLocationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SavedLocationEntity): Long

    @Update
    suspend fun update(entity: SavedLocationEntity)

    @Query("UPDATE saved_locations SET isPinned = :isPinned, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updatePinned(id: Long, isPinned: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE saved_locations SET name = :name, updatedAt = :updatedAt WHERE id = :id")
    suspend fun rename(id: Long, name: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM saved_locations WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface MockHistoryDao {

    @Query(
        """
        SELECT * FROM mock_history
        WHERE (:query = '' OR label LIKE '%' || :query || '%' OR address LIKE '%' || :query || '%')
        ORDER BY usedAt DESC
        LIMIT 100
        """
    )
    fun observeHistory(query: String = ""): Flow<List<MockHistoryEntity>>

    @Query("SELECT * FROM mock_history ORDER BY usedAt DESC LIMIT 1")
    suspend fun getLatest(): MockHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MockHistoryEntity): Long

    @Query("UPDATE mock_history SET usedAt = :usedAt, label = :label, address = :address WHERE id = :id")
    suspend fun touch(id: Long, usedAt: Long, label: String, address: String?)

    @Query("DELETE FROM mock_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM mock_history")
    suspend fun clearAll()
}
