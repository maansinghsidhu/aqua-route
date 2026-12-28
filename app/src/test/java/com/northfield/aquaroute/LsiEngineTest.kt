package com.northfield.aquaroute

import com.northfield.aquaroute.domain.LsiBand
import com.northfield.aquaroute.domain.LsiEngine
import com.northfield.aquaroute.domain.PoolDimensions
import com.northfield.aquaroute.domain.PoolShape
import com.northfield.aquaroute.domain.PoolSurface
import com.northfield.aquaroute.domain.WaterReading
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LsiEngineTest {
    @Test
    fun calculateVolumeGallons_supportsAllPoolShapes() {
        val rect = LsiEngine.calculateVolumeGallons(PoolDimensions(PoolShape.RECTANGULAR, 30.0, 15.0, 5.0))
        val oval = LsiEngine.calculateVolumeGallons(PoolDimensions(PoolShape.OVAL, 30.0, 15.0, 5.0))
        val kidney = LsiEngine.calculateVolumeGallons(PoolDimensions(PoolShape.KIDNEY, 30.0, 15.0, 5.0))
        val freeform = LsiEngine.calculateVolumeGallons(PoolDimensions(PoolShape.FREEFORM, 30.0, 15.0, 5.0))

        assertEquals(16830.0, rect, 1.0)
        assertTrue(oval in 13000.0..13500.0)
        assertTrue(kidney in 12400.0..12800.0)
        assertTrue(freeform in 13200.0..13600.0)
    }

    @Test
    fun computeLsi_balancedPlasterPool_isWithinSafeCorridor() {
        val reading = WaterReading(
            ph = 7.5,
            tempF = 80.0,
            calciumHardnessPpm = 300.0,
            totalAlkalinityPpm = 90.0,
            cyaPpm = 40.0,
            tdsPpm = 1000.0,
            freeChlorinePpm = 3.5,
        )
        val result = LsiEngine.computeLsi(reading, PoolSurface.PLASTER)
        assertEquals(LsiBand.BALANCED, result.band)
        assertTrue(result.lsi in -0.30..0.30)
        assertTrue(result.carbonateAlkalinityPpm < reading.totalAlkalinityPpm)
    }

    @Test
    fun computeLsi_lowPhColdSoftWater_detectsCorrosiveBand() {
        val reading = WaterReading(
            ph = 6.9,
            tempF = 55.0,
            calciumHardnessPpm = 130.0,
            totalAlkalinityPpm = 50.0,
            cyaPpm = 60.0,
            tdsPpm = 1200.0,
            freeChlorinePpm = 2.0,
        )
        val result = LsiEngine.computeLsi(reading, PoolSurface.PLASTER)
        assertEquals(LsiBand.CORROSIVE, result.band)
        assertTrue(result.lsi < -0.30)
    }

    @Test
    fun computeLsi_highPhHotHardWater_detectsScaleFormingBand() {
        val reading = WaterReading(
            ph = 8.1,
            tempF = 94.0,
            calciumHardnessPpm = 550.0,
            totalAlkalinityPpm = 160.0,
            cyaPpm = 10.0,
            tdsPpm = 900.0,
            freeChlorinePpm = 1.5,
        )
        val result = LsiEngine.computeLsi(reading, PoolSurface.PLASTER)
        assertEquals(LsiBand.SCALE_FORMING, result.band)
        assertTrue(result.lsi > 0.30)
    }

    @Test
    fun computeDoses_returnsExactAdjustmentsAndCost() {
        val reading = WaterReading(
            ph = 7.9,
            tempF = 80.0,
            calciumHardnessPpm = 200.0,
            totalAlkalinityPpm = 90.0,
            cyaPpm = 20.0,
            tdsPpm = 1000.0,
            freeChlorinePpm = 1.0,
        )
        val doses = LsiEngine.computeDoses(reading, 20_000.0, PoolSurface.PLASTER)
        assertTrue(doses.muriaticAcidFlOz > 0.0)
        assertTrue(doses.calciumChlorideOz > 0.0)
        assertTrue(doses.liquidChlorineFlOz > 0.0)
        assertTrue(doses.cyaStabilizerOz > 0.0)
        assertTrue(doses.estimatedCostUsd > 0.0)

        // Vinyl target CH is 200 ppm so no calcium needed for vinyl at 200 ppm
        val vinylDoses = LsiEngine.computeDoses(reading, 20_000.0, PoolSurface.VINYL)
        assertEquals(0.0, vinylDoses.calciumChlorideOz, 0.01)
    }

    @Test
    fun metricConversions_matchExpectedValues() {
        assertEquals(25.0, LsiEngine.fahrenheitToCelsius(77.0), 0.1)
        assertEquals(37854.0, LsiEngine.gallonsToLiters(10_000.0), 2.0)
        assertEquals(296.0, LsiEngine.flOzToMl(10.0), 2.0)
        assertEquals(454.0, LsiEngine.ozToGrams(16.0), 2.0)
    }
}
