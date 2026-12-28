package com.northfield.aquaroute

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.northfield.aquaroute.data.ai.PoolAiDiagnosticService
import com.northfield.aquaroute.domain.CsvSanitizer
import com.northfield.aquaroute.domain.LsiEngine
import com.northfield.aquaroute.domain.PoolSurface
import com.northfield.aquaroute.domain.RecapFormatter
import com.northfield.aquaroute.domain.ServiceChecklist
import com.northfield.aquaroute.domain.UnitSystem
import com.northfield.aquaroute.domain.WaterReading
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CsvAndAiFallbackTest {
    @Test
    fun csvSanitizer_escapesFormulaInjectionTriggers() {
        assertEquals("\"'=cmd|' /C calc'!A0\"", CsvSanitizer.escapeCell("=cmd|' /C calc'!A0"))
        assertEquals("\"'+SUM(1,2)\"", CsvSanitizer.escapeCell("+SUM(1,2)"))
        assertEquals("\"'-2+3\"", CsvSanitizer.escapeCell("-2+3"))
        assertEquals("\"'@SUM(A1)\"", CsvSanitizer.escapeCell("@SUM(A1)"))
        assertEquals("\"' =1+1\"", CsvSanitizer.escapeCell(" =1+1"))
        assertEquals("\"Normal \"\"Pool\"\"\"", CsvSanitizer.escapeCell("Normal \"Pool\""))
    }

    @Test
    fun csvSanitizer_rejectsOversizedImportPayload() {
        val tooBig = ByteArray(CsvSanitizer.MAX_IMPORT_BYTES + 1) { 'a'.code.toByte() }
        val result = CsvSanitizer.validateImportPayload(tooBig)
        assertTrue(result.isFailure)
    }

    @Test
    fun aiService_providesDeterministicOfflineFallbackForAlgaeAndSaltCell() {
        val service = PoolAiDiagnosticService(ApplicationProvider.getApplicationContext())
        val algae = service.deterministicOfflineFallback(
            hasPhoto = false,
            symptomNotes = "Green algae on deep end steps",
            currentPh = 7.9,
            currentFc = 0.5,
            currentTa = 100.0,
        )
        assertTrue(algae.isOfflineFallback)
        assertEquals("High", algae.severity)
        assertTrue(algae.remediationSteps.size >= 3)

        val salt = service.deterministicOfflineFallback(
            hasPhoto = true,
            symptomNotes = "Inspect salt cell error light",
            currentPh = 7.7,
            currentFc = 1.5,
            currentTa = 90.0,
        )
        assertTrue(salt.isOfflineFallback)
        assertTrue(salt.diagnosisTitle.contains("Salt", ignoreCase = true))
    }

    @Test
    fun recapFormatter_rendersImperialAndMetricSummaries() {
        val reading = WaterReading(ph = 7.5, tempF = 80.0, freeChlorinePpm = 2.0)
        val lsi = LsiEngine.computeLsi(reading, PoolSurface.PLASTER)
        val doses = LsiEngine.computeDoses(reading, 15_000.0, PoolSurface.PLASTER)
        val checklist = ServiceChecklist(filterPsi = 19, skimmerEmptied = true, wallsBrushed = true, vacuumed = false)

        val imperial = RecapFormatter.formatSmsRecap(
            poolName = "Oakridge",
            reading = reading,
            lsiResult = lsi,
            doses = doses,
            checklist = checklist,
            unitSystem = UnitSystem.IMPERIAL,
            bandLabel = "Balanced",
        )
        assertTrue(imperial.contains("Oakridge"))
        assertTrue(imperial.contains("80°F"))
        assertTrue(imperial.contains("fl oz"))

        val metric = RecapFormatter.formatSmsRecap(
            poolName = "Oakridge",
            reading = reading,
            lsiResult = lsi,
            doses = doses,
            checklist = checklist,
            unitSystem = UnitSystem.METRIC,
            bandLabel = "Balanced",
        )
        assertTrue(metric.contains("°C"))
        assertTrue(metric.contains("mL"))
    }
}
