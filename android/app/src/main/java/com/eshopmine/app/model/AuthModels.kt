package com.eshopmine.app.model

data class Session(
    val activeUser: Boolean,
    val isAdmin: Boolean,
)

sealed interface AuthState {
    data object Loading : AuthState
    data class ConnectionError(val message: String) : AuthState
    data class Unauthenticated(val notice: String? = null) : AuthState
    data class Authenticated(val role: Role) : AuthState
}

data class ApiError(
    val code: Int,
    override val message: String,
    val detail: String? = null,
) : Exception(message)
