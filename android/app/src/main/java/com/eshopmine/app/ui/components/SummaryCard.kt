package com.eshopmine.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eshopmine.app.model.SummaryBlock
import com.eshopmine.app.ui.theme.ShopColors
import com.eshopmine.app.ui.theme.ShopRadii
import com.eshopmine.app.ui.theme.ShopTextStyles

@Composable
fun SummaryCard(
    block: SummaryBlock,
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
                Text(
                    text = block.month,
                    style = ShopTextStyles.CardName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                FinanceBox(
                    govtFee = block.govtFee,
                    serviceCharge = block.serviceCharge,
                    totalAmount = block.totalAmount,
                    due = block.due,
                    showBreakdown = true,
                    dueLabel = "Due Amount",
                )
            }
        }
    }
}
