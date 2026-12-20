package com.eshopmine.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eshopmine.app.ui.theme.ShopColors
import com.eshopmine.app.ui.theme.ShopFonts
import com.eshopmine.app.ui.theme.ShopRadii

@Composable
fun FinanceBox(
    govtFee: Int?,
    serviceCharge: Int?,
    totalAmount: Int?,
    due: Int,
    showBreakdown: Boolean,
    dueLabel: String = "Balance Due",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ShopRadii.Control),
        color = ShopColors.Muted,
        border = BorderStroke(1.dp, ShopColors.GlassBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (showBreakdown) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val useTwoColumnWrap = maxWidth < 250.dp
                    if (useTwoColumnWrap) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                FinanceMetric(
                                    label = "Govt Fee",
                                    value = formatRupees(govtFee ?: 0),
                                    modifier = Modifier.weight(1f),
                                )
                                FinanceMetric(
                                    label = "Svc. Charge",
                                    value = formatRupees(serviceCharge ?: 0),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            FinanceMetric(
                                label = "Total",
                                value = formatRupees(totalAmount ?: 0),
                                highlighted = true,
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FinanceMetric(
                                label = "Govt Fee",
                                value = formatRupees(govtFee ?: 0),
                                modifier = Modifier.weight(1f),
                            )
                            FinanceMetric(
                                label = "Svc. Charge",
                                value = formatRupees(serviceCharge ?: 0),
                                modifier = Modifier.weight(1f),
                            )
                            FinanceMetric(
                                label = "Total",
                                value = formatRupees(totalAmount ?: 0),
                                highlighted = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                HorizontalDivider(color = ShopColors.GlassBorder, thickness = 1.dp)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = dueLabel,
                    color = ShopColors.TextSecondary,
                    fontFamily = ShopFonts.Sans,
                    fontSize = 13.6.sp,
                )
                Text(
                    text = if (due > 0) formatRupees(due) else "Fully Paid",
                    color = if (due > 0) ShopColors.Danger else ShopColors.Success,
                    fontFamily = ShopFonts.Sans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.4.sp,
                )
            }
        }
    }
}

@Composable
private fun FinanceMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label.uppercase(),
            color = ShopColors.TextSecondary,
            fontFamily = ShopFonts.Sans,
            fontSize = 11.6.sp,
            letterSpacing = 0.3.sp,
        )
        Text(
            text = value,
            color = if (highlighted) ShopColors.Accent else ShopColors.TextPrimary,
            fontFamily = ShopFonts.Sans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.6.sp,
        )
    }
}

fun formatRupees(amount: Int): String = "₹$amount.00"
