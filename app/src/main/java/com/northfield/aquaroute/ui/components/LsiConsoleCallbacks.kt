package com.northfield.aquaroute.ui.components

import com.northfield.aquaroute.domain.PoolDimensions
import com.northfield.aquaroute.domain.PoolSurface
import com.northfield.aquaroute.domain.ServiceChecklist
import com.northfield.aquaroute.domain.WaterReading

data class LsiConsoleCallbacks(
    val onUpdateReading: ((WaterReading) -> WaterReading) -> Unit,
    val onUpdateDimensions: ((PoolDimensions) -> PoolDimensions) -> Unit,
    val onUpdateSurface: (PoolSurface) -> Unit,
    val onUpdateChecklist: ((ServiceChecklist) -> ServiceChecklist) -> Unit,
    val onSaveAndLogStop: () -> Unit,
    val onSmsRecap: () -> Unit,
    val onOpenDoorHanger: () -> Unit,
)
