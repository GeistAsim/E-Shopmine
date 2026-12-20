package com.eshopmine.app.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eshopmine.app.model.Record
import com.eshopmine.app.model.Role
import com.eshopmine.app.ui.components.ConfirmDeleteDialog
import com.eshopmine.app.ui.components.EmptyTransactionsView
import com.eshopmine.app.ui.components.ErrorStateView
import com.eshopmine.app.ui.components.LoadingOverlay
import com.eshopmine.app.ui.components.TxnCard
import com.eshopmine.app.ui.home.TransactionsListHeader
import com.eshopmine.app.ui.theme.ShopColors

@Composable
fun SearchRoute(
    query: String,
    role: Role,
    onNewTransaction: () -> Unit,
    onEditTransaction: (Record) -> Unit,
    onDialPhone: (String) -> Unit,
    onCopyApplicationId: (String) -> Unit,
    onShowFeedback: suspend (message: String, isError: Boolean) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(query) {
        viewModel.updateQueryAndSearch(query)
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is SearchEvent.Snackbar -> onShowFeedback(event.message, event.isError)
            }
        }
    }

    SearchScreen(
        uiState = uiState,
        role = role,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::retry,
        onNewTransaction = onNewTransaction,
        onEditTransaction = onEditTransaction,
        onConfirmDelete = viewModel::deleteRecord,
        onDialPhone = onDialPhone,
        onCopyApplicationId = onCopyApplicationId,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    uiState: SearchUiState,
    role: Role,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onNewTransaction: () -> Unit,
    onEditTransaction: (Record) -> Unit,
    onConfirmDelete: (String) -> Unit,
    onDialPhone: (String) -> Unit,
    onCopyApplicationId: (String) -> Unit,
) {
    var pendingDeleteRecord by remember { mutableStateOf<Record?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        when (uiState) {
            SearchUiState.Loading -> {
                LoadingOverlay(visible = true)
            }

            is SearchUiState.Error -> {
                ErrorStateView(
                    message = uiState.message,
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            is SearchUiState.Success -> {
                val pullState = rememberPullToRefreshState()
                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = onRefresh,
                    state = pullState,
                    indicator = {
                        PullToRefreshDefaults.Indicator(
                            state = pullState,
                            isRefreshing = uiState.isRefreshing,
                            containerColor = ShopColors.CardBg,
                            color = ShopColors.Accent,
                            modifier = Modifier.align(Alignment.TopCenter),
                        )
                    },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 320.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            TransactionsListHeader(
                                title = "Transactions",
                                recordCount = uiState.records.size,
                                showNewButton = role.isAdmin,
                                onNewClick = onNewTransaction,
                            )
                        }

                        if (uiState.records.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                EmptyTransactionsView(
                                    title = "No matches found",
                                    subtitle = "No records matched \"${uiState.query}\". Try searching by name, phone, month (e.g. Nov26), or \"due\".",
                                    showNewAction = role.isAdmin,
                                    onNewTransactionClick = onNewTransaction,
                                    icon = Icons.Outlined.SearchOff,
                                )
                            }
                        } else {
                            items(
                                items = uiState.records,
                                key = { it.id },
                            ) { record ->
                                TxnCard(
                                    record = record,
                                    role = role,
                                    onCallClick = onDialPhone,
                                    onCopyApplicationId = onCopyApplicationId,
                                    onEditClick = onEditTransaction,
                                    onDeleteClick = { pendingDeleteRecord = it },
                                )
                            }
                        }
                    }
                }

                LoadingOverlay(visible = uiState.isMutating)
            }
        }
    }

    pendingDeleteRecord?.let { target ->
        ConfirmDeleteDialog(
            onConfirm = {
                pendingDeleteRecord = null
                onConfirmDelete(target.id)
            },
            onDismiss = { pendingDeleteRecord = null },
        )
    }
}
