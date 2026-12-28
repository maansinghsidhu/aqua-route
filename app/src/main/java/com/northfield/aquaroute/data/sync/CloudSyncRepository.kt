package com.northfield.aquaroute.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.aquaroute.BuildConfig
import com.northfield.aquaroute.data.ai.AiWaterDiagnosticResult
import com.northfield.aquaroute.data.local.AquaRouteBackupPayload
import com.northfield.aquaroute.data.local.AquaRoutePreferences
import com.northfield.aquaroute.data.local.PoolStopEntity
import com.northfield.aquaroute.data.local.WaterLogEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInUid: String? = null,
    val signedInEmail: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncStatus: String? = null,
)

class CloudSyncRepository(
    private val context: Context,
    private val preferences: AquaRoutePreferences,
) {
    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    fun refreshSessionState() {
        val hasFirebase = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
        if (!hasFirebase) {
            _state.update {
                it.copy(
                    isFirebaseConfigured = false,
                    signedInUid = null,
                    signedInEmail = null,
                )
            }
            return
        }
        val auth = getTenantAuth()
        val user = auth?.currentUser
        _state.update {
            it.copy(
                isFirebaseConfigured = true,
                signedInUid = user?.uid,
                signedInEmail = user?.email,
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<String> = withContext(Dispatchers.IO) {
        val hasFirebase = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
        if (!hasFirebase) {
            return@withContext Result.failure(
                IllegalStateException("Cloud sync is in offline preview mode (google-services.json not bundled)."),
            )
        }
        val clientIdRes = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        val serverClientId = if (clientIdRes != 0) appContext.getString(clientIdRes) else ""
        if (serverClientId.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("OAuth Web Client ID not configured in Firebase project; staying offline."),
            )
        }

        runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val response = credentialManager.getCredential(activity, request)
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val auth = getTenantAuth()
                    ?: error("FirebaseAuth unavailable")
                val authResult = auth.signInWithCredential(firebaseCred).await()
                val uid = authResult.user?.uid ?: error("Missing UID")
                _state.update {
                    it.copy(
                        isFirebaseConfigured = true,
                        signedInUid = uid,
                        signedInEmail = authResult.user?.email,
                        lastSyncStatus = "Signed in (${authResult.user?.email ?: uid})",
                    )
                }
                uid
            } else {
                error("Unsupported credential type")
            }
        }
    }

    suspend fun signOut() {
        withContext(Dispatchers.IO) {
            runCatching { getTenantAuth()?.signOut() }
        }
        _state.update {
            it.copy(
                signedInUid = null,
                signedInEmail = null,
                lastSyncStatus = "Signed out — offline mode active",
            )
        }
    }

    suspend fun syncPayloadToCloud(
        payload: AquaRouteBackupPayload,
        recentAiDiagnosis: AiWaterDiagnosticResult? = null,
    ): Result<String> = withContext(Dispatchers.IO) {
        val auth = getTenantAuth()
        val uid = auth?.currentUser?.uid
        val db = getNamedFirestore()
        if (uid == null || db == null) {
            return@withContext Result.failure(
                IllegalStateException("Sign in with Google on a provisioned build to sync to cloud."),
            )
        }

        _state.update { it.copy(isSyncing = true, lastSyncStatus = "Syncing to ${BuildConfig.FIRESTORE_DATABASE_ID}...") }
        runCatching {
            val batch = db.batch()
            val userDoc = db.collection("users").document(uid)

            payload.stops.take(100).forEach { stop ->
                val ref = userDoc.collection("records")
                    .document("pool_stops")
                    .collection("items")
                    .document(stop.id)
                batch.set(ref, stopToMap(stop))
            }

            payload.logs.take(150).forEach { log ->
                val ref = userDoc.collection("records")
                    .document("water_logs")
                    .collection("items")
                    .document(log.id)
                batch.set(ref, logToMap(log))
            }

            payload.templates.take(40).forEach { tmpl ->
                val ref = userDoc.collection("records")
                    .document("route_schedules")
                    .collection("items")
                    .document(tmpl.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to tmpl.id,
                        "name" to tmpl.name,
                        "stopNamesSummary" to tmpl.stopNamesSummary,
                        "stopIdsCsv" to tmpl.stopIdsCsv,
                        "createdAtEpochMs" to tmpl.createdAtEpochMs,
                    ),
                )
            }

            val prefsSnapshot = preferences.getSnapshot()
            batch.set(
                userDoc.collection("preferences").document("app_settings"),
                mapOf(
                    "unitSystem" to prefsSnapshot.unitSystem.name,
                    "themeMode" to prefsSnapshot.themeMode.name,
                    "dynamicColorEnabled" to prefsSnapshot.dynamicColorEnabled,
                    "techSignatureName" to prefsSnapshot.techSignatureName,
                    "updatedAtEpochMs" to System.currentTimeMillis(),
                ),
            )

            batch.set(
                userDoc.collection("backups").document("latest"),
                mapOf(
                    "version" to payload.version,
                    "exportedAtEpochMs" to payload.exportedAtEpochMs,
                    "stopCount" to payload.stops.size,
                    "logCount" to payload.logs.size,
                ),
            )

            if (recentAiDiagnosis != null) {
                batch.set(
                    userDoc.collection("ai_history").document("latest"),
                    mapOf(
                        "diagnosisTitle" to recentAiDiagnosis.diagnosisTitle,
                        "severity" to recentAiDiagnosis.severity,
                        "remediationSteps" to recentAiDiagnosis.remediationSteps,
                        "recordedAtEpochMs" to System.currentTimeMillis(),
                    ),
                )
            }

            batch.commit().await()
            val now = System.currentTimeMillis()
            preferences.setLastSyncEpochMs(now)
            val summary = "Synced ${payload.stops.size} stops & ${payload.logs.size} logs"
            _state.update { it.copy(isSyncing = false, lastSyncStatus = summary) }
            summary
        }.onFailure { err ->
            _state.update { it.copy(isSyncing = false, lastSyncStatus = err.message ?: "Sync failed") }
        }
    }

    private fun getTenantAuth(): FirebaseAuth? = runCatching {
        if (FirebaseApp.getApps(appContext).isEmpty()) return null
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }.getOrNull()

    private fun getNamedFirestore(): FirebaseFirestore? = runCatching {
        if (FirebaseApp.getApps(appContext).isEmpty()) return null
        FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)
    }.getOrNull()

    private fun stopToMap(stop: PoolStopEntity): Map<String, Any?> = mapOf(
        "id" to stop.id,
        "poolName" to stop.poolName,
        "ownerName" to stop.ownerName,
        "address" to stop.address,
        "gateCode" to stop.gateCode,
        "shape" to stop.shape,
        "surface" to stop.surface,
        "lengthFt" to stop.lengthFt,
        "widthFt" to stop.widthFt,
        "avgDepthFt" to stop.avgDepthFt,
        "volumeGallons" to stop.volumeGallons,
        "sortOrder" to stop.sortOrder,
        "isCompletedToday" to stop.isCompletedToday,
        "lastCompletedEpochMs" to stop.lastCompletedEpochMs,
        "filterPsi" to stop.filterPsi,
        "skimmerEmptied" to stop.skimmerEmptied,
        "wallsBrushed" to stop.wallsBrushed,
        "vacuumed" to stop.vacuumed,
        "serviceNotes" to stop.serviceNotes,
        "lastLsi" to stop.lastLsi,
        "lastPh" to stop.lastPh,
        "lastTempF" to stop.lastTempF,
        "lastCalciumPpm" to stop.lastCalciumPpm,
        "lastAlkalinityPpm" to stop.lastAlkalinityPpm,
        "lastCyaPpm" to stop.lastCyaPpm,
        "lastTdsPpm" to stop.lastTdsPpm,
        "lastFreeChlorinePpm" to stop.lastFreeChlorinePpm,
        "chemicalCostUsd" to stop.chemicalCostUsd,
        "updatedAtEpochMs" to stop.updatedAtEpochMs,
    )

    private fun logToMap(log: WaterLogEntity): Map<String, Any?> = mapOf(
        "id" to log.id,
        "stopId" to log.stopId,
        "recordedAtEpochMs" to log.recordedAtEpochMs,
        "ph" to log.ph,
        "tempF" to log.tempF,
        "calciumHardnessPpm" to log.calciumHardnessPpm,
        "totalAlkalinityPpm" to log.totalAlkalinityPpm,
        "cyaPpm" to log.cyaPpm,
        "tdsPpm" to log.tdsPpm,
        "freeChlorinePpm" to log.freeChlorinePpm,
        "lsi" to log.lsi,
        "acidFlOz" to log.acidFlOz,
        "bicarbOz" to log.bicarbOz,
        "calciumOz" to log.calciumOz,
        "chlorineFlOz" to log.chlorineFlOz,
        "cyaOz" to log.cyaOz,
        "estimatedCostUsd" to log.estimatedCostUsd,
        "notes" to log.notes,
    )
}
