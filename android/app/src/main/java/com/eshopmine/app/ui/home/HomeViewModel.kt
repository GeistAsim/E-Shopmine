package com.eshopmine.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eshopmine.app.data.repository.RecordRepository
import com.eshopmine.app.model.Record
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

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(
        val records: List<Record>,
        val isRefreshing: Boolean = false,
        val isMutating: Boolean = false,
    ) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

sealed interface HomeEvent {
    data class Snackbar(val message: String, val isError: Boolean) : HomeEvent
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val recordRepository: RecordRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<HomeEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<HomeEvent> = _events.asSharedFlow()

    init {
        loadHome(isPullRefresh = false)
        viewModelScope.launch {
            recordRepository.dataVersion
                .drop(1)
                .collect {
                    loadHome(isPullRefresh = false)
                }
        }
    }

    fun refresh() {
        loadHome(isPullRefresh = true)
    }

    fun retry() {
        loadHome(isPullRefresh = false)
    }

    fun deleteRecord(recordId: String) {
        val current = _uiState.value
        if (current is HomeUiState.Success) {
            _uiState.value = current.copy(isMutating = true)
        }

        viewModelScope.launch {
            recordRepository.delete(recordId)
                .onSuccess {
                    val latest = _uiState.value
                    if (latest is HomeUiState.Success) {
                        _uiState.value = latest.copy(
                            records = latest.records.filterNot { it.id == recordId },
                            isMutating = false,
                        )
                    }
                    _events.tryEmit(
                        HomeEvent.Snackbar(
                            message = "Transaction deleted successfully",
                            isError = false,
                        ),
                    )
                }
                .onFailure { error ->
                    val latest = _uiState.value
                    if (latest is HomeUiState.Success) {
                        _uiState.value = latest.copy(isMutating = false)
                    }
                    _events.tryEmit(
                        HomeEvent.Snackbar(
                            message = error.message ?: "Failed to delete transaction",
                            isError = true,
                        ),
                    )
                }
        }
    }

    private fun loadHome(isPullRefresh: Boolean) {
        viewModelScope.launch {
            val current = _uiState.value
            if (isPullRefresh && current is HomeUiState.Success) {
                _uiState.value = current.copy(isRefreshing = true)
            } else if (current !is HomeUiState.Success) {
                _uiState.value = HomeUiState.Loading
            }

            recordRepository.fetchHome()
                .onSuccess { records ->
                    _uiState.value = HomeUiState.Success(records = records)
                }
                .onFailure { error ->
                    val msg = error.message ?: "Unable to fetch data"
                    if (current is HomeUiState.Success && isPullRefresh) {
                        _uiState.value = current.copy(isRefreshing = false)
                        _events.tryEmit(HomeEvent.Snackbar(message = msg, isError = true))
                    } else {
                        _uiState.value = HomeUiState.Error(message = msg)
                    }
                }
        }
    }
}
