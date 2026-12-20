package com.eshopmine.app.data.remote

import com.eshopmine.app.data.local.TokenStore
import com.eshopmine.app.data.remote.dto.CreateLogRequest
import com.eshopmine.app.data.remote.dto.UpdateLogRequest
import com.eshopmine.app.data.repository.RecordRepository
import com.eshopmine.app.data.repository.SummaryRepository
import com.eshopmine.app.model.ApiError
import com.eshopmine.app.model.Role
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.atomic.AtomicInteger

class ApiContractTest {

    private lateinit var server: MockWebServer
    private lateinit var tokenStore: FakeTokenStore
    private lateinit var sessionNotifier: SessionEventNotifier
    private lateinit var api: ShopApi
    private lateinit var errorParser: ApiErrorParser
    private lateinit var recordRepository: RecordRepository
    private lateinit var summaryRepository: SummaryRepository

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()

        tokenStore = FakeTokenStore()
        sessionNotifier = SessionEventNotifier()
        errorParser = ApiErrorParser(json)

        val baseUrl = server.url("/").toString()
        val refreshClient = OkHttpClient.Builder().build()
        val okHttp = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStore))
            .addInterceptor(
                TokenRefreshInterceptor(
                    tokenStore = tokenStore,
                    errorParser = errorParser,
                    refreshClient = refreshClient,
                    apiBaseUrl = baseUrl,
                    json = json,
                    sessionEventNotifier = sessionNotifier,
                ),
            )
            .build()

        api = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttp)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ShopApi::class.java)

        recordRepository = RecordRepository(api, errorParser)
        summaryRepository = SummaryRepository(api, errorParser)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `login sends form-urlencoded credentials and ignores 401 global logout`() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setBody("""{"detail":"Incorrect username or password"}"""),
        )
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"admin":false,"access_token":"jwt-1","token_type":"bearer"}"""),
        )

        val firstFailure = runCatching { api.login("dummy", "wrong") }
        assertTrue(firstFailure.isFailure)

        val response = api.login("dummy", "dummy")
        assertEquals("jwt-1", response.accessToken)
        assertFalse(response.admin)

        val recorded1 = server.takeRequest()
        assertEquals("POST", recorded1.method)
        assertEquals("/token", recorded1.path)
        assertTrue(recorded1.getHeader("Content-Type")!!.contains("application/x-www-form-urlencoded"))
        assertNull(recorded1.getHeader("Authorization"))
        assertEquals("username=dummy&password=wrong", recorded1.body.readUtf8())
    }

    @Test
    fun `400 expired token refreshes once under lock for concurrent requests`() = runTest {
        tokenStore.saveToken("expired-jwt", isAdmin = false)
        val refreshHits = AtomicInteger(0)

        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                return when (request.path) {
                    "/refresh/token" -> {
                        refreshHits.incrementAndGet()
                        assertEquals("Bearer expired-jwt", request.getHeader("Authorization"))
                        MockResponse()
                            .setResponseCode(201)
                            .setBody("""{"admin":false,"access_token":"fresh-jwt","token_type":"bearer"}""")
                    }
                    "/home" -> {
                        if (request.getHeader("Authorization") == "Bearer expired-jwt") {
                            MockResponse()
                                .setResponseCode(400)
                                .setBody("""{"detail":"Token has expired!!!"}""")
                        } else {
                            MockResponse()
                                .setResponseCode(200)
                                .setBody("[]")
                        }
                    }
                    else -> MockResponse().setResponseCode(404)
                }
            }
        }

        val results = listOf(
            async { api.home() },
            async { api.home() },
        ).awaitAll()

        assertEquals(2, results.size)
        assertEquals(1, refreshHits.get())
        assertEquals("fresh-jwt", tokenStore.getActiveToken())
    }

    @Test
    fun `200 Previous Token is Valid on reactive refresh clears tokens and notifies logout`() = runTest {
        tokenStore.saveToken("stale-jwt", isAdmin = false)

        server.enqueue(
            MockResponse()
                .setResponseCode(400)
                .setBody("""{"detail":"Token has expired!!!"}"""),
        )
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"admin":false,"token":"Previous Token is Valid!!!"}"""),
        )

        val result = recordRepository.fetchHome()
        assertTrue(result.isFailure)
        assertNull(tokenStore.getActiveToken())
        val event = sessionNotifier.events.first()
        assertNull(event.notice)
    }

    @Test
    fun `400 Inactive User clears tokens and emits Account not activated`() = runTest {
        tokenStore.saveToken("inactive-jwt", isAdmin = false)
        server.enqueue(
            MockResponse()
                .setResponseCode(400)
                .setBody("""{"detail":"Inactive User"}"""),
        )

        val failure = runCatching { api.session() }
        assertTrue(failure.isFailure)
        assertNull(tokenStore.getActiveToken())
        val event = sessionNotifier.events.first()
        assertEquals("Account not activated", event.notice)
    }

    @Test
    fun `home 404 returns empty list while search bare string 404 returns empty list`() = runTest {
        tokenStore.saveToken("valid-jwt", isAdmin = false)
        server.enqueue(
            MockResponse()
                .setResponseCode(404)
                .setBody("""{"detail":"Data Not Found!"}"""),
        )
        server.enqueue(
            MockResponse()
                .setResponseCode(404)
                .setBody(""""Not Found passport+due""""),
        )

        val homeResult = recordRepository.fetchHome()
        assertEquals(emptyList<Any>(), homeResult.getOrThrow())

        val searchResult = recordRepository.search("  passport/due  ")
        assertEquals(emptyList<Any>(), searchResult.getOrThrow())

        server.takeRequest()
        val searchReq = server.takeRequest()
        assertEquals("/search/post/passport+due", searchReq.path)
    }

    @Test
    fun `create and update serialize exact schema without Total_Amount or user_id`() = runTest {
        tokenStore.saveToken("admin-jwt", isAdmin = true)
        server.enqueue(MockResponse().setResponseCode(201).setBody(""""Insertion Done Successfully!""""))
        server.enqueue(MockResponse().setResponseCode(200).setBody(""""Document Update Successfully""""))
        server.enqueue(MockResponse().setResponseCode(200).setBody(""""Document delete successfully!""""))

        val createMsg = recordRepository.create(
            CreateLogRequest(
                name = "Mehmed",
                contact = "9999999999",
                service = "Passport",
                serviceType = "New",
                govtFee = 1500,
                serviceCharge = 500,
                due = 200,
            ),
        ).getOrThrow()
        assertEquals("Insertion Done Successfully!", createMsg)

        val updateMsg = recordRepository.update(
            UpdateLogRequest(
                id = "abc123",
                name = "Mehmed",
                contact = "9999999999",
                service = "Passport",
                serviceType = "Renewal",
                govtFee = 1500,
                serviceCharge = 500,
                month = "Nov26",
                createdAt = "2026-11-28",
                applicationId = "APP-1",
                due = 0,
            ),
        ).getOrThrow()
        assertEquals("Document Update Successfully", updateMsg)

        val deleteMsg = recordRepository.delete("abc123").getOrThrow()
        assertEquals("Document delete successfully!", deleteMsg)

        val createReq = server.takeRequest()
        val createBody = createReq.body.readUtf8()
        assertTrue(createBody.contains(""""Created_At":"Default""""))
        assertTrue(createBody.contains(""""Application_ID":"NA""""))
        assertFalse(createBody.contains("Total_Amount"))
        assertFalse(createBody.contains("user_id"))

        val updateReq = server.takeRequest()
        val updateBody = updateReq.body.readUtf8()
        assertTrue(updateBody.contains(""""id":"abc123""""))
        assertTrue(updateBody.contains(""""Month":"Nov26""""))
        assertFalse(updateBody.contains("Total_Amount"))
        assertFalse(updateBody.contains("user_id"))

        val deleteReq = server.takeRequest()
        assertEquals("DELETE", deleteReq.method)
        assertEquals("/delete/post", deleteReq.path)
        assertEquals("""{"id":"abc123"}""", deleteReq.body.readUtf8())
    }

    @Test
    fun `switch role uses token field and parses 403 error message`() = runTest {
        tokenStore.saveToken("user-jwt", isAdmin = false)
        server.enqueue(
            MockResponse()
                .setResponseCode(201)
                .setBody("""{"admin":true,"token":"admin-jwt"}"""),
        )
        server.enqueue(
            MockResponse()
                .setResponseCode(403)
                .setBody("""{"detail":"You are not Allow as Admin!!!"}"""),
        )

        val switched = api.switchRole()
        assertTrue(switched.admin)
        assertEquals("admin-jwt", switched.token)

        val forbidden = runCatching { api.switchRole() }.exceptionOrNull()!!
        val apiError = errorParser.toApiError(forbidden)
        assertEquals(403, apiError.code)
        assertEquals("You are not Allow as Admin!!!", apiError.message)
    }

    @Test
    fun `summary endpoint parses 3 summary blocks and error parser handles 422 and HTML`() = runTest {
        tokenStore.saveToken("admin-jwt", isAdmin = true)
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    [
                      {"id":"1","Month":"Current Month","Govt_Fee":1000,"Service_Charge":200,"Total_Amount":1200,"Due":100},
                      {"id":"2","Month":"Previous Month","Govt_Fee":500,"Service_Charge":100,"Total_Amount":600,"Due":0},
                      {"id":"3","Month":"All Months","Govt_Fee":1500,"Service_Charge":300,"Total_Amount":1800,"Due":100}
                    ]
                    """.trimIndent(),
                ),
        )

        val blocks = summaryRepository.fetchSummary().getOrThrow()
        assertEquals(3, blocks.size)
        assertEquals("Current Month", blocks[0].month)
        assertEquals(1200, blocks[0].totalAmount)

        assertEquals(
            "Input should be a valid integer",
            errorParser.parseMessage(
                422,
                """{"detail":[{"type":"int_parsing","loc":["body","Due"],"msg":"Input should be a valid integer"}]}""",
            ),
        )
        assertEquals(
            "Server error (HTTP 502). Please try again.",
            errorParser.parseMessage(502, "<html><body>Bad Gateway</body></html>"),
        )
        assertEquals(
            ApiError(405, "You are not allow for this operation!", """{"detail":"You are not allow for this operation!"}"""),
            ApiError(
                405,
                errorParser.parseMessage(405, """{"detail":"You are not allow for this operation!"}"""),
                """{"detail":"You are not allow for this operation!"}""",
            ),
        )
    }
}

class FakeTokenStore : TokenStore {
    private var normalToken: String? = null
    private var adminToken: String? = null

    override suspend fun getActiveToken(): String? = getActiveTokenSync()

    override fun getActiveTokenSync(): String? = adminToken ?: normalToken

    override suspend fun getActiveRole(): Role =
        if (adminToken != null) Role.ADMIN else Role.NORMAL

    override suspend fun hasNormalToken(): Boolean = !normalToken.isNullOrBlank()

    override suspend fun saveToken(token: String, isAdmin: Boolean) {
        saveTokenSync(token, isAdmin)
    }

    override fun saveTokenSync(token: String, isAdmin: Boolean) {
        if (isAdmin) {
            adminToken = token
        } else {
            adminToken = null
            normalToken = token
        }
    }

    override suspend fun clearAll() {
        clearAllSync()
    }

    override fun clearAllSync() {
        normalToken = null
        adminToken = null
    }
}
