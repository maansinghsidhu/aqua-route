package com.northfield.aquaroute.ui.sheets

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.aquaroute.R
import com.northfield.aquaroute.data.local.PoolStopEntity
import com.northfield.aquaroute.domain.LsiBand
import com.northfield.aquaroute.domain.PoolShape
import com.northfield.aquaroute.domain.PoolSurface
import com.northfield.aquaroute.domain.RecapFormatter
import com.northfield.aquaroute.ui.AquaRouteUiState
import com.northfield.aquaroute.ui.theme.TabularMetricStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun AddEditStopSheet(
    existingStop: PoolStopEntity?,
    onDismiss: () -> Unit,
    onSave: (
        poolName: String,
        ownerName: String,
        address: String,
        gateCode: String,
        shape: PoolShape,
        surface: PoolSurface,
        lengthFt: Double,
        widthFt: Double,
        avgDepthFt: Double,
    ) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var poolName by remember(existingStop?.id) { mutableStateOf(existingStop?.poolName.orEmpty()) }
    var ownerName by remember(existingStop?.id) { mutableStateOf(existingStop?.ownerName.orEmpty()) }
    var address by remember(existingStop?.id) { mutableStateOf(existingStop?.address.orEmpty()) }
    var gateCode by remember(existingStop?.id) { mutableStateOf(existingStop?.gateCode.orEmpty()) }
    var shape by remember(existingStop?.id) {
        mutableStateOf(
            existingStop?.let { runCatching { PoolShape.valueOf(it.shape) }.getOrNull() } ?: PoolShape.RECTANGULAR,
        )
    }
    var surface by remember(existingStop?.id) {
        mutableStateOf(
            existingStop?.let { runCatching { PoolSurface.valueOf(it.surface) }.getOrNull() } ?: PoolSurface.PLASTER,
        )
    }
    var lengthStr by remember(existingStop?.id) {
        mutableStateOf((existingStop?.lengthFt ?: 32.0).toInt().toString())
    }
    var widthStr by remember(existingStop?.id) {
        mutableStateOf((existingStop?.widthFt ?: 16.0).toInt().toString())
    }
    var depthStr by remember(existingStop?.id) {
        mutableStateOf(String.format(Locale.US, "%.1f", existingStop?.avgDepthFt ?: 5.0))
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (existingStop == null) {
                    stringResource(R.string.sheet_add_stop_title)
                } else {
                    stringResource(R.string.sheet_edit_stop_title)
                },
                style = MaterialTheme.typography.headlineSmall,
            )

            OutlinedTextField(
                value = poolName,
                onValueChange = { poolName = it },
                label = { Text(stringResource(R.string.field_pool_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_pool_name"),
            )
            OutlinedTextField(
                value = ownerName,
                onValueChange = { ownerName = it },
                label = { Text(stringResource(R.string.field_owner_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_owner_name"),
            )
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text(stringResource(R.string.field_address)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_address"),
            )
            OutlinedTextField(
                value = gateCode,
                onValueChange = { gateCode = it },
                label = { Text(stringResource(R.string.field_gate_code)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_gate_code"),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = lengthStr,
                    onValueChange = { lengthStr = it },
                    label = { Text(stringResource(R.string.label_length_ft)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = widthStr,
                    onValueChange = { widthStr = it },
                    label = { Text(stringResource(R.string.label_width_ft)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = depthStr,
                    onValueChange = { depthStr = it },
                    label = { Text(stringResource(R.string.label_depth_ft)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PoolSurface.entries.forEach { item ->
                    val label = when (item) {
                        PoolSurface.PLASTER -> stringResource(R.string.surface_plaster)
                        PoolSurface.VINYL -> stringResource(R.string.surface_vinyl)
                        PoolSurface.FIBERGLASS -> stringResource(R.string.surface_fiberglass)
                    }
                    FilterChip(
                        selected = surface == item,
                        onClick = { surface = item },
                        label = { Text(label) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PoolShape.entries.forEach { item ->
                    val label = when (item) {
                        PoolShape.RECTANGULAR -> stringResource(R.string.shape_rectangular)
                        PoolShape.OVAL -> stringResource(R.string.shape_oval)
                        PoolShape.KIDNEY -> stringResource(R.string.shape_kidney)
                        PoolShape.FREEFORM -> stringResource(R.string.shape_freeform)
                    }
                    FilterChip(
                        selected = shape == item,
                        onClick = { shape = item },
                        label = { Text(label) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }

            Button(
                onClick = {
                    onSave(
                        poolName,
                        ownerName,
                        address,
                        gateCode,
                        shape,
                        surface,
                        lengthStr.toDoubleOrNull() ?: 32.0,
                        widthStr.toDoubleOrNull() ?: 16.0,
                        depthStr.toDoubleOrNull() ?: 5.0,
                    )
                },
                enabled = poolName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("btn_confirm_save_stop"),
            ) {
                Text(stringResource(R.string.btn_save_stop))
            }

            if (existingStop != null && onDelete != null) {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_delete_stop"),
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_delete_stop))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showDeleteConfirm && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = {
                Text(
                    text = stringResource(R.string.confirm_delete_title),
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.confirm_delete_body),
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    modifier = Modifier.semantics { testTagsAsResourceId = true }.testTag("btn_confirm_delete"),
                ) {
                    Text(stringResource(R.string.btn_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirm = false },
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                ) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun DoorHangerSheet(
    state: AquaRouteUiState,
    onDismiss: () -> Unit,
    onPickBeforePhoto: (String?) -> Unit,
    onPickAfterPhoto: (String?) -> Unit,
    onShareSms: () -> Unit,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: (android.net.Uri) -> Unit,
    onOpenPaywall: () -> Unit,
) {
    val beforePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> uri?.let { onPickBeforePhoto(it.toString()) } }

    val afterPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> uri?.let { onPickAfterPhoto(it.toString()) } }

    val jsonImportPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> uri?.let(onImportJson) }

    val editor = state.editor
    val activeStop = state.activeStop
    val bandLabel = when (editor.lsiResult.band) {
        LsiBand.CORROSIVE -> stringResource(R.string.lsi_band_corrosive)
        LsiBand.BALANCED -> stringResource(R.string.lsi_band_balanced)
        LsiBand.SCALE_FORMING -> stringResource(R.string.lsi_band_scale)
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.door_hanger_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.testTag("txt_door_hanger_title"),
            )
            Text(
                text = stringResource(R.string.door_hanger_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Live Door-Hanger Preview Card
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_door_hanger_preview"),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeStop?.poolName ?: stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = state.preferences.techSignatureName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.shapes.small,
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = "LSI ${RecapFormatter.formatLsi(editor.lsiResult.lsi)} • $bandLabel",
                                style = TabularMetricStyle,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }

                    Text(
                        text = String.format(
                            Locale.US,
                            "pH %.2f  •  FC %.1f  •  TA %.0f  •  CH %.0f  •  CYA %.0f",
                            editor.reading.ph,
                            editor.reading.freeChlorinePpm,
                            editor.reading.totalAlkalinityPpm,
                            editor.reading.calciumHardnessPpm,
                            editor.reading.cyaPpm,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                    )

                    val recap = RecapFormatter.formatSmsRecap(
                        poolName = activeStop?.poolName ?: stringResource(R.string.app_name),
                        reading = editor.reading,
                        lsiResult = editor.lsiResult,
                        doses = editor.doses,
                        checklist = editor.checklist,
                        unitSystem = state.preferences.unitSystem,
                        bandLabel = bandLabel,
                    )
                    Text(
                        text = recap,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("txt_door_hanger_recap"),
                    )
                }
            }

            // Photo Picker Before / After buttons (zero permissions)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        beforePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_pick_before_photo"),
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (editor.beforePhotoUri != null) {
                            "${stringResource(R.string.btn_pick_before_photo)} (${stringResource(R.string.photo_attached_label)})"
                        } else {
                            stringResource(R.string.btn_pick_before_photo)
                        },
                    )
                }
                OutlinedButton(
                    onClick = {
                        afterPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_pick_after_photo"),
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (editor.afterPhotoUri != null) {
                            "${stringResource(R.string.btn_pick_after_photo)} (${stringResource(R.string.photo_attached_label)})"
                        } else {
                            stringResource(R.string.btn_pick_after_photo)
                        },
                    )
                }
            }

            Button(
                onClick = onShareSms,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("btn_share_sms_recap"),
            ) {
                Icon(Icons.Rounded.Sms, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.btn_share_sms))
            }

            if (!state.preferences.isProActive) {
                Text(
                    text = stringResource(R.string.pro_gate_pdf_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Button(
                onClick = if (state.preferences.isProActive) onExportPdf else onOpenPaywall,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("btn_export_pdf_hanger"),
            ) {
                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.btn_export_pdf))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_csv"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.btn_export_csv))
                }
                OutlinedButton(
                    onClick = onExportJson,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_json"),
                ) {
                    Text(stringResource(R.string.btn_export_json))
                }
            }

            OutlinedButton(
                onClick = { jsonImportPicker.launch(arrayOf("application/json", "*/*")) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_import_json"),
            ) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_import_json))
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
