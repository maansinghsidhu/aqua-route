package com.northfield.aquaroute.ui.sheets

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.aquaroute.R
import com.northfield.aquaroute.data.billing.BillingSku
import com.northfield.aquaroute.domain.ThemeMode
import com.northfield.aquaroute.domain.UnitSystem
import com.northfield.aquaroute.ui.AquaRouteUiState
import com.northfield.aquaroute.ui.components.LsiTrendChartCanvas
import java.util.Locale

private const val PRIVACY_URL = "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#aqua-route"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AiDiagnosticsSheet(
    state: AquaRouteUiState,
    onDismiss: () -> Unit,
    onPickPhoto: (String?) -> Unit,
    onSymptomChange: (String) -> Unit,
    onAnalyze: () -> Unit,
    onApplyReadings: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> uri?.let { onPickPhoto(it.toString()) } }

    val editor = state.editor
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
                text = stringResource(R.string.ai_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.ai_sheet_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedButton(
                onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_ai_pick_photo"),
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (editor.aiPhotoUri != null) {
                        "${stringResource(R.string.ai_pick_photo)} (${stringResource(R.string.photo_attached_label)})"
                    } else {
                        stringResource(R.string.ai_pick_photo)
                    },
                )
            }

            OutlinedTextField(
                value = editor.aiSymptomInput,
                onValueChange = onSymptomChange,
                label = { Text(stringResource(R.string.ai_symptom_hint)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_ai_symptom"),
                maxLines = 3,
            )

            if (!state.preferences.isProActive) {
                Text(
                    text = stringResource(R.string.ai_pro_required),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Button(
                onClick = if (state.preferences.isProActive) onAnalyze else onOpenPaywall,
                enabled = !editor.aiLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("btn_ai_analyze"),
            ) {
                if (editor.aiLoading) {
                    CircularProgressIndicator(strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.ai_btn_analyze))
                }
            }

            editor.aiResult?.let { res ->
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_ai_result"),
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
                            Text(
                                text = res.diagnosisTitle,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Text(
                                    text = if (res.isOfflineFallback) {
                                        stringResource(R.string.ai_offline_badge)
                                    } else {
                                        stringResource(R.string.ai_live_badge)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }

                        res.remediationSteps.forEach { step ->
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }

                        OutlinedButton(
                            onClick = onApplyReadings,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_ai_apply_readings"),
                        ) {
                            Text(stringResource(R.string.ai_btn_apply_readings))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun TrendsSheet(
    state: AquaRouteUiState,
    onDismiss: () -> Unit,
    onSaveTemplate: (String) -> Unit,
    onDeleteTemplate: (String) -> Unit,
    onOpenPaywall: () -> Unit,
) {
    var templateName by remember { mutableStateOf("") }
    val stopLogs = state.activeStop?.let { stop ->
        state.logs.filter { it.stopId == stop.id }
    } ?: state.logs
    val avgCost = if (stopLogs.isEmpty()) 0.0 else stopLogs.map { it.estimatedCostUsd }.average()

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
                text = stringResource(R.string.trends_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.trends_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (!state.preferences.isProActive) {
                Text(
                    text = stringResource(R.string.trends_pro_required),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Button(
                    onClick = onOpenPaywall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_trends_unlock_pro"),
                ) {
                    Text(stringResource(R.string.paywall_title))
                }
            } else {
                LsiTrendChartCanvas(
                    logs = stopLogs,
                    themeMode = state.preferences.themeMode,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(
                            R.string.trends_avg_cost_format,
                            String.format(Locale.US, "%.2f", avgCost),
                        ),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = stringResource(R.string.trends_total_logs_format, stopLogs.size),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }

                OutlinedTextField(
                    value = templateName,
                    onValueChange = { templateName = it },
                    label = { Text(stringResource(R.string.trends_template_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(
                    onClick = {
                        onSaveTemplate(templateName)
                        templateName = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.trends_save_template))
                }

                if (state.templates.isEmpty()) {
                    Text(
                        text = stringResource(R.string.trends_no_templates),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    state.templates.forEach { tmpl ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tmpl.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        tmpl.stopNamesSummary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteTemplate(tmpl.id) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = null)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun PaywallSheet(
    state: AquaRouteUiState,
    onDismiss: () -> Unit,
    onPurchase: (Activity?, BillingSku) -> Unit,
    onRestore: () -> Unit,
    onToggleQaPreview: (Boolean) -> Unit,
) {
    val activity = LocalContext.current as? Activity
    val prices = state.billing.pricesBySku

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
                text = stringResource(R.string.paywall_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.testTag("txt_paywall_title"),
            )
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            listOf(
                R.string.paywall_feature_1,
                R.string.paywall_feature_2,
                R.string.paywall_feature_3,
                R.string.paywall_feature_4,
            ).forEach { resId ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(resId), style = MaterialTheme.typography.bodyMedium)
                }
            }

            PlanOptionCard(
                title = stringResource(R.string.paywall_yearly),
                price = prices[BillingSku.YEARLY.productId] ?: BillingSku.YEARLY.fallbackPriceLabel,
                badge = stringResource(R.string.paywall_best_value),
                highlighted = true,
                tag = "btn_buy_yearly",
                onClick = { onPurchase(activity, BillingSku.YEARLY) },
            )
            PlanOptionCard(
                title = stringResource(R.string.paywall_monthly),
                price = prices[BillingSku.MONTHLY.productId] ?: BillingSku.MONTHLY.fallbackPriceLabel,
                badge = null,
                highlighted = false,
                tag = "btn_buy_monthly",
                onClick = { onPurchase(activity, BillingSku.MONTHLY) },
            )
            PlanOptionCard(
                title = stringResource(R.string.paywall_lifetime),
                price = prices[BillingSku.LIFETIME.productId] ?: BillingSku.LIFETIME.fallbackPriceLabel,
                badge = null,
                highlighted = false,
                tag = "btn_buy_lifetime",
                onClick = { onPurchase(activity, BillingSku.LIFETIME) },
            )

            state.billing.statusMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            TextButton(
                onClick = onRestore,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.paywall_restore))
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.paywall_qa_preview),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = stringResource(R.string.paywall_qa_preview_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.preferences.debugProPreview,
                        onCheckedChange = onToggleQaPreview,
                        modifier = Modifier.testTag("switch_qa_pro_preview"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    price: String,
    badge: String?,
    highlighted: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    OutlinedCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = if (highlighted) 2.dp else 1.dp,
            color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .testTag(tag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                if (badge != null) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(text = title, style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = price,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SettingsSyncSheet(
    state: AquaRouteUiState,
    onDismiss: () -> Unit,
    onSelectUnit: (UnitSystem) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onUpdateTechName: (String) -> Unit,
    onSignInGoogle: (Activity?) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var techNameInput by remember(state.preferences.techSignatureName) {
        mutableStateOf(state.preferences.techSignatureName)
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
            )

            Text(
                text = stringResource(R.string.settings_units_title),
                style = MaterialTheme.typography.titleSmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.preferences.unitSystem == UnitSystem.IMPERIAL,
                    onClick = { onSelectUnit(UnitSystem.IMPERIAL) },
                    label = { Text(stringResource(R.string.settings_imperial)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chip_unit_imperial"),
                )
                FilterChip(
                    selected = state.preferences.unitSystem == UnitSystem.METRIC,
                    onClick = { onSelectUnit(UnitSystem.METRIC) },
                    label = { Text(stringResource(R.string.settings_metric)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chip_unit_metric"),
                )
            }

            Text(
                text = stringResource(R.string.settings_theme_title),
                style = MaterialTheme.typography.titleSmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    ThemeMode.SYSTEM to R.string.settings_theme_system,
                    ThemeMode.LIGHT to R.string.settings_theme_light,
                    ThemeMode.DARK to R.string.settings_theme_dark,
                ).forEach { (mode, labelId) ->
                    FilterChip(
                        selected = state.preferences.themeMode == mode,
                        onClick = { onSelectTheme(mode) },
                        label = { Text(stringResource(labelId)) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_dynamic_color),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Switch(
                    checked = state.preferences.dynamicColorEnabled,
                    onCheckedChange = onToggleDynamicColor,
                )
            }

            OutlinedTextField(
                value = techNameInput,
                onValueChange = {
                    techNameInput = it
                    onUpdateTechName(it)
                },
                label = { Text(stringResource(R.string.settings_tech_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_sync_title),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = stringResource(R.string.settings_sync_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    state.cloudSync.lastSyncStatus?.let { status ->
                        Text(
                            text = status,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (state.cloudSync.signedInUid == null) {
                        OutlinedButton(
                            onClick = { onSignInGoogle(activity) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_google_signin"),
                        ) {
                            Text(stringResource(R.string.settings_btn_google_signin))
                        }
                    } else {
                        Button(
                            onClick = onSyncNow,
                            enabled = !state.cloudSync.isSyncing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_sync_now"),
                        ) {
                            Icon(Icons.Rounded.CloudUpload, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.settings_btn_sync_now))
                        }
                        TextButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(R.string.settings_btn_signout))
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL))
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Icon(Icons.Rounded.PrivacyTip, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.settings_privacy_policy))
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
