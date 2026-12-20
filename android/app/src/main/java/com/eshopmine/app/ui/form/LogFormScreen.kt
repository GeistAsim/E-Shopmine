package com.eshopmine.app.ui.form

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eshopmine.app.ui.components.ErrorStateView
import com.eshopmine.app.ui.components.GradientButton
import com.eshopmine.app.ui.components.LoadingOverlay
import com.eshopmine.app.ui.components.ShopLabeledTextField
import com.eshopmine.app.ui.theme.ShopColors
import com.eshopmine.app.ui.theme.ShopFonts
import com.eshopmine.app.ui.theme.ShopRadii
import com.eshopmine.app.ui.theme.ShopTextStyles
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun LogFormRoute(
    onClose: () -> Unit,
    onSaved: suspend (message: String) -> Unit,
    onShowError: suspend (message: String) -> Unit,
    viewModel: LogFormViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is FormEvent.Saved -> onSaved(event.message)
                is FormEvent.Error -> onShowError(event.message)
            }
        }
    }

    LogFormScreen(
        uiState = uiState,
        onRetryLoad = viewModel::retryLoad,
        onClose = onClose,
        onNameChange = viewModel::onNameChange,
        onContactChange = viewModel::onContactChange,
        onServiceChange = viewModel::onServiceChange,
        onServiceTypeChange = viewModel::onServiceTypeChange,
        onApplicationIdChange = viewModel::onApplicationIdChange,
        onCreatedAtSelected = viewModel::onCreatedAtSelected,
        onGovtFeeChange = viewModel::onGovtFeeChange,
        onServiceChargeChange = viewModel::onServiceChargeChange,
        onDueChange = viewModel::onDueChange,
        onSubmit = viewModel::submit,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogFormScreen(
    uiState: FormState,
    onRetryLoad: () -> Unit,
    onClose: () -> Unit,
    onNameChange: (String) -> Unit,
    onContactChange: (String) -> Unit,
    onServiceChange: (String) -> Unit,
    onServiceTypeChange: (String) -> Unit,
    onApplicationIdChange: (String) -> Unit,
    onCreatedAtSelected: (String) -> Unit,
    onGovtFeeChange: (String) -> Unit,
    onServiceChargeChange: (String) -> Unit,
    onDueChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (uiState.isInitializing) {
            LoadingOverlay(visible = true)
            return
        }

        if (uiState.loadError != null) {
            ErrorStateView(
                message = uiState.loadError,
                onRetry = onRetryLoad,
                secondaryActionLabel = "Go Back",
                onSecondaryAction = onClose,
                modifier = Modifier.fillMaxSize(),
            )
            return
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 800.dp),
                shape = RoundedCornerShape(ShopRadii.Sheet),
                color = ShopColors.CardBg,
                border = BorderStroke(1.dp, ShopColors.GlassBorder),
                shadowElevation = 8.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(ShopRadii.Control))
                                    .background(ShopColors.PrimaryGradient),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (uiState.isEditMode) Icons.Outlined.Edit else Icons.Outlined.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (uiState.isEditMode) "Edit Transaction" else "New Transaction",
                                    style = ShopTextStyles.FormTitle,
                                )
                                Text(
                                    text = if (uiState.isEditMode) {
                                        "Update transaction details"
                                    } else {
                                        "Fill in the details below"
                                    },
                                    color = ShopColors.TextSecondary,
                                    fontFamily = ShopFonts.Sans,
                                    fontSize = 13.5.sp,
                                )
                            }
                        }

                        IconButton(onClick = onClose) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close transaction form",
                                tint = ShopColors.TextSecondary,
                            )
                        }
                    }

                    HorizontalDivider(color = ShopColors.GlassBorder, thickness = 1.dp)

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                    ) {
                        val twoCol = maxWidth >= 560.dp

                        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                            // Section 1: Client Information
                            FormSectionHeader(
                                icon = Icons.Outlined.Person,
                                title = "Client Information",
                            )

                            if (uiState.isEditMode) {
                                ShopLabeledTextField(
                                    label = "Log ID",
                                    value = uiState.id,
                                    onValueChange = {},
                                    placeholder = "",
                                    enabled = false,
                                    textStyle = ShopTextStyles.Input.copy(fontFamily = ShopFonts.Mono),
                                )
                            }

                            ShopLabeledTextField(
                                label = "Full Name",
                                value = uiState.name,
                                onValueChange = onNameChange,
                                placeholder = "e.g. Mehmed Khan",
                                errorMessage = uiState.nameError,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            )

                            ShopLabeledTextField(
                                label = "Contact No.",
                                value = uiState.contact,
                                onValueChange = onContactChange,
                                placeholder = "e.g. 7598421562",
                                errorMessage = uiState.contactError,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Phone,
                                    imeAction = ImeAction.Next,
                                ),
                            )

                            // Section 2: Service Details
                            FormSectionHeader(
                                icon = Icons.Outlined.LocalOffer,
                                title = "Service Details",
                            )

                            if (twoCol) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    ShopLabeledTextField(
                                        label = "Service",
                                        value = uiState.service,
                                        onValueChange = onServiceChange,
                                        placeholder = "e.g. Passport",
                                        errorMessage = uiState.serviceError,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                        modifier = Modifier.weight(1f),
                                    )
                                    ShopLabeledTextField(
                                        label = "Service Type",
                                        value = uiState.serviceType,
                                        onValueChange = onServiceTypeChange,
                                        placeholder = "e.g. New",
                                        errorMessage = uiState.serviceTypeError,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            } else {
                                ShopLabeledTextField(
                                    label = "Service",
                                    value = uiState.service,
                                    onValueChange = onServiceChange,
                                    placeholder = "e.g. Passport",
                                    errorMessage = uiState.serviceError,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                )
                                ShopLabeledTextField(
                                    label = "Service Type",
                                    value = uiState.serviceType,
                                    onValueChange = onServiceTypeChange,
                                    placeholder = "e.g. New",
                                    errorMessage = uiState.serviceTypeError,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                )
                            }

                            ShopLabeledTextField(
                                label = "Application ID",
                                value = uiState.applicationId,
                                onValueChange = onApplicationIdChange,
                                placeholder = "e.g. ABC-458-DEF-96321",
                                textStyle = ShopTextStyles.Input.copy(fontFamily = ShopFonts.Mono),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            )

                            CreatedAtField(
                                value = uiState.createdAt,
                                onOpenPicker = { showDatePicker = true },
                                onResetToday = { onCreatedAtSelected("Default") },
                            )

                            if (uiState.isBackdatedNewRecord) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(ShopRadii.Control),
                                    color = ShopColors.InfoBg,
                                    border = BorderStroke(1.dp, ShopColors.InfoBorder),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Info,
                                            contentDescription = null,
                                            tint = ShopColors.InfoText,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "Backdated new records are grouped under the current month in Financial Summary.",
                                            color = ShopColors.InfoText,
                                            fontFamily = ShopFonts.Sans,
                                            fontSize = 12.5.sp,
                                            lineHeight = 17.sp,
                                        )
                                    }
                                }
                            }

                            // Section 3: Financial Details
                            FormSectionHeader(
                                icon = Icons.Outlined.Payments,
                                title = "Financial Details",
                            )

                            if (twoCol) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    ShopLabeledTextField(
                                        label = "Govt Fee (₹)",
                                        value = uiState.govtFee,
                                        onValueChange = onGovtFeeChange,
                                        placeholder = "0",
                                        errorMessage = uiState.govtFeeError,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Number,
                                            imeAction = ImeAction.Next,
                                        ),
                                        modifier = Modifier.weight(1f),
                                    )
                                    ShopLabeledTextField(
                                        label = "Service Charge (₹)",
                                        value = uiState.serviceCharge,
                                        onValueChange = onServiceChargeChange,
                                        placeholder = "0",
                                        errorMessage = uiState.serviceChargeError,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Number,
                                            imeAction = ImeAction.Next,
                                        ),
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            } else {
                                ShopLabeledTextField(
                                    label = "Govt Fee (₹)",
                                    value = uiState.govtFee,
                                    onValueChange = onGovtFeeChange,
                                    placeholder = "0",
                                    errorMessage = uiState.govtFeeError,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next,
                                    ),
                                )
                                ShopLabeledTextField(
                                    label = "Service Charge (₹)",
                                    value = uiState.serviceCharge,
                                    onValueChange = onServiceChargeChange,
                                    placeholder = "0",
                                    errorMessage = uiState.serviceChargeError,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next,
                                    ),
                                )
                            }

                            // Live Total Amount Box
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(ShopRadii.Control),
                                color = ShopColors.InputBg,
                                border = BorderStroke(1.dp, ShopColors.InputBorderSubtle),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CreditCard,
                                            contentDescription = null,
                                            tint = ShopColors.Accent,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "Total Amount",
                                            color = ShopColors.Accent,
                                            fontFamily = ShopFonts.Sans,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                        )
                                    }

                                    Text(
                                        text = "₹${uiState.totalAmount}",
                                        color = ShopColors.Accent,
                                        fontFamily = ShopFonts.Sans,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                    )
                                }
                            }

                            ShopLabeledTextField(
                                label = "Due Amount (₹)",
                                value = uiState.due,
                                onValueChange = onDueChange,
                                placeholder = "0",
                                errorMessage = uiState.dueError,
                                textStyle = ShopTextStyles.Input.copy(
                                    color = ShopColors.Danger,
                                    fontWeight = FontWeight.Bold,
                                ),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done,
                                ),
                            )

                            HorizontalDivider(color = ShopColors.GlassBorder, thickness = 1.dp)

                            if (twoCol) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                                ) {
                                    CancelFormButton(onClick = onClose)
                                    GradientButton(
                                        onClick = onSubmit,
                                        enabled = !uiState.isSubmitting,
                                    ) {
                                        Text(
                                            text = if (uiState.isEditMode) {
                                                "Save Changes"
                                            } else {
                                                "Create Transaction"
                                            },
                                        )
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    GradientButton(
                                        onClick = onSubmit,
                                        enabled = !uiState.isSubmitting,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = if (uiState.isEditMode) {
                                                "Save Changes"
                                            } else {
                                                "Create Transaction"
                                            },
                                        )
                                    }
                                    CancelFormButton(
                                        onClick = onClose,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        LoadingOverlay(visible = uiState.isSubmitting)
    }

    if (showDatePicker) {
        val initialDate = remember(uiState.createdAt) {
            if (uiState.createdAt.equals("Default", ignoreCase = true)) {
                LocalDate.now()
            } else {
                runCatching { LocalDate.parse(uiState.createdAt, DateTimeFormatter.ISO_LOCAL_DATE) }
                    .getOrElse { LocalDate.now() }
            }
        }
        val initialMillis = remember(initialDate) {
            initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                        val millis = pickerState.selectedDateMillis
                        if (millis != null) {
                            val selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            if (selectedDate == LocalDate.now()) {
                                onCreatedAtSelected("Default")
                            } else {
                                onCreatedAtSelected(
                                    selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
                                )
                            }
                        }
                    },
                ) {
                    Text(text = "Select", color = ShopColors.Accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = "Cancel", color = ShopColors.TextSecondary)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = ShopColors.CardBg),
        ) {
            DatePicker(
                state = pickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = ShopColors.CardBg,
                    selectedDayContainerColor = ShopColors.Accent,
                    todayDateBorderColor = ShopColors.Accent,
                    todayContentColor = ShopColors.Accent,
                ),
            )
        }
    }
}

@Composable
private fun FormSectionHeader(
    icon: ImageVector,
    title: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ShopColors.TextSecondary,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = title.uppercase(),
            style = ShopTextStyles.SectionLabel,
        )
        HorizontalDivider(
            color = ShopColors.GlassBorder,
            thickness = 1.dp,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun CreatedAtField(
    value: String,
    onOpenPicker: () -> Unit,
    onResetToday: () -> Unit,
) {
    val isDefault = value.equals("Default", ignoreCase = true)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Created At",
            color = ShopColors.TextPrimary,
            fontFamily = ShopFonts.Sans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(ShopRadii.Control))
                .clickable(onClick = onOpenPicker),
            shape = RoundedCornerShape(ShopRadii.Control),
            color = ShopColors.InputBg,
            border = BorderStroke(1.dp, ShopColors.InputBorderSubtle),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = "Choose transaction date",
                        tint = ShopColors.TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (isDefault) "Default (Today)" else value,
                        style = ShopTextStyles.Input,
                    )
                }

                if (!isDefault) {
                    Text(
                        text = "Use Today",
                        color = ShopColors.Accent,
                        fontFamily = ShopFonts.Sans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onResetToday)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CancelFormButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(ShopRadii.Control),
        colors = ButtonDefaults.textButtonColors(
            containerColor = ShopColors.Muted,
            contentColor = ShopColors.TextSecondary,
        ),
    ) {
        Text(
            text = "Cancel",
            fontFamily = ShopFonts.Sans,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
