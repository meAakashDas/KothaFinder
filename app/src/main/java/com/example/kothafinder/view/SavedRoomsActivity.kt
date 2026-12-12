package com.example.kothafinder.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.kothafinder.components.EmptyStateView
import com.example.kothafinder.components.RoomCard
import com.example.kothafinder.model.RoomModel
import com.example.kothafinder.repository.RoomRepoImpl
import com.example.kothafinder.repository.SavedRoomRepoImpl
import com.example.kothafinder.repository.UserRepoImpl
import com.example.kothafinder.ui.theme.KothaFinderTheme
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.KothaTopBar
import com.example.kothafinder.utils.FirebaseStatus
import com.example.kothafinder.utils.IntentKeys
import com.example.kothafinder.utils.SampleRoomsData
import com.example.kothafinder.viewmodel.RoomViewModel
import com.example.kothafinder.viewmodel.SavedRoomViewModel

class SavedRoomsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KothaFinderTheme {
                val context = LocalContext.current
                val lifecycleOwner = LocalLifecycleOwner.current
                val roomVM = remember { RoomViewModel(RoomRepoImpl()) }
                val savedVM = remember { SavedRoomViewModel(SavedRoomRepoImpl()) }
                val userRepo = remember { UserRepoImpl() }

                val liveRooms by roomVM.rooms.observeAsState(emptyList())
                val savedIds by savedVM.savedIds.observeAsState(emptySet())
                val isFirebaseReady = remember { FirebaseStatus.isConfigured(context) }
                var hasInitialized by remember { mutableStateOf(false) }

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
                    hasInitialized = true
                }

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME && hasInitialized) {
                            refreshData()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                val signedInUid = if (isFirebaseReady) userRepo.getCurrentUserId() else null
                val rooms = if (isFirebaseReady) liveRooms else SampleRoomsData.getPreviewRooms()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        KothaTopBar(
                            title = "Saved Rooms",
                            scrolled = false,
                            onBack = { finish() }
                        )
                    }
                ) { innerPadding ->
                    SavedRoomsBody(
                        rooms = rooms,
                        savedIds = savedIds,
                        isSignedIn = !signedInUid.isNullOrBlank(),
                        onLoginClick = {
                            context.startActivity(Intent(context, LoginActivity::class.java))
                        },
                        onBrowseClick = {
                            val intent = Intent(context, DashboardActivity::class.java).apply {
                                putExtra(IntentKeys.START_TAB, 0)
                            }
                            context.startActivity(intent)
                            finish()
                        },
                        onToggleSave = { room ->
                            if (signedInUid.isNullOrBlank()) {
                                context.startActivity(Intent(context, LoginActivity::class.java))
                            } else {
                                savedVM.toggleSave(signedInUid, room.id, true) { ok, msg ->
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

@Composable
fun SavedRoomsBody(
    rooms: List<RoomModel>,
    savedIds: Set<String>,
    isSignedIn: Boolean,
    onLoginClick: () -> Unit,
    onBrowseClick: () -> Unit,
    onToggleSave: (RoomModel) -> Unit,
    onOpenRoom: (RoomModel) -> Unit,
    modifier: Modifier = Modifier,
    extraContentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val layoutDirection = LocalLayoutDirection.current

    if (!isSignedIn) {
        EmptyStateView(
            modifier = modifier
                .fillMaxSize()
                .padding(extraContentPadding),
            icon = Icons.Default.Bookmark,
            title = "Sign in to save rooms",
            message = "Save listings to access them anytime.",
            actionText = "Sign In",
            onAction = onLoginClick
        )
        return
    }

    val savedRooms = remember(rooms, savedIds) {
        rooms.filter { savedIds.contains(it.id) }
    }
    val listState = rememberLazyListState()

    if (savedRooms.isEmpty()) {
        EmptyStateView(
            modifier = modifier
                .fillMaxSize()
                .padding(extraContentPadding),
            icon = Icons.Default.Bookmark,
            title = "No saved rooms",
            message = "Tap the bookmark icon on a room to save it.",
            actionText = "Browse Rooms",
            onAction = onBrowseClick
        )
        return
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = extraContentPadding.calculateStartPadding(layoutDirection) + KothaSpacing.lg,
            end = extraContentPadding.calculateEndPadding(layoutDirection) + KothaSpacing.lg,
            top = extraContentPadding.calculateTopPadding() + KothaSpacing.sm,
            bottom = extraContentPadding.calculateBottomPadding() + KothaSpacing.md
        ),
        verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)
    ) {
        item {
            Text(
                text = "${savedRooms.size} saved",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(savedRooms, key = { it.id }) { room ->
            RoomCard(
                room = room,
                isSaved = true,
                onClick = { onOpenRoom(room) },
                onToggleSave = { onToggleSave(room) }
            )
        }
        item {
            Spacer(modifier = Modifier.height(KothaSpacing.md))
        }
    }
}
