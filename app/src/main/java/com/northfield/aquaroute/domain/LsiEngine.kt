package com.northfield.aquaroute.domain

import kotlin.math.log10
import kotlin.math.max
import kotlin.math.round

object LsiEngine {
    private val tempAnchors = listOf(
        32.0 to 0.0,
        37.0 to 0.1,
        46.0 to 0.2,
        53.0 to 0.3,
        60.0 to 0.4,
        66.0 to 0.5,
        76.0 to 0.6,
        84.0 to 0.7,
        94.0 to 0.8,
        105.0 to 0.9,
    )

    private val cyaPhFactors = listOf(
        7.0 to 0.22,
        7.2 to 0.26,
        7.4 to 0.31,
        7.6 to 0.33,
        7.8 to 0.35,
        8.0 to 0.36,
        8.2 to 0.37,
    )

    fun calculateVolumeGallons(dimensions: PoolDimensions): Double {
        val length = dimensions.lengthFt.coerceIn(4.0, 200.0)
        val width = dimensions.widthFt.coerceIn(4.0, 120.0)
        val depth = dimensions.avgDepthFt.coerceIn(1.5, 20.0)
        val multiplier = when (dimensions.shape) {
            PoolShape.RECTANGULAR -> 7.48
            PoolShape.OVAL -> 5.90
            PoolShape.KIDNEY -> 5.61
            PoolShape.FREEFORM -> 5.98
        }
        return roundTo(length * width * depth * multiplier, 0)
    }

    fun surfaceTargets(surface: PoolSurface): SurfaceTargets = when (surface) {
        PoolSurface.PLASTER -> SurfaceTargets(
            targetPh = 7.5,
            targetTaPpm = 90.0,
            targetChPpm = 325.0,
            targetFcPpm = 3.5,
            targetCyaPpm = 45.0,
        )
        PoolSurface.VINYL -> SurfaceTargets(
            targetPh = 7.5,
            targetTaPpm = 100.0,
            targetChPpm = 200.0,
            targetFcPpm = 3.5,
            targetCyaPpm = 45.0,
        )
        PoolSurface.FIBERGLASS -> SurfaceTargets(
            targetPh = 7.5,
            targetTaPpm = 95.0,
            targetChPpm = 250.0,
            targetFcPpm = 3.5,
            targetCyaPpm = 45.0,
        )
    }

    fun computeLsi(
        reading: WaterReading,
        surface: PoolSurface,
    ): LsiResult {
        val ph = reading.ph.coerceIn(6.2, 8.8)
        val tempF = reading.tempF.coerceIn(32.0, 108.0)
        val ch = reading.calciumHardnessPpm.coerceIn(25.0, 1500.0)
        val ta = reading.totalAlkalinityPpm.coerceIn(10.0, 400.0)
        val cya = reading.cyaPpm.coerceIn(0.0, 200.0)
        val tds = reading.tdsPpm.coerceIn(100.0, 8000.0)

        val cyaFactor = interpolate(ph, cyaPhFactors)
        val carbonateAlk = max(5.0, ta - (cya * cyaFactor))
        val tf = interpolate(tempF, tempAnchors)
        val cf = log10(ch) - 0.4
        val af = log10(carbonateAlk)
        val tdsFactor = computeTdsFactor(tds)
        val rawLsi = ph + tf + cf + af - tdsFactor
        val lsi = roundTo(rawLsi, 2)

        val band = when {
            lsi < -0.30 -> LsiBand.CORROSIVE
            lsi > 0.30 -> LsiBand.SCALE_FORMING
            else -> LsiBand.BALANCED
        }

        return LsiResult(
            lsi = lsi,
            band = band,
            carbonateAlkalinityPpm = roundTo(carbonateAlk, 1),
            phFactor = roundTo(ph, 2),
            tempFactor = roundTo(tf, 2),
            calciumFactor = roundTo(cf, 2),
            alkalinityFactor = roundTo(af, 2),
            tdsFactor = roundTo(tdsFactor, 2),
            targets = surfaceTargets(surface),
        )
    }

    fun computeDoses(
        reading: WaterReading,
        volumeGallons: Double,
        surface: PoolSurface,
        prices: ChemicalUnitPrices = ChemicalUnitPrices(),
    ): ChemicalDoses {
        val volScale = (volumeGallons.coerceIn(500.0, 250_000.0)) / 10_000.0
        val targets = surfaceTargets(surface)

        val phDropNeeded = max(0.0, reading.ph - targets.targetPh)
        val taExcess = max(0.0, reading.totalAlkalinityPpm - (targets.targetTaPpm + 10.0))
        val acidFromPh = if (phDropNeeded > 0.05) {
            (phDropNeeded / 0.2) * 20.0 * volScale * (reading.totalAlkalinityPpm.coerceIn(40.0, 200.0) / 100.0)
        } else {
            0.0
        }
        val acidFromTa = if (taExcess > 0.0) (taExcess / 10.0) * 25.6 * volScale else 0.0
        val muriaticAcidFlOz = roundTo(max(acidFromPh, acidFromTa), 1)

        val taDeficit = max(0.0, targets.targetTaPpm - reading.totalAlkalinityPpm)
        val bicarbOz = if (taDeficit >= 5.0) roundTo((taDeficit / 10.0) * 22.4 * volScale, 1) else 0.0

        val chDeficit = max(0.0, targets.targetChPpm - reading.calciumHardnessPpm)
        val calciumOz = if (chDeficit >= 15.0) roundTo((chDeficit / 10.0) * 20.0 * volScale, 1) else 0.0

        val fcDeficit = max(0.0, targets.targetFcPpm - reading.freeChlorinePpm)
        val chlorineFlOz = if (fcDeficit >= 0.2) roundTo(fcDeficit * 10.2 * volScale, 1) else 0.0

        val cyaDeficit = max(0.0, targets.targetCyaPpm - reading.cyaPpm)
        val cyaOz = if (cyaDeficit >= 5.0) roundTo((cyaDeficit / 10.0) * 13.0 * volScale, 1) else 0.0

        val estimatedCost = roundTo(
            (muriaticAcidFlOz / 128.0) * prices.muriaticPerGalUsd +
                (bicarbOz / 16.0) * prices.bicarbPerLbUsd +
                (calciumOz / 16.0) * prices.calciumPerLbUsd +
                (chlorineFlOz / 128.0) * prices.liquidChlorinePerGalUsd +
                (cyaOz / 16.0) * prices.cyaPerLbUsd,
            2,
        )

        return ChemicalDoses(
            muriaticAcidFlOz = muriaticAcidFlOz,
            sodiumBicarbOz = bicarbOz,
            calciumChlorideOz = calciumOz,
            liquidChlorineFlOz = chlorineFlOz,
            cyaStabilizerOz = cyaOz,
            estimatedCostUsd = estimatedCost,
        )
    }

    private fun computeTdsFactor(tdsPpm: Double): Double = when {
        tdsPpm < 1000.0 -> 12.10
        tdsPpm < 2000.0 -> 12.10 + ((tdsPpm - 1000.0) / 1000.0) * 0.10
        tdsPpm < 3000.0 -> 12.20 + ((tdsPpm - 2000.0) / 1000.0) * 0.10
        else -> 12.30 + ((tdsPpm - 3000.0).coerceAtMost(3000.0) / 3000.0) * 0.15
    }

    private fun interpolate(
        x: Double,
        anchors: List<Pair<Double, Double>>,
    ): Double {
        if (x <= anchors.first().first) return anchors.first().second
        if (x >= anchors.last().first) return anchors.last().second
        for (i in 0 until anchors.lastIndex) {
            val (x0, y0) = anchors[i]
            val (x1, y1) = anchors[i + 1]
            if (x in x0..x1) {
                val fraction = (x - x0) / (x1 - x0)
                return y0 + fraction * (y1 - y0)
            }
        }
        return anchors.last().second
    }

    fun fahrenheitToCelsius(tempF: Double): Double = roundTo((tempF - 32.0) * 5.0 / 9.0, 1)

    fun gallonsToLiters(gallons: Double): Double = roundTo(gallons * 3.78541, 0)

    fun flOzToMl(flOz: Double): Double = roundTo(flOz * 29.5735, 0)

    fun ozToGrams(oz: Double): Double = roundTo(oz * 28.3495, 0)

    private fun roundTo(
        value: Double,
        decimals: Int,
    ): Double {
        val factor = when (decimals) {
            0 -> 1.0
            1 -> 10.0
            2 -> 100.0
            else -> 1000.0
        }
        return round(value * factor) / factor
    }
}
