package com.eshopmine.app.data.remote

import com.eshopmine.app.data.local.TokenStore
import com.eshopmine.app.data.remote.dto.RefreshResponse
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Named

class TokenRefreshInterceptor @Inject constructor(
    private val tokenStore: TokenStore,
    private val errorParser: ApiErrorParser,
    @RefreshHttpClient private val refreshClient: OkHttpClient,
    @Named("apiBaseUrl") private val apiBaseUrl: String,
    private val json: Json,
    private val sessionEventNotifier: SessionEventNotifier,
) : Interceptor {

    private val refreshLock = Any()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        val isLoginEndpoint =
            request.method.equals("POST", ignoreCase = true) &&
                request.url.encodedPath.endsWith("/token")
        val isRefreshEndpoint =
            request.url.encodedPath.endsWith("/refresh/token")

        if (isLoginEndpoint || isRefreshEndpoint) {
            return response
        }

        handleTerminalAuthError(response)?.let { return it }

        if (response.code != 400) {
            return response
        }

        val bodyText = runCatching { response.peekBody(MAX_PEEK_BYTES).string() }.getOrNull()
        if (!errorParser.isExpiredToken(response.code, bodyText)) {
            return response
        }

        val sentToken = request.header("Authorization")
            ?.removePrefix("Bearer ")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: return response

        val newToken = obtainRefreshedToken(sentToken) ?: return response

        response.close()
        val retriedRequest = request.newBuilder()
            .header("Authorization", "Bearer $newToken")
            .build()
        val retriedResponse = chain.proceed(retriedRequest)
        handleTerminalAuthError(retriedResponse)
        return retriedResponse
    }

    private fun handleTerminalAuthError(response: Response): Response? {
        if (response.code == 401) {
            tokenStore.clearAllSync()
            sessionEventNotifier.notifyInvalidated(null)
            return response
        }

        if (response.code == 400) {
            val bodyText = runCatching { response.peekBody(MAX_PEEK_BYTES).string() }.getOrNull()
            if (errorParser.isInactiveUser(response.code, bodyText)) {
                tokenStore.clearAllSync()
                sessionEventNotifier.notifyInvalidated("Account not activated")
                return response
            }
        }
        return null
    }

    private fun obtainRefreshedToken(failedToken: String): String? {
        synchronized(refreshLock) {
            val latestToken = tokenStore.getActiveTokenSync()
            if (!latestToken.isNullOrBlank() && latestToken != failedToken) {
                return latestToken
            }

            val refreshUrl = apiBaseUrl.toHttpUrl().resolve("refresh/token") ?: return null
            val refreshRequest = Request.Builder()
                .url(refreshUrl)
                .get()
                .header("Authorization", "Bearer $failedToken")
                .build()

            val refreshResponse = runCatching {
                refreshClient.newCall(refreshRequest).execute()
            }.getOrNull() ?: run {
                tokenStore.clearAllSync()
                sessionEventNotifier.notifyInvalidated(null)
                return null
            }

            return refreshResponse.use { resp ->
                if (resp.code == 201) {
                    val rawBody = resp.body?.string().orEmpty()
                    val parsed = runCatching {
                        json.decodeFromString<RefreshResponse>(rawBody)
                    }.getOrNull()
                    val freshToken = parsed?.accessToken?.takeIf { it.isNotBlank() }
                    if (freshToken != null) {
                        tokenStore.saveTokenSync(freshToken, parsed.admin)
                        return@use freshToken
                    }
                }
                // Covers 200 ("Previous Token is Valid!!!"), 400, 401, or malformed payload.
                tokenStore.clearAllSync()
                sessionEventNotifier.notifyInvalidated(null)
                null
            }
        }
    }

    companion object {
        private const val MAX_PEEK_BYTES = 64L * 1024L
    }
}
