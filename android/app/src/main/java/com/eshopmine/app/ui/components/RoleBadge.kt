package com.eshopmine.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eshopmine.app.model.Role
import com.eshopmine.app.ui.theme.ShopColors
import com.eshopmine.app.ui.theme.ShopFonts

@Composable
fun RoleBadge(
    role: Role,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (role.isAdmin) ShopColors.AdminBg else ShopColors.UserBg
    val textColor = if (role.isAdmin) ShopColors.AdminText else ShopColors.UserText
    val borderColor = if (role.isAdmin) ShopColors.AdminBorder else ShopColors.UserBorder
    val label = if (role.isAdmin) "Administrator" else "Normal User"

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = label,
                color = textColor,
                fontFamily = ShopFonts.Sans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
            )
        }
    }
}
