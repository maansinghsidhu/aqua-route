package com.northfield.aquaroute.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.aquaroute.R
import com.northfield.aquaroute.data.local.PoolStopEntity
import com.northfield.aquaroute.domain.PoolSurface
import com.northfield.aquaroute.domain.RecapFormatter

@Composable
fun RouteStopCarousel(
    stops: List<PoolStopEntity>,
    activeStopId: String?,
    onSelectStop: (PoolStopEntity) -> Unit,
    onToggleComplete: (PoolStopEntity, Boolean) -> Unit,
    onEditStop: (PoolStopEntity) -> Unit,
    onPinNotification: (PoolStopEntity) -> Unit,
    onAddStopClick: () -> Unit,
    onResetTodayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.carousel_section_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (stops.any { it.isCompletedToday }) {
                TextButton(
                    onClick = onResetTodayClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_reset_route"),
                ) {
                    Text(text = stringResource(R.string.carousel_reset_route))
                }
            }
        }

        if (stops.isEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.empty_route_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.empty_route_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        onClick = onAddStopClick,
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_empty_add_stop"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.btn_add_stop),
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        } else {
            LazyRow(
                state = listState,
                flingBehavior = snapBehavior,
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.testTag("route_stop_carousel"),
            ) {
                itemsIndexed(stops, key = { _, item -> item.id }) { index, stop ->
                    val isSelected = stop.id == activeStopId
                    StopCarouselCard(
                        stop = stop,
                        index = index,
                        isSelected = isSelected,
                        onSelect = { onSelectStop(stop) },
                        onToggleComplete = { onToggleComplete(stop, !stop.isCompletedToday) },
                        onEdit = { onEditStop(stop) },
                        onPinNotification = { onPinNotification(stop) },
                    )
                }

                item(key = "add_stop_card") {
                    OutlinedCard(
                        onClick = onAddStopClick,
                        modifier = Modifier
                            .width(156.dp)
                            .heightIn(min = 136.dp)
                            .testTag("btn_add_stop_card"),
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.btn_add_stop),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.btn_add_stop),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StopCarouselCard(
    stop: PoolStopEntity,
    index: Int,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onPinNotification: () -> Unit,
) {
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val borderStroke = if (isSelected) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }
    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val surfaceLabel = when (runCatching { PoolSurface.valueOf(stop.surface) }.getOrNull()) {
        PoolSurface.VINYL -> stringResource(R.string.surface_vinyl)
        PoolSurface.FIBERGLASS -> stringResource(R.string.surface_fiberglass)
        else -> stringResource(R.string.surface_plaster)
    }

    Surface(
        onClick = onSelect,
        shape = MaterialTheme.shapes.large,
        color = containerColor,
        border = borderStroke,
        modifier = Modifier
            .width(256.dp)
            .heightIn(min = 136.dp)
            .testTag("stop_card_$index"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stop.poolName,
                    style = MaterialTheme.typography.titleMedium,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_toggle_done_$index"),
                ) {
                    Icon(
                        imageVector = if (stop.isCompletedToday) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.RadioButtonUnchecked
                        },
                        contentDescription = if (stop.isCompletedToday) {
                            stringResource(R.string.stop_done_label)
                        } else {
                            stringResource(R.string.stop_pending_label)
                        },
                        tint = if (stop.isCompletedToday) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            contentColor.copy(alpha = 0.7f)
                        },
                    )
                }
            }

            Text(
                text = "${stringResource(R.string.stop_gate_prefix)}: ${stop.gateCode.ifBlank { "--" }} • $surfaceLabel",
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                ) {
                    Text(
                        text = "LSI ${RecapFormatter.formatLsi(stop.lastLsi)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                Row {
                    if (isSelected) {
                        IconButton(
                            onClick = onPinNotification,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_pin_stop_notif"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = stringResource(R.string.stop_pin_notification),
                                tint = contentColor,
                            )
                        }
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_edit_stop_$index"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.sheet_edit_stop_title),
                            tint = contentColor,
                        )
                    }
                }
            }
        }
    }
}
