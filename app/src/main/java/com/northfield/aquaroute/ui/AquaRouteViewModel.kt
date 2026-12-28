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
    val volumeGallons: Double
        get() = LsiEngine.calculateVolumeGallons(dimensions)

    val lsiResult: LsiResult
        get() = LsiEngine.computeLsi(reading, surface)

    val doses: ChemicalDoses
        get() = LsiEngine.computeDoses(reading, volumeGallons, surface)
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
        AquaRouteUiState(
            stops = repo.stops,
            logs = repo.logs,
            templates = repo.templates,
            preferences = repo.prefs,
            billing = billing,
            cloudSync = sync,
            editor = editor,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AquaRouteUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeededIfEmpty()
            val prefs = repository.preferences.getSnapshot()
            val stops = uiState.value.stops.ifEmpty {
                withContext(Dispatchers.IO) {
                    com.northfield.aquaroute.data.local.AquaRouteDatabase.getInstance(appContext)
                        .aquaRouteDao()
                        .getAllStops()
                }
            }
            val chosen = stops.firstOrNull { it.id == (editorState.value.activeStopId ?: prefs.activeStopId) }
                ?: stops.firstOrNull()
            if (chosen != null) {
                loadStopIntoEditor(chosen)
            }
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
        viewModelScope.launch {
            repository.preferences.setActiveStopId(stop.id)
        }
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
                dimensions = PoolDimensions(
                    shape = shape,
                    lengthFt = stop.lengthFt,
                    widthFt = stop.widthFt,
                    avgDepthFt = stop.avgDepthFt,
                ),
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

    fun updateReading(transform: (WaterReading) -> WaterReading) {
        editorState.update { it.copy(reading = transform(it.reading)) }
    }

    fun updateDimensions(transform: (PoolDimensions) -> PoolDimensions) {
        editorState.update { it.copy(dimensions = transform(it.dimensions)) }
    }

    fun updateSurface(surface: PoolSurface) {
        editorState.update { it.copy(surface = surface) }
    }

    fun updateChecklist(transform: (ServiceChecklist) -> ServiceChecklist) {
        editorState.update { it.copy(checklist = transform(it.checklist)) }
    }

    fun openSheet(sheet: ActiveSheet) {
        editorState.update { it.copy(activeSheet = sheet) }
    }

    fun closeSheet() {
        editorState.update { it.copy(activeSheet = null) }
    }

    fun clearSnackbar() {
        editorState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        editorState.update { it.copy(snackbarMessage = msg) }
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
        val currentStops = uiState.value.stops
        val stop = if (existingStop != null) {
            existingStop.copy(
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
            )
        } else {
            val defaultReading = WaterReading()
            val defaultLsi = LsiEngine.computeLsi(defaultReading, surface).lsi
            PoolStopEntity(
                id = "stop-${UUID.randomUUID().toString().take(8)}",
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
                sortOrder = (currentStops.maxOfOrNull { it.sortOrder } ?: -1) + 1,
                isCompletedToday = false,
                lastCompletedEpochMs = 0L,
                filterPsi = 18,
                skimmerEmptied = false,
                wallsBrushed = false,
                vacuumed = false,
                serviceNotes = "",
                beforePhotoUri = null,
                afterPhotoUri = null,
                lastLsi = defaultLsi,
                lastPh = defaultReading.ph,
                lastTempF = defaultReading.tempF,
                lastCalciumPpm = defaultReading.calciumHardnessPpm,
                lastAlkalinityPpm = defaultReading.totalAlkalinityPpm,
                lastCyaPpm = defaultReading.cyaPpm,
                lastTdsPpm = defaultReading.tdsPpm,
                lastFreeChlorinePpm = defaultReading.freeChlorinePpm,
                chemicalCostUsd = 0.0,
                updatedAtEpochMs = now,
            )
        }

        viewModelScope.launch {
            repository.saveStop(stop)
            loadStopIntoEditor(stop)
            repository.preferences.setActiveStopId(stop.id)
            AquaRouteWidget.refreshAll(appContext)
            closeSheet()
        }
    }

    fun deleteActiveStop() {
        val stop = uiState.value.activeStop ?: return
        viewModelScope.launch {
            repository.deleteStop(stop.id)
            val remaining = uiState.value.stops.filter { it.id != stop.id }
            remaining.firstOrNull()?.let { loadStopIntoEditor(it) }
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
        val updatedDimensionsStop = stop.copy(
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
                stop = updatedDimensionsStop,
                reading = editor.reading,
                lsi = editor.lsiResult.lsi,
                doses = editor.doses,
                checklist = editor.checklist,
                markCompleted = true,
            )
            loadStopIntoEditor(saved)
            AquaRouteWidget.refreshAll(appContext)
            showMessage(appContext.getString(R.string.msg_stop_logged))
        }
    }

    fun pinActiveStopNotification() {
        val stop = uiState.value.activeStop ?: return
        val posted = StopNotificationManager.postActiveStopNotification(appContext, stop)
        val msg = if (posted) {
            appContext.getString(R.string.stop_notification_pinned)
        } else {
            appContext.getString(R.string.stop_notification_disabled)
        }
        showMessage(msg)
    }

    fun copySmsRecapAndShare(launchShare: Boolean) {
        val state = uiState.value
        val poolName = state.activeStop?.poolName ?: appContext.getString(R.string.app_name)
        val bandLabel = bandDisplayLabel(state.editor.lsiResult.band)
        val recapText = RecapFormatter.formatSmsRecap(
            poolName = poolName,
            reading = state.editor.reading,
            lsiResult = state.editor.lsiResult,
            doses = state.editor.doses,
            checklist = state.editor.checklist,
            unitSystem = state.preferences.unitSystem,
            bandLabel = bandLabel,
        )
        val clipboard = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("AquaRoute Recap", recapText))
        showMessage(appContext.getString(R.string.msg_recap_copied))

        if (launchShare) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, poolName)
                putExtra(Intent.EXTRA_TEXT, recapText)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(shareIntent, appContext.getString(R.string.btn_share_sms)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { appContext.startActivity(chooser) }
        }
    }

    fun setBeforePhotoUri(uri: String?) {
        editorState.update { it.copy(beforePhotoUri = uri) }
    }

    fun setAfterPhotoUri(uri: String?) {
        editorState.update { it.copy(afterPhotoUri = uri) }
    }

    fun exportAndShareDoorHangerPdf() {
        val state = uiState.value
        if (!state.preferences.isProActive) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        val stop = state.activeStop
        viewModelScope.launch {
            val outFile = File(appContext.filesDir, "doorhangers/aquaroute-door-hanger.pdf")
            val input = DoorHangerPdfInput(
                poolName = stop?.poolName ?: appContext.getString(R.string.app_name),
                ownerName = stop?.ownerName.orEmpty(),
                address = stop?.address.orEmpty(),
                surfaceLabel = surfaceDisplayLabel(state.editor.surface),
                volumeGallons = state.editor.volumeGallons,
                reading = state.editor.reading,
                lsiResult = state.editor.lsiResult,
                bandLabel = bandDisplayLabel(state.editor.lsiResult.band),
                doses = state.editor.doses,
                checklist = state.editor.checklist,
                unitSystem = state.preferences.unitSystem,
                beforePhotoUri = state.editor.beforePhotoUri,
                afterPhotoUri = state.editor.afterPhotoUri,
            )
            val result = withContext(Dispatchers.IO) {
                DoorHangerPdfExporter.exportPdf(appContext, input, outFile)
            }
            result.onSuccess { file ->
                shareFile(file, "application/pdf")
                showMessage(appContext.getString(R.string.msg_pdf_ready))
            }.onFailure { err ->
                showMessage(err.message ?: "PDF export failed")
            }
        }
    }

    fun exportCsvAndShare() {
        viewModelScope.launch {
            repository.exportCsvFile().onSuccess { file ->
                shareFile(file, "text/csv")
                showMessage(appContext.getString(R.string.msg_csv_ready))
            }.onFailure { err ->
                showMessage(err.message ?: "CSV export failed")
            }
        }
    }

    fun exportJsonAndShare() {
        viewModelScope.launch {
            repository.exportJsonFile().onSuccess { file ->
                shareFile(file, "application/json")
                showMessage(appContext.getString(R.string.msg_json_ready))
            }.onFailure { err ->
                showMessage(err.message ?: "JSON export failed")
            }
        }
    }

    fun importJsonFromUri(uri: Uri) {
        viewModelScope.launch {
            repository.importJsonUri(uri).onSuccess { count ->
                AquaRouteWidget.refreshAll(appContext)
                showMessage(appContext.getString(R.string.msg_import_ok_format, count))
            }.onFailure { err ->
                showMessage(err.message ?: "Import failed")
            }
        }
    }

    fun setAiPhotoUri(uri: String?) {
        editorState.update { it.copy(aiPhotoUri = uri) }
    }

    fun setAiSymptomInput(text: String) {
        editorState.update { it.copy(aiSymptomInput = text) }
    }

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
                photoUri = editor.aiPhotoUri,
                symptomNotes = editor.aiSymptomInput,
                currentPh = editor.reading.ph,
                currentFc = editor.reading.freeChlorinePpm,
                currentTa = editor.reading.totalAlkalinityPpm,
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
        viewModelScope.launch {
            repository.saveRouteTemplate(name, uiState.value.stops)
        }
    }

    fun deleteRouteTemplate(id: String) {
        viewModelScope.launch {
            repository.deleteRouteTemplate(id)
        }
    }

    fun setUnitSystem(unitSystem: UnitSystem) {
        viewModelScope.launch { repository.preferences.setUnitSystem(unitSystem) }
    }

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch { repository.preferences.setThemeMode(themeMode) }
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.preferences.setDynamicColorEnabled(enabled) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch { repository.preferences.setDebugProPreview(enabled) }
    }

    fun setTechSignatureName(name: String) {
        viewModelScope.launch { repository.preferences.setTechSignatureName(name) }
    }

    fun purchasePro(
        activity: Activity?,
        sku: BillingSku,
    ) {
        if (activity == null) {
            showMessage("Unable to launch Play Billing flow")
            return
        }
        billingManager.launchPurchase(activity, sku)
    }

    fun restorePurchases() {
        viewModelScope.launch {
            billingManager.refreshPurchases()
            showMessage(billingManager.state.value.statusMessage ?: "Checked Play Store purchases")
        }
    }

    fun signInWithGoogle(activity: Activity?) {
        if (activity == null) return
        viewModelScope.launch {
            syncRepository.signInWithGoogle(activity)
                .onSuccess { showMessage("Signed in to AquaRoute Cloud Sync") }
                .onFailure { err -> showMessage(err.message ?: "Sign-in unavailable") }
        }
    }

    fun signOutGoogle() {
        viewModelScope.launch {
            syncRepository.signOut()
        }
    }

    fun syncToCloudNow() {
        if (!uiState.value.preferences.isProActive) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        viewModelScope.launch {
            val payload = repository.buildBackupPayload()
            syncRepository.syncPayloadToCloud(payload, editorState.value.aiResult)
                .onSuccess { msg -> showMessage(msg) }
                .onFailure { err -> showMessage(err.message ?: "Sync failed") }
        }
    }

    fun bandDisplayLabel(band: LsiBand): String = when (band) {
        LsiBand.CORROSIVE -> appContext.getString(R.string.lsi_band_corrosive)
        LsiBand.BALANCED -> appContext.getString(R.string.lsi_band_balanced)
        LsiBand.SCALE_FORMING -> appContext.getString(R.string.lsi_band_scale)
    }

    fun surfaceDisplayLabel(surface: PoolSurface): String = when (surface) {
        PoolSurface.PLASTER -> appContext.getString(R.string.surface_plaster)
        PoolSurface.VINYL -> appContext.getString(R.string.surface_vinyl)
        PoolSurface.FIBERGLASS -> appContext.getString(R.string.surface_fiberglass)
    }

    private fun shareFile(
        file: File,
        mimeType: String,
    ) {
        val uri = FileProvider.getUriForFile(
            appContext,
            "${appContext.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, file.name).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { appContext.startActivity(chooser) }
    }
}
