package com.northfield.aquaroute

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.northfield.aquaroute.data.local.AquaRouteDatabase
import com.northfield.aquaroute.data.local.PoolStopEntity
import com.northfield.aquaroute.data.local.WaterLogEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AquaRouteDatabaseTest {
    private lateinit var db: AquaRouteDatabase

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AquaRouteDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun upsertParentStop_preservesChildWaterLogsWithoutCascadeWipe() = runBlocking {
        val dao = db.aquaRouteDao()
        val stop = PoolStopEntity(
            id = "stop-1",
            poolName = "Cedar Pool",
            ownerName = "Alex",
            address = "101 Main",
            gateCode = "1234",
            shape = "RECTANGULAR",
            surface = "PLASTER",
            lengthFt = 30.0,
            widthFt = 15.0,
            avgDepthFt = 5.0,
            volumeGallons = 16830.0,
            sortOrder = 0,
            isCompletedToday = false,
            lastCompletedEpochMs = 0L,
            filterPsi = 18,
            skimmerEmptied = true,
            wallsBrushed = false,
            vacuumed = false,
            serviceNotes = "",
            beforePhotoUri = null,
            afterPhotoUri = null,
            lastLsi = 0.0,
            lastPh = 7.5,
            lastTempF = 78.0,
            lastCalciumPpm = 300.0,
            lastAlkalinityPpm = 90.0,
            lastCyaPpm = 40.0,
            lastTdsPpm = 1000.0,
            lastFreeChlorinePpm = 3.0,
            chemicalCostUsd = 2.5,
            updatedAtEpochMs = 1000L,
        )
        dao.upsertStop(stop)
        dao.upsertLogs(
            listOf(
                WaterLogEntity(
                    id = "log-1",
                    stopId = "stop-1",
                    recordedAtEpochMs = 1000L,
                    ph = 7.5,
                    tempF = 78.0,
                    calciumHardnessPpm = 300.0,
                    totalAlkalinityPpm = 90.0,
                    cyaPpm = 40.0,
                    tdsPpm = 1000.0,
                    freeChlorinePpm = 3.0,
                    lsi = 0.0,
                    acidFlOz = 0.0,
                    bicarbOz = 0.0,
                    calciumOz = 0.0,
                    chlorineFlOz = 5.0,
                    cyaOz = 0.0,
                    estimatedCostUsd = 0.5,
                    notes = "Clean",
                ),
            ),
        )

        // Upsert updated parent stop — child water log must survive
        dao.upsertStop(stop.copy(isCompletedToday = true, lastLsi = 0.04))
        assertEquals(1, dao.getAllLogs().size)
        assertEquals(true, dao.getStopById("stop-1")?.isCompletedToday)
    }
}
