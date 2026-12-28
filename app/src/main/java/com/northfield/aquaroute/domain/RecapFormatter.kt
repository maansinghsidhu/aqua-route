package com.northfield.aquaroute.domain

import java.util.Locale

object RecapFormatter {
    fun formatLsi(lsi: Double): String = String.format(Locale.US, "%+.2f", lsi)

    fun formatSmsRecap(
        poolName: String,
        reading: WaterReading,
        lsiResult: LsiResult,
        doses: ChemicalDoses,
        checklist: ServiceChecklist,
        unitSystem: UnitSystem,
        bandLabel: String,
    ): String {
        val tempStr = if (unitSystem == UnitSystem.METRIC) {
            String.format(Locale.US, "%.1f°C", LsiEngine.fahrenheitToCelsius(reading.tempF))
        } else {
            String.format(Locale.US, "%.0f°F", reading.tempF)
        }
        val doseLines = buildList {
            if (doses.liquidChlorineFlOz > 0.0) {
                add("• Liquid Chlorine: ${formatLiquid(doses.liquidChlorineFlOz, unitSystem)}")
            }
            if (doses.muriaticAcidFlOz > 0.0) {
                add("• Muriatic Acid: ${formatLiquid(doses.muriaticAcidFlOz, unitSystem)}")
            }
            if (doses.sodiumBicarbOz > 0.0) {
                add("• Sodium Bicarb: ${formatDry(doses.sodiumBicarbOz, unitSystem)}")
            }
            if (doses.calciumChlorideOz > 0.0) {
                add("• Calcium Chloride: ${formatDry(doses.calciumChlorideOz, unitSystem)}")
            }
            if (doses.cyaStabilizerOz > 0.0) {
                add("• CYA Stabilizer: ${formatDry(doses.cyaStabilizerOz, unitSystem)}")
            }
        }
        val tasks = buildList {
            add("Filter PSI: ${checklist.filterPsi}")
            if (checklist.skimmerEmptied) add("Baskets emptied")
            if (checklist.wallsBrushed) add("Walls brushed")
            if (checklist.vacuumed) add("Vacuumed")
        }

        return buildString {
            appendLine("AquaRoute Pool Service Recap — $poolName")
            appendLine("LSI: ${formatLsi(lsiResult.lsi)} ($bandLabel)")
            appendLine(
                String.format(
                    Locale.US,
                    "Readings: pH %.2f | FC %.1f | TA %.0f | CH %.0f | CYA %.0f | %s",
                    reading.ph,
                    reading.freeChlorinePpm,
                    reading.totalAlkalinityPpm,
                    reading.calciumHardnessPpm,
                    reading.cyaPpm,
                    tempStr,
                ),
            )
            if (doseLines.isNotEmpty()) {
                appendLine("Chemicals Added:")
                doseLines.forEach { appendLine(it) }
            } else {
                appendLine("Water balanced — no chemical adjustments required.")
            }
            appendLine("Service: ${tasks.joinToString(" • ")}")
            if (checklist.serviceNotes.isNotBlank()) {
                append("Notes: ${checklist.serviceNotes.trim()}")
            }
        }.trim()
    }

    fun formatLiquid(
        flOz: Double,
        unitSystem: UnitSystem,
    ): String = if (unitSystem == UnitSystem.METRIC) {
        String.format(Locale.US, "%.0f mL", LsiEngine.flOzToMl(flOz))
    } else {
        String.format(Locale.US, "%.1f fl oz", flOz)
    }

    fun formatDry(
        oz: Double,
        unitSystem: UnitSystem,
    ): String = if (unitSystem == UnitSystem.METRIC) {
        String.format(Locale.US, "%.0f g", LsiEngine.ozToGrams(oz))
    } else if (oz >= 16.0) {
        String.format(Locale.US, "%.2f lb (%.0f oz)", oz / 16.0, oz)
    } else {
        String.format(Locale.US, "%.1f oz", oz)
    }
}
