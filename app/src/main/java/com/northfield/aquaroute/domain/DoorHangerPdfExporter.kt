package com.northfield.aquaroute.domain

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DoorHangerPdfInput(
    val poolName: String,
    val ownerName: String,
    val address: String,
    val surfaceLabel: String,
    val volumeGallons: Double,
    val reading: WaterReading,
    val lsiResult: LsiResult,
    val bandLabel: String,
    val doses: ChemicalDoses,
    val checklist: ServiceChecklist,
    val unitSystem: UnitSystem,
    val beforePhotoUri: String?,
    val afterPhotoUri: String?,
)

object DoorHangerPdfExporter {
    private const val PAGE_WIDTH = 612
    private const val PAGE_HEIGHT = 792
    private const val PHOTO_MAX_DIM = 360

    fun exportPdf(
        context: Context,
        input: DoorHangerPdfInput,
        outFile: File,
    ): Result<File> = runCatching {
        outFile.parentFile?.mkdirs()
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            drawDoorHangerPage(context, page.canvas, input)
            document.finishPage(page)
            FileOutputStream(outFile).use { stream ->
                document.writeTo(stream)
            }
            outFile
        } finally {
            document.close()
        }
    }

    private fun drawDoorHangerPage(
        context: Context,
        canvas: Canvas,
        input: DoorHangerPdfInput,
    ) {
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B2524")
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#355351")
            textSize = 11.5f
        }
        val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B2524")
            textSize = 12f
            typeface = Typeface.MONOSPACE
        }
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }

        drawHeaderAndPoolCard(canvas, input, cardPaint, sectionPaint, bodyPaint)
        canvas.drawRoundRect(RectF(28f, 198f, 584f, 338f), 14f, 14f, cardPaint)
        drawMiniLsiGauge(canvas, input.lsiResult, input.bandLabel)
        drawChemistryAndDoseCards(canvas, input, cardPaint, sectionPaint, bodyPaint, monoPaint)
        drawChecklistAndPhotos(context, canvas, input, cardPaint, sectionPaint, bodyPaint, monoPaint)
    }

    private fun drawHeaderAndPoolCard(
        canvas: Canvas,
        input: DoorHangerPdfInput,
        cardPaint: Paint,
        sectionPaint: Paint,
        bodyPaint: Paint,
    ) {
        canvas.drawRect(
            0f,
            0f,
            PAGE_WIDTH.toFloat(),
            PAGE_HEIGHT.toFloat(),
            Paint().apply { color = Color.parseColor("#F2FBF9") },
        )
        canvas.drawRect(
            0f,
            0f,
            PAGE_WIDTH.toFloat(),
            96f,
            Paint().apply { color = Color.parseColor("#00695C") },
        )
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B2EFE5")
            textSize = 12f
        }
        val dateStr = SimpleDateFormat("EEE, MMM d, yyyy • HH:mm", Locale.US).format(Date())
        canvas.drawText("AquaRoute Pool Service Report", 32f, 44f, titlePaint)
        canvas.drawText("${input.poolName} • $dateStr", 32f, 70f, subtitlePaint)

        canvas.drawRoundRect(RectF(28f, 114f, 584f, 184f), 14f, 14f, cardPaint)
        canvas.drawText(input.poolName, 44f, 138f, sectionPaint)
        val volText = if (input.unitSystem == UnitSystem.METRIC) {
            "${LsiEngine.gallonsToLiters(input.volumeGallons).toInt()} L"
        } else {
            "${input.volumeGallons.toInt()} gal"
        }
        canvas.drawText(
            "Owner: ${input.ownerName.ifBlank { "Homeowner" }}  •  ${input.surfaceLabel}  •  $volText",
            44f,
            158f,
            bodyPaint,
        )
        if (input.address.isNotBlank()) {
            canvas.drawText(input.address, 44f, 174f, bodyPaint)
        }
    }

    private fun drawChemistryAndDoseCards(
        canvas: Canvas,
        input: DoorHangerPdfInput,
        cardPaint: Paint,
        sectionPaint: Paint,
        bodyPaint: Paint,
        monoPaint: Paint,
    ) {
        canvas.drawRoundRect(RectF(28f, 352f, 300f, 514f), 14f, 14f, cardPaint)
        canvas.drawText("Water Chemistry", 44f, 378f, sectionPaint)
        val tempLabel = if (input.unitSystem == UnitSystem.METRIC) {
            String.format(Locale.US, "Temp: %.1f °C", LsiEngine.fahrenheitToCelsius(input.reading.tempF))
        } else {
            String.format(Locale.US, "Temp: %.0f °F", input.reading.tempF)
        }
        val readings = listOf(
            String.format(Locale.US, "pH: %.2f   |   FC: %.1f ppm", input.reading.ph, input.reading.freeChlorinePpm),
            String.format(
                Locale.US,
                "TA: %.0f ppm  |   CH: %.0f ppm",
                input.reading.totalAlkalinityPpm,
                input.reading.calciumHardnessPpm,
            ),
            String.format(Locale.US, "CYA: %.0f ppm |   TDS: %.0f ppm", input.reading.cyaPpm, input.reading.tdsPpm),
            "$tempLabel | Carb Alk: ${input.lsiResult.carbonateAlkalinityPpm}",
        )
        readings.forEachIndexed { idx, line ->
            canvas.drawText(line, 44f, 408f + idx * 24f, monoPaint)
        }

        canvas.drawRoundRect(RectF(312f, 352f, 584f, 514f), 14f, 14f, cardPaint)
        canvas.drawText("Chemicals Added", 328f, 378f, sectionPaint)
        val doseLines = buildDoseLines(input.doses, input.unitSystem)
        doseLines.take(5).forEachIndexed { idx, line ->
            canvas.drawText("• $line", 328f, 408f + idx * 20f, bodyPaint)
        }
    }

    private fun buildDoseLines(
        doses: ChemicalDoses,
        unitSystem: UnitSystem,
    ): List<String> = buildList {
        if (doses.liquidChlorineFlOz > 0.0) {
            add("Chlorine 12.5%: ${RecapFormatter.formatLiquid(doses.liquidChlorineFlOz, unitSystem)}")
        }
        if (doses.muriaticAcidFlOz > 0.0) {
            add("Muriatic Acid: ${RecapFormatter.formatLiquid(doses.muriaticAcidFlOz, unitSystem)}")
        }
        if (doses.sodiumBicarbOz > 0.0) {
            add("Sodium Bicarb: ${RecapFormatter.formatDry(doses.sodiumBicarbOz, unitSystem)}")
        }
        if (doses.calciumChlorideOz > 0.0) {
            add("Calcium Chloride: ${RecapFormatter.formatDry(doses.calciumChlorideOz, unitSystem)}")
        }
        if (doses.cyaStabilizerOz > 0.0) {
            add("CYA Stabilizer: ${RecapFormatter.formatDry(doses.cyaStabilizerOz, unitSystem)}")
        }
        if (isEmpty()) {
            add("No adjustments needed today")
        }
    }

    private fun drawChecklistAndPhotos(
        context: Context,
        canvas: Canvas,
        input: DoorHangerPdfInput,
        cardPaint: Paint,
        sectionPaint: Paint,
        bodyPaint: Paint,
        monoPaint: Paint,
    ) {
        canvas.drawRoundRect(RectF(28f, 528f, 584f, 622f), 14f, 14f, cardPaint)
        canvas.drawText("Service Checklist", 44f, 554f, sectionPaint)
        val checkStr = buildString {
            append("[x] Filter PSI: ${input.checklist.filterPsi}   ")
            append(if (input.checklist.skimmerEmptied) "[x] Baskets   " else "[ ] Baskets   ")
            append(if (input.checklist.wallsBrushed) "[x] Brushed   " else "[ ] Brushed   ")
            append(if (input.checklist.vacuumed) "[x] Vacuumed" else "[ ] Vacuumed")
        }
        canvas.drawText(checkStr, 44f, 578f, monoPaint)
        if (input.checklist.serviceNotes.isNotBlank()) {
            canvas.drawText("Tech Notes: ${input.checklist.serviceNotes.take(86)}", 44f, 602f, bodyPaint)
        }

        val beforeBmp = input.beforePhotoUri?.let { loadScaledBitmap(context, it) }
        val afterBmp = input.afterPhotoUri?.let { loadScaledBitmap(context, it) }
        if (beforeBmp != null || afterBmp != null) {
            canvas.drawText("Site Photos", 32f, 646f, sectionPaint)
            beforeBmp?.let {
                canvas.drawBitmap(it, null, RectF(32f, 656f, 286f, 756f), null)
                it.recycle()
            }
            afterBmp?.let {
                canvas.drawBitmap(it, null, RectF(326f, 656f, 580f, 756f), null)
                it.recycle()
            }
        }
        canvas.drawText("Generated offline by AquaRoute • Northfield Software LTD", 32f, 776f, bodyPaint)
    }

    private fun drawMiniLsiGauge(
        canvas: Canvas,
        lsiResult: LsiResult,
        bandLabel: String,
    ) {
        val arcRect = RectF(64f, 218f, 214f, 368f)
        val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 14f
            strokeCap = Paint.Cap.ROUND
        }
        arcPaint.color = Color.parseColor("#B3261E")
        canvas.drawArc(arcRect, 180f, 54f, false, arcPaint)
        arcPaint.color = Color.parseColor("#007A5A")
        canvas.drawArc(arcRect, 236f, 68f, false, arcPaint)
        arcPaint.color = Color.parseColor("#B26A00")
        canvas.drawArc(arcRect, 306f, 54f, false, arcPaint)

        val lsiBigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B2524")
            textSize = 32f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00695C")
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#355351")
            textSize = 11.5f
        }
        canvas.drawText("LSI ${RecapFormatter.formatLsi(lsiResult.lsi)}", 246f, 256f, lsiBigPaint)
        canvas.drawText("Balance State: $bandLabel", 246f, 282f, labelPaint)
        canvas.drawText(
            "Target corridor: -0.30 to +0.30 (Carb Alk ${lsiResult.carbonateAlkalinityPpm} ppm)",
            246f,
            306f,
            subPaint,
        )
    }

    private fun loadScaledBitmap(
        context: Context,
        uriString: String,
    ): Bitmap? = runCatching {
        val uri = Uri.parse(uriString)
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        var sampleSize = 1
        while (boundsOpts.outWidth / sampleSize > PHOTO_MAX_DIM ||
            boundsOpts.outHeight / sampleSize > PHOTO_MAX_DIM
        ) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }.getOrNull()
}
