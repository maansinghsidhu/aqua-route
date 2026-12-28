package com.northfield.aquaroute.domain

import kotlinx.serialization.Serializable

@Serializable
enum class PoolShape {
    RECTANGULAR,
    OVAL,
    KIDNEY,
    FREEFORM,
}

@Serializable
enum class PoolSurface {
    PLASTER,
    VINYL,
    FIBERGLASS,
}

@Serializable
enum class UnitSystem {
    IMPERIAL,
    METRIC,
}

@Serializable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Serializable
enum class LsiBand {
    CORROSIVE,
    BALANCED,
    SCALE_FORMING,
}

@Serializable
data class PoolDimensions(
    val shape: PoolShape = PoolShape.RECTANGULAR,
    val lengthFt: Double = 32.0,
    val widthFt: Double = 16.0,
    val avgDepthFt: Double = 5.0,
)

@Serializable
data class WaterReading(
    val ph: Double = 7.5,
    val tempF: Double = 78.0,
    val calciumHardnessPpm: Double = 300.0,
    val totalAlkalinityPpm: Double = 90.0,
    val cyaPpm: Double = 40.0,
    val tdsPpm: Double = 1000.0,
    val freeChlorinePpm: Double = 3.0,
)

@Serializable
data class SurfaceTargets(
    val targetPh: Double,
    val targetTaPpm: Double,
    val targetChPpm: Double,
    val targetFcPpm: Double,
    val targetCyaPpm: Double,
)

@Serializable
data class LsiResult(
    val lsi: Double,
    val band: LsiBand,
    val carbonateAlkalinityPpm: Double,
    val phFactor: Double,
    val tempFactor: Double,
    val calciumFactor: Double,
    val alkalinityFactor: Double,
    val tdsFactor: Double,
    val targets: SurfaceTargets,
)

@Serializable
data class ChemicalDoses(
    val muriaticAcidFlOz: Double,
    val sodiumBicarbOz: Double,
    val calciumChlorideOz: Double,
    val liquidChlorineFlOz: Double,
    val cyaStabilizerOz: Double,
    val estimatedCostUsd: Double,
)

@Serializable
data class ChemicalUnitPrices(
    val muriaticPerGalUsd: Double = 9.50,
    val bicarbPerLbUsd: Double = 1.65,
    val calciumPerLbUsd: Double = 2.45,
    val liquidChlorinePerGalUsd: Double = 5.80,
    val cyaPerLbUsd: Double = 4.25,
)

@Serializable
data class ServiceChecklist(
    val filterPsi: Int = 18,
    val skimmerEmptied: Boolean = true,
    val wallsBrushed: Boolean = true,
    val vacuumed: Boolean = false,
    val serviceNotes: String = "",
)
