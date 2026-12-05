package com.example.kothafinder.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.kothafinder.model.RoomModel
import com.example.kothafinder.ui.theme.KothaHaptics
import com.example.kothafinder.ui.theme.KothaMotion
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.kothaPressable
import com.example.kothafinder.ui.theme.rememberHapticPerformer
import com.example.kothafinder.ui.theme.rememberReducedMotion
import com.example.kothafinder.utils.Formatters
import com.example.kothafinder.utils.Validators

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoomCard(
    room: RoomModel,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: (() -> Unit)? = null,
    showStatusBadge: Boolean = false,
    footerContent: (@Composable () -> Unit)? = null
) {
    val cardInteractionSource = remember { MutableInteractionSource() }
    val performHaptic = rememberHapticPerformer()
    val reducedMotion = rememberReducedMotion()

    val specsSummary = remember(room) {
        buildList {
            add("${room.waterSupply} Water")
            if (room.parking.isNotBlank() && room.parking != "None") add("${room.parking} Parking")
            if (room.wifiAvailable) add("Wi-Fi")
            if (room.furnished) add("Furnished")
            if (room.attachedBathroom) add("Attached Bath")
        }.joinToString(" · ")
    }

    Card(
        onClick = {
            performHaptic(KothaHaptics.TAP)
            onClick()
        },
        modifier = Modifier
            .fillMaxWidth()
            .kothaPressable(
                interactionSource = cardInteractionSource,
                pressedScale = 0.98f
            ),
        interactionSource = cardInteractionSource,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Exact concentric radii: outer card 22dp - 6dp inset = 16dp image radius
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                val cleanUrl = room.imageUrl.trim()
                if (Validators.isValidHttpUrl(cleanUrl)) {
                    SubcomposeAsyncImage(
                        model = cleanUrl,
                        contentDescription = room.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = { RoomImagePlaceholder() },
                        error = { RoomImagePlaceholder() }
                    )
                } else {
                    RoomImagePlaceholder()
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.34f), Color.Transparent)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.34f))
                            )
                        )
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(KothaSpacing.sm + 2.dp),
                    color = Color.Black.copy(alpha = 0.48f),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.28f))
                ) {
                    Text(
                        text = "${room.area.ifBlank { "Kathmandu" }} · ${room.roomType}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                if (onToggleSave != null) {
                    val heartScale = remember { Animatable(1f) }
                    LaunchedEffect(isSaved) {
                        if (!reducedMotion && isSaved) {
                            heartScale.snapTo(0.72f)
                            heartScale.animateTo(
                                targetValue = 1f,
                                animationSpec = KothaMotion.momentumSpring()
                            )
                        } else {
                            heartScale.snapTo(1f)
                        }
                    }

                    val bookmarkColor by animateColorAsState(
                        targetValue = if (isSaved) MaterialTheme.colorScheme.primary else Color.White,
                        animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.snappySpring(),
                        label = "saveBookmarkColor"
                    )

                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(KothaSpacing.sm + 2.dp),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.44f),
                        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.32f))
                    ) {
                        IconButton(
                            onClick = {
                                performHaptic(KothaHaptics.CONFIRM)
                                onToggleSave()
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = if (isSaved) {
                                    Icons.Filled.Bookmark
                                } else {
                                    Icons.Outlined.BookmarkBorder
                                },
                                contentDescription = if (isSaved) {
                                    "Remove from saved rooms"
                                } else {
                                    "Save room"
                                },
                                tint = bookmarkColor,
                                modifier = Modifier
                                    .size(19.dp)
                                    .graphicsLayer {
                                        scaleX = heartScale.value
                                        scaleY = heartScale.value
                                    }
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = KothaSpacing.lg,
                        end = KothaSpacing.lg,
                        top = KothaSpacing.sm,
                        bottom = KothaSpacing.lg
                    ),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (room.ownerVerified || showStatusBadge) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(KothaSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(KothaSpacing.xs)
                    ) {
                        if (room.ownerVerified) {
                            VerifiedOwnerBadge()
                        }
                        if (showStatusBadge) {
                            RoomStatusBadge(status = room.status)
                        }
                    }
                }

                Text(
                    text = room.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val locationHint = room.nearbyLandmark.ifBlank { room.address }
                if (locationHint.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = locationHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = Formatters.formatNpr(room.monthlyRent),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "/ month",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }

                    if (room.deposit > 0) {
                        Text(
                            text = "Deposit ${Formatters.formatNpr(room.deposit)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = specsSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (footerContent != null) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = KothaSpacing.lg),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = KothaSpacing.lg, vertical = KothaSpacing.md)
                ) {
                    footerContent()
                }
            }
        }
    }
}

@Composable
private fun RoomImagePlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.HomeWork,
            contentDescription = "Room placeholder",
            modifier = Modifier.size(46.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
        )
    }
}
