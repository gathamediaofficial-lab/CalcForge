package com.example.ui.viewmodel

import androidx.compose.ui.text.TextRange
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.UserPreferencesRepository
import com.example.domain.ConversionEntry
import com.example.domain.CustomUnitSpec
import com.example.domain.MeasurementUnit
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs

enum class UnitPickerTarget {
    FROM, TO
}

data class ConverterUiState(
    val selectedCategory: UnitCategory = UnitCategory.LENGTH,
    val fromUnit: MeasurementUnit = UnitConverterEngine.defaultPair(UnitCategory.LENGTH).first,
    val toUnit: MeasurementUnit = UnitConverterEngine.defaultPair(UnitCategory.LENGTH).second,
    val inputText: String = "1",
    val inputSelection: TextRange = TextRange(1),
    val convertedFormatted: String = "",
    val convertedRaw: Double = 0.0,
    val formulaSummary: String = "",
    val allConversions: List<ConversionEntry> = emptyList(),
    val pickerTarget: UnitPickerTarget? = null,
    val showAllConversions: Boolean = false,
    val customCurrencyRates: Map<String, Double> = emptyMap(),
    val isRateEditorOpen: Boolean = false,
    val customUnits: List<CustomUnitSpec> = emptyList(),
    val isCustomUnitDialogOpen: Boolean = false
)

class ConverterViewModel(
    private val preferencesRepository: UserPreferencesRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(recompute(ConverterUiState()))
    val uiState: StateFlow<ConverterUiState> = _uiState.asStateFlow()

    init {
        if (preferencesRepository != null) {
            viewModelScope.launch {
                preferencesRepository.preferencesFlow.collect { prefs ->
                    _uiState.update { state ->
                        val available = UnitConverterEngine.resolveUnits(
                            state.selectedCategory,
                            prefs.customCurrencyRates,
                            prefs.customUnits
                        )
                        val (defFrom, defTo) = UnitConverterEngine.defaultPair(state.selectedCategory)
                        val nextFrom = available.firstOrNull { it.id == state.fromUnit.id } ?: defFrom
                        val nextTo = available.firstOrNull { it.id == state.toUnit.id } ?: defTo
                        recompute(
                            state.copy(
                                customCurrencyRates = prefs.customCurrencyRates,
                                customUnits = prefs.customUnits,
                                fromUnit = nextFrom,
                                toUnit = nextTo
                            )
                        )
                    }
                }
            }
        }
    }

    fun selectCategory(category: UnitCategory) {
        val (defaultFrom, defaultTo) = UnitConverterEngine.defaultPair(category)
        _uiState.update { state ->
            recompute(
                state.copy(
                    selectedCategory = category,
                    fromUnit = defaultFrom,
                    toUnit = defaultTo,
                    pickerTarget = null
                )
            )
        }
    }

    fun setInputFromCalculator(value: Double) {
        if (!value.isFinite()) return
        val clean = if (value == -0.0 || abs(value) < 1e-15) 0.0 else value
        val formatted = if (clean == 0.0) {
            "0"
        } else {
            val plain = BigDecimal.valueOf(clean)
                .round(MathContext(10, RoundingMode.HALF_UP))
                .stripTrailingZeros()
                .toPlainString()
            if (plain.length <= 16) plain else {
                BigDecimal.valueOf(clean)
                    .round(MathContext(7, RoundingMode.HALF_UP))
                    .stripTrailingZeros()
                    .toString()
                    .take(16)
            }
        }
        _uiState.update { state ->
            recompute(
                state.copy(
                    inputText = formatted,
                    inputSelection = TextRange(formatted.length)
                )
            )
        }
    }

    fun openRateEditor() {
        _uiState.update { it.copy(isRateEditorOpen = true) }
    }

    fun dismissRateEditor() {
        _uiState.update { it.copy(isRateEditorOpen = false) }
    }

    fun saveCurrencyRate(currencyId: String, ratePerUsd: Double) {
        if (currencyId == "usd" || !ratePerUsd.isFinite() || ratePerUsd <= 0.0) return
        _uiState.update { state ->
            val updatedRates = state.customCurrencyRates + (currencyId to ratePerUsd)
            recompute(state.copy(customCurrencyRates = updatedRates))
        }
        preferencesRepository?.let { repo ->
            viewModelScope.launch { repo.setCustomCurrencyRate(currencyId, ratePerUsd) }
        }
    }

    fun resetCurrencyRates() {
        _uiState.update { state ->
            recompute(state.copy(customCurrencyRates = emptyMap()))
        }
        preferencesRepository?.let { repo ->
            viewModelScope.launch { repo.resetCurrencyRates() }
        }
    }

    fun openCustomUnitDialog() {
        _uiState.update { it.copy(isCustomUnitDialogOpen = true) }
    }

    fun dismissCustomUnitDialog() {
        _uiState.update { it.copy(isCustomUnitDialogOpen = false) }
    }

    fun saveCustomUnit(
        name: String,
        symbol: String,
        multiplier: Double,
        referenceUnit: MeasurementUnit
    ): Boolean {
        val state = _uiState.value
        val factor = UnitConverterEngine.factorToBaseFromReference(
            referenceUnit = referenceUnit,
            multiplier = multiplier,
            customCurrencyRates = state.customCurrencyRates
        ) ?: return false

        val cleanName = name.trim()
        val cleanSym = symbol.trim()
        if (cleanName.isEmpty() || cleanSym.isEmpty()) return false

        _uiState.update { it.copy(isCustomUnitDialogOpen = false) }
        preferencesRepository?.let { repo ->
            viewModelScope.launch {
                repo.saveCustomUnit(
                    categoryName = state.selectedCategory.name,
                    name = cleanName,
                    symbol = cleanSym,
                    factorToBase = factor
                )
            }
        }
        return true
    }

    fun deleteCustomUnit(unitId: String) {
        preferencesRepository?.let { repo ->
            viewModelScope.launch { repo.deleteCustomUnit(unitId) }
        }
    }

    fun openUnitPicker(target: UnitPickerTarget) {
        _uiState.update { it.copy(pickerTarget = target) }
    }

    fun dismissUnitPicker() {
        _uiState.update { it.copy(pickerTarget = null) }
    }

    fun selectUnit(unit: MeasurementUnit) {
        _uiState.update { state ->
            val updated = when (state.pickerTarget) {
                UnitPickerTarget.FROM -> state.copy(fromUnit = unit, pickerTarget = null)
                UnitPickerTarget.TO -> state.copy(toUnit = unit, pickerTarget = null)
                null -> state
            }
            recompute(updated)
        }
    }

    fun swapUnits() {
        _uiState.update { state ->
            recompute(
                state.copy(
                    fromUnit = state.toUnit,
                    toUnit = state.fromUnit
                )
            )
        }
    }

    fun toggleAllConversions() {
        _uiState.update { it.copy(showAllConversions = !it.showAllConversions) }
    }

    fun onSelectionChanged(selection: TextRange) {
        _uiState.update { state ->
            state.copy(inputSelection = clampSelection(selection, state.inputText.length))
        }
    }

    fun onDigit(digit: String) {
        _uiState.update { state ->
            val text = state.inputText
            val sel = clampSelection(state.inputSelection, text.length)
            val start = sel.min
            val end = sel.max

            // Replace standalone "0" or "-0" cleanly when typing at the end
            if (text == "0" && start == 1 && end == 1) {
                return@update recompute(state.copy(inputText = digit, inputSelection = TextRange(digit.length)))
            }
            if (text == "-0" && start == 2 && end == 2) {
                val next = "-$digit"
                return@update recompute(state.copy(inputText = next, inputSelection = TextRange(next.length)))
            }

            val next = text.substring(0, start) + digit + text.substring(end)
            if (next.length > 16) return@update state
            recompute(
                state.copy(
                    inputText = next,
                    inputSelection = TextRange(start + digit.length)
                )
            )
        }
    }

    fun onDecimalPoint() {
        _uiState.update { state ->
            val text = state.inputText
            val sel = clampSelection(state.inputSelection, text.length)
            val start = sel.min
            val end = sel.max
            val remainingWithoutSelection = text.substring(0, start) + text.substring(end)
            if (remainingWithoutSelection.contains('.')) return@update state

            val prefix = text.substring(0, start)
            val insertion = if (prefix.isEmpty() || prefix == "-") "0." else "."
            val next = prefix + insertion + text.substring(end)
            recompute(
                state.copy(
                    inputText = next,
                    inputSelection = TextRange(start + insertion.length)
                )
            )
        }
    }

    fun onToggleSign() {
        _uiState.update { state ->
            val text = state.inputText
            val sel = clampSelection(state.inputSelection, text.length)
            val (next, nextSel) = if (text.startsWith("-")) {
                text.drop(1) to TextRange(
                    (sel.start - 1).coerceAtLeast(0),
                    (sel.end - 1).coerceAtLeast(0)
                )
            } else if (text == "0") {
                "-" to TextRange(1)
            } else {
                "-$text" to TextRange(sel.start + 1, sel.end + 1)
            }
            recompute(
                state.copy(
                    inputText = next,
                    inputSelection = clampSelection(nextSel, next.length)
                )
            )
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            val text = state.inputText
            val sel = clampSelection(state.inputSelection, text.length)
            val (afterDelete, nextCursor) = if (!sel.collapsed) {
                text.removeRange(sel.min, sel.max) to sel.min
            } else {
                val cursor = sel.start
                if (cursor == 0) return@update state
                text.removeRange(cursor - 1, cursor) to (cursor - 1)
            }

            if (afterDelete.isEmpty() || afterDelete == "-") {
                recompute(state.copy(inputText = "0", inputSelection = TextRange(1)))
            } else {
                recompute(
                    state.copy(
                        inputText = afterDelete,
                        inputSelection = TextRange(nextCursor.coerceIn(0, afterDelete.length))
                    )
                )
            }
        }
    }

    fun onClear() {
        _uiState.update { state ->
            recompute(state.copy(inputText = "0", inputSelection = TextRange(1)))
        }
    }

    private fun clampSelection(sel: TextRange, length: Int): TextRange = TextRange(
        start = sel.start.coerceIn(0, length),
        end = sel.end.coerceIn(0, length)
    )

    private fun recompute(state: ConverterUiState): ConverterUiState {
        val numeric = state.inputText.toDoubleOrNull() ?: 0.0
        val rates = state.customCurrencyRates
        val converted = UnitConverterEngine.convert(numeric, state.fromUnit, state.toUnit, rates)
        return state.copy(
            convertedRaw = converted,
            convertedFormatted = UnitConverterEngine.formatConvertedValue(converted),
            formulaSummary = UnitConverterEngine.formulaSummary(state.fromUnit, state.toUnit, rates),
            allConversions = UnitConverterEngine.convertToAll(numeric, state.fromUnit, rates, state.customUnits)
        )
    }
}
