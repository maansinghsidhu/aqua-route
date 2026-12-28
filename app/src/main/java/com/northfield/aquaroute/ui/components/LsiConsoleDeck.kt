package com.northfield.aquaroute.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.aquaroute.R
import com.northfield.aquaroute.domain.ChemicalDoses
import com.northfield.aquaroute.domain.LsiEngine
import com.northfield.aquaroute.domain.PoolDimensions
import com.northfield.aquaroute.domain.PoolShape
import com.northfield.aquaroute.domain.PoolSurface
import com.northfield.aquaroute.domain.RecapFormatter
import com.northfield.aquaroute.domain.ServiceChecklist
import com.northfield.aquaroute.domain.UnitSystem
import com.northfield.aquaroute.domain.WaterReading
import com.northfield.aquaroute.ui.theme.TabularMetricStyle
import java.util.Locale
import kotlin.math.round

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LsiConsoleDeck(
    reading: WaterReading,
    dimensions: PoolDimensions,
    surface: PoolSurface,
    volumeGallons: Double,
    doses: ChemicalDoses,
    checklist: ServiceChecklist,
    unitSystem: UnitSystem,
    onUpdateReading: ((WaterReading) -> WaterReading) -> Unit,
    onUpdateDimensions: ((PoolDimensions) -> PoolDimensions) -> Unit,
    onUpdateSurface: (PoolSurface) -> Unit,
    onUpdateChecklist: ((ServiceChecklist) -> ServiceChecklist) -> Unit,
    onSaveAndLogStop: () -> Unit,
    onSmsRecap: () -> Unit,
    onOpenDoorHanger: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Chemistry Sliders & Stepper Controls
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ChemistrySliderRow(
                    label = stringResource(R.string.chem_ph),
                    valueDisplay = String.format(Locale.US, "%.2f", reading.ph),
                    value = reading.ph.toFloat(),
                    range = 6.6f..8.4f,
                    step = 0.1f,
                    tagPrefix = "ph",
                    onValueChange = { next ->
                        onUpdateReading { it.copy(ph = (round(next * 10.0) / 10.0).coerceIn(6.6, 8.4)) }
                    },
                )
                ChemistrySliderRow(
                    label = if (unitSystem == UnitSystem.METRIC) {
                        stringResource(R.string.chem_temp_c)
                    } else {
                        stringResource(R.string.chem_temp_f)
                    },
                    valueDisplay = if (unitSystem == UnitSystem.METRIC) {
                        String.format(Locale.US, "%.1f°C", LsiEngine.fahrenheitToCelsius(reading.tempF))
                    } else {
                        String.format(Locale.US, "%.0f°F", reading.tempF)
                    },
                    value = reading.tempF.toFloat(),
                    range = 40f..104f,
                    step = 2f,
                    tagPrefix = "temp",
                    onValueChange = { next ->
                        onUpdateReading { it.copy(tempF = round(next.toDouble()).coerceIn(40.0, 104.0)) }
                    },
                )
                ChemistrySliderRow(
                    label = stringResource(R.string.chem_ch),
                    valueDisplay = String.format(Locale.US, "%.0f", reading.calciumHardnessPpm),
                    value = reading.calciumHardnessPpm.toFloat(),
                    range = 50f..800f,
                    step = 25f,
                    tagPrefix = "ch",
                    onValueChange = { next ->
                        onUpdateReading { it.copy(calciumHardnessPpm = round(next.toDouble()).coerceIn(50.0, 800.0)) }
                    },
                )
                ChemistrySliderRow(
                    label = stringResource(R.string.chem_ta),
                    valueDisplay = String.format(Locale.US, "%.0f", reading.totalAlkalinityPpm),
                    value = reading.totalAlkalinityPpm.toFloat(),
                    range = 20f..240f,
                    step = 10f,
                    tagPrefix = "ta",
                    onValueChange = { next ->
                        onUpdateReading { it.copy(totalAlkalinityPpm = round(next.toDouble()).coerceIn(20.0, 240.0)) }
                    },
                )
                ChemistrySliderRow(
                    label = stringResource(R.string.chem_cya),
                    valueDisplay = String.format(Locale.US, "%.0f", reading.cyaPpm),
                    value = reading.cyaPpm.toFloat(),
                    range = 0f..150f,
                    step = 10f,
                    tagPrefix = "cya",
                    onValueChange = { next ->
                        onUpdateReading { it.copy(cyaPpm = round(next.toDouble()).coerceIn(0.0, 150.0)) }
                    },
                )
                ChemistrySliderRow(
                    label = stringResource(R.string.chem_tds),
                    valueDisplay = String.format(Locale.US, "%.0f", reading.tdsPpm),
                    value = reading.tdsPpm.toFloat(),
                    range = 300f..5500f,
                    step = 200f,
                    tagPrefix = "tds",
                    onValueChange = { next ->
                        onUpdateReading { it.copy(tdsPpm = round(next.toDouble()).coerceIn(300.0, 5500.0)) }
                    },
                )
                ChemistrySliderRow(
                    label = stringResource(R.string.chem_fc),
                    valueDisplay = String.format(Locale.US, "%.1f", reading.freeChlorinePpm),
                    value = reading.freeChlorinePpm.toFloat(),
                    range = 0f..12f,
                    step = 0.5f,
                    tagPrefix = "fc",
                    onValueChange = { next ->
                        onUpdateReading { it.copy(freeChlorinePpm = (round(next * 2.0) / 2.0).coerceIn(0.0, 12.0)) }
                    },
                )
            }
        }

        // 2. Pool Geometry & Surface Selector
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.pool_specs_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        val volText = if (unitSystem == UnitSystem.METRIC) {
                            stringResource(R.string.volume_liters_format, LsiEngine.gallonsToLiters(volumeGallons).toInt())
                        } else {
                            stringResource(R.string.volume_gallons_format, volumeGallons.toInt())
                        }
                        Text(
                            text = volText,
                            style = TabularMetricStyle,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("txt_pool_volume"),
                        )
                    }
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
                            onClick = { onUpdateSurface(item) },
                            label = { Text(label) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chip_surface_${item.name.lowercase()}"),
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
                            selected = dimensions.shape == item,
                            onClick = { onUpdateDimensions { it.copy(shape = item) } },
                            label = { Text(label) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chip_shape_${item.name.lowercase()}"),
                        )
                    }
                }
            }
        }

        // 3. Live Chemical Dosing Prescription Card
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.testTag("card_dosing_prescription"),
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
                        text = stringResource(R.string.dosing_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(
                            R.string.dose_est_cost_format,
                            String.format(Locale.US, "%.2f", doses.estimatedCostUsd),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                val hasAnyDose = doses.liquidChlorineFlOz > 0.0 ||
                    doses.muriaticAcidFlOz > 0.0 ||
                    doses.sodiumBicarbOz > 0.0 ||
                    doses.calciumChlorideOz > 0.0 ||
                    doses.cyaStabilizerOz > 0.0

                if (!hasAnyDose) {
                    Text(
                        text = stringResource(R.string.dosing_balanced_ok),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("txt_dose_balanced"),
                    )
                } else {
                    if (doses.liquidChlorineFlOz > 0.0) {
                        DoseRow(
                            label = stringResource(R.string.dose_liquid_chlorine),
                            amount = RecapFormatter.formatLiquid(doses.liquidChlorineFlOz, unitSystem),
                            tag = "dose_chlorine",
                        )
                    }
                    if (doses.muriaticAcidFlOz > 0.0) {
                        DoseRow(
                            label = stringResource(R.string.dose_muriatic_acid),
                            amount = RecapFormatter.formatLiquid(doses.muriaticAcidFlOz, unitSystem),
                            tag = "dose_acid",
                        )
                    }
                    if (doses.sodiumBicarbOz > 0.0) {
                        DoseRow(
                            label = stringResource(R.string.dose_sodium_bicarb),
                            amount = RecapFormatter.formatDry(doses.sodiumBicarbOz, unitSystem),
                            tag = "dose_bicarb",
                        )
                    }
                    if (doses.calciumChlorideOz > 0.0) {
                        DoseRow(
                            label = stringResource(R.string.dose_calcium_chloride),
                            amount = RecapFormatter.formatDry(doses.calciumChlorideOz, unitSystem),
                            tag = "dose_calcium",
                        )
                    }
                    if (doses.cyaStabilizerOz > 0.0) {
                        DoseRow(
                            label = stringResource(R.string.dose_cya_stabilizer),
                            amount = RecapFormatter.formatDry(doses.cyaStabilizerOz, unitSystem),
                            tag = "dose_cya",
                        )
                    }
                }
            }
        }

        // 4. Stop Service Checklist & Primary Save/Share Actions
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.checklist_title),
                    style = MaterialTheme.typography.titleMedium,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.checklist_filter_psi),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                onUpdateChecklist {
                                    it.copy(filterPsi = (it.filterPsi - 1).coerceIn(0, 60))
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_psi_minus"),
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "-")
                        }
                        Text(
                            text = "${checklist.filterPsi} PSI",
                            style = TabularMetricStyle,
                            modifier = Modifier.testTag("txt_filter_psi"),
                        )
                        IconButton(
                            onClick = {
                                onUpdateChecklist {
                                    it.copy(filterPsi = (it.filterPsi + 1).coerceIn(0, 60))
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_psi_plus"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "+")
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = checklist.skimmerEmptied,
                        onClick = { onUpdateChecklist { it.copy(skimmerEmptied = !it.skimmerEmptied) } },
                        label = { Text(stringResource(R.string.checklist_skimmer)) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_check_skimmer"),
                    )
                    FilterChip(
                        selected = checklist.wallsBrushed,
                        onClick = { onUpdateChecklist { it.copy(wallsBrushed = !it.wallsBrushed) } },
                        label = { Text(stringResource(R.string.checklist_brush)) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_check_brush"),
                    )
                    FilterChip(
                        selected = checklist.vacuumed,
                        onClick = { onUpdateChecklist { it.copy(vacuumed = !it.vacuumed) } },
                        label = { Text(stringResource(R.string.checklist_vacuum)) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_check_vacuum"),
                    )
                }

                OutlinedTextField(
                    value = checklist.serviceNotes,
                    onValueChange = { note -> onUpdateChecklist { it.copy(serviceNotes = note) } },
                    label = { Text(stringResource(R.string.checklist_notes_hint)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_service_notes"),
                    maxLines = 3,
                )

                Button(
                    onClick = onSaveAndLogStop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("btn_save_log_stop"),
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_save_log))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onSmsRecap,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_sms_recap"),
                    ) {
                        Icon(Icons.Rounded.Sms, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_sms_recap))
                    }
                    OutlinedButton(
                        onClick = onOpenDoorHanger,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_open_door_hanger"),
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_door_hanger))
                    }
                }
            }
        }
    }
}

@Composable
private fun ChemistrySliderRow(
    label: String,
    valueDisplay: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    step: Float,
    tagPrefix: String,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onValueChange((value - step).coerceIn(range.start, range.endInclusive)) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_${tagPrefix}_minus"),
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "$label -")
                }
                Text(
                    text = valueDisplay,
                    style = TabularMetricStyle,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("txt_${tagPrefix}_value"),
                )
                IconButton(
                    onClick = { onValueChange((value + step).coerceIn(range.start, range.endInclusive)) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_${tagPrefix}_plus"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "$label +")
                }
            }
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("slider_$tagPrefix"),
        )
    }
}

@Composable
private fun DoseRow(
    label: String,
    amount: String,
    tag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = amount,
            style = TabularMetricStyle,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag(tag),
        )
    }
}
