package com.northfield.aquaroute.ui

import android.app.Activity
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.aquaroute.R
import com.northfield.aquaroute.data.AquaRouteRepository
import com.northfield.aquaroute.data.ai.AiWaterDiagnosticResult
import com.northfield.aquaroute.data.ai.PoolAiDiagnosticService
import com.northfield.aquaroute.data.billing.BillingSku
import com.northfield.aquaroute.data.billing.BillingUiState
import com.northfield.aquaroute.data.billing.PlayBillingManager
import com.northfield.aquaroute.data.local.AquaRouteDatabase
import com.northfield.aquaroute.data.local.PoolStopEntity
import com.northfield.aquaroute.data.local.RouteTemplateEntity
import com.northfield.aquaroute.data.local.UserPreferencesState
import com.northfield.aquaroute.data.local.WaterLogEntity
import com.northfield.aquaroute.data.sync.CloudSyncRepository
import com.northfield.aquaroute.data.sync.CloudSyncState
import com.northfield.aquaroute.domain.ChemicalDoses
import com.northfield.aquaroute.domain.DoorHangerPdfExporter
import com.northfield.aquaroute.domain.DoorHangerPdfInput
import com.northfield.aquaroute.domain.LsiBand
import com.northfield.aquaroute.domain.LsiEngine
import com.northfield.aquaroute.domain.LsiResult
import com.northfield.aquaroute.domain.PoolDimensions
import com.northfield.aquaroute.domain.PoolShape
import com.northfield.aquaroute.domain.PoolSurface
import com.northfield.aquaroute.domain.RecapFormatter
import com.northfield.aquaroute.domain.ServiceChecklist
import com.northfield.aquaroute.domain.ThemeMode
import com.northfield.aquaroute.domain.UnitSystem
import com.northfield.aquaroute.domain.WaterReading
import com.northfield.aquaroute.notification.StopNotificationManager
import com.northfield.aquaroute.widget.AquaRouteWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

enum class ActiveSheet {
    ADD_STOP,
    EDIT_STOP,
    DOOR_HANGER,
    AI_DOCTOR,
    TRENDS,
    PAYWALL,
    SETTINGS,
}

data class ConsoleEditorState(
    val activeStopId: String? = null,
    val reading: WaterReading = WaterReading(),
    val dimensions: PoolDimensions = PoolDimensions(),
    val surface: PoolSurface = PoolSurface.PLASTER,
    val checklist: ServiceChecklist = ServiceChecklist(),
    val beforePhotoUri: String? = null,
    val afterPhotoUri: String? = null,
    val activeSheet: ActiveSheet? = null,
    val aiPhotoUri: String? = null,
    val aiSymptomInput: String = "",
    val aiLoading: Boolean = false,
    val aiResult: AiWaterDiagnosticResult? = null,
    val snackbarMessage: String? = null,
) {
    val volumeGallons: Double get() = LsiEngine.calculateVolumeGallons(dimensions)
    val lsiResult: LsiResult get() = LsiEngine.computeLsi(reading, surface)
    val doses: ChemicalDoses get() = LsiEngine.computeDoses(reading, volumeGallons, surface)
}

data class AquaRouteUiState(
    val stops: List<PoolStopEntity> = emptyList(),
    val logs: List<WaterLogEntity> = emptyList(),
    val templates: List<RouteTemplateEntity> = emptyList(),
    val preferences: UserPreferencesState = UserPreferencesState(),
    val billing: BillingUiState = BillingUiState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val editor: ConsoleEditorState = ConsoleEditorState(),
) {
    val activeStop: PoolStopEntity?
        get() = stops.firstOrNull { it.id == editor.activeStopId } ?: stops.firstOrNull()
}

private const val KEY_ACTIVE_STOP_ID = "active_stop_id"

class AquaRouteViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val repository = AquaRouteRepository(appContext)
    private val billingManager = PlayBillingManager(appContext, repository.preferences)
    private val aiService = PoolAiDiagnosticService(appContext)
    private val syncRepository = CloudSyncRepository(appContext, repository.preferences)

    private val editorState = MutableStateFlow(
        ConsoleEditorState(activeStopId = savedStateHandle[KEY_ACTIVE_STOP_ID]),
    )

    private data class RepoCombined(
        val stops: List<PoolStopEntity>,
        val logs: List<WaterLogEntity>,
        val templates: List<RouteTemplateEntity>,
        val prefs: UserPreferencesState,
    )

    private val repoFlow = combine(
        repository.stopsFlow,
        repository.logsFlow,
        repository.templatesFlow,
        repository.preferences.preferencesFlow,
    ) { stops, logs, templates, prefs ->
        RepoCombined(stops, logs, templates, prefs)
    }

    val uiState: StateFlow<AquaRouteUiState> = combine(
        repoFlow,
        billingManager.state,
        syncRepository.state,
        editorState,
    ) { repo, billing, sync, editor ->
        AquaRouteUiState(repo.stops, repo.logs, repo.templates, repo.prefs, billing, sync, editor)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AquaRouteUiState())

    init {
        viewModelScope.launch {
            repository.ensureSeededIfEmpty()
            val prefs = repository.preferences.getSnapshot()
            val stops = withContext(Dispatchers.IO) {
                AquaRouteDatabase.getInstance(appContext).aquaRouteDao().getAllStops()
            }
            val chosen = stops.firstOrNull { it.id == (editorState.value.activeStopId ?: prefs.activeStopId) }
                ?: stops.firstOrNull()
            chosen?.let(::loadStopIntoEditor)
        }
        billingManager.startAndRefresh()
        syncRepository.refreshSessionState()
    }

    fun onResumeRefresh() {
        viewModelScope.launch {
            billingManager.refreshPurchases()
            syncRepository.refreshSessionState()
        }
    }

    fun selectStop(stop: PoolStopEntity) {
        loadStopIntoEditor(stop)
        viewModelScope.launch { repository.preferences.setActiveStopId(stop.id) }
    }

    private fun loadStopIntoEditor(stop: PoolStopEntity) {
        savedStateHandle[KEY_ACTIVE_STOP_ID] = stop.id
        val shape = runCatching { PoolShape.valueOf(stop.shape) }.getOrDefault(PoolShape.RECTANGULAR)
        val surface = runCatching { PoolSurface.valueOf(stop.surface) }.getOrDefault(PoolSurface.PLASTER)
        editorState.update {
            it.copy(
                activeStopId = stop.id,
                reading = WaterReading(
                    ph = stop.lastPh,
                    tempF = stop.lastTempF,
                    calciumHardnessPpm = stop.lastCalciumPpm,
                    totalAlkalinityPpm = stop.lastAlkalinityPpm,
                    cyaPpm = stop.lastCyaPpm,
                    tdsPpm = stop.lastTdsPpm,
                    freeChlorinePpm = stop.lastFreeChlorinePpm,
                ),
                dimensions = PoolDimensions(shape, stop.lengthFt, stop.widthFt, stop.avgDepthFt),
                surface = surface,
                checklist = ServiceChecklist(
                    filterPsi = stop.filterPsi,
                    skimmerEmptied = stop.skimmerEmptied,
                    wallsBrushed = stop.wallsBrushed,
                    vacuumed = stop.vacuumed,
                    serviceNotes = stop.serviceNotes,
                ),
                beforePhotoUri = stop.beforePhotoUri,
                afterPhotoUri = stop.afterPhotoUri,
            )
        }
    }

    fun updateReading(transform: (WaterReading) -> WaterReading) =
        editorState.update { it.copy(reading = transform(it.reading)) }

    fun updateDimensions(transform: (PoolDimensions) -> PoolDimensions) =
        editorState.update { it.copy(dimensions = transform(it.dimensions)) }

    fun updateSurface(surface: PoolSurface) = editorState.update { it.copy(surface = surface) }

    fun updateChecklist(transform: (ServiceChecklist) -> ServiceChecklist) =
        editorState.update { it.copy(checklist = transform(it.checklist)) }

    fun openSheet(sheet: ActiveSheet) = editorState.update { it.copy(activeSheet = sheet) }

    fun closeSheet() = editorState.update { it.copy(activeSheet = null) }

    fun clearSnackbar() = editorState.update { it.copy(snackbarMessage = null) }

    fun updatePhotoUri(
        isBefore: Boolean,
        uri: String?,
    ) = editorState.update {
        if (isBefore) it.copy(beforePhotoUri = uri) else it.copy(afterPhotoUri = uri)
    }

    fun saveStopMetadata(
        existingStop: PoolStopEntity?,
        poolName: String,
        ownerName: String,
        address: String,
        gateCode: String,
        shape: PoolShape,
        surface: PoolSurface,
        lengthFt: Double,
        widthFt: Double,
        avgDepthFt: Double,
    ) {
        val cleanName = poolName.trim()
        if (cleanName.isBlank()) return
        val dims = PoolDimensions(shape, lengthFt, widthFt, avgDepthFt)
        val vol = LsiEngine.calculateVolumeGallons(dims)
        val now = System.currentTimeMillis()
        val stop = existingStop?.copy(
            poolName = cleanName,
            ownerName = ownerName.trim(),
            address = address.trim(),
            gateCode = gateCode.trim(),
            shape = shape.name,
            surface = surface.name,
            lengthFt = dims.lengthFt,
            widthFt = dims.widthFt,
            avgDepthFt = dims.avgDepthFt,
            volumeGallons = vol,
            updatedAtEpochMs = now,
        ) ?: buildNewStop(cleanName, ownerName, address, gateCode, dims, surface, vol, now)

        viewModelScope.launch {
            repository.saveStop(stop)
            loadStopIntoEditor(stop)
            repository.preferences.setActiveStopId(stop.id)
            AquaRouteWidget.refreshAll(appContext)
            closeSheet()
        }
    }

    private fun buildNewStop(
        cleanName: String,
        ownerName: String,
        address: String,
        gateCode: String,
        dims: PoolDimensions,
        surface: PoolSurface,
        vol: Double,
        now: Long,
    ): PoolStopEntity {
        val def = WaterReading()
        return PoolStopEntity(
            id = "stop-${UUID.randomUUID().toString().take(8)}",
            poolName = cleanName,
            ownerName = ownerName.trim(),
            address = address.trim(),
            gateCode = gateCode.trim(),
            shape = dims.shape.name,
            surface = surface.name,
            lengthFt = dims.lengthFt,
            widthFt = dims.widthFt,
            avgDepthFt = dims.avgDepthFt,
            volumeGallons = vol,
            sortOrder = (uiState.value.stops.maxOfOrNull { it.sortOrder } ?: -1) + 1,
            isCompletedToday = false,
            lastCompletedEpochMs = 0L,
            filterPsi = 18,
            skimmerEmptied = false,
            wallsBrushed = false,
            vacuumed = false,
            serviceNotes = "",
            beforePhotoUri = null,
            afterPhotoUri = null,
            lastLsi = LsiEngine.computeLsi(def, surface).lsi,
            lastPh = def.ph,
            lastTempF = def.tempF,
            lastCalciumPpm = def.calciumHardnessPpm,
            lastAlkalinityPpm = def.totalAlkalinityPpm,
            lastCyaPpm = def.cyaPpm,
            lastTdsPpm = def.tdsPpm,
            lastFreeChlorinePpm = def.freeChlorinePpm,
            chemicalCostUsd = 0.0,
            updatedAtEpochMs = now,
        )
    }

    fun deleteActiveStop() {
        val stop = uiState.value.activeStop ?: return
        viewModelScope.launch {
            repository.deleteStop(stop.id)
            uiState.value.stops.firstOrNull { it.id != stop.id }?.let(::loadStopIntoEditor)
            AquaRouteWidget.refreshAll(appContext)
            closeSheet()
        }
    }

    fun toggleStopComplete(
        stop: PoolStopEntity,
        completed: Boolean,
    ) {
        viewModelScope.launch {
            repository.toggleStopComplete(stop.id, completed)
            AquaRouteWidget.refreshAll(appContext)
        }
    }

    fun resetTodayRoute() {
        viewModelScope.launch {
            repository.resetTodayRoute()
            AquaRouteWidget.refreshAll(appContext)
        }
    }

    fun saveAndLogActiveStop() {
        val state = uiState.value
        val stop = state.activeStop ?: return
        val editor = state.editor
        val updatedStop = stop.copy(
            shape = editor.dimensions.shape.name,
            surface = editor.surface.name,
            lengthFt = editor.dimensions.lengthFt,
            widthFt = editor.dimensions.widthFt,
            avgDepthFt = editor.dimensions.avgDepthFt,
            volumeGallons = editor.volumeGallons,
            beforePhotoUri = editor.beforePhotoUri,
            afterPhotoUri = editor.afterPhotoUri,
        )
        viewModelScope.launch {
            val saved = repository.saveWaterReadingAndLog(
                stop = updatedStop,
                reading = editor.reading,
                lsi = editor.lsiResult.lsi,
                doses = editor.doses,
                checklist = editor.checklist,
                markCompleted = true,
            )
            loadStopIntoEditor(saved)
            AquaRouteWidget.refreshAll(appContext)
            editorState.update { it.copy(snackbarMessage = appContext.getString(R.string.msg_stop_logged)) }
        }
    }

    fun pinActiveStopNotification() {
        val stop = uiState.value.activeStop ?: return
        val posted = StopNotificationManager.postActiveStopNotification(appContext, stop)
        val resId = if (posted) R.string.stop_notification_pinned else R.string.stop_notification_disabled
        editorState.update { it.copy(snackbarMessage = appContext.getString(resId)) }
    }

    fun copySmsRecapAndShare(launchShare: Boolean) {
        val state = uiState.value
        val poolName = state.activeStop?.poolName ?: appContext.getString(R.string.app_name)
        val bandLabel = when (state.editor.lsiResult.band) {
            LsiBand.CORROSIVE -> appContext.getString(R.string.lsi_band_corrosive)
            LsiBand.BALANCED -> appContext.getString(R.string.lsi_band_balanced)
            LsiBand.SCALE_FORMING -> appContext.getString(R.string.lsi_band_scale)
        }
        val recapText = RecapFormatter.formatSmsRecap(
            poolName,
            state.editor.reading,
            state.editor.lsiResult,
            state.editor.doses,
            state.editor.checklist,
            state.preferences.unitSystem,
            bandLabel,
        )
        val clipboard = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("AquaRoute Recap", recapText))
        editorState.update { it.copy(snackbarMessage = appContext.getString(R.string.msg_recap_copied)) }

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
    }

    fun exportAndShareDoorHangerPdf() {
        val state = uiState.value
        if (!state.preferences.isProActive) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        val stop = state.activeStop
        val surfaceLabel = when (state.editor.surface) {
            PoolSurface.PLASTER -> appContext.getString(R.string.surface_plaster)
            PoolSurface.VINYL -> appContext.getString(R.string.surface_vinyl)
            PoolSurface.FIBERGLASS -> appContext.getString(R.string.surface_fiberglass)
        }
        val bandLabel = when (state.editor.lsiResult.band) {
            LsiBand.CORROSIVE -> appContext.getString(R.string.lsi_band_corrosive)
            LsiBand.BALANCED -> appContext.getString(R.string.lsi_band_balanced)
            LsiBand.SCALE_FORMING -> appContext.getString(R.string.lsi_band_scale)
        }
        viewModelScope.launch {
            val outFile = File(appContext.filesDir, "doorhangers/aquaroute-door-hanger.pdf")
            val input = DoorHangerPdfInput(
                poolName = stop?.poolName ?: appContext.getString(R.string.app_name),
                ownerName = stop?.ownerName.orEmpty(),
                address = stop?.address.orEmpty(),
                surfaceLabel = surfaceLabel,
                volumeGallons = state.editor.volumeGallons,
                reading = state.editor.reading,
                lsiResult = state.editor.lsiResult,
                bandLabel = bandLabel,
                doses = state.editor.doses,
                checklist = state.editor.checklist,
                unitSystem = state.preferences.unitSystem,
                beforePhotoUri = state.editor.beforePhotoUri,
                afterPhotoUri = state.editor.afterPhotoUri,
            )
            val result = withContext(Dispatchers.IO) { DoorHangerPdfExporter.exportPdf(appContext, input, outFile) }
            result.onSuccess {
                shareFile(it, "application/pdf")
                editorState.update { e -> e.copy(snackbarMessage = appContext.getString(R.string.msg_pdf_ready)) }
            }.onFailure { err ->
                editorState.update { e -> e.copy(snackbarMessage = err.message ?: "PDF export failed") }
            }
        }
    }

    fun exportCsvAndShare() = viewModelScope.launch {
        repository.exportCsvFile().onSuccess {
            shareFile(it, "text/csv")
            editorState.update { e -> e.copy(snackbarMessage = appContext.getString(R.string.msg_csv_ready)) }
        }
    }

    fun exportJsonAndShare() = viewModelScope.launch {
        repository.exportJsonFile().onSuccess {
            shareFile(it, "application/json")
            editorState.update { e -> e.copy(snackbarMessage = appContext.getString(R.string.msg_json_ready)) }
        }
    }

    fun importJsonFromUri(uri: Uri) = viewModelScope.launch {
        repository.importJsonUri(uri).onSuccess { count ->
            AquaRouteWidget.refreshAll(appContext)
            editorState.update { e -> e.copy(snackbarMessage = appContext.getString(R.string.msg_import_ok_format, count)) }
        }.onFailure { err ->
            editorState.update { e -> e.copy(snackbarMessage = err.message ?: "Import failed") }
        }
    }

    fun setAiPhotoUri(uri: String?) = editorState.update { it.copy(aiPhotoUri = uri) }

    fun setAiSymptomInput(text: String) = editorState.update { it.copy(aiSymptomInput = text) }

    fun runAiDiagnostic() {
        val state = uiState.value
        if (!state.preferences.isProActive) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        val editor = state.editor
        editorState.update { it.copy(aiLoading = true) }
        viewModelScope.launch {
            val result = aiService.analyzePhotoOrSymptom(
                editor.aiPhotoUri,
                editor.aiSymptomInput,
                editor.reading.ph,
                editor.reading.freeChlorinePpm,
                editor.reading.totalAlkalinityPpm,
            )
            editorState.update { it.copy(aiLoading = false, aiResult = result) }
        }
    }

    fun applyAiResultToConsole() {
        val ai = editorState.value.aiResult ?: return
        editorState.update { cur ->
            val r = cur.reading
            cur.copy(
                reading = r.copy(
                    ph = ai.suggestedPh ?: r.ph,
                    freeChlorinePpm = ai.suggestedFreeChlorinePpm ?: r.freeChlorinePpm,
                    totalAlkalinityPpm = ai.suggestedTotalAlkalinityPpm ?: r.totalAlkalinityPpm,
                    calciumHardnessPpm = ai.suggestedCalciumPpm ?: r.calciumHardnessPpm,
                    cyaPpm = ai.suggestedCyaPpm ?: r.cyaPpm,
                ),
                activeSheet = null,
            )
        }
    }

    fun saveCurrentRouteTemplate(name: String) {
        if (!uiState.value.preferences.isProActive) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        viewModelScope.launch { repository.saveRouteTemplate(name, uiState.value.stops) }
    }

    fun deleteRouteTemplate(id: String) {
        viewModelScope.launch { repository.deleteRouteTemplate(id) }
    }

    fun updatePrefs(
        unitSystem: UnitSystem? = null,
        themeMode: ThemeMode? = null,
        dynamicColorEnabled: Boolean? = null,
        debugProPreview: Boolean? = null,
        techSignatureName: String? = null,
    ) {
        viewModelScope.launch {
            unitSystem?.let { repository.preferences.setUnitSystem(it) }
            themeMode?.let { repository.preferences.setThemeMode(it) }
            dynamicColorEnabled?.let { repository.preferences.setDynamicColorEnabled(it) }
            debugProPreview?.let { repository.preferences.setDebugProPreview(it) }
            techSignatureName?.let { repository.preferences.setTechSignatureName(it) }
        }
    }

    fun purchasePro(
        activity: Activity?,
        sku: BillingSku,
    ) {
        if (activity == null) {
            editorState.update { it.copy(snackbarMessage = "Unable to launch Play Billing flow") }
            return
        }
        billingManager.launchPurchase(activity, sku)
    }

    fun restorePurchases() = viewModelScope.launch {
        billingManager.refreshPurchases()
        editorState.update {
            it.copy(snackbarMessage = billingManager.state.value.statusMessage ?: "Checked Play Store purchases")
        }
    }

    fun signInWithGoogle(activity: Activity?) {
        if (activity == null) return
        viewModelScope.launch {
            syncRepository.signInWithGoogle(activity)
                .onSuccess { editorState.update { e -> e.copy(snackbarMessage = "Signed in to AquaRoute Cloud Sync") } }
                .onFailure { err -> editorState.update { e -> e.copy(snackbarMessage = err.message ?: "Sign-in unavailable") } }
        }
    }

    fun signOutGoogle() = viewModelScope.launch { syncRepository.signOut() }

    fun syncToCloudNow() {
        if (!uiState.value.preferences.isProActive) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        viewModelScope.launch {
            val payload = repository.buildBackupPayload()
            syncRepository.syncPayloadToCloud(payload, editorState.value.aiResult)
                .onSuccess { msg -> editorState.update { it.copy(snackbarMessage = msg) } }
                .onFailure { err -> editorState.update { it.copy(snackbarMessage = err.message ?: "Sync failed") } }
        }
    }

    private fun shareFile(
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
}
