package com.eshopmine.app.data.repository

import com.eshopmine.app.data.remote.ApiErrorParser
import com.eshopmine.app.data.remote.ShopApi
import com.eshopmine.app.model.SummaryBlock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SummaryRepository @Inject constructor(
    private val api: ShopApi,
    private val errorParser: ApiErrorParser,
) {
    private val _summary = MutableStateFlow<List<SummaryBlock>>(emptyList())
    val summary: StateFlow<List<SummaryBlock>> = _summary.asStateFlow()

    suspend fun fetchSummary(): Result<List<SummaryBlock>> {
        return try {
            val blocks = api.summary().map { it.toDomain() }
            _summary.value = blocks
            Result.success(blocks)
        } catch (throwable: Throwable) {
            Result.failure(errorParser.toApiError(throwable))
        }
    }

    fun clear() {
        _summary.value = emptyList()
    }
}
