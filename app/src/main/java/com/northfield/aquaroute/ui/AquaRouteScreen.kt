package com.northfield.aquaroute.ui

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShowChart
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.aquaroute.R
import com.northfield.aquaroute.ui.components.LsiBalanceArcCanvas
import com.northfield.aquaroute.ui.components.LsiConsoleDeck
import com.northfield.aquaroute.ui.components.RouteStopCarousel
import com.northfield.aquaroute.ui.sheets.AddEditStopSheet
import com.northfield.aquaroute.ui.sheets.AiDiagnosticsSheet
import com.northfield.aquaroute.ui.sheets.DoorHangerSheet
import com.northfield.aquaroute.ui.sheets.PaywallSheet
import com.northfield.aquaroute.ui.sheets.SettingsSyncSheet
import com.northfield.aquaroute.ui.sheets.TrendsSheet

@OptIn(ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun AquaRouteScreen(
    state: AquaRouteUiState,
    viewModel: AquaRouteViewModel,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarMessage = state.editor.snackbarMessage

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage)
            viewModel.clearSnackbar()
        }
    }

    val doneCount = state.stops.count { it.isCompletedToday }
    val totalCount = state.stops.size

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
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

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = stringResource(R.string.route_progress_format, doneCount, totalCount),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("txt_route_progress"),
                            )
                        }
                        IconButton(
                            onClick = { viewModel.openSheet(ActiveSheet.SETTINGS) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_open_settings"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.btn_settings),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AssistChip(
                        onClick = { viewModel.openSheet(ActiveSheet.AI_DOCTOR) },
                        label = { Text(stringResource(R.string.btn_ai_diag)) },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_ai_doctor"),
                    )
                    AssistChip(
                        onClick = { viewModel.openSheet(ActiveSheet.DOOR_HANGER) },
                        label = { Text(stringResource(R.string.btn_door_hanger)) },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_door_hanger"),
                    )
                    AssistChip(
                        onClick = { viewModel.openSheet(ActiveSheet.TRENDS) },
                        label = { Text(stringResource(R.string.btn_trends)) },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.ShowChart,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_trends"),
                    )
                    AssistChip(
                        onClick = { viewModel.openSheet(ActiveSheet.PAYWALL) },
                        label = {
                            Text(
                                if (state.preferences.isProActive) {
                                    stringResource(R.string.btn_pro_active)
                                } else {
                                    stringResource(R.string.btn_pro_badge)
                                },
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_pro_paywall"),
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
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
                    viewModel.openSheet(ActiveSheet.EDIT_STOP)
                },
                onPinNotification = { stop ->
                    viewModel.selectStop(stop)
                    viewModel.pinActiveStopNotification()
                },
                onAddStopClick = { viewModel.openSheet(ActiveSheet.ADD_STOP) },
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
                onUpdateReading = viewModel::updateReading,
                onUpdateDimensions = viewModel::updateDimensions,
                onUpdateSurface = viewModel::updateSurface,
                onUpdateChecklist = viewModel::updateChecklist,
                onSaveAndLogStop = viewModel::saveAndLogActiveStop,
                onSmsRecap = { viewModel.copySmsRecapAndShare(launchShare = false) },
                onOpenDoorHanger = { viewModel.openSheet(ActiveSheet.DOOR_HANGER) },
            )
        }
    }

    when (state.editor.activeSheet) {
        ActiveSheet.ADD_STOP -> {
            AddEditStopSheet(
                existingStop = null,
                onDismiss = viewModel::closeSheet,
                onSave = { name, owner, addr, gate, shape, surface, l, w, d ->
                    viewModel.saveStopMetadata(null, name, owner, addr, gate, shape, surface, l, w, d)
                },
                onDelete = null,
            )
        }

        ActiveSheet.EDIT_STOP -> {
            val stop = state.activeStop
            AddEditStopSheet(
                existingStop = stop,
                onDismiss = viewModel::closeSheet,
                onSave = { name, owner, addr, gate, shape, surface, l, w, d ->
                    viewModel.saveStopMetadata(stop, name, owner, addr, gate, shape, surface, l, w, d)
                },
                onDelete = viewModel::deleteActiveStop,
            )
        }

        ActiveSheet.DOOR_HANGER -> {
            DoorHangerSheet(
                state = state,
                onDismiss = viewModel::closeSheet,
                onPickBeforePhoto = viewModel::setBeforePhotoUri,
                onPickAfterPhoto = viewModel::setAfterPhotoUri,
                onShareSms = { viewModel.copySmsRecapAndShare(launchShare = true) },
                onExportPdf = viewModel::exportAndShareDoorHangerPdf,
                onExportCsv = viewModel::exportCsvAndShare,
                onExportJson = viewModel::exportJsonAndShare,
                onImportJson = viewModel::importJsonFromUri,
                onOpenPaywall = { viewModel.openSheet(ActiveSheet.PAYWALL) },
            )
        }

        ActiveSheet.AI_DOCTOR -> {
            AiDiagnosticsSheet(
                state = state,
                onDismiss = viewModel::closeSheet,
                onPickPhoto = viewModel::setAiPhotoUri,
                onSymptomChange = viewModel::setAiSymptomInput,
                onAnalyze = viewModel::runAiDiagnostic,
                onApplyReadings = viewModel::applyAiResultToConsole,
                onOpenPaywall = { viewModel.openSheet(ActiveSheet.PAYWALL) },
            )
        }

        ActiveSheet.TRENDS -> {
            TrendsSheet(
                state = state,
                onDismiss = viewModel::closeSheet,
                onSaveTemplate = viewModel::saveCurrentRouteTemplate,
                onDeleteTemplate = viewModel::deleteRouteTemplate,
                onOpenPaywall = { viewModel.openSheet(ActiveSheet.PAYWALL) },
            )
        }

        ActiveSheet.PAYWALL -> {
            PaywallSheet(
                state = state,
                onDismiss = viewModel::closeSheet,
                onPurchase = viewModel::purchasePro,
                onRestore = viewModel::restorePurchases,
                onToggleQaPreview = viewModel::setDebugProPreview,
            )
        }

        ActiveSheet.SETTINGS -> {
            SettingsSyncSheet(
                state = state,
                onDismiss = viewModel::closeSheet,
                onSelectUnit = viewModel::setUnitSystem,
                onSelectTheme = viewModel::setThemeMode,
                onToggleDynamicColor = viewModel::setDynamicColorEnabled,
                onUpdateTechName = viewModel::setTechSignatureName,
                onSignInGoogle = viewModel::signInWithGoogle,
                onSyncNow = viewModel::syncToCloudNow,
                onSignOut = viewModel::signOutGoogle,
            )
        }

        null -> Unit
    }
}
