package com.northfield.aquaroute.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.northfield.aquaroute.R
import com.northfield.aquaroute.ui.components.LsiBalanceArcCanvas
import com.northfield.aquaroute.ui.components.LsiConsoleCallbacks
import com.northfield.aquaroute.ui.components.LsiConsoleDeck
import com.northfield.aquaroute.ui.components.RouteStopCarousel
import com.northfield.aquaroute.ui.sheets.AddEditStopSheet
import com.northfield.aquaroute.ui.sheets.AiDiagnosticsSheet
import com.northfield.aquaroute.ui.sheets.DoorHangerSheet
import com.northfield.aquaroute.ui.sheets.PaywallSheet
import com.northfield.aquaroute.ui.sheets.SettingsSyncSheet
import com.northfield.aquaroute.ui.sheets.TrendsSheet

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AquaRouteScreen(
    state: AquaRouteUiState,
    viewModel: AquaRouteViewModel,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarMessage = state.editor.snackbarMessage
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.pinActiveStopNotification()
        } else {
            val msg = context.getString(R.string.stop_notification_disabled)
            viewModel.updateEditor { it.copy(snackbarMessage = msg) }
        }
    }

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage)
            viewModel.updateEditor { it.copy(snackbarMessage = null) }
        }
    }

    val consoleCallbacks = remember(viewModel) {
        LsiConsoleCallbacks(
            onUpdateReading = { fn -> viewModel.updateEditor { it.copy(reading = fn(it.reading)) } },
            onUpdateDimensions = { fn -> viewModel.updateEditor { it.copy(dimensions = fn(it.dimensions)) } },
            onUpdateSurface = { next -> viewModel.updateEditor { it.copy(surface = next) } },
            onUpdateChecklist = { fn -> viewModel.updateEditor { it.copy(checklist = fn(it.checklist)) } },
            onSaveAndLogStop = viewModel::saveAndLogActiveStop,
            onSmsRecap = { viewModel.copySmsRecapAndShare(launchShare = false) },
            onOpenDoorHanger = { viewModel.setSheet(ActiveSheet.DOOR_HANGER) },
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            AquaRouteTopBar(
                doneCount = state.stops.count { it.isCompletedToday },
                totalCount = state.stops.size,
                isProActive = state.preferences.isProActive,
                onOpenSheet = viewModel::setSheet,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            RouteStopCarousel(
                stops = state.stops,
                activeStopId = state.activeStop?.id,
                onSelectStop = viewModel::selectStop,
                onToggleComplete = viewModel::toggleStopComplete,
                onEditStop = { stop ->
                    viewModel.selectStop(stop)
                    viewModel.setSheet(ActiveSheet.EDIT_STOP)
                },
                onPinNotification = { stop ->
                    viewModel.selectStop(stop)
                    val hasNotifPerm = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS,
                        ) == PackageManager.PERMISSION_GRANTED
                    if (hasNotifPerm) {
                        viewModel.pinActiveStopNotification()
                    } else {
                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                onAddStopClick = { viewModel.setSheet(ActiveSheet.ADD_STOP) },
                onResetTodayClick = viewModel::resetTodayRoute,
            )
            LsiBalanceArcCanvas(
                lsiResult = state.editor.lsiResult,
                themeMode = state.preferences.themeMode,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            LsiConsoleDeck(
                reading = state.editor.reading,
                dimensions = state.editor.dimensions,
                surface = state.editor.surface,
                volumeGallons = state.editor.volumeGallons,
                doses = state.editor.doses,
                checklist = state.editor.checklist,
                unitSystem = state.preferences.unitSystem,
                callbacks = consoleCallbacks,
            )
        }
    }

    AquaRouteSheetHost(state = state, viewModel = viewModel)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AquaRouteTopBar(
    doneCount: Int,
    totalCount: Int,
    isProActive: Boolean,
    onOpenSheet: (ActiveSheet) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        text = stringResource(R.string.route_progress_format, doneCount, totalCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp).testTag("txt_route_progress"),
                    )
                }
                IconButton(
                    onClick = { onOpenSheet(ActiveSheet.SETTINGS) },
                    modifier = Modifier.size(48.dp).testTag("btn_open_settings"),
                ) {
                    Icon(imageVector = Icons.Rounded.Settings, contentDescription = stringResource(R.string.btn_settings))
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AssistChip(
                onClick = { onOpenSheet(ActiveSheet.AI_DOCTOR) },
                label = { Text(stringResource(R.string.btn_ai_diag)) },
                leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("chip_ai_doctor"),
            )
            AssistChip(
                onClick = { onOpenSheet(ActiveSheet.DOOR_HANGER) },
                label = { Text(stringResource(R.string.btn_door_hanger)) },
                leadingIcon = { Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("chip_door_hanger"),
            )
            AssistChip(
                onClick = { onOpenSheet(ActiveSheet.TRENDS) },
                label = { Text(stringResource(R.string.btn_trends)) },
                leadingIcon = {
                    Icon(Icons.AutoMirrored.Rounded.ShowChart, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                modifier = Modifier.heightIn(min = 48.dp).testTag("chip_trends"),
            )
            AssistChip(
                onClick = { onOpenSheet(ActiveSheet.PAYWALL) },
                label = { Text(stringResource(if (isProActive) R.string.btn_pro_active else R.string.btn_pro_badge)) },
                leadingIcon = {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                modifier = Modifier.heightIn(min = 48.dp).testTag("chip_pro_paywall"),
            )
        }
    }
}

@Composable
private fun AquaRouteSheetHost(
    state: AquaRouteUiState,
    viewModel: AquaRouteViewModel,
) {
    when (state.editor.activeSheet) {
        ActiveSheet.ADD_STOP -> AddEditStopSheet(
            existingStop = null,
            onDismiss = { viewModel.setSheet(null) },
            onSave = { n, o, a, g, s, su, l, w, d -> viewModel.saveStopMetadata(null, n, o, a, g, s, su, l, w, d) },
            onDelete = null,
        )
        ActiveSheet.EDIT_STOP -> AddEditStopSheet(
            existingStop = state.activeStop,
            onDismiss = { viewModel.setSheet(null) },
            onSave = { n, o, a, g, s, su, l, w, d ->
                viewModel.saveStopMetadata(state.activeStop, n, o, a, g, s, su, l, w, d)
            },
            onDelete = viewModel::deleteActiveStop,
        )
        ActiveSheet.DOOR_HANGER -> DoorHangerSheet(
            state = state,
            onDismiss = { viewModel.setSheet(null) },
            onPickBeforePhoto = { uri -> viewModel.updateEditor { it.copy(beforePhotoUri = uri) } },
            onPickAfterPhoto = { uri -> viewModel.updateEditor { it.copy(afterPhotoUri = uri) } },
            onShareSms = { viewModel.copySmsRecapAndShare(launchShare = true) },
            onExportPdf = { viewModel.exportData(ExportKind.PDF) },
            onExportCsv = { viewModel.exportData(ExportKind.CSV) },
            onExportJson = { viewModel.exportData(ExportKind.JSON) },
            onImportJson = viewModel::importJsonFromUri,
            onOpenPaywall = { viewModel.setSheet(ActiveSheet.PAYWALL) },
        )
        ActiveSheet.AI_DOCTOR -> AiDiagnosticsSheet(
            state = state,
            onDismiss = { viewModel.setSheet(null) },
            onPickPhoto = { uri -> viewModel.updateEditor { it.copy(aiPhotoUri = uri) } },
            onSymptomChange = { txt -> viewModel.updateEditor { it.copy(aiSymptomInput = txt) } },
            onAnalyze = viewModel::runAiDiagnostic,
            onApplyReadings = viewModel::applyAiResultToConsole,
            onOpenPaywall = { viewModel.setSheet(ActiveSheet.PAYWALL) },
        )
        ActiveSheet.TRENDS -> TrendsSheet(
            state = state,
            onDismiss = { viewModel.setSheet(null) },
            onSaveTemplate = { name -> viewModel.manageTemplate(newName = name) },
            onDeleteTemplate = { id -> viewModel.manageTemplate(deleteId = id) },
            onOpenPaywall = { viewModel.setSheet(ActiveSheet.PAYWALL) },
        )
        ActiveSheet.PAYWALL -> PaywallSheet(
            state = state,
            onDismiss = { viewModel.setSheet(null) },
            onPurchase = { act, sku -> viewModel.handleBilling(act, sku, restore = false) },
            onRestore = { viewModel.handleBilling(null, null, restore = true) },
            onToggleQaPreview = { viewModel.updatePrefs(debugProPreview = it) },
        )
        ActiveSheet.SETTINGS -> SettingsSyncSheet(
            state = state,
            onDismiss = { viewModel.setSheet(null) },
            onSelectUnit = { viewModel.updatePrefs(unitSystem = it) },
            onSelectTheme = { viewModel.updatePrefs(themeMode = it) },
            onToggleDynamicColor = { viewModel.updatePrefs(dynamicColorEnabled = it) },
            onUpdateTechName = { viewModel.updatePrefs(techSignatureName = it) },
            onSignInGoogle = { act -> viewModel.handleCloudSync(act, signIn = true) },
            onSyncNow = { viewModel.handleCloudSync(null, syncNow = true) },
            onSignOut = { viewModel.handleCloudSync(null, signOut = true) },
        )
        null -> Unit
    }
}
