package com.eshopmine.app.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.eshopmine.app.data.repository.RecordRepository
import com.eshopmine.app.model.Record
import com.eshopmine.app.ui.navigation.AppRoute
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

sealed interface SearchUiState {
    data object Loading : SearchUiState
    data class Success(
        val query: String,
        val records: List<Record>,
        val isRefreshing: Boolean = false,
        val isMutating: Boolean = false,
    ) : SearchUiState
    data class Error(val query: String, val message: String) : SearchUiState
}

sealed interface SearchEvent {
    data class Snackbar(val message: String, val isError: Boolean) : SearchEvent
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val recordRepository: RecordRepository,
) : ViewModel() {

    private var activeQuery: String = savedStateHandle.toRoute<AppRoute.Search>().query

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Loading)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SearchEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<SearchEvent> = _events.asSharedFlow()

    init {
        executeSearch(activeQuery, isPullRefresh = false)
        viewModelScope.launch {
            recordRepository.dataVersion
                .drop(1)
                .collect {
                    executeSearch(activeQuery, isPullRefresh = false)
                }
        }
    }

    fun updateQueryAndSearch(newQuery: String) {
        if (newQuery == activeQuery && _uiState.value !is SearchUiState.Error) return
        activeQuery = newQuery
        executeSearch(newQuery, isPullRefresh = false)
    }

    fun refresh() {
        executeSearch(activeQuery, isPullRefresh = true)
    }

    fun retry() {
        executeSearch(activeQuery, isPullRefresh = false)
    }

    fun deleteRecord(recordId: String) {
        val current = _uiState.value
        if (current is SearchUiState.Success) {
            _uiState.value = current.copy(isMutating = true)
        }

        viewModelScope.launch {
            recordRepository.delete(recordId)
                .onSuccess {
                    val latest = _uiState.value
                    if (latest is SearchUiState.Success) {
                        _uiState.value = latest.copy(
                            records = latest.records.filterNot { it.id == recordId },
                            isMutating = false,
                        )
                    }
                    _events.tryEmit(
                        SearchEvent.Snackbar(
                            message = "Transaction deleted successfully",
                            isError = false,
                        ),
                    )
                }
                .onFailure { error ->
                    val latest = _uiState.value
                    if (latest is SearchUiState.Success) {
                        _uiState.value = latest.copy(isMutating = false)
                    }
                    _events.tryEmit(
                        SearchEvent.Snackbar(
                            message = error.message ?: "Failed to delete transaction",
                            isError = true,
                        ),
                    )
                }
        }
    }

    private fun executeSearch(query: String, isPullRefresh: Boolean) {
        viewModelScope.launch {
            val current = _uiState.value
            if (isPullRefresh && current is SearchUiState.Success) {
                _uiState.value = current.copy(isRefreshing = true)
            } else {
                _uiState.value = SearchUiState.Loading
            }

            recordRepository.search(query)
                .onSuccess { records ->
                    _uiState.value = SearchUiState.Success(
                        query = query,
                        records = records,
                    )
                }
                .onFailure { error ->
                    val msg = error.message ?: "Search request failed"
                    if (current is SearchUiState.Success && isPullRefresh) {
                        _uiState.value = current.copy(isRefreshing = false)
                        _events.tryEmit(SearchEvent.Snackbar(message = msg, isError = true))
                    } else {
                        _uiState.value = SearchUiState.Error(query = query, message = msg)
                    }
                }
        }
    }
}
