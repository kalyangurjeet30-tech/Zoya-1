package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ShortcutDao {
    @Query("SELECT * FROM shortcuts ORDER BY usageCount DESC, lastUsedTimestamp DESC")
    fun getAllShortcuts(): Flow<List<ShortcutEntity>>

    @Query("SELECT * FROM shortcuts WHERE isEnabled = 1")
    fun getEnabledShortcuts(): Flow<List<ShortcutEntity>>

    @Query("SELECT * FROM shortcuts WHERE id = :id")
    suspend fun getShortcutById(id: Long): ShortcutEntity?

    @Query("SELECT * FROM shortcuts WHERE LOWER(aliasPhrase) = LOWER(:phrase) AND isEnabled = 1 LIMIT 1")
    suspend fun findMatchingShortcut(phrase: String): ShortcutEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShortcut(shortcut: ShortcutEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(shortcuts: List<ShortcutEntity>)

    @Update
    suspend fun updateShortcut(shortcut: ShortcutEntity)

    @Delete
    suspend fun deleteShortcut(shortcut: ShortcutEntity)

    @Query("DELETE FROM shortcuts WHERE id = :id")
    suspend fun deleteShortcutById(id: Long)

    @Query("UPDATE shortcuts SET usageCount = usageCount + 1, lastUsedTimestamp = :timestamp WHERE id = :id")
    suspend fun recordShortcutUsage(id: Long, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE shortcuts SET isEnabled = :isEnabled WHERE id = :id")
    suspend fun setShortcutEnabled(id: Long, isEnabled: Boolean)

    @Query("SELECT COUNT(*) FROM shortcuts")
    suspend fun getCount(): Int
}
