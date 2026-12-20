package com.eshopmine.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.eshopmine.app.model.Role
import com.eshopmine.app.ui.theme.ShopColors
import com.eshopmine.app.ui.theme.ShopFonts
import com.eshopmine.app.ui.theme.ShopRadii

@Composable
fun SwitchRoleDialog(
    currentRole: Role,
    isSwitching: Boolean,
    onSelectRole: (Role) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = { if (!isSwitching) onDismiss() }) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(ShopRadii.Modal),
            color = ShopColors.CardBg,
            border = BorderStroke(1.dp, ShopColors.GlassBorder),
            shadowElevation = 16.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Switch Role",
                        color = ShopColors.TextPrimary,
                        fontFamily = ShopFonts.Sans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    )
                    Text(
                        text = "Select a role to experience different access levels.",
                        color = ShopColors.TextSecondary,
                        fontFamily = ShopFonts.Sans,
                        fontSize = 12.sp,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RoleOptionCard(
                        title = "Administrator",
                        subtitle = "Full access — create, edit, delete, summary",
                        icon = Icons.Outlined.Shield,
                        active = currentRole == Role.ADMIN,
                        activeBg = ShopColors.AdminBg,
                        activeBorder = ShopColors.AdminBorderActive,
                        activeIconBg = ShopColors.AdminBgActive,
                        activeText = ShopColors.AdminTextActive,
                        enabled = !isSwitching,
                        onClick = { onSelectRole(Role.ADMIN) },
                    )
                    RoleOptionCard(
                        title = "Standard User",
                        subtitle = "View only — financial fields hidden",
                        icon = Icons.Outlined.Person,
                        active = currentRole == Role.NORMAL,
                        activeBg = ShopColors.UserBg,
                        activeBorder = ShopColors.UserBorderActive,
                        activeIconBg = ShopColors.UserBgActive,
                        activeText = ShopColors.UserTextActive,
                        enabled = !isSwitching,
                        onClick = { onSelectRole(Role.NORMAL) },
                    )
                }

                if (isSwitching) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = ShopColors.Accent,
                        )
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    enabled = !isSwitching,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(ShopRadii.Control),
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = ShopColors.Muted,
                        contentColor = ShopColors.TextSecondary,
                    ),
                ) {
                    Text(
                        text = "Close",
                        fontFamily = ShopFonts.Sans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    active: Boolean,
    activeBg: Color,
    activeBorder: Color,
    activeIconBg: Color,
    activeText: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val containerBg = if (active) activeBg else Color.Transparent
    val borderColor = if (active) activeBorder else ShopColors.InputBorderSubtle
    val borderWidth = if (active) 2.dp else 1.dp
    val iconBg = if (active) activeIconBg else ShopColors.MutedHover
    val iconTint = if (active) activeText else ShopColors.TextSecondary

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ShopRadii.Modal))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(ShopRadii.Modal),
        color = containerBg,
        border = BorderStroke(borderWidth, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(14.dp),
                color = iconBg,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    color = if (active) activeText else ShopColors.TextPrimary,
                    fontFamily = ShopFonts.Sans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                )
                Text(
                    text = subtitle,
                    color = ShopColors.TextSecondary,
                    fontFamily = ShopFonts.Sans,
                    fontSize = 11.5.sp,
                )
            }

            if (active) {
                Surface(
                    shape = RoundedCornerShape(ShopRadii.Control),
                    color = activeIconBg,
                ) {
                    Text(
                        text = "Active",
                        color = activeText,
                        fontFamily = ShopFonts.Sans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}
