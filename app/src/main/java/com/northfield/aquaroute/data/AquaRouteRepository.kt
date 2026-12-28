package com.northfield.aquaroute.data

import android.content.Context
import android.net.Uri
import com.northfield.aquaroute.data.local.AquaRouteBackupPayload
import com.northfield.aquaroute.data.local.AquaRouteDao
import com.northfield.aquaroute.data.local.AquaRouteDatabase
import com.northfield.aquaroute.data.local.AquaRoutePreferences
import com.northfield.aquaroute.data.local.PoolStopEntity
import com.northfield.aquaroute.data.local.RouteTemplateEntity
import com.northfield.aquaroute.data.local.WaterLogEntity
import com.northfield.aquaroute.domain.ChemicalDoses
import com.northfield.aquaroute.domain.CsvSanitizer
import com.northfield.aquaroute.domain.LsiEngine
import com.northfield.aquaroute.domain.PoolDimensions
import com.northfield.aquaroute.domain.PoolShape
import com.northfield.aquaroute.domain.PoolSurface
import com.northfield.aquaroute.domain.ServiceChecklist
import com.northfield.aquaroute.domain.WaterReading
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

class AquaRouteRepository(
    private val context: Context,
    private val dao: AquaRouteDao = AquaRouteDatabase.getInstance(context).aquaRouteDao(),
    val preferences: AquaRoutePreferences = AquaRoutePreferences(context),
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    val stopsFlow: Flow<List<PoolStopEntity>> = dao.observeStops()
    val logsFlow: Flow<List<WaterLogEntity>> = dao.observeAllLogs()
    val templatesFlow: Flow<List<RouteTemplateEntity>> = dao.observeTemplates()

    suspend fun ensureSeededIfEmpty() = withContext(Dispatchers.IO) {
        if (dao.getAllStops().isNotEmpty()) return@withContext
        val now = System.currentTimeMillis()
        dao.upsertStops(buildSeedStops(now))
        dao.upsertLogs(buildSeedLogs(now))
    }

    private fun buildSeedStops(now: Long): List<PoolStopEntity> = listOf(
        PoolStopEntity(
            id = "stop-oakridge",
            poolName = "Oakridge Lap Pool",
            ownerName = "Elena Vance",
            address = "418 Oakridge Terrace",
            gateCode = "4812#",
            shape = PoolShape.RECTANGULAR.name,
            surface = PoolSurface.PLASTER.name,
            lengthFt = 36.0,
            widthFt = 16.0,
            avgDepthFt = 5.0,
            volumeGallons = LsiEngine.calculateVolumeGallons(
                PoolDimensions(PoolShape.RECTANGULAR, 36.0, 16.0, 5.0),
            ),
            sortOrder = 0,
            isCompletedToday = false,
            lastCompletedEpochMs = 0L,
            filterPsi = 18,
            skimmerEmptied = true,
            wallsBrushed = true,
            vacuumed = false,
            serviceNotes = "Check heater bypass valve on next visit.",
            beforePhotoUri = null,
            afterPhotoUri = null,
            lastLsi = -0.04,
            lastPh = 7.5,
            lastTempF = 79.0,
            lastCalciumPpm = 310.0,
            lastAlkalinityPpm = 90.0,
            lastCyaPpm = 40.0,
            lastTdsPpm = 950.0,
            lastFreeChlorinePpm = 3.2,
            chemicalCostUsd = 3.45,
            updatedAtEpochMs = now,
        ),
        PoolStopEntity(
            id = "stop-vega",
            poolName = "Vega Saltwater Kidney",
            ownerName = "Marcus Vega",
            address = "1120 Arroyo Way",
            gateCode = "1905*",
            shape = PoolShape.KIDNEY.name,
            surface = PoolSurface.PLASTER.name,
            lengthFt = 30.0,
            widthFt = 15.0,
            avgDepthFt = 4.8,
            volumeGallons = LsiEngine.calculateVolumeGallons(
                PoolDimensions(PoolShape.KIDNEY, 30.0, 15.0, 4.8),
            ),
            sortOrder = 1,
            isCompletedToday = false,
            lastCompletedEpochMs = 0L,
            filterPsi = 21,
            skimmerEmptied = true,
            wallsBrushed = false,
            vacuumed = false,
            serviceNotes = "Salt cell at 60%; watch pH drift.",
            beforePhotoUri = null,
            afterPhotoUri = null,
            lastLsi = 0.24,
            lastPh = 7.8,
            lastTempF = 84.0,
            lastCalciumPpm = 350.0,
            lastAlkalinityPpm = 105.0,
            lastCyaPpm = 60.0,
            lastTdsPpm = 3400.0,
            lastFreeChlorinePpm = 2.6,
            chemicalCostUsd = 4.80,
            updatedAtEpochMs = now,
        ),
        PoolStopEntity(
            id = "stop-canyon",
            poolName = "Canyon Crest Fiberglass",
            ownerName = "Priya Nair",
            address = "890 Rimrock Rd",
            gateCode = "7730#",
            shape = PoolShape.OVAL.name,
            surface = PoolSurface.FIBERGLASS.name,
            lengthFt = 26.0,
            widthFt = 14.0,
            avgDepthFt = 4.5,
            volumeGallons = LsiEngine.calculateVolumeGallons(
                PoolDimensions(PoolShape.OVAL, 26.0, 14.0, 4.5),
            ),
            sortOrder = 2,
            isCompletedToday = true,
            lastCompletedEpochMs = now - 3_600_000L,
            filterPsi = 15,
            skimmerEmptied = true,
            wallsBrushed = true,
            vacuumed = true,
            serviceNotes = "Water crystal clear.",
            beforePhotoUri = null,
            afterPhotoUri = null,
            lastLsi = -0.12,
            lastPh = 7.4,
            lastTempF = 76.0,
            lastCalciumPpm = 240.0,
            lastAlkalinityPpm = 90.0,
            lastCyaPpm = 45.0,
            lastTdsPpm = 850.0,
            lastFreeChlorinePpm = 3.5,
            chemicalCostUsd = 2.15,
            updatedAtEpochMs = now - 3_600_000L,
        ),
    )

    private fun buildSeedLogs(now: Long): List<WaterLogEntity> {
        val dayMs = 86_400_000L
        return listOf(
            WaterLogEntity(
                id = "log-seed-1",
                stopId = "stop-oakridge",
                recordedAtEpochMs = now - 35L * dayMs,
                ph = 7.6,
                tempF = 76.0,
                calciumHardnessPpm = 300.0,
                totalAlkalinityPpm = 95.0,
                cyaPpm = 40.0,
                tdsPpm = 900.0,
                freeChlorinePpm = 2.8,
                lsi = 0.05,
                acidFlOz = 8.0,
                bicarbOz = 0.0,
                calciumOz = 0.0,
                chlorineFlOz = 10.0,
                cyaOz = 0.0,
                estimatedCostUsd = 1.95,
                notes = "Routine weekly balance",
            ),
            WaterLogEntity(
                id = "log-seed-2",
                stopId = "stop-oakridge",
                recordedAtEpochMs = now - 14L * dayMs,
                ph = 7.4,
                tempF = 78.0,
                calciumHardnessPpm = 305.0,
                totalAlkalinityPpm = 90.0,
                cyaPpm = 40.0,
                tdsPpm = 930.0,
                freeChlorinePpm = 3.0,
                lsi = -0.14,
                acidFlOz = 0.0,
                bicarbOz = 0.0,
                calciumOz = 0.0,
                chlorineFlOz = 8.0,
                cyaOz = 0.0,
                estimatedCostUsd = 1.25,
                notes = "Post-rain top off",
            ),
            WaterLogEntity(
                id = "log-seed-3",
                stopId = "stop-oakridge",
                recordedAtEpochMs = now - 7L * dayMs,
                ph = 7.5,
                tempF = 79.0,
                calciumHardnessPpm = 310.0,
                totalAlkalinityPpm = 90.0,
                cyaPpm = 40.0,
                tdsPpm = 950.0,
                freeChlorinePpm = 3.2,
                lsi = -0.04,
                acidFlOz = 0.0,
                bicarbOz = 0.0,
                calciumOz = 0.0,
                chlorineFlOz = 6.0,
                cyaOz = 0.0,
                estimatedCostUsd = 1.05,
                notes = "Stable mineral balance",
            ),
        )
    }

    suspend fun saveStop(stop: PoolStopEntity) = withContext(Dispatchers.IO) {
        dao.upsertStop(stop)
    }

    suspend fun deleteStop(stopId: String) = withContext(Dispatchers.IO) {
        dao.deleteStopById(stopId)
    }

    suspend fun toggleStopComplete(
        stopId: String,
        completed: Boolean,
    ): PoolStopEntity? = withContext(Dispatchers.IO) {
        val current = dao.getStopById(stopId) ?: return@withContext null
        val now = System.currentTimeMillis()
        val updated = current.copy(
            isCompletedToday = completed,
            lastCompletedEpochMs = if (completed) now else current.lastCompletedEpochMs,
            updatedAtEpochMs = now,
        )
        dao.upsertStop(updated)
        updated
    }

    suspend fun markNextIncompleteStopComplete(): PoolStopEntity? = withContext(Dispatchers.IO) {
        val next = dao.getAllStops().firstOrNull { !it.isCompletedToday } ?: return@withContext null
        toggleStopComplete(next.id, true)
    }

    suspend fun resetTodayRoute() = withContext(Dispatchers.IO) {
        dao.resetAllDailyCompletions(System.currentTimeMillis())
    }

    suspend fun saveWaterReadingAndLog(
        stop: PoolStopEntity,
        reading: WaterReading,
        lsi: Double,
        doses: ChemicalDoses,
        checklist: ServiceChecklist,
        markCompleted: Boolean,
    ): PoolStopEntity = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val updatedStop = stop.copy(
            isCompletedToday = if (markCompleted) true else stop.isCompletedToday,
            lastCompletedEpochMs = if (markCompleted) now else stop.lastCompletedEpochMs,
            filterPsi = checklist.filterPsi,
            skimmerEmptied = checklist.skimmerEmptied,
            wallsBrushed = checklist.wallsBrushed,
            vacuumed = checklist.vacuumed,
            serviceNotes = checklist.serviceNotes,
            lastLsi = lsi,
            lastPh = reading.ph,
            lastTempF = reading.tempF,
            lastCalciumPpm = reading.calciumHardnessPpm,
            lastAlkalinityPpm = reading.totalAlkalinityPpm,
            lastCyaPpm = reading.cyaPpm,
            lastTdsPpm = reading.tdsPpm,
            lastFreeChlorinePpm = reading.freeChlorinePpm,
            chemicalCostUsd = doses.estimatedCostUsd,
            updatedAtEpochMs = now,
        )
        dao.upsertStop(updatedStop)

        val logEntry = WaterLogEntity(
            id = UUID.randomUUID().toString(),
            stopId = stop.id,
            recordedAtEpochMs = now,
            ph = reading.ph,
            tempF = reading.tempF,
            calciumHardnessPpm = reading.calciumHardnessPpm,
            totalAlkalinityPpm = reading.totalAlkalinityPpm,
            cyaPpm = reading.cyaPpm,
            tdsPpm = reading.tdsPpm,
            freeChlorinePpm = reading.freeChlorinePpm,
            lsi = lsi,
            acidFlOz = doses.muriaticAcidFlOz,
            bicarbOz = doses.sodiumBicarbOz,
            calciumOz = doses.calciumChlorideOz,
            chlorineFlOz = doses.liquidChlorineFlOz,
            cyaOz = doses.cyaStabilizerOz,
            estimatedCostUsd = doses.estimatedCostUsd,
            notes = checklist.serviceNotes,
        )
        dao.upsertLogs(listOf(logEntry))
        updatedStop
    }

    suspend fun saveRouteTemplate(
        name: String,
        stops: List<PoolStopEntity>,
    ) = withContext(Dispatchers.IO) {
        val cleanName = name.trim().ifBlank { "Daily Route" }
        val template = RouteTemplateEntity(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            stopNamesSummary = stops.joinToString(" -> ") { it.poolName }.take(140),
            stopIdsCsv = stops.joinToString(",") { it.id },
            createdAtEpochMs = System.currentTimeMillis(),
        )
        dao.upsertTemplate(template)
    }

    suspend fun deleteRouteTemplate(id: String) = withContext(Dispatchers.IO) {
        dao.deleteTemplateById(id)
    }

    suspend fun buildBackupPayload(): AquaRouteBackupPayload = withContext(Dispatchers.IO) {
        AquaRouteBackupPayload(
            exportedAtEpochMs = System.currentTimeMillis(),
            stops = dao.getAllStops(),
            logs = dao.getAllLogs(),
            templates = dao.getAllTemplates(),
        )
    }

    suspend fun exportJsonFile(): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildBackupPayload()
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val out = File(dir, "aquaroute-backup.json")
            out.writeText(json.encodeToString(payload), Charsets.UTF_8)
            out
        }
    }

    suspend fun exportCsvFile(): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val stopsById = dao.getAllStops().associateBy { it.id }
            val logs = dao.getAllLogs()
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val out = File(dir, "aquaroute-logs.csv")
            val header = CsvSanitizer.formatCsvRow(
                listOf(
                    "LogID",
                    "PoolName",
                    "TimestampMs",
                    "pH",
                    "TempF",
                    "CH_ppm",
                    "TA_ppm",
                    "CYA_ppm",
                    "TDS_ppm",
                    "FC_ppm",
                    "LSI",
                    "Acid_flOz",
                    "Bicarb_oz",
                    "Calcium_oz",
                    "Chlorine_flOz",
                    "CYA_oz",
                    "EstCost_USD",
                    "Notes",
                ),
            )
            val rows = logs.map { log ->
                CsvSanitizer.formatCsvRow(
                    listOf(
                        log.id,
                        stopsById[log.stopId]?.poolName ?: log.stopId,
                        log.recordedAtEpochMs.toString(),
                        log.ph.toString(),
                        log.tempF.toString(),
                        log.calciumHardnessPpm.toString(),
                        log.totalAlkalinityPpm.toString(),
                        log.cyaPpm.toString(),
                        log.tdsPpm.toString(),
                        log.freeChlorinePpm.toString(),
                        log.lsi.toString(),
                        log.acidFlOz.toString(),
                        log.bicarbOz.toString(),
                        log.calciumOz.toString(),
                        log.chlorineFlOz.toString(),
                        log.cyaOz.toString(),
                        log.estimatedCostUsd.toString(),
                        log.notes,
                    ),
                )
            }
            out.writeText((listOf(header) + rows).joinToString("\n"), Charsets.UTF_8)
            out
        }
    }

    suspend fun importJsonUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                val out = java.io.ByteArrayOutputStream()
                val buf = ByteArray(8192)
                var total = 0
                while (true) {
                    val read = stream.read(buf)
                    if (read <= 0) break
                    total += read
                    if (total > CsvSanitizer.MAX_IMPORT_BYTES) {
                        error("Import exceeds ${CsvSanitizer.MAX_IMPORT_BYTES / 1024} KB limit")
                    }
                    out.write(buf, 0, read)
                }
                out.toByteArray()
            } ?: error("Unable to open selected file")
            val jsonText = CsvSanitizer.validateImportPayload(bytes).getOrThrow()
            val payload = json.decodeFromString<AquaRouteBackupPayload>(jsonText)
            val boundedStops = payload.stops.take(CsvSanitizer.MAX_IMPORT_ITEMS)
            val stopIdSet = boundedStops.map { it.id }.toSet()
            val boundedLogs = payload.logs
                .filter { it.stopId in stopIdSet }
                .take(CsvSanitizer.MAX_IMPORT_ITEMS)
            val boundedTemplates = payload.templates.take(CsvSanitizer.MAX_IMPORT_ITEMS)
            dao.upsertStops(boundedStops)
            dao.upsertLogs(boundedLogs)
            boundedTemplates.forEach { dao.upsertTemplate(it) }
            boundedStops.size
        }
    }
}
