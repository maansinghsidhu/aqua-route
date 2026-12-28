package com.northfield.aquaroute

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.northfield.aquaroute.data.local.PoolStopEntity
import com.northfield.aquaroute.domain.LsiEngine
import com.northfield.aquaroute.domain.PoolDimensions
import com.northfield.aquaroute.domain.PoolShape
import com.northfield.aquaroute.domain.PoolSurface
import com.northfield.aquaroute.domain.ServiceChecklist
import com.northfield.aquaroute.domain.ThemeMode
import com.northfield.aquaroute.domain.UnitSystem
import com.northfield.aquaroute.domain.WaterReading
import com.northfield.aquaroute.ui.components.LsiBalanceArcCanvas
import com.northfield.aquaroute.ui.components.LsiConsoleCallbacks
import com.northfield.aquaroute.ui.components.LsiConsoleDeck
import com.northfield.aquaroute.ui.components.RouteStopCarousel
import com.northfield.aquaroute.ui.theme.AquaRouteTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AquaRouteUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun lsiConsole_updatesGaugeAndChecklistWhenControlsTapped() {
        var reading by mutableStateOf(WaterReading(ph = 7.5, freeChlorinePpm = 2.0))
        var dimensions by mutableStateOf(PoolDimensions(PoolShape.RECTANGULAR, 32.0, 16.0, 5.0))
        var surface by mutableStateOf(PoolSurface.PLASTER)
        var checklist by mutableStateOf(ServiceChecklist(filterPsi = 18))
        var savedCalled = false

        composeRule.setContent {
            AquaRouteTheme(themeMode = ThemeMode.LIGHT) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                ) {
                    LsiBalanceArcCanvas(
                        lsiResult = LsiEngine.computeLsi(reading, surface),
                        themeMode = ThemeMode.LIGHT,
                    )
                    LsiConsoleDeck(
                        reading = reading,
                        dimensions = dimensions,
                        surface = surface,
                        volumeGallons = LsiEngine.calculateVolumeGallons(dimensions),
                        doses = LsiEngine.computeDoses(
                            reading,
                            LsiEngine.calculateVolumeGallons(dimensions),
                            surface,
                        ),
                        checklist = checklist,
                        unitSystem = UnitSystem.IMPERIAL,
                        callbacks = LsiConsoleCallbacks(
                            onUpdateReading = { fn -> reading = fn(reading) },
                            onUpdateDimensions = { fn -> dimensions = fn(dimensions) },
                            onUpdateSurface = { next -> surface = next },
                            onUpdateChecklist = { fn -> checklist = fn(checklist) },
                            onSaveAndLogStop = { savedCalled = true },
                            onSmsRecap = {},
                            onOpenDoorHanger = {},
                        ),
                    )
                }
            }
        }

        composeRule.onNodeWithTag("txt_lsi_value").assertIsDisplayed()
        composeRule.onNodeWithTag("txt_lsi_band").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_ph_plus").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(reading.ph > 7.5)

        composeRule.onNodeWithTag("btn_psi_plus").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(checklist.filterPsi == 19)

        composeRule.onNodeWithTag("btn_save_log_stop").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(savedCalled)
    }

    @Test
    fun routeStopCarousel_darkMode_displaysStopsAndTogglesDone() {
        val sampleStop = PoolStopEntity(
            id = "stop-test",
            poolName = "Oakridge Lap Pool",
            ownerName = "Elena",
            address = "418 Oakridge",
            gateCode = "4812#",
            shape = PoolShape.RECTANGULAR.name,
            surface = PoolSurface.PLASTER.name,
            lengthFt = 36.0,
            widthFt = 16.0,
            avgDepthFt = 5.0,
            volumeGallons = 21542.0,
            sortOrder = 0,
            isCompletedToday = false,
            lastCompletedEpochMs = 0L,
            filterPsi = 18,
            skimmerEmptied = true,
            wallsBrushed = true,
            vacuumed = false,
            serviceNotes = "",
            beforePhotoUri = null,
            afterPhotoUri = null,
            lastLsi = -0.04,
            lastPh = 7.5,
            lastTempF = 79.0,
            lastCalciumPpm = 310.0,
            lastAlkalinityPpm = 90.0,
            lastCyaPpm = 40.0,
            lastTdsPpm = 950.0,
            lastFreeChlorinePpm = 3.2,
            chemicalCostUsd = 3.45,
            updatedAtEpochMs = 1000L,
        )
        var toggled = false

        composeRule.setContent {
            AquaRouteTheme(themeMode = ThemeMode.DARK) {
                RouteStopCarousel(
                    stops = listOf(sampleStop),
                    activeStopId = sampleStop.id,
                    onSelectStop = {},
                    onToggleComplete = { _, next -> toggled = next },
                    onEditStop = {},
                    onPinNotification = {},
                    onAddStopClick = {},
                    onResetTodayClick = {},
                )
            }
        }

        composeRule.onNodeWithTag("stop_card_0").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_toggle_done_0").performClick()
        assertTrue(toggled)
    }
}
