package com.eshopmine.app.data.repository

import androidx.lifecycle.SavedStateHandle
import com.eshopmine.app.data.remote.ApiErrorParser
import com.eshopmine.app.data.remote.FakeTokenStore
import com.eshopmine.app.data.remote.SessionEventNotifier
import com.eshopmine.app.data.remote.ShopApi
import com.eshopmine.app.data.remote.dto.RecordDto
import com.eshopmine.app.data.remote.dto.SessionResponse
import com.eshopmine.app.data.remote.dto.SwitchRoleResponse
import com.eshopmine.app.data.remote.dto.TokenResponse
import com.eshopmine.app.model.AuthState
import com.eshopmine.app.model.Role
import com.eshopmine.app.ui.form.LogFormViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class AuthAndFormTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `switchRole skips network when already active and validates session before toggling`() = runTest {
        val api = mockk<ShopApi>()
        val tokenStore = FakeTokenStore()
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        val errorParser = ApiErrorParser(json)
        val recordRepo = RecordRepository(api, errorParser)
        val summaryRepo = SummaryRepository(api, errorParser)
        val repo = AuthRepository(
            api = api,
            tokenStore = tokenStore,
            errorParser = errorParser,
            recordRepository = recordRepo,
            summaryRepository = summaryRepo,
            sessionEventNotifier = SessionEventNotifier(),
            appScope = TestScope(testDispatcher),
        )

        coEvery { api.login("admin", "secret") } returns TokenResponse(
            admin = false,
            accessToken = "normal-jwt",
            tokenType = "bearer",
        )
        coEvery { api.session() } returns SessionResponse(isAdmin = false, activeUser = true)
        coEvery { api.switchRole() } returns SwitchRoleResponse(admin = true, token = "admin-jwt")

        val loginResult = repo.login("admin", "secret")
        assertTrue(loginResult is AuthActionResult.Success)
        assertEquals(AuthState.Authenticated(Role.NORMAL), repo.authState.value)

        // Tapping already-active NORMAL is a no-op (Gap #1 fix).
        val sameRoleResult = repo.switchRole(Role.NORMAL)
        assertTrue(sameRoleResult is AuthActionResult.Success)
        coVerify(exactly = 0) { api.switchRole() }

        // Tapping ADMIN calls /user/session first, then /switch/user/role.
        val upgradeResult = repo.switchRole(Role.ADMIN)
        assertTrue(upgradeResult is AuthActionResult.Success)
        assertEquals(AuthState.Authenticated(Role.ADMIN), repo.authState.value)
        assertEquals("admin-jwt", tokenStore.getActiveToken())
        coVerify(exactly = 2) { api.session() }
        coVerify(exactly = 1) { api.switchRole() }
    }

    @Test
    fun `login clears token when session reports Inactive User`() = runTest {
        val api = mockk<ShopApi>()
        val tokenStore = FakeTokenStore()
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        val errorParser = ApiErrorParser(json)
        val repo = AuthRepository(
            api = api,
            tokenStore = tokenStore,
            errorParser = errorParser,
            recordRepository = RecordRepository(api, errorParser),
            summaryRepository = SummaryRepository(api, errorParser),
            sessionEventNotifier = SessionEventNotifier(),
            appScope = TestScope(testDispatcher),
        )

        coEvery { api.login("newuser", "pass") } returns TokenResponse(
            admin = false,
            accessToken = "inactive-jwt",
            tokenType = "bearer",
        )
        val inactiveResponse = Response.error<SessionResponse>(
            400,
            """{"detail":"Inactive User"}""".toResponseBody("application/json".toMediaType()),
        )
        coEvery { api.session() } throws HttpException(inactiveResponse)

        val result = repo.login("newuser", "pass")
        assertTrue(result is AuthActionResult.Error)
        assertEquals("Account not activated", (result as AuthActionResult.Error).message)
        assertFalse(tokenStore.hasNormalToken())
    }

    @Test
    fun `LogFormViewModel validates fields, computes live total, and warns on backdate`() = runTest {
        val api = mockk<ShopApi>(relaxed = true)
        val errorParser = ApiErrorParser(Json { ignoreUnknownKeys = true })
        val recordRepo = RecordRepository(api, errorParser)

        val vm = LogFormViewModel(
            savedStateHandle = SavedStateHandle(),
            recordRepository = recordRepo,
        )

        vm.submit()
        assertEquals("Full name is required", vm.uiState.value.nameError)
        assertEquals("Contact number is required", vm.uiState.value.contactError)
        assertEquals("Service is required", vm.uiState.value.serviceError)
        assertEquals("Service type is required", vm.uiState.value.serviceTypeError)

        vm.onNameChange("Mehmed")
        vm.onContactChange("7598421562")
        vm.onServiceChange("Passport")
        vm.onServiceTypeChange("New")
        vm.onGovtFeeChange("1500")
        vm.onServiceChargeChange("350")
        vm.onCreatedAtSelected("2025-01-15")

        assertEquals(1850, vm.uiState.value.totalAmount)
        assertTrue(vm.uiState.value.isBackdatedNewRecord)

        coEvery { api.create(any()) } returns "Insertion Done Successfully!"
        vm.submit()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            api.create(
                match {
                    it.name == "Mehmed" &&
                        it.govtFee == 1500 &&
                        it.serviceCharge == 350 &&
                        it.applicationId == "NA" &&
                        it.createdAt == "2025-01-15"
                },
            )
        }
    }

    @Test
    fun `LogFormViewModel edit mode recovers record via search fallback when cache is empty`() = runTest {
        val api = mockk<ShopApi>()
        val errorParser = ApiErrorParser(Json { ignoreUnknownKeys = true })
        val recordRepo = RecordRepository(api, errorParser)
        val expectedId = "6748a1b2c3d4e5f60718293a"

        coEvery { api.search(expectedId) } returns listOf(
            RecordDto(
                id = expectedId,
                userId = "u1",
                name = "Amina",
                contact = "9876543210",
                service = "PAN Card",
                serviceType = "Correction",
                govtFee = 107,
                serviceCharge = 150,
                totalAmount = 257,
                month = "Oct26",
                createdAt = "2026-10-12",
                applicationId = "PAN-99",
                due = 50,
            ),
        )

        val vm = LogFormViewModel(
            savedStateHandle = SavedStateHandle(mapOf("recordId" to expectedId)),
            recordRepository = recordRepo,
        )
        advanceUntilIdle()

        assertFalse(vm.uiState.value.isInitializing)
        assertEquals("Amina", vm.uiState.value.name)
        assertEquals("2026-10-12", vm.uiState.value.createdAt)
        assertEquals("Oct26", vm.uiState.value.month)
        assertEquals(257, vm.uiState.value.totalAmount)
    }
}
