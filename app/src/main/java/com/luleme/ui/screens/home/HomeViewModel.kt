package com.luleme.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luleme.domain.model.Record
import com.luleme.domain.model.RecordType
import com.luleme.domain.repository.RecordRepository
import com.luleme.domain.repository.UserSettingsRepository
import com.luleme.domain.util.RestStreak
import com.luleme.ui.util.observeLocalDates
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(
        val todayRecords: List<Record>,
        val todayTakeoffCount: Int,
        val hasRestToday: Boolean,
        val weekCount: Int,
        val restStreak: Int,
        val age: Int
    ) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val recordRepository: RecordRepository,
    private val userSettingsRepository: UserSettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeData()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeData() {
        viewModelScope.launch {
            try {
                observeLocalDates().flatMapLatest { today ->
                    val todayString = today.format(DateTimeFormatter.ISO_DATE)
                    val startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                    val endOfWeek = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
                    val age = userSettingsRepository.getSettings()?.age ?: 25

                    combine(
                        recordRepository.observeRecordsBetween(todayString, todayString),
                        recordRepository.observeRestRecordForDate(todayString),
                        recordRepository.observeDailyCountsBetween(
                            startOfWeek.format(DateTimeFormatter.ISO_DATE),
                            endOfWeek.format(DateTimeFormatter.ISO_DATE)
                        ),
                        recordRepository.observeTakeoffDates(),
                        recordRepository.observeRecordDates()
                    ) { todayRecords, restRecord, weekCounts, takeoffDates, allDates ->
                        val takeoffDateSet = takeoffDates.mapTo(mutableSetOf()) { LocalDate.parse(it) }
                        val firstRecordDate = allDates.firstOrNull()?.let { LocalDate.parse(it) }
                        HomeUiState.Success(
                            todayRecords = todayRecords,
                            todayTakeoffCount = todayRecords.count { it.type == RecordType.TAKEOFF },
                            hasRestToday = restRecord != null,
                            weekCount = weekCounts.values.sum(),
                            restStreak = RestStreak.currentRestStreak(takeoffDateSet, firstRecordDate, today),
                            age = age
                        )
                    }
                }.collect { state ->
                    _uiState.value = state
                }
            } catch (e: Exception) {
                // If we are already showing data (Success), don't replace it with an error screen on refresh failure.
                // Only show Error state if we have nothing to show.
                if (_uiState.value !is HomeUiState.Success) {
                    _uiState.value = HomeUiState.Error(e.message ?: "未知错误")
                } else {
                    // TODO: In a real app, we might want to emit a one-time event (like a Snackbar) here
                    // to notify the user that the refresh failed, without destroying the UI.
                    e.printStackTrace()
                }
            }
        }
    }

    fun recordToday() {
        viewModelScope.launch {
            try {
                recordRepository.addRecord()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun toggleRestToday() {
        viewModelScope.launch {
            try {
                val today = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
                recordRepository.toggleRestForDate(today)
            } catch (e: Exception) {
                // 打卡失败时保持现状，数据流刷新后自然纠正
                e.printStackTrace()
            }
        }
    }
}
