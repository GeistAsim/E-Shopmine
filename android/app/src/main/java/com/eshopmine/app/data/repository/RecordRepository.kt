package com.eshopmine.app.data.repository

import com.eshopmine.app.data.remote.ApiErrorParser
import com.eshopmine.app.data.remote.ShopApi
import com.eshopmine.app.data.remote.dto.CreateLogRequest
import com.eshopmine.app.data.remote.dto.DeleteRequest
import com.eshopmine.app.data.remote.dto.UpdateLogRequest
import com.eshopmine.app.model.Record
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecordRepository @Inject constructor(
    private val api: ShopApi,
    private val errorParser: ApiErrorParser,
) {
    private val _cachedRecords = MutableStateFlow<List<Record>>(emptyList())
    val cachedRecords: StateFlow<List<Record>> = _cachedRecords.asStateFlow()

    private val _dataVersion = MutableStateFlow(0)
    val dataVersion: StateFlow<Int> = _dataVersion.asStateFlow()

    suspend fun fetchHome(): Result<List<Record>> {
        return try {
            val records = api.home().map { it.toDomain() }
            _cachedRecords.value = records
            Result.success(records)
        } catch (throwable: Throwable) {
            if (throwable is HttpException && throwable.code() == 404) {
                _cachedRecords.value = emptyList()
                Result.success(emptyList())
            } else {
                Result.failure(errorParser.toApiError(throwable))
            }
        }
    }

    suspend fun search(rawQuery: String): Result<List<Record>> {
        val formattedQuery = formatSearchQuery(rawQuery)
        if (formattedQuery.isEmpty()) {
            return Result.success(emptyList())
        }

        return try {
            val records = api.search(formattedQuery).map { it.toDomain() }
            mergeIntoCache(records)
            Result.success(records)
        } catch (throwable: Throwable) {
            if (throwable is HttpException && throwable.code() == 404) {
                Result.success(emptyList())
            } else {
                Result.failure(errorParser.toApiError(throwable))
            }
        }
    }

    suspend fun getRecordById(recordId: String): Result<Record?> {
        _cachedRecords.value.firstOrNull { it.id == recordId }?.let {
            return Result.success(it)
        }

        return try {
            val matches = api.search(recordId).map { it.toDomain() }
            val exact = matches.firstOrNull { it.id == recordId }
            if (exact != null) {
                mergeIntoCache(listOf(exact))
            }
            Result.success(exact)
        } catch (throwable: Throwable) {
            if (throwable is HttpException && throwable.code() == 404) {
                Result.success(null)
            } else {
                Result.failure(errorParser.toApiError(throwable))
            }
        }
    }

    suspend fun create(request: CreateLogRequest): Result<String> {
        return try {
            val message = api.create(request)
            invalidate()
            Result.success(message)
        } catch (throwable: Throwable) {
            Result.failure(errorParser.toApiError(throwable))
        }
    }

    suspend fun update(request: UpdateLogRequest): Result<String> {
        return try {
            val message = api.update(request)
            invalidate()
            Result.success(message)
        } catch (throwable: Throwable) {
            Result.failure(errorParser.toApiError(throwable))
        }
    }

    suspend fun delete(recordId: String): Result<String> {
        return try {
            val message = api.delete(DeleteRequest(id = recordId))
            _cachedRecords.value = _cachedRecords.value.filterNot { it.id == recordId }
            Result.success(message)
        } catch (throwable: Throwable) {
            Result.failure(errorParser.toApiError(throwable))
        }
    }

    fun invalidate() {
        _dataVersion.value += 1
    }

    fun clear() {
        _cachedRecords.value = emptyList()
        _dataVersion.value = 0
    }

    private fun mergeIntoCache(records: List<Record>) {
        if (records.isEmpty()) return
        val incomingById = records.associateBy { it.id }
        val updatedExisting = _cachedRecords.value.map { incomingById[it.id] ?: it }
        val existingIds = updatedExisting.map { it.id }.toSet()
        val newRecords = records.filterNot { it.id in existingIds }
        _cachedRecords.value = updatedExisting + newRecords
    }

    companion object {
        fun formatSearchQuery(raw: String): String =
            raw.replace("/", " ")
                .trim()
                .split(Regex("\\s+"))
                .filter { it.isNotEmpty() }
                .joinToString("+")
    }
}
