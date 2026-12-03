package com.monolauncher.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class SettingsData(
    val favorites: List<String> = emptyList(),
    val hidden: Set<String> = emptySet(),
    val customNames: Map<String, String> = emptyMap(),
    val distraction: Set<String> = emptySet(),
    val focusMode: Boolean = false,
    val showDate: Boolean = true,
    val showGlyphs: Boolean = true,
    val downAction: String = "notificacoes",
    val leftAction: String = "camera",
    val rightAction: String = "telefone"
)

private val Context.monoStore: DataStore<Preferences> by preferencesDataStore(name = "mono_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val favorites = stringPreferencesKey("favorites")
        val hidden = stringPreferencesKey("hidden")
        val customNames = stringPreferencesKey("custom_names")
        val distraction = stringPreferencesKey("distraction")
        val focusMode = booleanPreferencesKey("focus_mode")
        val showDate = booleanPreferencesKey("show_date")
        val showGlyphs = booleanPreferencesKey("show_glyphs")
        val downAction = stringPreferencesKey("down_action")
        val leftAction = stringPreferencesKey("left_action")
        val rightAction = stringPreferencesKey("right_action")
    }

    val data: Flow<SettingsData> = context.monoStore.data.map { prefs ->
        SettingsData(
            favorites = prefs[Keys.favorites].toList(),
            hidden = prefs[Keys.hidden].toStringSet(),
            customNames = prefs[Keys.customNames].toNameMap(),
            distraction = prefs[Keys.distraction].toStringSet(),
            focusMode = prefs[Keys.focusMode] ?: false,
            showDate = prefs[Keys.showDate] ?: true,
            showGlyphs = prefs[Keys.showGlyphs] ?: true,
            downAction = prefs[Keys.downAction] ?: "notificacoes",
            leftAction = prefs[Keys.leftAction] ?: "camera",
            rightAction = prefs[Keys.rightAction] ?: "telefone"
        )
    }

    suspend fun setFavorites(list: List<String>) {
        context.monoStore.edit { prefs ->
            prefs[Keys.favorites] = list.joinToString("\n")
        }
    }

    suspend fun setHidden(set: Set<String>) {
        context.monoStore.edit { prefs ->
            prefs[Keys.hidden] = set.joinToString("\n")
        }
    }

    suspend fun setDistraction(set: Set<String>) {
        context.monoStore.edit { prefs ->
            prefs[Keys.distraction] = set.joinToString("\n")
        }
    }

    suspend fun setCustomName(packageName: String, name: String?) {
        context.monoStore.edit { prefs ->
            val current = prefs[Keys.customNames].toNameMap().toMutableMap()
            if (name.isNullOrBlank()) current.remove(packageName) else current[packageName] = name
            prefs[Keys.customNames] = current.entries.joinToString("\n") { (key, value) ->
                "$key\t$value"
            }
        }
    }

    suspend fun setFocusMode(enabled: Boolean) {
        context.monoStore.edit { prefs -> prefs[Keys.focusMode] = enabled }
    }

    suspend fun setShowDate(enabled: Boolean) {
        context.monoStore.edit { prefs -> prefs[Keys.showDate] = enabled }
    }

    suspend fun setShowGlyphs(enabled: Boolean) {
        context.monoStore.edit { prefs -> prefs[Keys.showGlyphs] = enabled }
    }

    suspend fun setDownAction(action: String) {
        context.monoStore.edit { prefs -> prefs[Keys.downAction] = action }
    }

    suspend fun setLeftAction(action: String) {
        context.monoStore.edit { prefs -> prefs[Keys.leftAction] = action }
    }

    suspend fun setRightAction(action: String) {
        context.monoStore.edit { prefs -> prefs[Keys.rightAction] = action }
    }

    suspend fun reset() {
        context.monoStore.edit { prefs -> prefs.clear() }
    }

    private fun String?.toList(): List<String> = this
        ?.split('\n')
        ?.filter { it.isNotBlank() }
        ?: emptyList()

    private fun String?.toStringSet(): Set<String> = toList().toSet()

    private fun String?.toNameMap(): Map<String, String> = this
        ?.lineSequence()
        ?.filter { it.contains('\t') }
        ?.associate { line -> line.substringBefore('\t') to line.substringAfter('\t') }
        ?: emptyMap()
}
