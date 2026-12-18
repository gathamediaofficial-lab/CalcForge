package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AngleMode
import com.example.domain.CustomUnitSpec
import com.example.domain.OutputFormatMode
import com.example.domain.TapeEngine
import com.example.domain.TapeEntry
import com.example.domain.TapeOperator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "calcforge_prefs")

enum class StartupTabPreference {
    CALCULATOR, CONVERTER, TOOLS, SOLVER, HISTORY
}

data class CustomFormula(
    val id: String,
    val name: String,
    val expression: String
)

data class UserPreferences(
    val isDarkMode: Boolean = true,
    val angleMode: AngleMode = AngleMode.DEG,
    val outputFormatMode: OutputFormatMode = OutputFormatMode.STANDARD,
    val isScientificExpanded: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val naturalDisplayEnabled: Boolean = true,
    val startupTab: StartupTabPreference = StartupTabPreference.CALCULATOR,
    val visibleBottomTabs: Set<StartupTabPreference> = StartupTabPreference.entries.toSet(),
    val memoryValue: Double = 0.0,
    val hasMemory: Boolean = false,
    val customCurrencyRates: Map<String, Double> = emptyMap(),
    val customFormulas: List<CustomFormula> = emptyList(),
    val customUnits: List<CustomUnitSpec> = emptyList(),
    val tapeEntries: List<TapeEntry> = emptyList(),
    val variables: Map<String, Double> = emptyMap()
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val ANGLE_MODE = stringPreferencesKey("angle_mode")
        val OUTPUT_FORMAT_MODE = stringPreferencesKey("output_format_mode")
        val IS_SCIENTIFIC_EXPANDED = booleanPreferencesKey("is_scientific_expanded")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val NATURAL_DISPLAY_ENABLED = booleanPreferencesKey("natural_display_enabled")
        val STARTUP_TAB = stringPreferencesKey("startup_tab")
        val VISIBLE_BOTTOM_TABS = stringPreferencesKey("visible_bottom_tabs")
        val MEMORY_VALUE = doublePreferencesKey("memory_value")
        val HAS_MEMORY = booleanPreferencesKey("has_memory")
        val CUSTOM_CURRENCY_RATES = stringPreferencesKey("custom_currency_rates")
        val CUSTOM_FORMULAS = stringPreferencesKey("custom_formulas")
        val CUSTOM_UNITS = stringPreferencesKey("custom_units")
        val CALCULATOR_TAPE = stringPreferencesKey("calculator_tape")
        val USER_VARIABLES = stringPreferencesKey("user_variables")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val angleModeName = prefs[Keys.ANGLE_MODE] ?: AngleMode.DEG.name
        val angleMode = runCatching { AngleMode.valueOf(angleModeName) }.getOrDefault(AngleMode.DEG)
        val formatName = prefs[Keys.OUTPUT_FORMAT_MODE] ?: OutputFormatMode.STANDARD.name
        val outputFormatMode = runCatching { OutputFormatMode.valueOf(formatName) }.getOrDefault(OutputFormatMode.STANDARD)
        val visibleTabs = decodeVisibleTabs(prefs[Keys.VISIBLE_BOTTOM_TABS])
        val startupTabName = prefs[Keys.STARTUP_TAB] ?: StartupTabPreference.CALCULATOR.name
        val rawStartupTab = runCatching { StartupTabPreference.valueOf(startupTabName) }
            .getOrDefault(StartupTabPreference.CALCULATOR)
        val effectiveStartupTab = if (rawStartupTab in visibleTabs) {
            rawStartupTab
        } else {
            StartupTabPreference.entries.first { it in visibleTabs }
        }
        UserPreferences(
            isDarkMode = prefs[Keys.IS_DARK_MODE] ?: true,
            angleMode = angleMode,
            outputFormatMode = outputFormatMode,
            isScientificExpanded = prefs[Keys.IS_SCIENTIFIC_EXPANDED] ?: false,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            naturalDisplayEnabled = prefs[Keys.NATURAL_DISPLAY_ENABLED] ?: true,
            startupTab = effectiveStartupTab,
            visibleBottomTabs = visibleTabs,
            memoryValue = prefs[Keys.MEMORY_VALUE] ?: 0.0,
            hasMemory = prefs[Keys.HAS_MEMORY] ?: false,
            customCurrencyRates = decodeRates(prefs[Keys.CUSTOM_CURRENCY_RATES]),
            customFormulas = decodeFormulas(prefs[Keys.CUSTOM_FORMULAS]),
            customUnits = decodeCustomUnits(prefs[Keys.CUSTOM_UNITS]),
            tapeEntries = decodeTape(prefs[Keys.CALCULATOR_TAPE]),
            variables = decodeVariables(prefs[Keys.USER_VARIABLES])
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IS_DARK_MODE] = enabled }
    }

    suspend fun setAngleMode(mode: AngleMode) {
        context.dataStore.edit { it[Keys.ANGLE_MODE] = mode.name }
    }

    suspend fun setOutputFormatMode(mode: OutputFormatMode) {
        context.dataStore.edit { it[Keys.OUTPUT_FORMAT_MODE] = mode.name }
    }

    suspend fun setScientificExpanded(expanded: Boolean) {
        context.dataStore.edit { it[Keys.IS_SCIENTIFIC_EXPANDED] = expanded }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setNaturalDisplayEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NATURAL_DISPLAY_ENABLED] = enabled }
    }

    suspend fun setStartupTab(tab: StartupTabPreference) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STARTUP_TAB] = tab.name
            val currentVisible = decodeVisibleTabs(prefs[Keys.VISIBLE_BOTTOM_TABS])
            if (tab !in currentVisible) {
                prefs[Keys.VISIBLE_BOTTOM_TABS] = encodeVisibleTabs(currentVisible + tab)
            }
        }
    }

    suspend fun toggleVisibleBottomTab(tab: StartupTabPreference) {
        context.dataStore.edit { prefs ->
            val current = decodeVisibleTabs(prefs[Keys.VISIBLE_BOTTOM_TABS])
            val next = if (tab in current) {
                if (current.size <= 1) return@edit
                current - tab
            } else {
                current + tab
            }
            prefs[Keys.VISIBLE_BOTTOM_TABS] = encodeVisibleTabs(next)
            val curStartup = runCatching {
                StartupTabPreference.valueOf(prefs[Keys.STARTUP_TAB] ?: StartupTabPreference.CALCULATOR.name)
            }.getOrDefault(StartupTabPreference.CALCULATOR)
            if (curStartup !in next) {
                prefs[Keys.STARTUP_TAB] = StartupTabPreference.entries.first { it in next }.name
            }
        }
    }

    suspend fun resetVisibleBottomTabs() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.VISIBLE_BOTTOM_TABS)
        }
    }

    suspend fun setMemory(value: Double, hasMemory: Boolean) {
        context.dataStore.edit {
            it[Keys.MEMORY_VALUE] = value
            it[Keys.HAS_MEMORY] = hasMemory
        }
    }

    suspend fun setCustomCurrencyRate(currencyId: String, ratePerUsd: Double) {
        if (currencyId == "usd" || !ratePerUsd.isFinite() || ratePerUsd <= 0.0) return
        context.dataStore.edit { prefs ->
            val current = decodeRates(prefs[Keys.CUSTOM_CURRENCY_RATES]).toMutableMap()
            current[currencyId] = ratePerUsd
            prefs[Keys.CUSTOM_CURRENCY_RATES] = encodeRates(current)
        }
    }

    suspend fun resetCurrencyRates() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.CUSTOM_CURRENCY_RATES)
        }
    }

    suspend fun saveCustomFormula(name: String, expression: String) {
        val cleanName = name.trim()
        val cleanExpr = expression.trim()
        if (cleanName.isEmpty() || cleanExpr.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = decodeFormulas(prefs[Keys.CUSTOM_FORMULAS]).toMutableList()
            current.add(0, CustomFormula(UUID.randomUUID().toString(), cleanName, cleanExpr))
            prefs[Keys.CUSTOM_FORMULAS] = encodeFormulas(current.take(40))
        }
    }

    suspend fun deleteCustomFormula(id: String) {
        context.dataStore.edit { prefs ->
            val current = decodeFormulas(prefs[Keys.CUSTOM_FORMULAS]).filterNot { it.id == id }
            prefs[Keys.CUSTOM_FORMULAS] = encodeFormulas(current)
        }
    }

    suspend fun saveCustomUnit(
        categoryName: String,
        name: String,
        symbol: String,
        factorToBase: Double
    ) {
        val cleanName = name.trim()
        val cleanSym = symbol.trim()
        if (cleanName.isEmpty() || cleanSym.isEmpty() || !factorToBase.isFinite() || factorToBase <= 0.0) return
        context.dataStore.edit { prefs ->
            val current = decodeCustomUnits(prefs[Keys.CUSTOM_UNITS]).toMutableList()
            current.add(
                0,
                CustomUnitSpec(
                    id = "custom_${UUID.randomUUID()}",
                    categoryName = categoryName,
                    name = cleanName,
                    symbol = cleanSym,
                    factorToBase = factorToBase
                )
            )
            prefs[Keys.CUSTOM_UNITS] = encodeCustomUnits(current.take(60))
        }
    }

    suspend fun deleteCustomUnit(id: String) {
        context.dataStore.edit { prefs ->
            val current = decodeCustomUnits(prefs[Keys.CUSTOM_UNITS]).filterNot { it.id == id }
            prefs[Keys.CUSTOM_UNITS] = encodeCustomUnits(current)
        }
    }

    suspend fun saveTapeEntries(entries: List<TapeEntry>) {
        val recalculated = TapeEngine.recalculate(entries.takeLast(60))
        context.dataStore.edit { prefs ->
            if (recalculated.isEmpty()) {
                prefs.remove(Keys.CALCULATOR_TAPE)
            } else {
                prefs[Keys.CALCULATOR_TAPE] = encodeTape(recalculated)
            }
        }
    }

    suspend fun setVariable(name: String, value: Double) {
        val key = name.trim().uppercase()
        if (key.length != 1 || key[0] !in 'A'..'Z' || !value.isFinite()) return
        context.dataStore.edit { prefs ->
            val current = decodeVariables(prefs[Keys.USER_VARIABLES]).toMutableMap()
            current[key] = value
            prefs[Keys.USER_VARIABLES] = encodeVariables(current)
        }
    }

    suspend fun clearVariable(name: String) {
        val key = name.trim().uppercase()
        context.dataStore.edit { prefs ->
            val current = decodeVariables(prefs[Keys.USER_VARIABLES]).toMutableMap()
            current.remove(key)
            if (current.isEmpty()) {
                prefs.remove(Keys.USER_VARIABLES)
            } else {
                prefs[Keys.USER_VARIABLES] = encodeVariables(current)
            }
        }
    }

    suspend fun clearAllVariables() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.USER_VARIABLES)
        }
    }

    private fun decodeRates(raw: String?): Map<String, Double> {
        if (raw.isNullOrBlank()) return emptyMap()
        val result = linkedMapOf<String, Double>()
        raw.split(";").forEach { entry ->
            val parts = entry.split("=")
            if (parts.size == 2) {
                val id = parts[0].trim()
                val rate = parts[1].trim().toDoubleOrNull()
                if (id.isNotEmpty() && id != "usd" && rate != null && rate.isFinite() && rate > 0.0) {
                    result[id] = rate
                }
            }
        }
        return result
    }

    private fun encodeRates(rates: Map<String, Double>): String =
        rates.entries.joinToString(";") { "${it.key}=${it.value}" }

    companion object {
        fun encodeFormulas(formulas: List<CustomFormula>): String {
            return formulas.joinToString(";") { f ->
                val n = URLEncoder.encode(f.name, "UTF-8")
                val e = URLEncoder.encode(f.expression, "UTF-8")
                val id = URLEncoder.encode(f.id, "UTF-8")
                "$id|$n|$e"
            }
        }

        fun decodeFormulas(raw: String?): List<CustomFormula> {
            if (raw.isNullOrBlank()) return emptyList()
            return raw.split(";").mapNotNull { token ->
                val parts = token.split("|")
                if (parts.size == 3) {
                    runCatching {
                        CustomFormula(
                            id = URLDecoder.decode(parts[0], "UTF-8"),
                            name = URLDecoder.decode(parts[1], "UTF-8"),
                            expression = URLDecoder.decode(parts[2], "UTF-8")
                        )
                    }.getOrNull()
                } else null
            }
        }

        fun encodeCustomUnits(units: List<CustomUnitSpec>): String {
            return units.joinToString(";") { u ->
                val id = URLEncoder.encode(u.id, "UTF-8")
                val cat = URLEncoder.encode(u.categoryName, "UTF-8")
                val name = URLEncoder.encode(u.name, "UTF-8")
                val sym = URLEncoder.encode(u.symbol, "UTF-8")
                "$id|$cat|$name|$sym|${u.factorToBase}"
            }
        }

        fun decodeCustomUnits(raw: String?): List<CustomUnitSpec> {
            if (raw.isNullOrBlank()) return emptyList()
            return raw.split(";").mapNotNull { token ->
                val parts = token.split("|")
                if (parts.size == 5) {
                    runCatching {
                        val factor = parts[4].toDoubleOrNull() ?: return@runCatching null
                        if (!factor.isFinite() || factor <= 0.0) return@runCatching null
                        CustomUnitSpec(
                            id = URLDecoder.decode(parts[0], "UTF-8"),
                            categoryName = URLDecoder.decode(parts[1], "UTF-8"),
                            name = URLDecoder.decode(parts[2], "UTF-8"),
                            symbol = URLDecoder.decode(parts[3], "UTF-8"),
                            factorToBase = factor
                        )
                    }.getOrNull()
                } else null
            }
        }

        fun encodeTape(entries: List<TapeEntry>): String {
            return entries.joinToString(";") { e ->
                val id = URLEncoder.encode(e.id, "UTF-8")
                val label = URLEncoder.encode(e.label, "UTF-8")
                val op = e.operator.name
                "$id|$label|$op|${e.value}"
            }
        }

        fun decodeTape(raw: String?): List<TapeEntry> {
            if (raw.isNullOrBlank()) return emptyList()
            val parsed = raw.split(";").mapNotNull { token ->
                val parts = token.split("|")
                if (parts.size == 4) {
                    runCatching {
                        val v = parts[3].toDoubleOrNull() ?: return@runCatching null
                        val op = runCatching { TapeOperator.valueOf(parts[2]) }.getOrDefault(TapeOperator.ADD)
                        TapeEntry(
                            id = URLDecoder.decode(parts[0], "UTF-8"),
                            label = URLDecoder.decode(parts[1], "UTF-8"),
                            operator = op,
                            value = v
                        )
                    }.getOrNull()
                } else null
            }
            return TapeEngine.recalculate(parsed)
        }

        fun encodeVisibleTabs(tabs: Set<StartupTabPreference>): String {
            val ordered = StartupTabPreference.entries.filter { it in tabs }
            val safe = ordered.ifEmpty { listOf(StartupTabPreference.CALCULATOR) }
            return safe.joinToString(",") { it.name }
        }

        fun decodeVisibleTabs(raw: String?): Set<StartupTabPreference> {
            if (raw.isNullOrBlank()) return StartupTabPreference.entries.toSet()
            val parsed = raw.split(",").mapNotNull { token ->
                runCatching { StartupTabPreference.valueOf(token.trim()) }.getOrNull()
            }.toSet()
            return parsed.ifEmpty { setOf(StartupTabPreference.CALCULATOR) }
        }

        fun encodeVariables(variables: Map<String, Double>): String {
            return variables.entries
                .filter { it.key.length == 1 && it.key[0] in 'A'..'Z' && it.value.isFinite() }
                .sortedBy { it.key }
                .joinToString(";") { "${it.key}=${it.value}" }
        }

        fun decodeVariables(raw: String?): Map<String, Double> {
            if (raw.isNullOrBlank()) return emptyMap()
            val out = linkedMapOf<String, Double>()
            raw.split(";").forEach { token ->
                val parts = token.split("=")
                if (parts.size == 2) {
                    val key = parts[0].trim().uppercase()
                    val v = parts[1].trim().toDoubleOrNull()
                    if (key.length == 1 && key[0] in 'A'..'Z' && v != null && v.isFinite()) {
                        out[key] = v
                    }
                }
            }
            return out
        }
    }
}
