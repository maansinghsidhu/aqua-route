package com.northfield.aquaroute.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.northfield.aquaroute.R
import com.northfield.aquaroute.data.local.PoolStopEntity
import com.northfield.aquaroute.domain.DoorHangerPdfExporter
import com.northfield.aquaroute.domain.DoorHangerPdfInput
import com.northfield.aquaroute.domain.LsiBand
import com.northfield.aquaroute.domain.PoolSurface
import com.northfield.aquaroute.domain.RecapFormatter
import com.northfield.aquaroute.domain.UnitSystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

internal class RouteExportCoordinator(private val appContext: Context) {
    fun copyAndShareSmsRecap(
        stop: PoolStopEntity?,
        editor: ConsoleEditorState,
        unitSystem: UnitSystem,
        launchShare: Boolean,
    ): String {
        val poolName = stop?.poolName ?: appContext.getString(R.string.app_name)
        val bandLabel = bandLabel(editor.lsiResult.band)
        val recapText = RecapFormatter.formatSmsRecap(
            poolName,
            editor.reading,
            editor.lsiResult,
            editor.doses,
            editor.checklist,
            unitSystem,
            bandLabel,
        )
        val clipboard = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("AquaRoute Recap", recapText))

        if (launchShare) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, poolName)
                putExtra(Intent.EXTRA_TEXT, recapText)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, appContext.getString(R.string.btn_share_sms)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { appContext.startActivity(chooser) }
        }
        return appContext.getString(R.string.msg_recap_copied)
    }

    suspend fun exportDoorHangerPdf(
        stop: PoolStopEntity?,
        editor: ConsoleEditorState,
        unitSystem: UnitSystem,
    ): Result<File> {
        val outFile = File(appContext.filesDir, "doorhangers/aquaroute-door-hanger.pdf")
        val input = DoorHangerPdfInput(
            poolName = stop?.poolName ?: appContext.getString(R.string.app_name),
            ownerName = stop?.ownerName.orEmpty(),
            address = stop?.address.orEmpty(),
            surfaceLabel = surfaceLabel(editor.surface),
            volumeGallons = editor.volumeGallons,
            reading = editor.reading,
            lsiResult = editor.lsiResult,
            bandLabel = bandLabel(editor.lsiResult.band),
            doses = editor.doses,
            checklist = editor.checklist,
            unitSystem = unitSystem,
            beforePhotoUri = editor.beforePhotoUri,
            afterPhotoUri = editor.afterPhotoUri,
        )
        return withContext(Dispatchers.IO) {
            DoorHangerPdfExporter.exportPdf(appContext, input, outFile)
        }
    }

    fun shareFile(
        file: File,
        mimeType: String,
    ) {
        val uri = FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, file.name).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        runCatching { appContext.startActivity(chooser) }
    }

    private fun bandLabel(band: LsiBand): String = when (band) {
        LsiBand.CORROSIVE -> appContext.getString(R.string.lsi_band_corrosive)
        LsiBand.BALANCED -> appContext.getString(R.string.lsi_band_balanced)
        LsiBand.SCALE_FORMING -> appContext.getString(R.string.lsi_band_scale)
    }

    private fun surfaceLabel(surface: PoolSurface): String = when (surface) {
        PoolSurface.PLASTER -> appContext.getString(R.string.surface_plaster)
        PoolSurface.VINYL -> appContext.getString(R.string.surface_vinyl)
        PoolSurface.FIBERGLASS -> appContext.getString(R.string.surface_fiberglass)
    }
}
