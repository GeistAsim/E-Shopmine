package com.eshopmine.app.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eshopmine.app.ui.components.EmptyTransactionsView
import com.eshopmine.app.ui.components.ErrorStateView
import com.eshopmine.app.ui.components.LoadingOverlay
import com.eshopmine.app.ui.components.SummaryCard
import com.eshopmine.app.ui.home.TransactionsListHeader
import com.eshopmine.app.ui.theme.ShopColors

@Composable
fun SummaryRoute(
    onShowFeedback: suspend (message: String, isError: Boolean) -> Unit,
    viewModel: SummaryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is SummaryEvent.Snackbar -> onShowFeedback(event.message, event.isError)
            }
        }
    }

    SummaryScreen(
        uiState = uiState,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::retry,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(
    uiState: SummaryUiState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when (uiState) {
            SummaryUiState.Loading -> {
                LoadingOverlay(visible = true)
            }

            is SummaryUiState.Error -> {
                ErrorStateView(
                    message = uiState.message,
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            is SummaryUiState.Success -> {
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
                                title = "Financial Summary",
                                recordCount = uiState.blocks.size,
                                showNewButton = false,
                                onNewClick = {},
                            )
                        }

                        if (uiState.blocks.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                EmptyTransactionsView(
                                    title = "No summary data",
                                    subtitle = "Summary totals will appear once transactions exist.",
                                    showNewAction = false,
                                    onNewTransactionClick = {},
                                )
                            }
                        } else {
                            items(
                                items = uiState.blocks,
                                key = { it.id },
                            ) { block ->
                                SummaryCard(block = block)
                            }
                        }
                    }
                }
            }
        }
    }
}
