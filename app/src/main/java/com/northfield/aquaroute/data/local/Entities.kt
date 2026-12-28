package com.northfield.aquaroute.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "pool_stops")
data class PoolStopEntity(
    @PrimaryKey val id: String,
    val poolName: String,
    val ownerName: String,
    val address: String,
    val gateCode: String,
    val shape: String,
    val surface: String,
    val lengthFt: Double,
    val widthFt: Double,
    val avgDepthFt: Double,
    val volumeGallons: Double,
    val sortOrder: Int,
    val isCompletedToday: Boolean,
    val lastCompletedEpochMs: Long,
    val filterPsi: Int,
    val skimmerEmptied: Boolean,
    val wallsBrushed: Boolean,
    val vacuumed: Boolean,
    val serviceNotes: String,
    val beforePhotoUri: String?,
    val afterPhotoUri: String?,
    val lastLsi: Double,
    val lastPh: Double,
    val lastTempF: Double,
    val lastCalciumPpm: Double,
    val lastAlkalinityPpm: Double,
    val lastCyaPpm: Double,
    val lastTdsPpm: Double,
    val lastFreeChlorinePpm: Double,
    val chemicalCostUsd: Double,
    val updatedAtEpochMs: Long,
)

@Serializable
@Entity(
    tableName = "water_logs",
    foreignKeys = [
        ForeignKey(
            entity = PoolStopEntity::class,
            parentColumns = ["id"],
            childColumns = ["stopId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["stopId"]), Index(value = ["recordedAtEpochMs"])],
)
data class WaterLogEntity(
    @PrimaryKey val id: String,
    val stopId: String,
    val recordedAtEpochMs: Long,
    val ph: Double,
    val tempF: Double,
    val calciumHardnessPpm: Double,
    val totalAlkalinityPpm: Double,
    val cyaPpm: Double,
    val tdsPpm: Double,
    val freeChlorinePpm: Double,
    val lsi: Double,
    val acidFlOz: Double,
    val bicarbOz: Double,
    val calciumOz: Double,
    val chlorineFlOz: Double,
    val cyaOz: Double,
    val estimatedCostUsd: Double,
    val notes: String,
)

@Serializable
@Entity(tableName = "route_templates")
data class RouteTemplateEntity(
    @PrimaryKey val id: String,
    val name: String,
    val stopNamesSummary: String,
    val stopIdsCsv: String,
    val createdAtEpochMs: Long,
)

@Serializable
data class AquaRouteBackupPayload(
    val version: Int = 1,
    val exportedAtEpochMs: Long,
    val stops: List<PoolStopEntity>,
    val logs: List<WaterLogEntity>,
    val templates: List<RouteTemplateEntity> = emptyList(),
)
