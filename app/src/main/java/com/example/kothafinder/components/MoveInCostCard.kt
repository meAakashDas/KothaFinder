package com.example.kothafinder.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kothafinder.model.RoomModel
import com.example.kothafinder.ui.theme.KothaMotion
import com.example.kothafinder.ui.theme.KothaSegmentedControl
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.rememberReducedMotion
import com.example.kothafinder.utils.Formatters
import com.example.kothafinder.utils.STAY_MONTH_OPTIONS

@Composable
fun MoveInCostCard(room: RoomModel) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    val selectedMonths = STAY_MONTH_OPTIONS[selectedIndex]
    val reducedMotion = rememberReducedMotion()
    val segmentLabels = remember { STAY_MONTH_OPTIONS.map { "$it mo" } }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KothaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)
        ) {
            Text(
                text = "Move-in Cost Breakdown",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            CostRow(
                label = "Monthly Rent",
                amount = Formatters.formatNpr(room.monthlyRent)
            )
            CostRow(
                label = "Security Deposit (Refundable)",
                amount = Formatters.formatNpr(room.deposit)
            )
            CostRow(
                label = "Est. Monthly Utilities",
                amount = Formatters.formatNpr(room.estimatedUtilities)
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = KothaSpacing.md, vertical = KothaSpacing.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "First Month Total",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = Formatters.formatNpr(room.firstMonthTotal()),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            )

            Text(
                text = "Estimate Stay Duration",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            KothaSegmentedControl(
                options = segmentLabels,
                selectedIndex = selectedIndex,
                onSelected = { selectedIndex = it }
            )

            AnimatedContent(
                targetState = selectedMonths,
                transitionSpec = {
                    fadeIn(
                        animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.snappySpring()
                    ) togetherWith fadeOut(
                        animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.snappySpring()
                    )
                },
                label = "stayTotalAnimation"
            ) { months ->
                Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.sm)) {
                    CostRow(
                        label = "Rent + Utilities ($months mo)",
                        amount = Formatters.formatNpr(room.stayTotalWithoutDeposit(months))
                    )
                    CostRow(
                        label = "Total Including Deposit",
                        amount = Formatters.formatNpr(room.stayTotalWithDeposit(months)),
                        emphasize = true
                    )
                }
            }

            Text(
                text = "Electricity and water charges may vary by actual meter usage.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CostRow(
    label: String,
    amount: String,
    emphasize: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (emphasize) FontWeight.SemiBold else FontWeight.Normal,
            color = if (emphasize) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFeatureSettings = "tnum"
            ),
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
