package com.northfield.aquaroute.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.aquaroute.BuildConfig
import com.northfield.aquaroute.domain.ThemeMode
import com.northfield.aquaroute.domain.UnitSystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException

private val Context.aquaRouteDataStore: DataStore<Preferences> by preferencesDataStore(name = "aquaroute_prefs")

data class UserPreferencesState(
    val unitSystem: UnitSystem = UnitSystem.IMPERIAL,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColorEnabled: Boolean = false,
    val debugProPreview: Boolean = false,
    val billingEntitledPro: Boolean = false,
    val activeStopId: String? = null,
    val lastSyncEpochMs: Long = 0L,
    val techSignatureName: String = "Northfield Pool Care",
) {
    val isProActive: Boolean
        get() = billingEntitledPro || (BuildConfig.DEBUG && debugProPreview)
}

class AquaRoutePreferences(private val context: Context) {
    private object Keys {
        val unitSystem = stringPreferencesKey("unit_system")
        val themeMode = stringPreferencesKey("theme_mode")
        val dynamicColor = booleanPreferencesKey("dynamic_color")
        val debugProPreview = booleanPreferencesKey("debug_pro_preview")
        val billingEntitledPro = booleanPreferencesKey("billing_entitled_pro")
        val activeStopId = stringPreferencesKey("active_stop_id")
        val lastSyncEpochMs = longPreferencesKey("last_sync_epoch_ms")
        val techSignatureName = stringPreferencesKey("tech_signature_name")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.aquaRouteDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferencesState(
                unitSystem = prefs[Keys.unitSystem]?.let { runCatching { UnitSystem.valueOf(it) }.getOrNull() }
                    ?: UnitSystem.IMPERIAL,
                themeMode = prefs[Keys.themeMode]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                    ?: ThemeMode.SYSTEM,
                dynamicColorEnabled = prefs[Keys.dynamicColor] ?: false,
                debugProPreview = prefs[Keys.debugProPreview] ?: false,
                billingEntitledPro = prefs[Keys.billingEntitledPro] ?: false,
                activeStopId = prefs[Keys.activeStopId],
                lastSyncEpochMs = prefs[Keys.lastSyncEpochMs] ?: 0L,
                techSignatureName = prefs[Keys.techSignatureName] ?: "Northfield Pool Care",
            )
        }

    suspend fun getSnapshot(): UserPreferencesState = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setUnitSystem(unitSystem: UnitSystem) {
        withContext(Dispatchers.IO) {
            context.aquaRouteDataStore.edit { it[Keys.unitSystem] = unitSystem.name }
        }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        withContext(Dispatchers.IO) {
            context.aquaRouteDataStore.edit { it[Keys.themeMode] = themeMode.name }
        }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.aquaRouteDataStore.edit { it[Keys.dynamicColor] = enabled }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.aquaRouteDataStore.edit { it[Keys.debugProPreview] = enabled }
        }
    }

    suspend fun setBillingEntitledPro(entitled: Boolean) {
        withContext(Dispatchers.IO) {
            context.aquaRouteDataStore.edit { it[Keys.billingEntitledPro] = entitled }
        }
    }

    suspend fun setActiveStopId(stopId: String?) {
        withContext(Dispatchers.IO) {
            context.aquaRouteDataStore.edit {
                if (stopId == null) {
                    it.remove(Keys.activeStopId)
                } else {
                    it[Keys.activeStopId] = stopId
                }
            }
        }
    }

    suspend fun setLastSyncEpochMs(epochMs: Long) {
        withContext(Dispatchers.IO) {
            context.aquaRouteDataStore.edit { it[Keys.lastSyncEpochMs] = epochMs }
        }
    }

    suspend fun setTechSignatureName(name: String) {
        withContext(Dispatchers.IO) {
            context.aquaRouteDataStore.edit {
                it[Keys.techSignatureName] = name.trim().ifBlank { "Northfield Pool Care" }
            }
        }
    }
}
