package com.eshopmine.app.data.remote

import com.eshopmine.app.data.local.TokenStore
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenStore: TokenStore,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val isLoginEndpoint =
            original.method.equals("POST", ignoreCase = true) &&
                original.url.encodedPath.endsWith("/token")

        if (isLoginEndpoint || original.header("Authorization") != null) {
            return chain.proceed(original)
        }

        val token = tokenStore.getActiveTokenSync()
        if (token.isNullOrBlank()) {
            return chain.proceed(original)
        }

        val authenticated = original.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(authenticated)
    }
}
