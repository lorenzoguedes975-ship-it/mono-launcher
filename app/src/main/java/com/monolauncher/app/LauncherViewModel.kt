package com.monolauncher.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.monolauncher.app.data.AppRepository
import com.monolauncher.app.data.SettingsData
import com.monolauncher.app.data.SettingsRepository
import com.monolauncher.app.model.AppEntry
import com.monolauncher.app.util.MathEval
import kotlinx.coroutines.launch

sealed interface SearchResult {
    data class AppItem(val entry: AppEntry) : SearchResult
    data class CommandItem(val name: String, val description: String) : SearchResult
    data class MathItem(val expression: String, val result: String) : SearchResult
}

data class MonoCommand(val name: String, val description: String)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    private val appRepository = AppRepository(application)

    var settings by mutableStateOf(SettingsData())
        private set

    var apps by mutableStateOf<List<AppEntry>>(emptyList())
        private set

    var notice by mutableStateOf<String?>(null)

    val favorites: List<AppEntry>
        get() = settings.favorites.mapNotNull { packageName ->
            apps.firstOrNull { it.packageName == packageName }
        }

    val commands = listOf(
        MonoCommand("config", "abrir configurações"),
        MonoCommand("foco", "alternar modo foco"),
        MonoCommand("ocultos", "listar apps ocultos"),
        MonoCommand("reset", "restaurar padrões")
    )

    init {
        viewModelScope.launch {
            settingsRepository.data.collect { loaded -> settings = loaded }
        }
        refreshApps()
    }

    fun refreshApps() {
        apps = appRepository.loadApps()
    }

    fun displayName(entry: AppEntry): String =
        settings.customNames[entry.packageName] ?: entry.label

    fun isFavorite(packageName: String): Boolean = packageName in settings.favorites

    fun isHidden(packageName: String): Boolean = packageName in settings.hidden

    fun isDistraction(packageName: String): Boolean = packageName in settings.distraction

    fun launch(entry: AppEntry) {
        if (!appRepository.launch(entry.packageName)) {
            notice = "não foi possível abrir ${displayName(entry)}"
        }
    }

    fun toggleFavorite(packageName: String) {
        val current = settings.favorites
        viewModelScope.launch {
            when {
                packageName in current -> settingsRepository.setFavorites(current - packageName)
                current.size >= 6 -> notice = "limite de 6 favoritos"
                else -> settingsRepository.setFavorites(current + packageName)
            }
        }
    }

    fun rename(entry: AppEntry, newName: String) {
        viewModelScope.launch {
            settingsRepository.setCustomName(entry.packageName, newName.trim().take(40))
        }
    }

    fun toggleHidden(packageName: String) {
        val current = settings.hidden
        viewModelScope.launch {
            settingsRepository.setHidden(
                if (packageName in current) current - packageName else current + packageName
            )
        }
    }

    fun toggleDistraction(packageName: String) {
        val current = settings.distraction
        viewModelScope.launch {
            settingsRepository.setDistraction(
                if (packageName in current) current - packageName else current + packageName
            )
        }
    }

    fun toggleFocus() {
        viewModelScope.launch { settingsRepository.setFocusMode(!settings.focusMode) }
    }

    fun setFocus(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setFocusMode(enabled) }
    }

    fun setShowDate(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowDate(enabled) }
    }

    fun setShowGlyphs(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowGlyphs(enabled) }
    }

    fun setDownAction(action: String) {
        viewModelScope.launch { settingsRepository.setDownAction(action) }
    }

    fun setLeftAction(action: String) {
        viewModelScope.launch { settingsRepository.setLeftAction(action) }
    }

    fun setRightAction(action: String) {
        viewModelScope.launch { settingsRepository.setRightAction(action) }
    }

    fun removeFavorite(packageName: String) {
        viewModelScope.launch { settingsRepository.setFavorites(settings.favorites - packageName) }
    }

    fun clearCustomName(packageName: String) {
        viewModelScope.launch { settingsRepository.setCustomName(packageName, null) }
    }

    fun resetAll() {
        viewModelScope.launch {
            settingsRepository.reset()
            notice = "configurações restauradas"
        }
    }

    fun search(rawQuery: String): List<SearchResult> {
        val query = rawQuery.trim()

        if (query.startsWith("=") || query.startsWith("?")) {
            val expression = query.drop(1).trim()
            if (expression.isEmpty()) return emptyList()
            val value = MathEval.evaluate(expression) ?: return emptyList()
            return listOf(SearchResult.MathItem(expression, MathEval.format(value)))
        }

        if (query.startsWith("/") || query.startsWith(">")) {
            val body = query.drop(1).trim()
            if (body.isEmpty()) {
                return commands.map { SearchResult.CommandItem(it.name, it.description) }
            }
            val command = body.substringBefore(' ').lowercase()
            val argument = body.substringAfter(' ', "").trim()

            if (command == "ocultos") {
                return apps.asSequence()
                    .filter { it.packageName in settings.hidden }
                    .filter {
                        argument.isEmpty() ||
                            normalize(displayName(it)).contains(normalize(argument))
                    }
                    .map { SearchResult.AppItem(it) }
                    .toList()
            }

            return commands
                .filter { it.name.startsWith(command) }
                .map { SearchResult.CommandItem(it.name, it.description) }
        }

        val hidden = settings.hidden
        val distraction = settings.distraction

        val visible = apps.asSequence()
            .filter { entry ->
                val isHidden = entry.packageName in hidden
                val isBlocked = settings.focusMode && entry.packageName in distraction
                !isHidden && !isBlocked
            }
            .toList()

        if (query.isEmpty()) return visible.map { SearchResult.AppItem(it) }

        val normalizedQuery = normalize(query)

        val matching = visible.filter { entry ->
            normalize(displayName(entry)).contains(normalizedQuery) ||
                normalize(entry.label).contains(normalizedQuery) ||
                entry.packageName.lowercase().contains(query.lowercase())
        }

        // Apps ocultos continuam acessíveis por busca exata do nome.
        val hiddenExact = apps.asSequence()
            .filter { it.packageName in hidden }
            .filter {
                normalize(displayName(it)) == normalizedQuery ||
                    normalize(it.label) == normalizedQuery ||
                    it.packageName.equals(query, ignoreCase = true)
            }
            .toList()

        return (matching + hiddenExact)
            .distinctBy { it.packageName }
            .map { SearchResult.AppItem(it) }
    }

    fun normalize(value: String): String = AppRepository.normalize(value)
}
