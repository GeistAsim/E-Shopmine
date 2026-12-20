package com.eshopmine.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.eshopmine.app.model.Record
import com.eshopmine.app.model.Role
import com.eshopmine.app.ui.form.FormState
import com.eshopmine.app.ui.form.LogFormScreen
import com.eshopmine.app.ui.home.HomeScreen
import com.eshopmine.app.ui.home.HomeUiState
import com.eshopmine.app.ui.login.LoginScreen
import com.eshopmine.app.ui.login.LoginUiState
import com.eshopmine.app.ui.theme.EShopmineTheme
import org.junit.Rule
import org.junit.Test

class EShopmineUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleRecord = Record(
        id = "6748a1b2c3d4e5f60718293a",
        userId = "u1",
        name = "Mehmed Khan",
        contact = "7598421562",
        service = "Passport",
        serviceType = "New",
        govtFee = 1500,
        serviceCharge = 500,
        totalAmount = 2000,
        month = "Nov26",
        createdAt = "2026-11-28",
        applicationId = "ABC-458-DEF-96321",
        due = 250,
    )

    @Test
    fun normalUserDoesNotSeeAdminControlsOrFeeBreakdown() {
        composeRule.setContent {
            EShopmineTheme {
                HomeScreen(
                    uiState = HomeUiState.Success(records = listOf(sampleRecord)),
                    role = Role.NORMAL,
                    onRefresh = {},
                    onRetry = {},
                    onNewTransaction = {},
                    onEditTransaction = {},
                    onConfirmDelete = {},
                    onDialPhone = {},
                    onCopyApplicationId = {},
                )
            }
        }

        composeRule.onNodeWithText("Mehmed Khan").assertIsDisplayed()
        composeRule.onNodeWithText("₹250.00").assertIsDisplayed()
        composeRule.onNodeWithText("New Transaction").assertDoesNotExist()
        composeRule.onNodeWithText("Edit").assertDoesNotExist()
        composeRule.onNodeWithText("Delete").assertDoesNotExist()
        composeRule.onNodeWithText("GOVT FEE").assertDoesNotExist()
    }

    @Test
    fun adminSeesFeeBreakdownAndDeleteConfirmationDialog() {
        composeRule.setContent {
            EShopmineTheme {
                HomeScreen(
                    uiState = HomeUiState.Success(records = listOf(sampleRecord)),
                    role = Role.ADMIN,
                    onRefresh = {},
                    onRetry = {},
                    onNewTransaction = {},
                    onEditTransaction = {},
                    onConfirmDelete = {},
                    onDialPhone = {},
                    onCopyApplicationId = {},
                )
            }
        }

        composeRule.onNodeWithText("New Transaction").assertIsDisplayed()
        composeRule.onNodeWithText("₹2000.00").assertIsDisplayed()
        composeRule.onNodeWithText("Delete").performClick()
        composeRule.onNodeWithText("Delete Transaction").assertIsDisplayed()
        composeRule.onNodeWithText("This cannot be undone").assertIsDisplayed()
    }

    @Test
    fun loginScreenDisplaysErrorBannerAndPasswordToggle() {
        composeRule.setContent {
            EShopmineTheme {
                LoginScreen(
                    uiState = LoginUiState(
                        username = "dummy",
                        password = "wrong",
                        errorMessage = "Username or Password Incorrect!",
                    ),
                    onUsernameChange = {},
                    onPasswordChange = {},
                    onTogglePasswordVisibility = {},
                    onSubmit = {},
                )
            }
        }

        composeRule.onNodeWithText("E-Shopmine").assertIsDisplayed()
        composeRule.onNodeWithText("Username or Password Incorrect!").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Show password").assertIsDisplayed()
    }

    @Test
    fun logFormDisplaysLiveTotalAndValidationErrors() {
        composeRule.setContent {
            EShopmineTheme {
                LogFormScreen(
                    uiState = FormState(
                        govtFee = "1500",
                        serviceCharge = "300",
                        nameError = "Full name is required",
                    ),
                    onRetryLoad = {},
                    onClose = {},
                    onNameChange = {},
                    onContactChange = {},
                    onServiceChange = {},
                    onServiceTypeChange = {},
                    onApplicationIdChange = {},
                    onCreatedAtSelected = {},
                    onGovtFeeChange = {},
                    onServiceChargeChange = {},
                    onDueChange = {},
                    onSubmit = {},
                )
            }
        }

        composeRule.onNodeWithText("₹1800").assertIsDisplayed()
        composeRule.onNodeWithText("Full name is required").assertIsDisplayed()
        composeRule.onNodeWithText("Create Transaction").assertIsDisplayed()
    }
}
