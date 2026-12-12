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
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.example.kothafinder.components.EmptyStateView
import com.example.kothafinder.components.LoadingView
import com.example.kothafinder.components.RoomCard
import com.example.kothafinder.model.RoomModel
import com.example.kothafinder.repository.RoomRepoImpl
import com.example.kothafinder.repository.SavedRoomRepoImpl
import com.example.kothafinder.repository.UserRepoImpl
import com.example.kothafinder.ui.theme.KothaFinderTheme
import com.example.kothafinder.ui.theme.KothaHaptics
import com.example.kothafinder.ui.theme.KothaPillChip
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.KothaTopBar
import com.example.kothafinder.ui.theme.kothaPressable
import com.example.kothafinder.ui.theme.rememberHapticPerformer
import com.example.kothafinder.utils.FirebaseStatus
import com.example.kothafinder.utils.IntentKeys
import com.example.kothafinder.utils.QUICK_PICK_AREAS
import com.example.kothafinder.utils.RoomStatus
import com.example.kothafinder.utils.SampleRoomsData
import com.example.kothafinder.viewmodel.RoomViewModel
import com.example.kothafinder.viewmodel.SavedRoomViewModel

class HomeScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KothaFinderTheme {
                val context = LocalContext.current
                val roomVM = remember { RoomViewModel(RoomRepoImpl()) }
                val savedVM = remember { SavedRoomViewModel(SavedRoomRepoImpl()) }
                val userRepo = remember { UserRepoImpl() }

                val liveRooms by roomVM.rooms.observeAsState(emptyList())
                val loading by roomVM.loading.observeAsState(false)
                val savedIds by savedVM.savedIds.observeAsState(emptySet())
                val isFirebaseReady = remember { FirebaseStatus.isConfigured(context) }

                val refreshData: () -> Unit = {
                    if (isFirebaseReady) {
                        roomVM.getApprovedRooms()
                        val uid = userRepo.getCurrentUserId()
                        if (!uid.isNullOrBlank()) {
                            savedVM.loadSavedIds(uid)
                        }
                    }
                }

                LaunchedEffect(Unit) {
                    refreshData()
                }

                val rooms = if (isFirebaseReady) liveRooms else SampleRoomsData.getPreviewRooms()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        KothaTopBar(
                            title = "KothaFinder",
                            scrolled = false,
                            onBack = { finish() }
                        )
                    }
                ) { innerPadding ->
                    HomeBody(
                        rooms = rooms,
                        savedIds = savedIds,
                        loading = loading && isFirebaseReady,
                        isPreviewMode = !isFirebaseReady,
                        onRefresh = refreshData,
                        onOpenSearch = { area ->
                            val intent = Intent(context, SearchScreen::class.java).apply {
                                putExtra(IntentKeys.INITIAL_AREA, area)
                            }
                            context.startActivity(intent)
                        },
                        onToggleSave = { room ->
                            val uid = if (isFirebaseReady) userRepo.getCurrentUserId() else null
                            if (uid.isNullOrBlank()) {
                                context.startActivity(Intent(context, LoginActivity::class.java))
                            } else {
                                savedVM.toggleSave(uid, room.id, savedIds.contains(room.id)) { ok, msg ->
                                    if (!ok) {
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        },
                        onOpenRoom = { room ->
                            val intent = Intent(context, RoomDetailActivity::class.java).apply {
                                putExtra(IntentKeys.ROOM_ID, room.id)
                            }
                            context.startActivity(intent)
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
fun HomeBody(
    rooms: List<RoomModel>,
    savedIds: Set<String>,
    loading: Boolean,
    isPreviewMode: Boolean,
    onRefresh: () -> Unit,
    onOpenSearch: (String) -> Unit,
    onToggleSave: (RoomModel) -> Unit,
    onOpenRoom: (RoomModel) -> Unit,
    modifier: Modifier = Modifier,
    extraContentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val publicRooms = remember(rooms) {
        rooms.filter { it.status == RoomStatus.APPROVED && it.isAvailable }
    }
    val areaCounts = remember(publicRooms) {
        publicRooms.groupingBy { it.area }.eachCount()
    }
    val listState = rememberLazyListState()
    val performHaptic = rememberHapticPerformer()
    val layoutDirection = LocalLayoutDirection.current

    PullToRefreshBox(
        isRefreshing = loading && publicRooms.isNotEmpty(),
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
            if (isPreviewMode) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = KothaSpacing.md, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Preview mode",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Preview mode — showing sample listings",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.sm)) {
                    Text(
                        text = "Find a room",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    val searchPillInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = {
                            performHaptic(KothaHaptics.TAP)
                            onOpenSearch("")
                        },
                        interactionSource = searchPillInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .kothaPressable(searchPillInteraction, pressedScale = 0.98f),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            0.5.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Search Baneshwor, Patan, budget...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm)) {
                    items(QUICK_PICK_AREAS) { area ->
                        val count = areaCounts[area] ?: 0
                        KothaPillChip(
                            text = if (count > 0) "$area · $count" else area,
                            selected = false,
                            onClick = { onOpenSearch(area) },
                            leadingIcon = Icons.Default.LocationOn
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = KothaSpacing.xs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
                    ) {
                        Text(
                            text = "Available Rooms",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (publicRooms.isNotEmpty()) {
                            Text(
                                text = "${publicRooms.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            performHaptic(KothaHaptics.TAP)
                            onRefresh()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh rooms",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (loading && publicRooms.isEmpty()) {
                item {
                    LoadingView(message = "Loading rooms...")
                }
            } else if (publicRooms.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Default.HomeWork,
                        title = "No rooms available",
                        message = "Pull to refresh or tap retry.",
                        actionText = "Retry",
                        onAction = onRefresh
                    )
                }
            } else {
                items(publicRooms, key = { it.id }) { room ->
                    RoomCard(
                        room = room,
                        isSaved = savedIds.contains(room.id),
                        onClick = { onOpenRoom(room) },
                        onToggleSave = { onToggleSave(room) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(KothaSpacing.md))
            }
        }
    }
}
