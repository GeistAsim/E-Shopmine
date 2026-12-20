package com.eshopmine.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eshopmine.app.model.Record
import com.eshopmine.app.model.Role
import com.eshopmine.app.ui.components.ConfirmDeleteDialog
import com.eshopmine.app.ui.components.EmptyTransactionsView
import com.eshopmine.app.ui.components.ErrorStateView
import com.eshopmine.app.ui.components.GradientButton
import com.eshopmine.app.ui.components.LoadingOverlay
import com.eshopmine.app.ui.components.TxnCard
import com.eshopmine.app.ui.theme.ShopColors
import com.eshopmine.app.ui.theme.ShopFonts
import com.eshopmine.app.ui.theme.ShopTextStyles

@Composable
fun HomeRoute(
    role: Role,
    onNewTransaction: () -> Unit,
    onEditTransaction: (Record) -> Unit,
    onDialPhone: (String) -> Unit,
    onCopyApplicationId: (String) -> Unit,
    onShowFeedback: suspend (message: String, isError: Boolean) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeEvent.Snackbar -> onShowFeedback(event.message, event.isError)
            }
        }
    }

    HomeScreen(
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
fun HomeScreen(
    uiState: HomeUiState,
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
            HomeUiState.Loading -> {
                LoadingOverlay(visible = true)
            }

            is HomeUiState.Error -> {
                ErrorStateView(
                    message = uiState.message,
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            is HomeUiState.Success -> {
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
                                    title = "No transactions yet",
                                    subtitle = if (role.isAdmin) {
                                        "Create your first client transaction record to track services and dues."
                                    } else {
                                        "No records are available under your account yet."
                                    },
                                    showNewAction = role.isAdmin,
                                    onNewTransactionClick = onNewTransaction,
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

                            if (uiState.records.size >= 50) {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Text(
                                        text = "Showing latest 50 records",
                                        color = ShopColors.TextSecondary,
                                        fontFamily = ShopFonts.Sans,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                    )
                                }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TransactionsListHeader(
    title: String,
    recordCount: Int,
    showNewButton: Boolean,
    onNewClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(10.dp),
//        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = ShopTextStyles.PageTitle,
            )
            Text(
                text = "$recordCount ${if (recordCount == 1) "record" else "records"}",
                color = ShopColors.TextSecondary,
                fontFamily = ShopFonts.Sans,
                fontSize = 14.sp,
            )
        }

        if (showNewButton) {
            GradientButton(
                onClick = onNewClick,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Text(text = "New Transaction")
            }
        }
    }
}
