package com.example.kothafinder.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.kothafinder.components.ConfirmDeleteDialog
import com.example.kothafinder.components.EmptyStateView
import com.example.kothafinder.components.KothaButton
import com.example.kothafinder.components.LoadingView
import com.example.kothafinder.components.RoomCard
import com.example.kothafinder.model.RoomModel
import com.example.kothafinder.repository.RoomRepoImpl
import com.example.kothafinder.repository.UserRepoImpl
import com.example.kothafinder.ui.theme.KothaFinderTheme
import com.example.kothafinder.ui.theme.KothaHaptics
import com.example.kothafinder.ui.theme.KothaPillChip
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.KothaTopBar
import com.example.kothafinder.ui.theme.kothaPressable
import com.example.kothafinder.ui.theme.kothaSemanticColors
import com.example.kothafinder.ui.theme.rememberHapticPerformer
import com.example.kothafinder.utils.FirebaseStatus
import com.example.kothafinder.utils.IntentKeys
import com.example.kothafinder.utils.RoomStatus
import com.example.kothafinder.viewmodel.RoomViewModel

class MyRoomsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KothaFinderTheme {
                val context = LocalContext.current
                val lifecycleOwner = LocalLifecycleOwner.current
                val roomVM = remember { RoomViewModel(RoomRepoImpl()) }
                val userRepo = remember { UserRepoImpl() }
                val ownerRooms by roomVM.ownerRooms.observeAsState(emptyList())
                val loading by roomVM.loading.observeAsState(false)
                val isFirebaseReady = remember { FirebaseStatus.isConfigured(context) }
                var hasInitialized by remember { mutableStateOf(false) }

                val refreshListings: () -> Unit = {
                    val uid = if (isFirebaseReady) userRepo.getCurrentUserId() else null
                    if (!uid.isNullOrBlank()) {
                        roomVM.getRoomsByOwner(uid)
                    }
                }

                LaunchedEffect(Unit) {
                    refreshListings()
                    hasInitialized = true
                }

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME && hasInitialized) {
                            refreshListings()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        KothaTopBar(
                            title = "My Listings",
                            scrolled = false,
                            onBack = { finish() }
                        )
                    }
                ) { innerPadding ->
                    MyRoomsBody(
                        ownerRooms = ownerRooms,
                        loading = loading,
                        onRefresh = refreshListings,
                        onAddRoom = {
                            context.startActivity(Intent(context, AddEditRoomActivity::class.java))
                        },
                        onEditRoom = { room ->
                            val intent = Intent(context, AddEditRoomActivity::class.java).apply {
                                putExtra(IntentKeys.ROOM_ID, room.id)
                            }
                            context.startActivity(intent)
                        },
                        onViewRoom = { room ->
                            val intent = Intent(context, RoomDetailActivity::class.java).apply {
                                putExtra(IntentKeys.ROOM_ID, room.id)
                            }
                            context.startActivity(intent)
                        },
                        onToggleAvailability = { room ->
                            roomVM.updateAvailability(room.id, !room.isAvailable) { _, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        },
                        onDeleteRoom = { room ->
                            roomVM.deleteRoom(room.id) { _, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        },
                        extraContentPadding = innerPadding
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyRoomsBody(
    ownerRooms: List<RoomModel>,
    loading: Boolean,
    onRefresh: () -> Unit,
    onAddRoom: () -> Unit,
    onEditRoom: (RoomModel) -> Unit,
    onViewRoom: (RoomModel) -> Unit,
    onToggleAvailability: (RoomModel) -> Unit,
    onDeleteRoom: (RoomModel) -> Unit,
    modifier: Modifier = Modifier,
    extraContentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val filterOptions = listOf("All", "Approved", "Pending", "Rejected")
    var selectedFilter by remember { mutableStateOf("All") }
    var roomToDelete by remember { mutableStateOf<RoomModel?>(null) }
    val semantics = kothaSemanticColors()
    val performHaptic = rememberHapticPerformer()
    val listState = rememberLazyListState()
    val layoutDirection = LocalLayoutDirection.current

    val approvedCount = remember(ownerRooms) {
        ownerRooms.count { it.status == RoomStatus.APPROVED }
    }
    val pendingCount = remember(ownerRooms) {
        ownerRooms.count { it.status == RoomStatus.PENDING }
    }
    val rejectedCount = remember(ownerRooms) {
        ownerRooms.count { it.status == RoomStatus.REJECTED }
    }

    val filteredRooms = remember(ownerRooms, selectedFilter) {
        when (selectedFilter) {
            "Approved" -> ownerRooms.filter { it.status == RoomStatus.APPROVED }
            "Pending" -> ownerRooms.filter { it.status == RoomStatus.PENDING }
            "Rejected" -> ownerRooms.filter { it.status == RoomStatus.REJECTED }
            else -> ownerRooms
        }
    }

    if (roomToDelete != null) {
        val target = roomToDelete
        if (target != null) {
            ConfirmDeleteDialog(
                title = "Delete Listing",
                message = "Are you sure you want to permanently delete \"${target.title}\"?",
                loading = loading,
                onConfirm = {
                    onDeleteRoom(target)
                    roomToDelete = null
                },
                onDismiss = { roomToDelete = null }
            )
        }
    }

    PullToRefreshBox(
        isRefreshing = loading && ownerRooms.isNotEmpty(),
        onRefresh = {
            performHaptic(KothaHaptics.TAP)
            onRefresh()
        },
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = extraContentPadding.calculateStartPadding(layoutDirection) + KothaSpacing.lg,
                end = extraContentPadding.calculateEndPadding(layoutDirection) + KothaSpacing.lg,
                top = extraContentPadding.calculateTopPadding() + KothaSpacing.sm,
                bottom = extraContentPadding.calculateBottomPadding() + KothaSpacing.md
            ),
            verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        0.5.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = KothaSpacing.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        KpiMetricTile(
                            label = "Total",
                            value = ownerRooms.size.toString(),
                            accentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            modifier = Modifier.height(34.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        )
                        KpiMetricTile(
                            label = "Approved",
                            value = approvedCount.toString(),
                            accentColor = semantics.success,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            modifier = Modifier.height(34.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        )
                        KpiMetricTile(
                            label = "Pending",
                            value = pendingCount.toString(),
                            accentColor = semantics.warning,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            modifier = Modifier.height(34.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        )
                        KpiMetricTile(
                            label = "Rejected",
                            value = rejectedCount.toString(),
                            accentColor = semantics.danger,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    KothaButton(
                        text = "Add New Room",
                        onClick = onAddRoom,
                        leadingIcon = Icons.Default.Add,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            performHaptic(KothaHaptics.TAP)
                            onRefresh()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh listings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm)) {
                    items(filterOptions) { option ->
                        KothaPillChip(
                            text = option,
                            selected = selectedFilter == option,
                            onClick = { selectedFilter = option }
                        )
                    }
                }
            }

            if (loading && ownerRooms.isEmpty()) {
                item {
                    LoadingView(message = "Loading your listings...")
                }
            } else if (filteredRooms.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Default.Apartment,
                        title = if (ownerRooms.isEmpty()) {
                            "No listings yet"
                        } else {
                            "No $selectedFilter listings"
                        },
                        message = if (ownerRooms.isEmpty()) {
                            "Post a room to start receiving inquiries."
                        } else {
                            "Try another filter or post a room."
                        },
                        actionText = "Add New Room",
                        onAction = onAddRoom
                    )
                }
            } else {
                items(filteredRooms, key = { it.id }) { room ->
                    RoomCard(
                        room = room,
                        isSaved = false,
                        onClick = { onViewRoom(room) },
                        showStatusBadge = true,
                        footerContent = {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
                            ) {
                                if (room.status == RoomStatus.REJECTED && room.adminNote.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = semantics.dangerBg,
                                        border = BorderStroke(
                                            0.5.dp,
                                            semantics.danger.copy(alpha = 0.25f)
                                        )
                                    ) {
                                        Text(
                                            text = "Admin Feedback: ${room.adminNote}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = semantics.danger,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(KothaSpacing.md)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(KothaSpacing.xs),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FooterActionPill(
                                        text = "View",
                                        icon = Icons.Default.Visibility,
                                        containerColor = semantics.inputSurface,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        onClick = { onViewRoom(room) }
                                    )
                                    FooterActionPill(
                                        text = "Edit",
                                        icon = Icons.Default.Edit,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                        contentColor = MaterialTheme.colorScheme.primary,
                                        onClick = { onEditRoom(room) }
                                    )
                                    FooterActionPill(
                                        text = if (room.isAvailable) "Mark Rented" else "Mark Open",
                                        icon = null,
                                        containerColor = if (room.isAvailable) {
                                            semantics.warningBg
                                        } else {
                                            semantics.successBg
                                        },
                                        contentColor = if (room.isAvailable) {
                                            semantics.warning
                                        } else {
                                            semantics.success
                                        },
                                        onClick = { onToggleAvailability(room) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        onClick = {
                                            performHaptic(KothaHaptics.TAP)
                                            roomToDelete = room
                                        },
                                        shape = CircleShape,
                                        color = semantics.dangerBg
                                    ) {
                                        Box(
                                            modifier = Modifier.size(36.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Delete listing",
                                                modifier = Modifier.size(18.dp),
                                                tint = semantics.danger
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(KothaSpacing.md))
            }
        }
    }
}

@Composable
private fun FooterActionPill(
    text: String,
    icon: ImageVector?,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val performHaptic = rememberHapticPerformer()
    Surface(
        onClick = {
            performHaptic(KothaHaptics.TAP)
            onClick()
        },
        interactionSource = interaction,
        modifier = modifier
            .height(36.dp)
            .kothaPressable(interaction, pressedScale = 0.95f),
        shape = CircleShape,
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = text,
                    modifier = Modifier.size(15.dp),
                    tint = contentColor
                )
                Spacer(modifier = Modifier.size(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun KpiMetricTile(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = KothaSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFeatureSettings = "tnum"
            ),
            fontWeight = FontWeight.Bold,
            color = accentColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
