package com.northfield.aquaroute.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AquaRouteDao {
    @Query("SELECT * FROM pool_stops ORDER BY sortOrder ASC, poolName ASC")
    fun observeStops(): Flow<List<PoolStopEntity>>

    @Query("SELECT * FROM pool_stops ORDER BY sortOrder ASC, poolName ASC")
    suspend fun getAllStops(): List<PoolStopEntity>

    @Query("SELECT COUNT(*) FROM pool_stops")
    suspend fun countStops(): Int

    @Query("SELECT * FROM pool_stops WHERE id = :id LIMIT 1")
    suspend fun getStopById(id: String): PoolStopEntity?

    @Upsert
    suspend fun upsertStop(stop: PoolStopEntity)

    @Upsert
    suspend fun upsertStops(stops: List<PoolStopEntity>)

    @Query("DELETE FROM pool_stops WHERE id = :id")
    suspend fun deleteStopById(id: String)

    @Query("SELECT * FROM water_logs WHERE stopId = :stopId ORDER BY recordedAtEpochMs DESC LIMIT 200")
    fun observeLogsForStop(stopId: String): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs ORDER BY recordedAtEpochMs DESC LIMIT 500")
    fun observeAllLogs(): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs ORDER BY recordedAtEpochMs DESC LIMIT 500")
    suspend fun getAllLogs(): List<WaterLogEntity>

    @Upsert
    suspend fun upsertLog(log: WaterLogEntity)

    @Upsert
    suspend fun upsertLogs(logs: List<WaterLogEntity>)

    @Query("SELECT * FROM route_templates ORDER BY createdAtEpochMs DESC")
    fun observeTemplates(): Flow<List<RouteTemplateEntity>>

    @Query("SELECT * FROM route_templates ORDER BY createdAtEpochMs DESC")
    suspend fun getAllTemplates(): List<RouteTemplateEntity>

    @Upsert
    suspend fun upsertTemplate(template: RouteTemplateEntity)

    @Upsert
    suspend fun upsertTemplates(templates: List<RouteTemplateEntity>)

    @Query("DELETE FROM route_templates WHERE id = :id")
    suspend fun deleteTemplateById(id: String)

    @Query("UPDATE pool_stops SET isCompletedToday = 0, updatedAtEpochMs = :nowMs")
    suspend fun resetAllDailyCompletions(nowMs: Long)
}
