package com.eshopmine.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TokenResponse(
    @SerialName("admin") val admin: Boolean = false,
    @SerialName("access_token") val accessToken: String,
    @SerialName("token_type") val tokenType: String,
)

@Serializable
data class SessionResponse(
    @SerialName("super") val isAdmin: Boolean = false,
    @SerialName("active_user") val activeUser: Boolean = false,
)

@Serializable
data class SwitchRoleResponse(
    @SerialName("admin") val admin: Boolean,
    @SerialName("token") val token: String,
)

@Serializable
data class RefreshResponse(
    @SerialName("admin") val admin: Boolean = false,
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("token") val token: String? = null,
)
