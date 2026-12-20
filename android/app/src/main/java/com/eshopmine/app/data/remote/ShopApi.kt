package com.eshopmine.app.data.remote

import com.eshopmine.app.data.remote.dto.CreateLogRequest
import com.eshopmine.app.data.remote.dto.DeleteRequest
import com.eshopmine.app.data.remote.dto.RecordDto
import com.eshopmine.app.data.remote.dto.RefreshResponse
import com.eshopmine.app.data.remote.dto.SessionResponse
import com.eshopmine.app.data.remote.dto.SummaryBlockDto
import com.eshopmine.app.data.remote.dto.SwitchRoleResponse
import com.eshopmine.app.data.remote.dto.TokenResponse
import com.eshopmine.app.data.remote.dto.UpdateLogRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ShopApi {

    @FormUrlEncoded
    @POST("token")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String,
    ): TokenResponse

    @GET("user/session")
    suspend fun session(): SessionResponse

    @GET("refresh/token")
    suspend fun refresh(
        @Header("Authorization") bearer: String,
    ): Response<RefreshResponse>

    @GET("switch/user/role")
    suspend fun switchRole(): SwitchRoleResponse

    @GET("home")
    suspend fun home(): List<RecordDto>

    @GET("search/post/{query}")
    suspend fun search(
        @Path("query") query: String,
    ): List<RecordDto>

    @POST("post")
    suspend fun create(
        @Body body: CreateLogRequest,
    ): String

    @PUT("post/update")
    suspend fun update(
        @Body body: UpdateLogRequest,
    ): String

    @HTTP(method = "DELETE", path = "delete/post", hasBody = true)
    suspend fun delete(
        @Body body: DeleteRequest,
    ): String

    @GET("finance/summary")
    suspend fun summary(): List<SummaryBlockDto>
}
