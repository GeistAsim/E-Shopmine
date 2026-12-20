package com.eshopmine.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eshopmine.app.R
import com.eshopmine.app.model.Role
import com.eshopmine.app.ui.theme.ShopColors
import com.eshopmine.app.ui.theme.ShopFonts
import com.eshopmine.app.ui.theme.ShopRadii
import com.eshopmine.app.ui.theme.ShopTextStyles

@Composable
fun AppTopBar(
    role: Role,
    searchQuery: String,
    isSearchActive: Boolean,
    isSummaryRoute: Boolean,
    isNewPostRoute: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onHomeClick: () -> Unit,
    onNewPostClick: () -> Unit,
    onSummaryClick: () -> Unit,
    onSwitchRoleClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchExpanded by rememberSaveable(isSearchActive) { mutableStateOf(isSearchActive) }
    var menuExpanded by rememberSaveable { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ShopColors.GlassSurface,
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                val isWide = maxWidth >= 600.dp

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.brand_logo),
                            contentDescription = "E-Shopmine home",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .width(64.dp)
                                .height(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    searchExpanded = false
                                    onHomeClick()
                                },
                        )

                        if (isWide) {
                            SearchPillField(
                                query = searchQuery,
                                onQueryChange = onSearchQueryChange,
                                onSubmit = onSearchSubmit,
                                modifier = Modifier
                                    .weight(1f)
                                    .widthIn(max = 320.dp),
                            )
                            Spacer(modifier = Modifier.weight(1f))

                            if (role.isAdmin) {
                                NavLabelButton(
                                    label = "New Post",
                                    icon = Icons.Outlined.Add,
                                    active = isNewPostRoute,
                                    onClick = onNewPostClick,
                                )
                                NavLabelButton(
                                    label = "Summary",
                                    icon = Icons.Outlined.BarChart,
                                    active = isSummaryRoute,
                                    onClick = onSummaryClick,
                                )
                            }
                            NavLabelButton(
                                label = "Switch Role",
                                icon = Icons.Outlined.SwapHoriz,
                                active = false,
                                onClick = onSwitchRoleClick,
                            )
                            NavLabelButton(
                                label = "Logout",
                                icon = Icons.AutoMirrored.Outlined.Logout,
                                active = false,
                                danger = true,
                                onClick = onLogoutClick,
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))

                            IconButton(
                                onClick = { searchExpanded = !searchExpanded },
                            ) {
                                Icon(
                                    imageVector = if (searchExpanded) Icons.Outlined.Close else Icons.Outlined.Search,
                                    contentDescription = if (searchExpanded) "Close search" else "Search transactions",
                                    tint = ShopColors.TextSecondary,
                                )
                            }

                            if (role.isAdmin) {
                                IconButton(onClick = onNewPostClick) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "New transaction",
                                        tint = if (isNewPostRoute) ShopColors.Accent else ShopColors.TextSecondary,
                                    )
                                }
                                IconButton(onClick = onSummaryClick) {
                                    Icon(
                                        imageVector = Icons.Outlined.BarChart,
                                        contentDescription = "Financial summary",
                                        tint = if (isSummaryRoute) ShopColors.Accent else ShopColors.TextSecondary,
                                    )
                                }
                            }

                            Box {
                                IconButton(onClick = { menuExpanded = true }) {
                                    Icon(
                                        imageVector = Icons.Outlined.MoreVert,
                                        contentDescription = "Account menu",
                                        tint = ShopColors.TextSecondary,
                                    )
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false },
                                    containerColor = ShopColors.CardBg,
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "Switch Role",
                                                color = ShopColors.TextPrimary,
                                                fontFamily = ShopFonts.Sans,
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.SwapHoriz,
                                                contentDescription = null,
                                                tint = ShopColors.TextSecondary,
                                            )
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onSwitchRoleClick()
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "Logout",
                                                color = ShopColors.Danger,
                                                fontFamily = ShopFonts.Sans,
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Outlined.Logout,
                                                contentDescription = null,
                                                tint = ShopColors.Danger,
                                            )
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onLogoutClick()
                                        },
                                    )
                                }
                            }
                        }
                    }

                    if (!isWide) {
                        AnimatedVisibility(visible = searchExpanded) {
                            SearchPillField(
                                query = searchQuery,
                                onQueryChange = onSearchQueryChange,
                                onSubmit = onSearchSubmit,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = ShopColors.SubtleDivider, thickness = 1.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RoleBadge(role = role)
                Text(
                    text = "Signed in",
                    color = ShopColors.TextSecondary,
                    fontFamily = ShopFonts.Sans,
                    fontSize = 12.sp,
                )
            }

            HorizontalDivider(color = ShopColors.GlassBorder, thickness = 1.dp)
        }
    }
}

@Composable
private fun SearchPillField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(ShopRadii.Control),
        color = ShopColors.BgPrimary.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, ShopColors.GlassBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = ShopColors.TextSecondary,
                modifier = Modifier.size(16.dp),
            )
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search transactions…",
                        color = ShopColors.TextSecondary,
                        fontFamily = ShopFonts.Sans,
                        fontSize = 14.sp,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = ShopTextStyles.Input,
                    cursorBrush = SolidColor(ShopColors.Accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Clear search query",
                    tint = ShopColors.TextSecondary,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable { onQueryChange("") },
                )
            }
        }
    }
}

@Composable
private fun NavLabelButton(
    label: String,
    icon: ImageVector,
    active: Boolean,
    danger: Boolean = false,
    onClick: () -> Unit,
) {
    val contentColor = when {
        danger -> ShopColors.Danger
        active -> ShopColors.Accent
        else -> ShopColors.TextSecondary
    }
    val containerColor = when {
        active -> ShopColors.InfoBg
        else -> Color.Transparent
    }

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(ShopRadii.Control))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(ShopRadii.Control),
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                color = contentColor,
                fontFamily = ShopFonts.Sans,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 12.sp,
            )
        }
    }
}
