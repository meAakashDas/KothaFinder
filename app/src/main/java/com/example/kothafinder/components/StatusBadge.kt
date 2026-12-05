package com.example.kothafinder.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.kothaSemanticColors
import com.example.kothafinder.utils.InquiryStatus
import com.example.kothafinder.utils.RoomStatus

@Composable
fun StatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    leadingIcon: ImageVector? = null
) {
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = KothaSpacing.sm + 2.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KothaSpacing.xs)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = text,
                    modifier = Modifier.size(13.dp),
                    tint = contentColor
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}

@Composable
fun RoomStatusBadge(status: String) {
    val semantics = kothaSemanticColors()
    when (status) {
        RoomStatus.APPROVED -> StatusBadge(
            text = "Approved",
            containerColor = semantics.successBg,
            contentColor = semantics.success,
            leadingIcon = Icons.Default.CheckCircle
        )
        RoomStatus.REJECTED -> StatusBadge(
            text = "Rejected",
            containerColor = semantics.dangerBg,
            contentColor = semantics.danger,
            leadingIcon = Icons.Default.Cancel
        )
        else -> StatusBadge(
            text = "Pending Review",
            containerColor = semantics.warningBg,
            contentColor = semantics.warning,
            leadingIcon = Icons.Default.Schedule
        )
    }
}

@Composable
fun InquiryStatusBadge(status: String) {
    val semantics = kothaSemanticColors()
    when (status) {
        InquiryStatus.ACCEPTED -> StatusBadge(
            text = "Accepted",
            containerColor = semantics.successBg,
            contentColor = semantics.success,
            leadingIcon = Icons.Default.CheckCircle
        )
        InquiryStatus.DECLINED -> StatusBadge(
            text = "Declined",
            containerColor = semantics.dangerBg,
            contentColor = semantics.danger,
            leadingIcon = Icons.Default.Cancel
        )
        else -> StatusBadge(
            text = "Pending",
            containerColor = semantics.warningBg,
            contentColor = semantics.warning,
            leadingIcon = Icons.Default.Schedule
        )
    }
}

@Composable
fun VerifiedOwnerBadge() {
    val semantics = kothaSemanticColors()
    StatusBadge(
        text = "Verified Owner",
        containerColor = semantics.verifiedBg,
        contentColor = semantics.verifiedFg,
        leadingIcon = Icons.Default.Verified
    )
}

@Composable
fun AvailabilityBadge(isAvailable: Boolean) {
    val semantics = kothaSemanticColors()
    if (isAvailable) {
        StatusBadge(
            text = "Available",
            containerColor = semantics.successBg,
            contentColor = semantics.success,
            leadingIcon = Icons.Default.EventAvailable
        )
    } else {
        StatusBadge(
            text = "Rented",
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            leadingIcon = Icons.Default.Lock
        )
    }
}
