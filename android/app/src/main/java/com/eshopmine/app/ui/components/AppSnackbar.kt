package com.eshopmine.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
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

class AppSnackbarVisuals(
    val title: String,
    override val message: String,
    val isError: Boolean,
    override val duration: SnackbarDuration =
        if (isError) SnackbarDuration.Long else SnackbarDuration.Short,
    override val actionLabel: String? = null,
    override val withDismissAction: Boolean = true,
) : SnackbarVisuals

suspend fun SnackbarHostState.showAppSnackbar(
    message: String,
    isError: Boolean = false,
    title: String = if (isError) "Error" else "Success",
) {
    currentSnackbarData?.dismiss()
    showSnackbar(
        AppSnackbarVisuals(
            title = title,
            message = message,
            isError = isError,
        ),
    )
}

@Composable
fun AppSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    ) { data ->
        AppSnackbarCard(data = data)
    }
}

@Composable
private fun AppSnackbarCard(
    data: SnackbarData,
) {
    val custom = data.visuals as? AppSnackbarVisuals
    val isError = custom?.isError == true
    val title = custom?.title ?: if (isError) "Error" else "Notice"
    val accentColor = if (isError) ShopColors.Danger else ShopColors.Accent
    val iconCircleBg = if (isError) ShopColors.DangerBgTransparent else ShopColors.GlowCyanMedium
    val icon = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ShopRadii.Control),
        color = ShopColors.GlassSurface,
        border = BorderStroke(1.dp, ShopColors.GlassBorder),
        shadowElevation = 10.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accentColor),
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = CircleShape,
                    color = iconCircleBg,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = title,
                        color = ShopColors.TextPrimary,
                        fontFamily = ShopFonts.Sans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )
                    Text(
                        text = data.visuals.message,
                        color = ShopColors.TextSecondary,
                        fontFamily = ShopFonts.Sans,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                }

                IconButton(
                    onClick = { data.dismiss() },
                    modifier = Modifier.size(28.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Dismiss notification",
                        tint = ShopColors.TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
