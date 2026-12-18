package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.prefsDataStore by preferencesDataStore(name = "mozaik_kar_prefs")

data class CachedLiveRate(
  val liraRateToman: Long = 2_400L,
  val usdRateToman: Long = 0L,
  val gold18Toman: Long = 0L,
  val usdtToman: Long = 0L,
  val usdPerTry: Double = 0.0,
  val updatedAtMillis: Long = 0L,
  val sourceLabel: String = "",
)

class LocalPrefsStore(private val context: Context) {
  private val keyLanguage = stringPreferencesKey("language_code")
  private val keyThemeId = stringPreferencesKey("selected_theme_id")
  private val keyBiometricEnabled = booleanPreferencesKey("biometric_enabled")
  private val keyRateSourceMode = stringPreferencesKey("rate_source_mode")
  private val keyCachedRateToman = longPreferencesKey("cached_rate_toman")
  private val keyCachedUsdToman = longPreferencesKey("cached_usd_toman")
  private val keyCachedGold18Toman = longPreferencesKey("cached_gold18_toman")
  private val keyCachedUsdtToman = longPreferencesKey("cached_usdt_toman")
  private val keyCachedUsdPerTry = doublePreferencesKey("cached_usd_per_try")
  private val keyCachedRateUpdatedMs = longPreferencesKey("cached_rate_updated_ms")
  private val keyCachedRateSource = stringPreferencesKey("cached_rate_source")
  private val keyCbiBankAutoSyncEnabled = booleanPreferencesKey("cbi_bank_auto_sync_enabled")
  private val keyCbiBankIntervalSec = intPreferencesKey("cbi_bank_interval_sec")
  private val keyCbiBankSnapshotJson = stringPreferencesKey("cbi_bank_snapshot_json")
  private val keyIpRouteMode = stringPreferencesKey("ip_route_mode")
  private val keyCleanIpAutoMaintain = booleanPreferencesKey("clean_ip_auto_maintain")
  private val keyCleanIpNodesJson = stringPreferencesKey("clean_ip_nodes_json")
  private val keyLastOfflineArchiveMs = longPreferencesKey("last_offline_archive_ms")
  private val keyCategoryBudgetsJson = stringPreferencesKey("personal_category_budgets_json")

  val languageCodeFlow: Flow<String> =
    context.prefsDataStore.data.map { prefs -> prefs[keyLanguage] ?: "fa" }

  val selectedThemeIdFlow: Flow<String> =
    context.prefsDataStore.data.map { prefs ->
      prefs[keyThemeId] ?: AppThemePreset.SLATE_TERRACOTTA.id
    }

  val biometricEnabledFlow: Flow<Boolean> =
    context.prefsDataStore.data.map { prefs -> prefs[keyBiometricEnabled] ?: true }

  val rateSourceModeFlow: Flow<String> =
    context.prefsDataStore.data.map { prefs ->
      prefs[keyRateSourceMode] ?: RateSourcePreference.BOTH.code
    }

  val cachedLiveRateFlow: Flow<CachedLiveRate> =
    context.prefsDataStore.data.map { prefs ->
      CachedLiveRate(
        liraRateToman = prefs[keyCachedRateToman] ?: 2_400L,
        usdRateToman = prefs[keyCachedUsdToman] ?: 0L,
        gold18Toman = prefs[keyCachedGold18Toman] ?: 0L,
        usdtToman = prefs[keyCachedUsdtToman] ?: 0L,
        usdPerTry = prefs[keyCachedUsdPerTry] ?: 0.0,
        updatedAtMillis = prefs[keyCachedRateUpdatedMs] ?: 0L,
        sourceLabel = prefs[keyCachedRateSource] ?: "",
      )
    }

  val cbiBankAutoSyncEnabledFlow: Flow<Boolean> =
    context.prefsDataStore.data.map { prefs -> prefs[keyCbiBankAutoSyncEnabled] ?: true }

  val cbiBankIntervalSecFlow: Flow<Int> =
    context.prefsDataStore.data.map { prefs ->
      (prefs[keyCbiBankIntervalSec] ?: 15).coerceIn(5, 300)
    }

  val cbiBankSnapshotJsonFlow: Flow<String> =
    context.prefsDataStore.data.map { prefs -> prefs[keyCbiBankSnapshotJson] ?: "" }

  val ipRouteModeFlow: Flow<IpRouteMode> =
    context.prefsDataStore.data.map { prefs -> IpRouteMode.fromCode(prefs[keyIpRouteMode]) }

  val cleanIpAutoMaintainFlow: Flow<Boolean> =
    context.prefsDataStore.data.map { prefs -> prefs[keyCleanIpAutoMaintain] ?: true }

  val cleanIpNodesFlow: Flow<List<CleanIpNode>> =
    context.prefsDataStore.data.map { prefs ->
      SmartNetworkRouter.nodesFromJson(prefs[keyCleanIpNodesJson] ?: "")
    }

  val lastOfflineArchiveMsFlow: Flow<Long> =
    context.prefsDataStore.data.map { prefs -> prefs[keyLastOfflineArchiveMs] ?: 0L }

  val categoryBudgetsFlow: Flow<Map<String, Long>> =
    context.prefsDataStore.data.map { prefs ->
      parseBudgetsJson(prefs[keyCategoryBudgetsJson].orEmpty())
    }

  suspend fun setLanguageCode(code: String) {
    context.prefsDataStore.edit { prefs -> prefs[keyLanguage] = code }
  }

  suspend fun setSelectedThemeId(themeId: String) {
    context.prefsDataStore.edit { prefs -> prefs[keyThemeId] = themeId }
  }

  suspend fun setBiometricEnabled(enabled: Boolean) {
    context.prefsDataStore.edit { prefs -> prefs[keyBiometricEnabled] = enabled }
  }

  suspend fun setRateSourceMode(modeCode: String) {
    context.prefsDataStore.edit { prefs -> prefs[keyRateSourceMode] = modeCode }
  }

  suspend fun saveCachedLiveRate(rate: CachedLiveRate) {
    context.prefsDataStore.edit { prefs ->
      prefs[keyCachedRateToman] = rate.liraRateToman
      prefs[keyCachedUsdToman] = rate.usdRateToman
      prefs[keyCachedGold18Toman] = rate.gold18Toman
      prefs[keyCachedUsdtToman] = rate.usdtToman
      prefs[keyCachedUsdPerTry] = rate.usdPerTry
      prefs[keyCachedRateUpdatedMs] = rate.updatedAtMillis
      prefs[keyCachedRateSource] = rate.sourceLabel
    }
  }

  suspend fun setCbiBankAutoSyncEnabled(enabled: Boolean) {
    context.prefsDataStore.edit { prefs -> prefs[keyCbiBankAutoSyncEnabled] = enabled }
  }

  suspend fun setCbiBankIntervalSec(seconds: Int) {
    context.prefsDataStore.edit { prefs ->
      prefs[keyCbiBankIntervalSec] = seconds.coerceIn(5, 300)
    }
  }

  suspend fun saveCbiBankSnapshotJson(json: String) {
    context.prefsDataStore.edit { prefs -> prefs[keyCbiBankSnapshotJson] = json }
  }

  suspend fun setIpRouteMode(mode: IpRouteMode) {
    context.prefsDataStore.edit { prefs -> prefs[keyIpRouteMode] = mode.code }
  }

  suspend fun setCleanIpAutoMaintain(enabled: Boolean) {
    context.prefsDataStore.edit { prefs -> prefs[keyCleanIpAutoMaintain] = enabled }
  }

  suspend fun saveCleanIpNodes(nodes: List<CleanIpNode>) {
    context.prefsDataStore.edit { prefs ->
      prefs[keyCleanIpNodesJson] = SmartNetworkRouter.nodesToJson(nodes)
    }
  }

  suspend fun setLastOfflineArchiveMs(millis: Long) {
    context.prefsDataStore.edit { prefs -> prefs[keyLastOfflineArchiveMs] = millis }
  }

  suspend fun saveCategoryBudgets(budgets: Map<String, Long>) {
    val obj = JSONObject()
    budgets.forEach { (k, v) ->
      if (k.isNotBlank() && v > 0L) obj.put(k, v)
    }
    context.prefsDataStore.edit { prefs ->
      prefs[keyCategoryBudgetsJson] = obj.toString()
    }
  }

  private fun parseBudgetsJson(raw: String): Map<String, Long> {
    if (raw.isBlank()) return emptyMap()
    return try {
      val obj = JSONObject(raw)
      val out = linkedMapOf<String, Long>()
      val keys = obj.keys()
      while (keys.hasNext()) {
        val key = keys.next()
        val cap = obj.optLong(key, 0L)
        if (cap > 0L) out[key] = cap
      }
      out
    } catch (_: Exception) {
      emptyMap()
    }
  }
}
