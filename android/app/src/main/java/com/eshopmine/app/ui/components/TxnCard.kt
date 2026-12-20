package com.eshopmine.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eshopmine.app.model.Record
import com.eshopmine.app.model.Role
import com.eshopmine.app.ui.theme.ShopColors
import com.eshopmine.app.ui.theme.ShopFonts
import com.eshopmine.app.ui.theme.ShopRadii
import com.eshopmine.app.ui.theme.ShopTextStyles

@Composable
fun TxnCard(
    record: Record,
    role: Role,
    onCallClick: (String) -> Unit,
    onCopyApplicationId: (String) -> Unit,
    onEditClick: (Record) -> Unit,
    onDeleteClick: (Record) -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ShopRadii.Card),
        colors = CardDefaults.elevatedCardColors(containerColor = ShopColors.CardBg),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(ShopRadii.Card),
            color = ShopColors.CardBg,
            border = BorderStroke(1.dp, ShopColors.GlassBorder),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header: Client Name & Contact link
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = record.name,
                        style = ShopTextStyles.CardName,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(enabled = record.contact.isNotBlank()) {
                                onCallClick(record.contact)
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Phone,
                            contentDescription = "Dial contact",
                            tint = ShopColors.TextSecondary,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = record.contact,
                            color = ShopColors.TextSecondary,
                            fontFamily = ShopFonts.Sans,
                            fontSize = 13.6.sp,
                        )
                    }
                }

                // Service / Type / Application ID grid
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        InfoField(
                            icon = Icons.Outlined.LocalOffer,
                            label = "Service",
                            value = record.service,
                            modifier = Modifier.weight(1f),
                        )
                        InfoField(
                            icon = Icons.Outlined.Tag,
                            label = "Type",
                            value = record.serviceType,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onCopyApplicationId(record.applicationId) }
                            .padding(vertical = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tag,
                                contentDescription = null,
                                tint = ShopColors.TextSecondary,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "APPLICATION ID",
                                style = ShopTextStyles.FieldLabel,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "Copy Application ID",
                                tint = ShopColors.TextSecondary,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                        Text(
                            text = record.applicationId,
                            style = ShopTextStyles.FieldValueMono,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Financial Box
                FinanceBox(
                    govtFee = record.govtFee,
                    serviceCharge = record.serviceCharge,
                    totalAmount = record.totalAmount,
                    due = record.due,
                    showBreakdown = role.isAdmin,
                    dueLabel = "Balance Due",
                )

                // Card Footer: Date + Admin Actions
                HorizontalDivider(color = ShopColors.SubtleDivider, thickness = 1.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = record.createdAt,
                        color = ShopColors.TextSecondary,
                        fontFamily = ShopFonts.Sans,
                        fontSize = 12.sp,
                    )

                    if (role.isAdmin) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CardActionPill(
                                label = "Edit",
                                icon = Icons.Outlined.Edit,
                                bgColor = ShopColors.InfoBg,
                                textColor = ShopColors.InfoText,
                                borderColor = ShopColors.InfoBorder,
                                onClick = { onEditClick(record) },
                            )
                            CardActionPill(
                                label = "Delete",
                                icon = Icons.Outlined.Delete,
                                bgColor = ShopColors.DangerBg,
                                textColor = ShopColors.DangerText,
                                borderColor = ShopColors.DangerBorder,
                                onClick = { onDeleteClick(record) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoField(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ShopColors.TextSecondary,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = label.uppercase(),
                style = ShopTextStyles.FieldLabel,
            )
        }
        Text(
            text = value,
            style = ShopTextStyles.FieldValue,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CardActionPill(
    label: String,
    icon: ImageVector,
    bgColor: Color,
    textColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(ShopRadii.Control))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(ShopRadii.Control),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = textColor,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = label,
                color = textColor,
                fontFamily = ShopFonts.Sans,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
            )
        }
    }
}
