package com.eshopmine.app.ui.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.eshopmine.app.data.remote.dto.CreateLogRequest
import com.eshopmine.app.data.remote.dto.UpdateLogRequest
import com.eshopmine.app.data.repository.RecordRepository
import com.eshopmine.app.ui.navigation.AppRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class FormState(
    val isEditMode: Boolean = false,
    val isInitializing: Boolean = false,
    val loadError: String? = null,
    val id: String = "",
    val month: String = "",
    val name: String = "",
    val contact: String = "",
    val service: String = "",
    val serviceType: String = "",
    val applicationId: String = "NA",
    val createdAt: String = "Default",
    val govtFee: String = "0",
    val serviceCharge: String = "0",
    val due: String = "0",
    val nameError: String? = null,
    val contactError: String? = null,
    val serviceError: String? = null,
    val serviceTypeError: String? = null,
    val govtFeeError: String? = null,
    val serviceChargeError: String? = null,
    val dueError: String? = null,
    val isSubmitting: Boolean = false,
) {
    val totalAmount: Int
        get() = (govtFee.trim().toIntOrNull() ?: 0) + (serviceCharge.trim().toIntOrNull() ?: 0)

    val isBackdatedNewRecord: Boolean
        get() {
            if (isEditMode || createdAt.equals("Default", ignoreCase = true)) return false
            val parsedDate = runCatching { LocalDate.parse(createdAt, DateTimeFormatter.ISO_LOCAL_DATE) }
                .getOrNull() ?: return false
            return YearMonth.from(parsedDate) != YearMonth.now()
        }
}

sealed interface FormEvent {
    data class Saved(val message: String) : FormEvent
    data class Error(val message: String) : FormEvent
}

@HiltViewModel
class LogFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val recordRepository: RecordRepository,
) : ViewModel() {

    private val recordId: String? = savedStateHandle.toRoute<AppRoute.Form>().recordId

    private val _uiState = MutableStateFlow(
        FormState(
            isEditMode = !recordId.isNullOrBlank(),
            isInitializing = !recordId.isNullOrBlank(),
        ),
    )
    val uiState: StateFlow<FormState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<FormEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<FormEvent> = _events.asSharedFlow()

    init {
        if (!recordId.isNullOrBlank()) {
            loadRecordForEdit(recordId)
        }
    }

    fun retryLoad() {
        val id = recordId ?: return
        loadRecordForEdit(id)
    }

    private fun loadRecordForEdit(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isInitializing = true, loadError = null) }
            recordRepository.getRecordById(id)
                .onSuccess { record ->
                    if (record == null) {
                        _uiState.update {
                            it.copy(
                                isInitializing = false,
                                loadError = "Transaction record could not be found.",
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isInitializing = false,
                                loadError = null,
                                id = record.id,
                                month = record.month,
                                name = record.name,
                                contact = record.contact,
                                service = record.service,
                                serviceType = record.serviceType,
                                applicationId = record.applicationId,
                                createdAt = record.createdAt,
                                govtFee = (record.govtFee ?: 0).toString(),
                                serviceCharge = (record.serviceCharge ?: 0).toString(),
                                due = record.due.toString(),
                            )
                        }
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isInitializing = false,
                            loadError = error.message ?: "Unable to load transaction.",
                        )
                    }
                }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, nameError = null) }
    fun onContactChange(value: String) = _uiState.update { it.copy(contact = value, contactError = null) }
    fun onServiceChange(value: String) = _uiState.update { it.copy(service = value, serviceError = null) }
    fun onServiceTypeChange(value: String) = _uiState.update { it.copy(serviceType = value, serviceTypeError = null) }
    fun onApplicationIdChange(value: String) = _uiState.update { it.copy(applicationId = value) }
    fun onCreatedAtSelected(value: String) = _uiState.update { it.copy(createdAt = value) }

    fun onGovtFeeChange(value: String) {
        _uiState.update { it.copy(govtFee = value, govtFeeError = null) }
    }

    fun onServiceChargeChange(value: String) {
        _uiState.update { it.copy(serviceCharge = value, serviceChargeError = null) }
    }

    fun onDueChange(value: String) {
        _uiState.update { it.copy(due = value, dueError = null) }
    }

    fun submit() {
        val current = _uiState.value
        if (current.isSubmitting || current.isInitializing) return

        val validated = validate(current)
        _uiState.value = validated
        if (hasErrors(validated)) return

        val govtFeeInt = parseMoneyField(validated.govtFee) ?: 0
        val serviceChargeInt = parseMoneyField(validated.serviceCharge) ?: 0
        val dueInt = parseMoneyField(validated.due) ?: 0
        val cleanAppId = validated.applicationId.trim().ifEmpty { "NA" }
        val cleanCreatedAt = validated.createdAt.trim().ifEmpty { "Default" }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }

            val result = if (validated.isEditMode) {
                recordRepository.update(
                    UpdateLogRequest(
                        id = validated.id,
                        name = validated.name.trim(),
                        contact = validated.contact.trim(),
                        service = validated.service.trim(),
                        serviceType = validated.serviceType.trim(),
                        govtFee = govtFeeInt,
                        serviceCharge = serviceChargeInt,
                        month = validated.month,
                        createdAt = cleanCreatedAt,
                        applicationId = cleanAppId,
                        due = dueInt,
                    ),
                )
            } else {
                recordRepository.create(
                    CreateLogRequest(
                        name = validated.name.trim(),
                        contact = validated.contact.trim(),
                        service = validated.service.trim(),
                        serviceType = validated.serviceType.trim(),
                        govtFee = govtFeeInt,
                        serviceCharge = serviceChargeInt,
                        createdAt = cleanCreatedAt,
                        applicationId = cleanAppId,
                        due = dueInt,
                    ),
                )
            }

            result
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false) }
                    val message = if (validated.isEditMode) {
                        "Transaction updated successfully"
                    } else {
                        "Transaction added successfully"
                    }
                    _events.tryEmit(FormEvent.Saved(message))
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isSubmitting = false) }
                    _events.tryEmit(
                        FormEvent.Error(
                            error.message ?: "Unable to save transaction",
                        ),
                    )
                }
        }
    }

    private fun validate(state: FormState): FormState {
        val nameErr = if (state.name.isBlank()) "Full name is required" else null
        val contactErr = if (state.contact.isBlank()) "Contact number is required" else null
        val serviceErr = if (state.service.isBlank()) "Service is required" else null
        val serviceTypeErr = if (state.serviceType.isBlank()) "Service type is required" else null
        val govtFeeErr = validateMoney(state.govtFee)
        val serviceChargeErr = validateMoney(state.serviceCharge)
        val dueErr = validateMoney(state.due)

        return state.copy(
            nameError = nameErr,
            contactError = contactErr,
            serviceError = serviceErr,
            serviceTypeError = serviceTypeErr,
            govtFeeError = govtFeeErr,
            serviceChargeError = serviceChargeErr,
            dueError = dueErr,
        )
    }

    private fun validateMoney(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val parsed = trimmed.toIntOrNull()
        return if (parsed == null || parsed < 0) {
            "Enter a non-negative whole number"
        } else {
            null
        }
    }

    private fun parseMoneyField(raw: String): Int? {
        val trimmed = raw.trim()
        return if (trimmed.isEmpty()) 0 else trimmed.toIntOrNull()
    }

    private fun hasErrors(state: FormState): Boolean = listOfNotNull(
        state.nameError,
        state.contactError,
        state.serviceError,
        state.serviceTypeError,
        state.govtFeeError,
        state.serviceChargeError,
        state.dueError,
    ).isNotEmpty()
}
