package com.example.kothafinder.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kothafinder.components.ConfirmDeleteDialog
import com.example.kothafinder.components.EmptyStateView
import com.example.kothafinder.components.KothaButton
import com.example.kothafinder.components.KothaButtonVariant
import com.example.kothafinder.components.KothaTextField
import com.example.kothafinder.components.LoadingView
import com.example.kothafinder.components.RoomCard
import com.example.kothafinder.components.StatusBadge
import com.example.kothafinder.components.VerifiedOwnerBadge
import com.example.kothafinder.model.RoomModel
import com.example.kothafinder.model.UserModel
import com.example.kothafinder.repository.RoomRepoImpl
import com.example.kothafinder.repository.UserRepoImpl
import com.example.kothafinder.ui.theme.KothaFinderTheme
import com.example.kothafinder.ui.theme.KothaHaptics
import com.example.kothafinder.ui.theme.KothaPillChip
import com.example.kothafinder.ui.theme.KothaSegmentedControl
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.KothaTopBar
import com.example.kothafinder.ui.theme.kothaSemanticColors
import com.example.kothafinder.ui.theme.rememberHapticPerformer
import com.example.kothafinder.utils.FirebaseStatus
import com.example.kothafinder.utils.Formatters
import com.example.kothafinder.utils.IntentKeys
import com.example.kothafinder.utils.RoomStatus
import com.example.kothafinder.utils.SampleRoomsData
import com.example.kothafinder.utils.UserRoles
import com.example.kothafinder.viewmodel.RoomViewModel
import com.example.kothafinder.viewmodel.UserViewModel

class AdminActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KothaFinderTheme {
                AdminScreen(onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val userVM = remember { UserViewModel(UserRepoImpl()) }
    val roomVM = remember { RoomViewModel(RoomRepoImpl()) }
    val semantics = kothaSemanticColors()
    val performHaptic = rememberHapticPerformer()
    val roomsListState = rememberLazyListState()
    val usersListState = rememberLazyListState()

    val currentUser by userVM.user.observeAsState(null)
    val userLoading by userVM.loading.observeAsState(false)
    val allUsers by userVM.allUsers.observeAsState(emptyList())
    val adminRooms by roomVM.adminRooms.observeAsState(emptyList())
    val roomLoading by roomVM.loading.observeAsState(false)

    val isFirebaseReady = remember { FirebaseStatus.isConfigured(context) }
    var profileLoaded by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedRoomFilter by remember { mutableStateOf("Pending") }
    var hasInitializedFilter by remember { mutableStateOf(false) }
    val noteMap = remember { mutableStateMapOf<String, String>() }
    var roomToDelete by remember { mutableStateOf<RoomModel?>(null) }

    val refreshAdminData: () -> Unit = {
        if (isFirebaseReady) {
            roomVM.getAllRoomsForAdmin { ok, _, rooms ->
                if (ok && !hasInitializedFilter) {
                    selectedRoomFilter = if (rooms.any { it.status == RoomStatus.PENDING }) {
                        "Pending"
                    } else {
                        "All"
                    }
                    hasInitializedFilter = true
                }
            }
            userVM.getAllUsers()
        }
    }

    LaunchedEffect(Unit) {
        if (isFirebaseReady) {
            val uid = userVM.repo.getCurrentUserId()
            if (uid.isNullOrBlank()) {
                profileLoaded = true
            } else {
                userVM.getUserById(uid) { _, _, loaded ->
                    profileLoaded = true
                    if (loaded?.role == UserRoles.ADMIN) {
                        refreshAdminData()
                    }
                }
            }
        } else {
            profileLoaded = true
        }
    }

    roomToDelete?.let { target ->
        ConfirmDeleteDialog(
            title = "Delete Listing",
            message = "Permanently delete \"${target.title}\"?",
            loading = roomLoading,
            onConfirm = {
                roomVM.deleteRoom(target.id) { ok, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    roomToDelete = null
                    if (ok) {
                        refreshAdminData()
                    }
                }
            },
            onDismiss = { roomToDelete = null }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            KothaTopBar(
                title = "Admin Moderation",
                scrolled = if (selectedTab == 0) {
                    roomsListState.canScrollBackward
                } else {
                    usersListState.canScrollBackward
                },
                onBack = onBack,
                actions = {
                    if (isFirebaseReady && currentUser?.role == UserRoles.ADMIN) {
                        IconButton(onClick = {
                            performHaptic(KothaHaptics.TAP)
                            refreshAdminData()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh moderation data",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (!isFirebaseReady) {
            EmptyStateView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                icon = Icons.Default.AdminPanelSettings,
                title = "Firebase Not Connected",
                message = FirebaseStatus.NOT_CONFIGURED_MESSAGE,
                actionText = "Go Back",
                onAction = onBack
            )
            return@Scaffold
        }

        if (!profileLoaded || (userLoading && currentUser == null)) {
            LoadingView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                message = "Verifying administrator access..."
            )
            return@Scaffold
        }

        if (currentUser?.role != UserRoles.ADMIN) {
            EmptyStateView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                icon = Icons.Default.AdminPanelSettings,
                title = "Admin Access Required",
                message = "Only administrators can open this panel.",
                actionText = "Go Back",
                onAction = onBack
            )
            return@Scaffold
        }

        val pendingCount = remember(adminRooms) {
            adminRooms.count { it.status == RoomStatus.PENDING }
        }
        val approvedCount = remember(adminRooms) {
            adminRooms.count { it.status == RoomStatus.APPROVED }
        }
        val rejectedCount = remember(adminRooms) {
            adminRooms.count { it.status == RoomStatus.REJECTED }
        }

        val filteredRooms = remember(adminRooms, selectedRoomFilter) {
            when (selectedRoomFilter) {
                "Pending" -> adminRooms.filter { it.status == RoomStatus.PENDING }
                "Approved" -> adminRooms.filter { it.status == RoomStatus.APPROVED }
                "Rejected" -> adminRooms.filter { it.status == RoomStatus.REJECTED }
                else -> adminRooms
            }
        }

        PullToRefreshBox(
            isRefreshing = (roomLoading || userLoading) && (adminRooms.isNotEmpty() || allUsers.isNotEmpty()),
            onRefresh = {
                performHaptic(KothaHaptics.TAP)
                refreshAdminData()
            },
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            if (selectedTab == 0) {
                LazyColumn(
                    state = roomsListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = innerPadding.calculateTopPadding() + KothaSpacing.sm,
                        bottom = innerPadding.calculateBottomPadding() + KothaSpacing.xl,
                        start = KothaSpacing.lg,
                        end = KothaSpacing.lg
                    ),
                    verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)
                ) {
                    item {
                        AdminOverviewHeader(
                            usersCount = allUsers.size,
                            pendingCount = pendingCount,
                            approvedCount = approvedCount,
                            rejectedCount = rejectedCount,
                            selectedTab = selectedTab,
                            roomsTotal = adminRooms.size,
                            onSelectTab = { selectedTab = it }
                        )
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm)) {
                            items(listOf("Pending", "All", "Approved", "Rejected")) { option ->
                                KothaPillChip(
                                    text = option,
                                    selected = selectedRoomFilter == option,
                                    onClick = { selectedRoomFilter = option }
                                )
                            }
                        }
                    }

                    if (adminRooms.isEmpty()) {
                        item {
                            KothaButton(
                                text = "Seed 20 Sample Rooms",
                                onClick = {
                                    roomVM.seedSampleRooms(SampleRoomsData.getPreviewRooms()) { ok, msg ->
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        if (ok) {
                                            refreshAdminData()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                variant = KothaButtonVariant.SECONDARY,
                                loading = roomLoading
                            )
                        }
                    }

                    if (roomLoading && adminRooms.isEmpty()) {
                        item {
                            LoadingView(message = "Loading rooms...")
                        }
                    } else if (filteredRooms.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Default.Apartment,
                                title = "No $selectedRoomFilter rooms",
                                message = "Nothing to review here."
                            )
                        }
                    } else {
                        items(filteredRooms, key = { it.id }) { room ->
                            val currentNote = noteMap[room.id] ?: room.adminNote
                            RoomCard(
                                room = room,
                                isSaved = false,
                                onClick = {
                                    val intent = Intent(context, RoomDetailActivity::class.java).apply {
                                        putExtra(IntentKeys.ROOM_ID, room.id)
                                    }
                                    context.startActivity(intent)
                                },
                                showStatusBadge = true,
                                footerContent = {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
                                    ) {
                                        Text(
                                            text = "Owner: ${room.ownerName.ifBlank { "Unknown" }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        KothaTextField(
                                            value = currentNote,
                                            onValueChange = { noteMap[room.id] = it },
                                            label = "Admin Note (Optional)"
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            KothaButton(
                                                text = "Approve",
                                                onClick = {
                                                    roomVM.moderateRoom(
                                                        id = room.id,
                                                        status = RoomStatus.APPROVED,
                                                        adminNote = currentNote
                                                    ) { ok, msg ->
                                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                        if (ok) {
                                                            performHaptic(KothaHaptics.CONFIRM)
                                                            refreshAdminData()
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.weight(1f),
                                                enabled = !roomLoading
                                            )
                                            KothaButton(
                                                text = "Reject",
                                                onClick = {
                                                    roomVM.moderateRoom(
                                                        id = room.id,
                                                        status = RoomStatus.REJECTED,
                                                        adminNote = currentNote
                                                    ) { ok, msg ->
                                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                        if (ok) {
                                                            performHaptic(KothaHaptics.CONFIRM)
                                                            refreshAdminData()
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.weight(1f),
                                                variant = KothaButtonVariant.DANGER,
                                                enabled = !roomLoading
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
                                                    modifier = Modifier.size(48.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.DeleteOutline,
                                                        contentDescription = "Delete room",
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
            } else {
                LazyColumn(
                    state = usersListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = innerPadding.calculateTopPadding() + KothaSpacing.sm,
                        bottom = innerPadding.calculateBottomPadding() + KothaSpacing.xl,
                        start = KothaSpacing.lg,
                        end = KothaSpacing.lg
                    ),
                    verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)
                ) {
                    item {
                        AdminOverviewHeader(
                            usersCount = allUsers.size,
                            pendingCount = pendingCount,
                            approvedCount = approvedCount,
                            rejectedCount = rejectedCount,
                            selectedTab = selectedTab,
                            roomsTotal = adminRooms.size,
                            onSelectTab = { selectedTab = it }
                        )
                    }

                    if (userLoading && allUsers.isEmpty()) {
                        item {
                            LoadingView(message = "Loading users...")
                        }
                    } else if (allUsers.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Default.People,
                                title = "No users found",
                                message = "Registered users will appear here."
                            )
                        }
                    } else {
                        items(allUsers, key = { it.id }) { listedUser ->
                            AdminUserCard(
                                user = listedUser,
                                loading = userLoading || roomLoading,
                                onToggleVerify = {
                                    val nextVerified = !listedUser.isVerified
                                    userVM.updateVerification(listedUser.id, nextVerified) { ok, msg ->
                                        if (ok) {
                                            performHaptic(KothaHaptics.CONFIRM)
                                            roomVM.syncOwnerVerification(listedUser.id, nextVerified) { _, syncMsg ->
                                                Toast.makeText(context, syncMsg, Toast.LENGTH_SHORT).show()
                                                refreshAdminData()
                                            }
                                        } else {
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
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
    }
}

@Composable
private fun AdminOverviewHeader(
    usersCount: Int,
    pendingCount: Int,
    approvedCount: Int,
    rejectedCount: Int,
    selectedTab: Int,
    roomsTotal: Int,
    onSelectTab: (Int) -> Unit
) {
    val semantics = kothaSemanticColors()
    Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)) {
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
                AdminKpiTile(
                    label = "Users",
                    value = usersCount.toString(),
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(
                    modifier = Modifier.height(34.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                )
                AdminKpiTile(
                    label = "Pending",
                    value = pendingCount.toString(),
                    accent = semantics.warning,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(
                    modifier = Modifier.height(34.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                )
                AdminKpiTile(
                    label = "Approved",
                    value = approvedCount.toString(),
                    accent = semantics.success,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(
                    modifier = Modifier.height(34.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                )
                AdminKpiTile(
                    label = "Rejected",
                    value = rejectedCount.toString(),
                    accent = semantics.danger,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        KothaSegmentedControl(
            options = listOf("Rooms ($roomsTotal)", "Users ($usersCount)"),
            selectedIndex = selectedTab,
            onSelected = onSelectTab
        )
    }
}

@Composable
private fun AdminKpiTile(
    label: String,
    value: String,
    accent: Color,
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
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminUserCard(
    user: UserModel,
    loading: Boolean,
    onToggleVerify: () -> Unit
) {
    val semantics = kothaSemanticColors()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            0.5.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KothaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(KothaSpacing.md)
            ) {
                Surface(
                    modifier = Modifier.size(50.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = Formatters.initials(user.name),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = user.name.ifBlank { "Unnamed User" },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (user.phone.isNotBlank()) {
                        Text(
                            text = user.phone,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(KothaSpacing.xs)
            ) {
                val roleLabel = when (user.role) {
                    UserRoles.ADMIN -> "Admin"
                    UserRoles.OWNER -> "Owner"
                    else -> "Seeker"
                }
                StatusBadge(
                    text = roleLabel,
                    containerColor = semantics.infoBg,
                    contentColor = semantics.info
                )
                if (user.isVerified) {
                    VerifiedOwnerBadge()
                }
            }

            Text(
                text = "Joined: ${Formatters.formatTimestamp(user.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (user.role == UserRoles.OWNER) {
                KothaButton(
                    text = if (user.isVerified) "Remove Verification" else "Verify Owner",
                    onClick = onToggleVerify,
                    modifier = Modifier.fillMaxWidth(),
                    variant = if (user.isVerified) {
                        KothaButtonVariant.OUTLINED
                    } else {
                        KothaButtonVariant.PRIMARY
                    },
                    enabled = !loading
                )
            }
        }
    }
}
