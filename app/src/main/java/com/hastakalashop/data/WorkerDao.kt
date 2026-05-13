package com.hastakalashop.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorker(worker: WorkerEntity): Long

    @Query("SELECT * FROM workers WHERE userId = :userId ORDER BY name ASC")
    fun getAllWorkers(userId: String): Flow<List<WorkerEntity>>
    
    @Query("SELECT * FROM workers WHERE userId = :userId AND name = :name LIMIT 1")
    suspend fun getWorkerByName(userId: String, name: String): WorkerEntity?
}
