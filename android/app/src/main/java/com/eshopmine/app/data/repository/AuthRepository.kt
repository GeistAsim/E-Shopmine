package com.eshopmine.app.data.repository

import com.eshopmine.app.data.local.TokenStore
import com.eshopmine.app.data.remote.ApiErrorParser
import com.eshopmine.app.data.remote.SessionEventNotifier
import com.eshopmine.app.data.remote.ShopApi
import com.eshopmine.app.di.ApplicationScope
import com.eshopmine.app.model.AuthState
import com.eshopmine.app.model.Role
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

sealed interface AuthActionResult {
    data object Success : AuthActionResult
    data class Error(val message: String) : AuthActionResult
}

@Singleton
class AuthRepository @Inject constructor(
    private val api: ShopApi,
    private val tokenStore: TokenStore,
    private val errorParser: ApiErrorParser,
    private val recordRepository: RecordRepository,
    private val summaryRepository: SummaryRepository,
    private val sessionEventNotifier: SessionEventNotifier,
    @ApplicationScope private val appScope: CoroutineScope,
) {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        appScope.launch {
            sessionEventNotifier.events.collect { event ->
                clearLocalCaches()
                _authState.value = AuthState.Unauthenticated(notice = event.notice)
            }
        }
    }

    suspend fun verifyStartupSession() {
        _authState.value = AuthState.Loading
        if (!tokenStore.hasNormalToken()) {
            _authState.value = AuthState.Unauthenticated()
            return
        }

        try {
            val session = api.session()
            if (session.activeUser) {
                _authState.value = AuthState.Authenticated(Role.fromIsAdmin(session.isAdmin))
            } else {
                tokenStore.clearAll()
                clearLocalCaches()
                _authState.value = AuthState.Unauthenticated()
            }
        } catch (throwable: Throwable) {
            val apiError = errorParser.toApiError(throwable)
            when {
                errorParser.isInactiveUser(apiError.code, apiError.detail) -> {
                    tokenStore.clearAll()
                    clearLocalCaches()
                    _authState.value = AuthState.Unauthenticated(notice = "Account not activated")
                }
                apiError.code in listOf(400, 401, 403) -> {
                    tokenStore.clearAll()
                    clearLocalCaches()
                    _authState.value = AuthState.Unauthenticated()
                }
                else -> {
                    _authState.value = AuthState.ConnectionError(apiError.message)
                }
            }
        }
    }

    suspend fun login(username: String, password: String): AuthActionResult {
        return try {
            val tokenResponse = api.login(username.trim(), password)
            tokenStore.saveToken(tokenResponse.accessToken, isAdmin = false)

            val session = api.session()
            if (!session.activeUser) {
                tokenStore.clearAll()
                clearLocalCaches()
                _authState.value = AuthState.Unauthenticated()
                return AuthActionResult.Error("Account not activated")
            }

            clearLocalCaches()
            _authState.value = AuthState.Authenticated(Role.fromIsAdmin(session.isAdmin))
            AuthActionResult.Success
        } catch (throwable: Throwable) {
            val apiError = errorParser.toApiError(throwable)
            if (throwable is HttpException && throwable.code() == 401) {
                return AuthActionResult.Error("Username or Password Incorrect!")
            }
            if (errorParser.isInactiveUser(apiError.code, apiError.detail)) {
                tokenStore.clearAll()
                clearLocalCaches()
                _authState.value = AuthState.Unauthenticated(notice = "Account not activated")
                return AuthActionResult.Error("Account not activated")
            }
            tokenStore.clearAll()
            clearLocalCaches()
            AuthActionResult.Error(apiError.message)
        }
    }

    suspend fun switchRole(targetRole: Role): AuthActionResult {
        val currentState = _authState.value
        if (currentState is AuthState.Authenticated && currentState.role == targetRole) {
            return AuthActionResult.Success
        }

        return try {
            // Validate/refresh via /user/session first because /switch/user/role answers 401 on expiry.
            val preflight = api.session()
            if (!preflight.activeUser) {
                logout()
                return AuthActionResult.Error("Session expired. Please log in again.")
            }

            val preflightRole = Role.fromIsAdmin(preflight.isAdmin)
            if (preflightRole == targetRole) {
                _authState.value = AuthState.Authenticated(preflightRole)
                recordRepository.invalidate()
                return AuthActionResult.Success
            }

            val switched = api.switchRole()
            tokenStore.saveToken(switched.token, switched.admin)
            val updatedRole = Role.fromIsAdmin(switched.admin)
            _authState.value = AuthState.Authenticated(updatedRole)
            recordRepository.invalidate()
            if (!updatedRole.isAdmin) {
                summaryRepository.clear()
            }
            AuthActionResult.Success
        } catch (throwable: Throwable) {
            val apiError = errorParser.toApiError(throwable)
            AuthActionResult.Error(apiError.message)
        }
    }

    suspend fun logout() {
        tokenStore.clearAll()
        clearLocalCaches()
        _authState.value = AuthState.Unauthenticated()
    }

    fun clearAuthNotice() {
        val current = _authState.value
        if (current is AuthState.Unauthenticated && current.notice != null) {
            _authState.value = AuthState.Unauthenticated(notice = null)
        }
    }

    private fun clearLocalCaches() {
        recordRepository.clear()
        summaryRepository.clear()
    }
}
