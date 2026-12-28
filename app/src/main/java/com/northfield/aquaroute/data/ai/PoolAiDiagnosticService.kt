package com.northfield.aquaroute.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class AiWaterDiagnosticResult(
    val diagnosisTitle: String,
    val severity: String,
    val suggestedPh: Double? = null,
    val suggestedFreeChlorinePpm: Double? = null,
    val suggestedTotalAlkalinityPpm: Double? = null,
    val suggestedCalciumPpm: Double? = null,
    val suggestedCyaPpm: Double? = null,
    val remediationSteps: List<String>,
    val isOfflineFallback: Boolean = false,
)

class PoolAiDiagnosticService(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun analyzePhotoOrSymptom(
        photoUri: String?,
        symptomNotes: String,
        currentPh: Double,
        currentFc: Double,
        currentTa: Double,
    ): AiWaterDiagnosticResult = withContext(Dispatchers.IO) {
        val hasFirebase = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (!hasFirebase) {
            return@withContext deterministicOfflineFallback(
                hasPhoto = !photoUri.isNullOrBlank(),
                symptomNotes = symptomNotes,
                currentPh = currentPh,
                currentFc = currentFc,
                currentTa = currentTa,
            )
        }

        runCatching {
            val bitmap = photoUri?.let { decodeScaledBitmap(it) }
            val model = Firebase.ai.generativeModel("gemini-2.5-flash")
            val promptText = buildString {
                appendLine("You are an expert commercial pool water & equipment pad diagnostician.")
                appendLine("Return ONLY valid JSON matching this schema (no markdown fences):")
                appendLine(
                    "{\"diagnosisTitle\":\"...\",\"severity\":\"Low|Moderate|High\"," +
                        "\"suggestedPh\":7.5,\"suggestedFreeChlorinePpm\":3.5," +
                        "\"suggestedTotalAlkalinityPpm\":90.0,\"suggestedCalciumPpm\":300.0," +
                        "\"suggestedCyaPpm\":45.0,\"remediationSteps\":[\"step 1\",\"step 2\"]}",
                )
                appendLine("Current readings: pH=$currentPh, FC=$currentFc ppm, TA=$currentTa ppm.")
                if (symptomNotes.isNotBlank()) {
                    appendLine("Technician notes / error code: $symptomNotes")
                }
            }
            val response = model.generateContent(
                content {
                    if (bitmap != null) {
                        image(bitmap)
                    }
                    text(promptText)
                },
            )
            bitmap?.recycle()
            val raw = response.text.orEmpty()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            json.decodeFromString<AiWaterDiagnosticResult>(raw).copy(isOfflineFallback = false)
        }.getOrElse {
            deterministicOfflineFallback(
                hasPhoto = !photoUri.isNullOrBlank(),
                symptomNotes = symptomNotes,
                currentPh = currentPh,
                currentFc = currentFc,
                currentTa = currentTa,
            )
        }
    }

    internal fun deterministicOfflineFallback(
        hasPhoto: Boolean,
        symptomNotes: String,
        currentPh: Double,
        currentFc: Double,
        currentTa: Double,
    ): AiWaterDiagnosticResult {
        val lower = symptomNotes.lowercase()
        return when {
            "green" in lower || "algae" in lower || "cloudy" in lower -> AiWaterDiagnosticResult(
                diagnosisTitle = "Algae Bloom / Low Sanitizer Recovery Protocol",
                severity = "High",
                suggestedPh = 7.2,
                suggestedFreeChlorinePpm = 10.0,
                suggestedTotalAlkalinityPpm = 90.0,
                suggestedCalciumPpm = 300.0,
                suggestedCyaPpm = 40.0,
                remediationSteps = listOf(
                    "1. Lower pH to 7.2 with muriatic acid so hypochlorous acid potency peaks.",
                    "2. Brush walls, steps, and tile line thoroughly before shocking.",
                    "3. Superchlorinate to 10+ ppm FC (or 40% of CYA) and run filter 24 hrs.",
                    "4. Backwash or clean cartridge filter once pressure rises +8 PSI above baseline.",
                ),
                isOfflineFallback = true,
            )
            "salt" in lower || "cell" in lower || "low salt" in lower || "inspect" in lower -> AiWaterDiagnosticResult(
                diagnosisTitle = "Salt Chlorine Generator & Scaling Inspection",
                severity = "Moderate",
                suggestedPh = 7.4,
                suggestedFreeChlorinePpm = 3.5,
                suggestedTotalAlkalinityPpm = 80.0,
                suggestedCalciumPpm = 300.0,
                suggestedCyaPpm = 60.0,
                remediationSteps = listOf(
                    "1. Power down SWG controller and inspect titanium plates for white calcium scale.",
                    "2. Acid-wash cell in 4:1 water-to-muriatic solution only if visible scale bridges plates.",
                    "3. Verify salinity with calibrated meter (target 3,000–3,400 ppm) before resetting cell.",
                    "4. Maintain LSI between -0.25 and +0.05 to protect high-pH cell chamber.",
                ),
                isOfflineFallback = true,
            )
            else -> AiWaterDiagnosticResult(
                diagnosisTitle = if (hasPhoto) {
                    "Offline Test-Strip Visual Preview (Ready for Live Cloud AI)"
                } else {
                    "Offline Water Chemistry Remediation Plan"
                },
                severity = if (currentFc < 1.5 || currentPh > 7.8) "Moderate" else "Low",
                suggestedPh = 7.5,
                suggestedFreeChlorinePpm = 3.5,
                suggestedTotalAlkalinityPpm = currentTa.coerceIn(80.0, 110.0),
                suggestedCalciumPpm = 300.0,
                suggestedCyaPpm = 45.0,
                remediationSteps = listOf(
                    "1. Adjust Total Alkalinity toward 90 ppm before fine-tuning pH to 7.5.",
                    "2. Hold Free Chlorine at 3.5 ppm (7.5% of CYA) to prevent biofilm.",
                    "3. Re-check filter PSI and empty skimmer/pump baskets after chemical circulation.",
                ),
                isOfflineFallback = true,
            )
        }
    }

    private fun decodeScaledBitmap(uriString: String): Bitmap? = runCatching {
        val uri = Uri.parse(uriString)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        var sample = 1
        while (bounds.outWidth / sample > 768 || bounds.outHeight / sample > 768) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)
        }
    }.getOrNull()
}
