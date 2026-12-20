package com.eshopmine.app.ui.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eshopmine.app.data.repository.RecordRepository
import com.eshopmine.app.data.repository.SummaryRepository
import com.eshopmine.app.model.SummaryBlock
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SummaryUiState {
    data object Loading : SummaryUiState
    data class Success(
        val blocks: List<SummaryBlock>,
        val isRefreshing: Boolean = false,
    ) : SummaryUiState
    data class Error(val message: String) : SummaryUiState
}

sealed interface SummaryEvent {
    data class Snackbar(val message: String, val isError: Boolean) : SummaryEvent
}

@HiltViewModel
class SummaryViewModel @Inject constructor(
    private val summaryRepository: SummaryRepository,
    private val recordRepository: RecordRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<SummaryUiState>(SummaryUiState.Loading)
    val uiState: StateFlow<SummaryUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SummaryEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<SummaryEvent> = _events.asSharedFlow()

    init {
        loadSummary(isPullRefresh = false)
        viewModelScope.launch {
            recordRepository.dataVersion
                .drop(1)
                .collect {
                    loadSummary(isPullRefresh = false)
                }
        }
    }

    fun refresh() {
        loadSummary(isPullRefresh = true)
    }

    fun retry() {
        loadSummary(isPullRefresh = false)
    }

    private fun loadSummary(isPullRefresh: Boolean) {
        viewModelScope.launch {
            val current = _uiState.value
            if (isPullRefresh && current is SummaryUiState.Success) {
                _uiState.value = current.copy(isRefreshing = true)
            } else {
                _uiState.value = SummaryUiState.Loading
            }

            summaryRepository.fetchSummary()
                .onSuccess { blocks ->
                    _uiState.value = SummaryUiState.Success(blocks = blocks)
                }
                .onFailure { error ->
                    val msg = error.message ?: "Failed to fetch finance summary"
                    if (current is SummaryUiState.Success && isPullRefresh) {
                        _uiState.value = current.copy(isRefreshing = false)
                        _events.tryEmit(SummaryEvent.Snackbar(message = msg, isError = true))
                    } else {
                        _uiState.value = SummaryUiState.Error(message = msg)
                    }
                }
        }
    }
}
