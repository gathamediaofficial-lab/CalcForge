package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalculationHistoryEntity
import com.example.data.HistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class HistoryFilter {
    ALL, PINNED, SCIENTIFIC
}

enum class HistoryGroup {
    TODAY, YESTERDAY, EARLIER
}

data class HistoryUiState(
    val searchQuery: String = "",
    val filter: HistoryFilter = HistoryFilter.ALL,
    val totalCount: Int = 0,
    val groupedEntries: Map<HistoryGroup, List<CalculationHistoryEntity>> = emptyMap(),
    val isClearDialogOpen: Boolean = false,
    val isExportDialogOpen: Boolean = false,
    val editingNoteEntry: CalculationHistoryEntity? = null
)

class HistoryViewModel(
    private val repository: HistoryRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val filter = MutableStateFlow(HistoryFilter.ALL)
    private val clearDialogOpen = MutableStateFlow(false)
    private val exportDialogOpen = MutableStateFlow(false)
    private val editingNoteEntry = MutableStateFlow<CalculationHistoryEntity?>(null)

    val uiState: StateFlow<HistoryUiState> = combine(
        repository.historyFlow,
        searchQuery,
        filter,
        clearDialogOpen,
        exportDialogOpen,
        editingNoteEntry
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val entries = values[0] as List<CalculationHistoryEntity>
        val query = values[1] as String
        val activeFilter = values[2] as HistoryFilter
        val isClearOpen = values[3] as Boolean
        val isExportOpen = values[4] as Boolean
        val noteEntry = values[5] as CalculationHistoryEntity?

        val trimmedQuery = query.trim().lowercase()
        val filtered = entries.filter { entry ->
            val matchesFilter = when (activeFilter) {
                HistoryFilter.ALL -> true
                HistoryFilter.PINNED -> entry.isPinned
                HistoryFilter.SCIENTIFIC -> entry.isScientific
            }
            val matchesQuery = trimmedQuery.isEmpty() ||
                entry.expression.lowercase().contains(trimmedQuery) ||
                entry.result.lowercase().contains(trimmedQuery) ||
                entry.angleMode.lowercase().contains(trimmedQuery) ||
                entry.note.lowercase().contains(trimmedQuery)
            matchesFilter && matchesQuery
        }

        val grouped = linkedMapOf<HistoryGroup, MutableList<CalculationHistoryEntity>>()
        val startOfToday = startOfDayMillis(0)
        val startOfYesterday = startOfDayMillis(-1)

        for (item in filtered) {
            val bucket = when {
                item.timestamp >= startOfToday -> HistoryGroup.TODAY
                item.timestamp >= startOfYesterday -> HistoryGroup.YESTERDAY
                else -> HistoryGroup.EARLIER
            }
            grouped.getOrPut(bucket) { mutableListOf() }.add(item)
        }

        HistoryUiState(
            searchQuery = query,
            filter = activeFilter,
            totalCount = entries.size,
            groupedEntries = grouped,
            isClearDialogOpen = isClearOpen,
            isExportDialogOpen = isExportOpen,
            editingNoteEntry = noteEntry
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState()
    )

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
    }

    fun onFilterSelected(selected: HistoryFilter) {
        filter.value = selected
    }

    fun openClearDialog() {
        clearDialogOpen.value = true
    }

    fun dismissClearDialog() {
        clearDialogOpen.value = false
    }

    fun openExportDialog() {
        exportDialogOpen.value = true
    }

    fun dismissExportDialog() {
        exportDialogOpen.value = false
    }

    fun openNoteDialog(entry: CalculationHistoryEntity) {
        editingNoteEntry.value = entry
    }

    fun dismissNoteDialog() {
        editingNoteEntry.value = null
    }

    fun saveNote(id: Long, note: String) {
        editingNoteEntry.value = null
        viewModelScope.launch { repository.updateNote(id, note.trim()) }
    }

    fun togglePin(id: Long) {
        viewModelScope.launch { repository.togglePin(id) }
    }

    fun deleteEntry(id: Long) {
        viewModelScope.launch { repository.deleteById(id) }
    }

    fun clearUnpinned() {
        clearDialogOpen.value = false
        viewModelScope.launch { repository.clearUnpinned() }
    }

    fun clearAll() {
        clearDialogOpen.value = false
        viewModelScope.launch { repository.clearAll() }
    }

    fun buildCsvExport(): String {
        val visibleEntries = uiState.value.groupedEntries.values.flatten()
        return toCsv(visibleEntries)
    }

    private fun startOfDayMillis(dayOffset: Int): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, dayOffset)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    companion object {
        fun toCsv(entries: List<CalculationHistoryEntity>): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
            val sb = StringBuilder()
            sb.appendLine("Timestamp,Expression,Result,AngleMode,Scientific,Pinned,Label")
            entries.forEach { e ->
                val ts = sdf.format(Date(e.timestamp))
                sb.append(csvEscape(ts)).append(',')
                    .append(csvEscape(e.expression)).append(',')
                    .append(csvEscape(e.result)).append(',')
                    .append(csvEscape(e.angleMode)).append(',')
                    .append(e.isScientific).append(',')
                    .append(e.isPinned).append(',')
                    .append(csvEscape(e.note))
                    .appendLine()
            }
            return sb.toString()
        }

        private fun csvEscape(raw: String): String {
            val needsQuotes = raw.contains(',') || raw.contains('"') || raw.contains('\n') || raw.contains('\r')
            if (!needsQuotes) return raw
            return "\"${raw.replace("\"", "\"\"")}\""
        }
    }
}
