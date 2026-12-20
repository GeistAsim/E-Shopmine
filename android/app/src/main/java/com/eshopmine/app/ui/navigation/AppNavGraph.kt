package com.eshopmine.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.eshopmine.app.data.repository.AuthActionResult
import com.eshopmine.app.data.repository.AuthRepository
import com.eshopmine.app.data.repository.RecordRepository
import com.eshopmine.app.model.AuthState
import com.eshopmine.app.model.Role
import com.eshopmine.app.ui.components.AppSnackbarHost
import com.eshopmine.app.ui.components.AppTopBar
import com.eshopmine.app.ui.components.ConfirmLogoutDialog
import com.eshopmine.app.ui.components.ErrorStateView
import com.eshopmine.app.ui.components.LoadingOverlay
import com.eshopmine.app.ui.components.SwitchRoleDialog
import com.eshopmine.app.ui.components.showAppSnackbar
import com.eshopmine.app.ui.form.LogFormRoute
import com.eshopmine.app.ui.home.HomeRoute
import com.eshopmine.app.ui.login.LoginRoute
import com.eshopmine.app.ui.search.SearchRoute
import com.eshopmine.app.ui.summary.SummaryRoute
import com.eshopmine.app.ui.theme.PageGlowBackground
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import javax.inject.Inject

sealed interface AppRoute {
    @Serializable
    data object Home : AppRoute

    @Serializable
    data class Search(val query: String) : AppRoute

    @Serializable
    data object Summary : AppRoute

    @Serializable
    data class Form(val recordId: String? = null) : AppRoute
}

data class ChromeUiState(
    val searchQuery: String = "",
    val showSwitchRoleDialog: Boolean = false,
    val showLogoutDialog: Boolean = false,
    val isSwitchingRole: Boolean = false,
)

sealed interface AppChromeEvent {
    data class Snackbar(val message: String, val isError: Boolean) : AppChromeEvent
}

@HiltViewModel
class AppViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val recordRepository: RecordRepository,
) : ViewModel() {

    val authState: StateFlow<AuthState> = authRepository.authState

    private val _chromeState = MutableStateFlow(ChromeUiState())
    val chromeState: StateFlow<ChromeUiState> = _chromeState.asStateFlow()

    private val _events = MutableSharedFlow<AppChromeEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<AppChromeEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            authRepository.verifyStartupSession()
        }
    }

    fun retryStartup() {
        viewModelScope.launch {
            authRepository.verifyStartupSession()
        }
    }

    fun onSearchQueryChange(query: String) {
        _chromeState.update { it.copy(searchQuery = query) }
    }

    fun clearSearchQuery() {
        _chromeState.update { it.copy(searchQuery = "") }
    }

    fun openSwitchRoleDialog() {
        _chromeState.update { it.copy(showSwitchRoleDialog = true) }
    }

    fun dismissSwitchRoleDialog() {
        _chromeState.update { it.copy(showSwitchRoleDialog = false) }
    }

    fun openLogoutDialog() {
        _chromeState.update { it.copy(showLogoutDialog = true) }
    }

    fun dismissLogoutDialog() {
        _chromeState.update { it.copy(showLogoutDialog = false) }
    }

    fun refreshHomeOnLogoTap() {
        clearSearchQuery()
        recordRepository.invalidate()
    }

    fun selectRole(targetRole: Role) {
        val auth = authState.value
        if (auth is AuthState.Authenticated && auth.role == targetRole) {
            _chromeState.update { it.copy(showSwitchRoleDialog = false) }
            return
        }

        viewModelScope.launch {
            _chromeState.update { it.copy(isSwitchingRole = true) }
            when (val result = authRepository.switchRole(targetRole)) {
                AuthActionResult.Success -> {
                    _chromeState.update {
                        it.copy(
                            isSwitchingRole = false,
                            showSwitchRoleDialog = false,
                        )
                    }
                    val label = if (targetRole.isAdmin) "Administrator" else "Standard User"
                    _events.tryEmit(
                        AppChromeEvent.Snackbar(
                            message = "Switched to $label",
                            isError = false,
                        ),
                    )
                }
                is AuthActionResult.Error -> {
                    _chromeState.update {
                        it.copy(
                            isSwitchingRole = false,
                            showSwitchRoleDialog = false,
                        )
                    }
                    _events.tryEmit(
                        AppChromeEvent.Snackbar(
                            message = result.message,
                            isError = true,
                        ),
                    )
                }
            }
        }
    }

    fun confirmLogout() {
        viewModelScope.launch {
            _chromeState.value = ChromeUiState()
            authRepository.logout()
        }
    }
}

@Composable
fun EShopmineRoot(
    onDialPhone: (String) -> Unit,
    onCopyApplicationId: (String) -> Unit,
    viewModel: AppViewModel = hiltViewModel(),
) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val chromeState by viewModel.chromeState.collectAsStateWithLifecycle()

    when (val currentAuth = authState) {
        AuthState.Loading -> {
            PageGlowBackground {
                LoadingOverlay(visible = true)
            }
        }

        is AuthState.ConnectionError -> {
            PageGlowBackground {
                ErrorStateView(
                    message = currentAuth.message,
                    onRetry = viewModel::retryStartup,
                    secondaryActionLabel = "Go to Login",
                    onSecondaryAction = viewModel::confirmLogout,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        is AuthState.Unauthenticated -> {
            LoginRoute()
        }

        is AuthState.Authenticated -> {
            AuthenticatedShell(
                role = currentAuth.role,
                chromeState = chromeState,
                viewModel = viewModel,
                onDialPhone = onDialPhone,
                onCopyApplicationId = onCopyApplicationId,
            )
        }
    }
}

@Composable
private fun AuthenticatedShell(
    role: Role,
    chromeState: ChromeUiState,
    viewModel: AppViewModel,
    onDialPhone: (String) -> Unit,
    onCopyApplicationId: (String) -> Unit,
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination

    val isSearchActive = currentDest?.hasRoute<AppRoute.Search>() == true
    val isSummaryRoute = currentDest?.hasRoute<AppRoute.Summary>() == true
    val isFormRoute = currentDest?.hasRoute<AppRoute.Form>() == true
    val isNewPostRoute = isFormRoute &&
        runCatching { backStackEntry?.toRoute<AppRoute.Form>()?.recordId == null }.getOrDefault(false)

    LaunchedEffect(role, isSummaryRoute, isFormRoute) {
        if (!role.isAdmin && (isSummaryRoute || isFormRoute)) {
            navController.popBackStack(AppRoute.Home, inclusive = false)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is AppChromeEvent.Snackbar -> {
                    snackbarHostState.showAppSnackbar(
                        message = event.message,
                        isError = event.isError,
                    )
                }
            }
        }
    }

    val handleCopyApplicationId: (String) -> Unit = { appId ->
        onCopyApplicationId(appId)
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) {
            coroutineScope.launch {
                snackbarHostState.showAppSnackbar(
                    message = "Application ID copied",
                    isError = false,
                    title = "Copied",
                )
            }
        }
    }

    PageGlowBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                AppTopBar(
                    role = role,
                    searchQuery = chromeState.searchQuery,
                    isSearchActive = isSearchActive,
                    isSummaryRoute = isSummaryRoute,
                    isNewPostRoute = isNewPostRoute,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    onSearchSubmit = {
                        val trimmed = chromeState.searchQuery.trim()
                        if (trimmed.isEmpty()) {
                            viewModel.clearSearchQuery()
                            navController.popBackStack(AppRoute.Home, inclusive = false)
                        } else {
                            navController.navigate(AppRoute.Search(query = trimmed)) {
                                popUpTo(AppRoute.Home) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    },
                    onHomeClick = {
                        viewModel.refreshHomeOnLogoTap()
                        navController.popBackStack(AppRoute.Home, inclusive = false)
                    },
                    onNewPostClick = {
                        if (role.isAdmin && !isNewPostRoute) {
                            navController.navigate(AppRoute.Form(recordId = null)) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onSummaryClick = {
                        if (role.isAdmin && !isSummaryRoute) {
                            navController.navigate(AppRoute.Summary) {
                                popUpTo(AppRoute.Home) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    },
                    onSwitchRoleClick = viewModel::openSwitchRoleDialog,
                    onLogoutClick = viewModel::openLogoutDialog,
                )
            },
            snackbarHost = {
                AppSnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding(),
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                NavHost(
                    navController = navController,
                    startDestination = AppRoute.Home,
                ) {
                    composable<AppRoute.Home> {
                        HomeRoute(
                            role = role,
                            onNewTransaction = {
                                if (role.isAdmin) {
                                    navController.navigate(AppRoute.Form(recordId = null)) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onEditTransaction = { record ->
                                if (role.isAdmin) {
                                    navController.navigate(AppRoute.Form(recordId = record.id)) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onDialPhone = onDialPhone,
                            onCopyApplicationId = handleCopyApplicationId,
                            onShowFeedback = { message, isError ->
                                snackbarHostState.showAppSnackbar(
                                    message = message,
                                    isError = isError,
                                )
                            },
                        )
                    }

                    composable<AppRoute.Search> { entry ->
                        val route = entry.toRoute<AppRoute.Search>()
                        SearchRoute(
                            query = route.query,
                            role = role,
                            onNewTransaction = {
                                if (role.isAdmin) {
                                    navController.navigate(AppRoute.Form(recordId = null)) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onEditTransaction = { record ->
                                if (role.isAdmin) {
                                    navController.navigate(AppRoute.Form(recordId = record.id)) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onDialPhone = onDialPhone,
                            onCopyApplicationId = handleCopyApplicationId,
                            onShowFeedback = { message, isError ->
                                snackbarHostState.showAppSnackbar(
                                    message = message,
                                    isError = isError,
                                )
                            },
                        )
                    }

                    composable<AppRoute.Summary> {
                        SummaryRoute(
                            onShowFeedback = { message, isError ->
                                snackbarHostState.showAppSnackbar(
                                    message = message,
                                    isError = isError,
                                )
                            },
                        )
                    }

                    composable<AppRoute.Form> {
                        LogFormRoute(
                            onClose = { navController.popBackStack() },
                            onSaved = { message ->
                                navController.popBackStack()
                                snackbarHostState.showAppSnackbar(
                                    message = message,
                                    isError = false,
                                )
                            },
                            onShowError = { message ->
                                snackbarHostState.showAppSnackbar(
                                    message = message,
                                    isError = true,
                                )
                            },
                        )
                    }
                }
            }
        }
    }

    if (chromeState.showSwitchRoleDialog) {
        SwitchRoleDialog(
            currentRole = role,
            isSwitching = chromeState.isSwitchingRole,
            onSelectRole = viewModel::selectRole,
            onDismiss = viewModel::dismissSwitchRoleDialog,
        )
    }

    if (chromeState.showLogoutDialog) {
        ConfirmLogoutDialog(
            onConfirm = viewModel::confirmLogout,
            onDismiss = viewModel::dismissLogoutDialog,
        )
    }
}
