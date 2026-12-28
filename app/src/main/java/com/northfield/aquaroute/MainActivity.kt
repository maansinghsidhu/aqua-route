package com.northfield.aquaroute

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.aquaroute.ui.AquaRouteScreen
import com.northfield.aquaroute.ui.AquaRouteViewModel
import com.northfield.aquaroute.ui.theme.AquaRouteTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AquaRouteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                viewModel.onResumeRefresh()
            }

            AquaRouteTheme(
                themeMode = state.preferences.themeMode,
                dynamicColor = state.preferences.dynamicColorEnabled,
            ) {
                AquaRouteScreen(
                    state = state,
                    viewModel = viewModel,
                )
            }
        }
    }
}
