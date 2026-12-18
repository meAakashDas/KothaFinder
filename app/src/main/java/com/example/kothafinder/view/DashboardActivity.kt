package com.example.kothafinder.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.kothafinder.model.RoomModel
import com.example.kothafinder.repository.RoomRepoImpl
import com.example.kothafinder.repository.SavedRoomRepoImpl
import com.example.kothafinder.repository.UserRepoImpl
import com.example.kothafinder.ui.theme.KothaFinderTheme
import com.example.kothafinder.ui.theme.KothaHaptics
import com.example.kothafinder.ui.theme.KothaMotion
import com.example.kothafinder.ui.theme.KothaTopBar
import com.example.kothafinder.ui.theme.kothaPressable
import com.example.kothafinder.ui.theme.rememberHapticPerformer
import com.example.kothafinder.ui.theme.rememberReducedMotion
import com.example.kothafinder.utils.FirebaseStatus
import com.example.kothafinder.utils.IntentKeys
import com.example.kothafinder.utils.SampleRoomsData
import com.example.kothafinder.utils.UserRoles
import com.example.kothafinder.viewmodel.RoomViewModel
import com.example.kothafinder.viewmodel.SavedRoomViewModel
import com.example.kothafinder.viewmodel.UserViewModel

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialArea = intent.getStringExtra(IntentKeys.INITIAL_AREA).orEmpty()
        val startTab = intent.getIntExtra(IntentKeys.START_TAB, 0).coerceIn(0, 3)
        setContent {
            KothaFinderTheme {
                DashboardScreen(
                    initialArea = initialArea,
                    startTab = startTab
                )
            }
        }
    }
}

private data class DashboardNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
private fun DashboardScreen(
    initialArea: String,
    startTab: Int
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val reducedMotion = rememberReducedMotion()
    val performHaptic = rememberHapticPerformer()

    val userVM = remember { UserViewModel(UserRepoImpl()) }
    val roomVM = remember { RoomViewModel(RoomRepoImpl()) }
    val savedVM = remember { SavedRoomViewModel(SavedRoomRepoImpl()) }

    val currentUser by userVM.user.observeAsState(null)
    val liveRooms by roomVM.rooms.observeAsState(emptyList())
    val ownerRooms by roomVM.ownerRooms.observeAsState(emptyList())
    val roomsLoading by roomVM.loading.observeAsState(false)
    val savedIds by savedVM.savedIds.observeAsState(emptySet())

    var selectedTab by rememberSaveable { mutableIntStateOf(startTab) }
    var searchInitialArea by rememberSaveable { mutableStateOf(initialArea) }
    var hasInitialized by remember { mutableStateOf(false) }

    val isFirebaseReady = remember { FirebaseStatus.isConfigured(context) }
    val signedInUid = if (isFirebaseReady) userVM.repo.getCurrentUserId() else null
    val isSignedIn = !signedInUid.isNullOrBlank()
    val isOwnerOrAdmin = currentUser?.role == UserRoles.OWNER || currentUser?.role == UserRoles.ADMIN

    val refreshAll: () -> Unit = {
        if (isFirebaseReady) {
            val uid = userVM.repo.getCurrentUserId()
            if (!uid.isNullOrBlank()) {
                userVM.getUserById(uid) { success, _, loadedUser ->
                    if (success && loadedUser != null &&
                        (loadedUser.role == UserRoles.OWNER || loadedUser.role == UserRoles.ADMIN)
                    ) {
                        roomVM.getRoomsByOwner(uid)
                    }
                }
                savedVM.loadSavedIds(uid)
            }
            roomVM.getApprovedRooms()
        }
    }

    LaunchedEffect(Unit) {
        refreshAll()
        hasInitialized = true
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && hasInitialized) {
                refreshAll()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val displayedRooms = if (isFirebaseReady) liveRooms else SampleRoomsData.getPreviewRooms()

    val onRequestLogin: () -> Unit = {
        context.startActivity(Intent(context, LoginActivity::class.java))
    }

    val onOpenInquiries: () -> Unit = {
        context.startActivity(Intent(context, InquiriesActivity::class.java))
    }

    val onOpenAddEditRoom: () -> Unit = {
        context.startActivity(Intent(context, AddEditRoomActivity::class.java))
    }

    val onOpenRoom: (RoomModel) -> Unit = { room ->
        val intent = Intent(context, RoomDetailActivity::class.java).apply {
            putExtra(IntentKeys.ROOM_ID, room.id)
        }
        context.startActivity(intent)
    }

    val onToggleSave: (RoomModel) -> Unit = { room ->
        val uid = if (isFirebaseReady) userVM.repo.getCurrentUserId() else null
        if (uid.isNullOrBlank()) {
            onRequestLogin()
        } else {
            val currentlySaved = savedIds.contains(room.id)
            savedVM.toggleSave(uid, room.id, currentlySaved) { success, message ->
                if (!success) {
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val onOpenSearchWithArea: (String) -> Unit = { area ->
        searchInitialArea = area
        selectedTab = 1
    }

    val navItems = listOf(
        DashboardNavItem("Explore", Icons.Filled.Home, Icons.Outlined.Home),
        DashboardNavItem("Search", Icons.Filled.Search, Icons.Outlined.Search),
        if (isOwnerOrAdmin) {
            DashboardNavItem("My Rooms", Icons.Filled.Apartment, Icons.Outlined.Apartment)
        } else {
            DashboardNavItem("Saved", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder)
        },
        DashboardNavItem("Account", Icons.Filled.Person, Icons.Outlined.Person)
    )

    val topBarTitle = when (selectedTab) {
        0 -> "KothaFinder"
        1 -> "Search"
        2 -> if (isOwnerOrAdmin) "My Rooms" else "Saved"
        else -> "Account"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            KothaTopBar(
                title = topBarTitle,
                scrolled = false,
                actions = {
                    if (isSignedIn) {
                        IconButton(
                            onClick = {
                                performHaptic(KothaHaptics.TAP)
                                onOpenInquiries()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Inbox,
                                contentDescription = "Inquiries",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else if (selectedTab != 3) {
                        TextButton(
                            onClick = {
                                performHaptic(KothaHaptics.TAP)
                                onRequestLogin()
                            }
                        ) {
                            Text(
                                text = "Sign In",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    windowInsets = NavigationBarDefaults.windowInsets
                ) {
                    navItems.forEachIndexed { index, item ->
                        val isSelected = selectedTab == index
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (selectedTab != index) {
                                    performHaptic(KothaHaptics.TAP)
                                    selectedTab = index
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (isOwnerOrAdmin) {
                val fabInteraction = remember { MutableInteractionSource() }
                FloatingActionButton(
                    onClick = {
                        performHaptic(KothaHaptics.CONFIRM)
                        onOpenAddEditRoom()
                    },
                    interactionSource = fabInteraction,
                    modifier = Modifier.kothaPressable(fabInteraction, pressedScale = 0.94f),
                    shape = RoundedCornerShape(18.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Post Room"
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(KothaMotion.reducedTween()) togetherWith fadeOut(KothaMotion.reducedTween())
                    } else {
                        val forward = targetState > initialState
                        (slideInHorizontally(KothaMotion.standardSpring()) { w ->
                            if (forward) w / 10 else -w / 10
                        } + fadeIn(KothaMotion.snappySpring())) togetherWith
                            (slideOutHorizontally(KothaMotion.standardSpring()) { w ->
                                if (forward) -w / 10 else w / 10
                            } + fadeOut(KothaMotion.snappySpring()))
                    }
                },
                label = "dashboardTabTransition"
            ) { tab ->
                when (tab) {
                    0 -> HomeBody(
                        rooms = displayedRooms,
                        savedIds = savedIds,
                        loading = roomsLoading && isFirebaseReady,
                        isPreviewMode = !isFirebaseReady,
                        onRefresh = refreshAll,
                        onOpenSearch = onOpenSearchWithArea,
                        onToggleSave = onToggleSave,
                        onOpenRoom = onOpenRoom,
                        extraContentPadding = innerPadding
                    )
                    1 -> SearchBody(
                        rooms = displayedRooms,
                        savedIds = savedIds,
                        initialArea = searchInitialArea,
                        roomViewModel = roomVM,
                        onToggleSave = onToggleSave,
                        onOpenRoom = onOpenRoom,
                        extraContentPadding = innerPadding
                    )
                    2 -> if (isOwnerOrAdmin) {
                        MyRoomsBody(
                            ownerRooms = ownerRooms,
                            loading = roomsLoading && isFirebaseReady,
                            onRefresh = refreshAll,
                            onAddRoom = onOpenAddEditRoom,
                            onEditRoom = { room ->
                                val intent = Intent(context, AddEditRoomActivity::class.java).apply {
                                    putExtra(IntentKeys.ROOM_ID, room.id)
                                }
                                context.startActivity(intent)
                            },
                            onViewRoom = onOpenRoom,
                            onToggleAvailability = { room ->
                                roomVM.updateAvailability(room.id, !room.isAvailable) { _, message ->
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                }
                            },
                            onDeleteRoom = { room ->
                                roomVM.deleteRoom(room.id) { _, message ->
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                }
                            },
                            extraContentPadding = innerPadding
                        )
                    } else {
                        SavedRoomsBody(
                            rooms = displayedRooms,
                            savedIds = savedIds,
                            isSignedIn = isSignedIn,
                            onLoginClick = onRequestLogin,
                            onBrowseClick = { selectedTab = 0 },
                            onToggleSave = onToggleSave,
                            onOpenRoom = onOpenRoom,
                            extraContentPadding = innerPadding
                        )
                    }
                    else -> ProfileBody(
                        user = currentUser,
                        onLogin = onRequestLogin,
                        onRegister = {
                            context.startActivity(Intent(context, RegistrationActivity::class.java))
                        },
                        onLogout = {
                            userVM.logout { success, message ->
                                if (success) {
                                    savedVM.clearSavedIds()
                                    Toast.makeText(context, "Signed out.", Toast.LENGTH_SHORT).show()
                                    val intent = Intent(context, LoginActivity::class.java).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    }
                                    context.startActivity(intent)
                                } else {
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onProfileUpdated = refreshAll,
                        extraContentPadding = innerPadding
                    )
                }
            }
        }
    }
}
