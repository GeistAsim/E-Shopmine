package com.eshopmine.app.data.remote

import com.eshopmine.app.model.ApiError
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiErrorParser @Inject constructor(
    private val json: Json,
) {
    fun parseMessage(code: Int, rawBody: String?): String {
        val trimmed = rawBody?.trim().orEmpty()
        if (trimmed.isEmpty()) {
            return fallbackMessage(code)
        }

        val parsed = runCatching {
            val element = json.parseToJsonElement(trimmed)
            when (element) {
                is JsonPrimitive -> element.contentOrNull
                is JsonObject -> {
                    when (val detail = element["detail"]) {
                        is JsonPrimitive -> detail.contentOrNull
                        is JsonArray -> detail.mapNotNull { item ->
                            item.jsonObject["msg"]?.jsonPrimitive?.contentOrNull
                        }.joinToString("; ").ifBlank { null }
                        else -> null
                    }
                }
                else -> null
            }
        }.getOrNull()

        return parsed?.takeIf { it.isNotBlank() }
            ?: if (!trimmed.startsWith("<")) trimmed else fallbackMessage(code)
    }

    fun toApiError(throwable: Throwable): ApiError = when (throwable) {
        is ApiError -> throwable
        is HttpException -> {
            val code = throwable.code()
            val rawBody = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull()
            ApiError(
                code = code,
                message = parseMessage(code, rawBody),
                detail = rawBody,
            )
        }
        is SocketTimeoutException -> ApiError(
            code = -1,
            message = "Server is waking up or timed out. Please try again.",
        )
        is IOException -> ApiError(
            code = -1,
            message = "Network error. Check your connection and try again.",
        )
        else -> ApiError(
            code = -1,
            message = throwable.message ?: "Unexpected error occurred.",
        )
    }

    fun isExpiredToken(code: Int, rawBody: String?): Boolean =
        code == 400 && parseMessage(code, rawBody) == EXPIRED_TOKEN_DETAIL

    fun isInactiveUser(code: Int, rawBody: String?): Boolean =
        code == 400 && parseMessage(code, rawBody) == INACTIVE_USER_DETAIL

    private fun fallbackMessage(code: Int): String = when (code) {
        401 -> "Session expired. Please log in again."
        403 -> "You are not allowed to perform this action."
        404 -> "Not found."
        405 -> "Administrator permission required."
        422 -> "Please check your input fields."
        in 500..599 -> "Server error (HTTP $code). Please try again."
        else -> "Request failed (HTTP $code)."
    }

    companion object {
        const val EXPIRED_TOKEN_DETAIL = "Token has expired!!!"
        const val INACTIVE_USER_DETAIL = "Inactive User"
        const val PREVIOUS_TOKEN_VALID_MESSAGE = "Previous Token is Valid!!!"
    }
}
