package com.paandaaa.luma.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: ScanResultEntity): Long

    @Query("SELECT * FROM scan_results ORDER BY date DESC")
    fun getAllResults(): Flow<List<ScanResultEntity>>

    @Query("SELECT * FROM scan_results ORDER BY date DESC LIMIT 1")
    fun getLatestResult(): Flow<ScanResultEntity?>

    @Query("SELECT * FROM scan_results WHERE id = :id")
    fun getResultById(id: Long): Flow<ScanResultEntity?>
}
