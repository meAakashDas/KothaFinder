package com.example.kothafinder.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.core.net.toUri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.SubcomposeAsyncImage
import com.example.kothafinder.components.AvailabilityBadge
import com.example.kothafinder.components.EmptyStateView
import com.example.kothafinder.components.KothaButton
import com.example.kothafinder.components.KothaButtonVariant
import com.example.kothafinder.components.KothaTextField
import com.example.kothafinder.components.LoadingView
import com.example.kothafinder.components.MoveInCostCard
import com.example.kothafinder.components.VerifiedOwnerBadge
import com.example.kothafinder.model.InquiryModel
import com.example.kothafinder.model.RoomModel
import com.example.kothafinder.repository.InquiryRepoImpl
import com.example.kothafinder.repository.RoomRepoImpl
import com.example.kothafinder.repository.SavedRoomRepoImpl
import com.example.kothafinder.repository.UserRepoImpl
import com.example.kothafinder.ui.theme.KothaFinderTheme
import com.example.kothafinder.ui.theme.KothaHaptics
import com.example.kothafinder.ui.theme.KothaMotion
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.KothaTopBar
import com.example.kothafinder.ui.theme.kothaPressable
import com.example.kothafinder.ui.theme.kothaSemanticColors
import com.example.kothafinder.ui.theme.rememberHapticPerformer
import com.example.kothafinder.ui.theme.rememberReducedMotion
import com.example.kothafinder.utils.FirebaseStatus
import com.example.kothafinder.utils.Formatters
import com.example.kothafinder.utils.IntentKeys
import com.example.kothafinder.utils.RoomStatus
import com.example.kothafinder.utils.SampleRoomsData
import com.example.kothafinder.utils.UserRoles
import com.example.kothafinder.utils.Validators
import com.example.kothafinder.viewmodel.InquiryViewModel
import com.example.kothafinder.viewmodel.RoomViewModel
import com.example.kothafinder.viewmodel.SavedRoomViewModel
import com.example.kothafinder.viewmodel.UserViewModel
import kotlinx.coroutines.launch

class RoomDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val roomId = intent.getStringExtra(IntentKeys.ROOM_ID).orEmpty()
        setContent {
            KothaFinderTheme {
                RoomDetailScreen(
                    roomId = roomId,
                    onBack = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoomDetailScreen(
    roomId: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val semantics = kothaSemanticColors()
    val performHaptic = rememberHapticPerformer()
    val reducedMotion = rememberReducedMotion()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val roomVM = remember { RoomViewModel(RoomRepoImpl()) }
    val userVM = remember { UserViewModel(UserRepoImpl()) }
    val savedVM = remember { SavedRoomViewModel(SavedRoomRepoImpl()) }
    val inquiryVM = remember { InquiryViewModel(InquiryRepoImpl()) }

    val selectedRoom by roomVM.selectedRoom.observeAsState(null)
    val roomLoading by roomVM.loading.observeAsState(false)
    val currentUser by userVM.user.observeAsState(null)
    val savedIds by savedVM.savedIds.observeAsState(emptySet())
    val inquiryLoading by inquiryVM.loading.observeAsState(false)

    val isFirebaseReady = remember { FirebaseStatus.isConfigured(context) }
    var hasLoadedOnce by remember { mutableStateOf(false) }

    val loadDetails: () -> Unit = {
        if (roomId.isNotBlank()) {
            if (!isFirebaseReady) {
                val preview = SampleRoomsData.getPreviewRooms().find { it.id == roomId }
                roomVM.setSelectedRoom(preview)
            } else {
                roomVM.getRoomById(roomId)
                val uid = userVM.repo.getCurrentUserId()
                if (!uid.isNullOrBlank()) {
                    userVM.getUserById(uid)
                    savedVM.loadSavedIds(uid)
                }
            }
        }
    }

    LaunchedEffect(roomId) {
        loadDetails()
        hasLoadedOnce = true
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && hasLoadedOnce) {
                loadDetails()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val signedInUid = if (isFirebaseReady) userVM.repo.getCurrentUserId() else null
    val isSignedIn = !signedInUid.isNullOrBlank()
    val isSaved = savedIds.contains(roomId)

    var visitDate by remember { mutableStateOf("") }
    var inquiryMessage by remember { mutableStateOf("") }
    var inquiryError by remember { mutableStateOf<String?>(null) }
    var inquirySent by remember { mutableStateOf(false) }

    val openLogin: () -> Unit = {
        context.startActivity(Intent(context, LoginActivity::class.java))
    }

    val onToggleSaveClick: () -> Unit = {
        performHaptic(KothaHaptics.CONFIRM)
        if (signedInUid.isNullOrBlank()) {
            openLogin()
        } else {
            savedVM.toggleSave(signedInUid, roomId, isSaved) { ok, msg ->
                if (!ok) {
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val showStickyTopBar by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 380
        }
    }

    if (roomLoading && selectedRoom == null && isFirebaseReady && roomId.isNotBlank()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                KothaTopBar(
                    title = "Room Details",
                    scrolled = false,
                    onBack = onBack
                )
            }
        ) { innerPadding ->
            LoadingView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                message = "Loading room details..."
            )
        }
        return
    }

    val room = selectedRoom
    if (room == null || roomId.isBlank()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                KothaTopBar(
                    title = "Room Details",
                    scrolled = false,
                    onBack = onBack
                )
            }
        ) { innerPadding ->
            EmptyStateView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                icon = Icons.Default.HomeWork,
                title = "Room not found",
                message = "This listing may have been removed or is unavailable.",
                actionText = "Back to Rooms",
                onAction = onBack
            )
        }
        return
    }

    val hasPendingBanner = signedInUid == room.ownerId &&
        (room.status == RoomStatus.PENDING || room.status == RoomStatus.REJECTED)
    val inquirySectionIndex = if (hasPendingBanner) 7 else 6

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(KothaSpacing.lg)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(330.dp)
                ) {
                    val cleanUrl = room.imageUrl.trim()
                    if (Validators.isValidHttpUrl(cleanUrl)) {
                        SubcomposeAsyncImage(
                            model = cleanUrl,
                            contentDescription = room.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            loading = { DetailImagePlaceholder() },
                            error = { DetailImagePlaceholder() }
                        )
                    } else {
                        DetailImagePlaceholder()
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.45f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.48f)
                                    )
                                )
                            )
                    )

                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(KothaSpacing.lg),
                        color = Color.Black.copy(alpha = 0.52f),
                        shape = CircleShape,
                        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "${room.area.ifBlank { "Kathmandu" }} · ${room.roomType}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            if (hasPendingBanner) {
                item {
                    val isRejected = room.status == RoomStatus.REJECTED
                    val bannerBg = if (isRejected) semantics.dangerBg else semantics.warningBg
                    val bannerFg = if (isRejected) semantics.danger else semantics.warning
                    Surface(
                        modifier = Modifier.padding(horizontal = KothaSpacing.lg),
                        shape = RoundedCornerShape(16.dp),
                        color = bannerBg,
                        border = BorderStroke(0.5.dp, bannerFg.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(KothaSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(KothaSpacing.xs)
                        ) {
                            Text(
                                text = if (isRejected) "Listing Rejected" else "Pending Admin Review",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = bannerFg
                            )
                            Text(
                                text = if (isRejected && room.adminNote.isNotBlank()) {
                                    room.adminNote
                                } else if (isRejected) {
                                    "Please update your listing details and resubmit for review."
                                } else {
                                    "This listing will appear in public search once approved by an admin."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = bannerFg
                            )
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = KothaSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(KothaSpacing.xs)
                    ) {
                        AvailabilityBadge(isAvailable = room.isAvailable)
                        if (room.ownerVerified) {
                            VerifiedOwnerBadge()
                        }
                    }

                    Text(
                        text = room.title,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    if (room.address.isNotBlank()) {
                        Text(
                            text = room.address,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (room.nearbyLandmark.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Landmark",
                                modifier = Modifier.size(17.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = room.nearbyLandmark,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = KothaSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
                ) {
                    Text(
                        text = "Room Details",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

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
                            verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(KothaSpacing.md)
                            ) {
                                EssentialInlineCell(
                                    icon = Icons.Default.WaterDrop,
                                    label = "Water Supply",
                                    value = room.waterSupply,
                                    modifier = Modifier.weight(1f)
                                )
                                EssentialInlineCell(
                                    icon = Icons.AutoMirrored.Filled.DirectionsBike,
                                    label = "Parking",
                                    value = room.parking,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(KothaSpacing.md)
                            ) {
                                EssentialInlineCell(
                                    icon = Icons.Default.Weekend,
                                    label = "Furnished",
                                    value = if (room.furnished) "Yes" else "No",
                                    modifier = Modifier.weight(1f)
                                )
                                EssentialInlineCell(
                                    icon = Icons.Default.Wifi,
                                    label = "Wi-Fi",
                                    value = if (room.wifiAvailable) "Yes" else "No",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(KothaSpacing.md)
                            ) {
                                EssentialInlineCell(
                                    icon = Icons.Default.Bathtub,
                                    label = "Attached Bath",
                                    value = if (room.attachedBathroom) "Yes" else "No",
                                    modifier = Modifier.weight(1f)
                                )
                                EssentialInlineCell(
                                    icon = Icons.Default.Kitchen,
                                    label = "Kitchen",
                                    value = if (room.kitchenAvailable) "Yes" else "No",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = KothaSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(KothaSpacing.xs)
                ) {
                    Text(
                        text = "Description",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = room.description.ifBlank { "No description provided." },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = KothaSpacing.lg)) {
                    MoveInCostCard(room = room)
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = KothaSpacing.lg)) {
                    OwnerInfoCard(
                        room = room,
                        isSignedIn = isSignedIn,
                        onLogin = openLogin,
                        onCall = { phone ->
                            val dialIntent = Intent(Intent.ACTION_DIAL, "tel:$phone".toUri())
                            context.startActivity(dialIntent)
                        }
                    )
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = KothaSpacing.lg)) {
                    ViewingInquiryCard(
                        room = room,
                        isSignedIn = isSignedIn,
                        signedInUid = signedInUid,
                        userRole = currentUser?.role,
                        visitDate = visitDate,
                        onVisitDateChange = {
                            visitDate = it
                            inquiryError = null
                        },
                        inquiryMessage = inquiryMessage,
                        onMessageChange = {
                            inquiryMessage = it
                            inquiryError = null
                        },
                        inquiryError = inquiryError,
                        inquiryLoading = inquiryLoading,
                        inquirySent = inquirySent,
                        onLogin = openLogin,
                        onEditListing = {
                            val intent = Intent(context, AddEditRoomActivity::class.java).apply {
                                putExtra(IntentKeys.ROOM_ID, room.id)
                            }
                            context.startActivity(intent)
                        },
                        onSubmitInquiry = {
                            val validation = Validators.validateInquiry(inquiryMessage, visitDate)
                            if (validation != null) {
                                inquiryError = validation
                                return@ViewingInquiryCard
                            }
                            val user = currentUser
                            if (signedInUid.isNullOrBlank() || user == null) {
                                openLogin()
                                return@ViewingInquiryCard
                            }
                            val inquiry = InquiryModel(
                                roomId = room.id,
                                roomTitle = room.title,
                                roomArea = room.area,
                                monthlyRent = room.monthlyRent,
                                seekerId = signedInUid,
                                seekerName = user.name,
                                seekerEmail = user.email,
                                seekerPhone = user.phone,
                                ownerId = room.ownerId,
                                ownerName = room.ownerName,
                                ownerPhone = room.ownerPhone,
                                message = inquiryMessage.trim(),
                                preferredVisitDate = visitDate.trim()
                            )
                            inquiryVM.createInquiry(inquiry) { success, message ->
                                if (success) {
                                    performHaptic(KothaHaptics.CONFIRM)
                                    inquirySent = true
                                    inquiryMessage = ""
                                    visitDate = ""
                                } else {
                                    inquiryError = message
                                }
                            }
                        },
                        onViewInquiries = {
                            context.startActivity(Intent(context, InquiriesActivity::class.java))
                        }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showStickyTopBar,
            enter = fadeIn(if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.snappySpring()),
            exit = fadeOut(if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.snappySpring()),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            KothaTopBar(
                title = room.title,
                subtitle = room.area.ifBlank { "Kathmandu" },
                scrolled = true,
                onBack = onBack,
                actions = {
                    IconButton(onClick = onToggleSaveClick) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = if (isSaved) "Remove saved room" else "Save room",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }

        AnimatedVisibility(
            visible = !showStickyTopBar,
            enter = fadeIn(if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.snappySpring()),
            exit = fadeOut(if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.snappySpring()),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = KothaSpacing.md, vertical = KothaSpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val backInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        performHaptic(KothaHaptics.TAP)
                        onBack()
                    },
                    interactionSource = backInteraction,
                    modifier = Modifier
                        .size(42.dp)
                        .kothaPressable(backInteraction, pressedScale = 0.92f),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.45f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.35f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                val saveInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = onToggleSaveClick,
                    interactionSource = saveInteraction,
                    modifier = Modifier
                        .size(42.dp)
                        .kothaPressable(saveInteraction, pressedScale = 0.92f),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.45f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.35f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = if (isSaved) "Remove saved room" else "Save room",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = semantics.chromeDock,
            shadowElevation = 6.dp,
            border = BorderStroke(0.5.dp, semantics.dockBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = KothaSpacing.lg, vertical = KothaSpacing.md),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = Formatters.formatNpr(room.monthlyRent),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "per month",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val primaryActionText = when {
                    !isSignedIn -> "Sign In to Visit"
                    signedInUid == room.ownerId -> "Edit Listing"
                    currentUser?.role == UserRoles.OWNER -> "Owner Preview"
                    else -> "Request Visit"
                }
                val primaryEnabled = currentUser?.role != UserRoles.OWNER || signedInUid == room.ownerId

                KothaButton(
                    text = primaryActionText,
                    onClick = {
                        when {
                            !isSignedIn -> openLogin()
                            signedInUid == room.ownerId -> {
                                val intent = Intent(context, AddEditRoomActivity::class.java).apply {
                                    putExtra(IntentKeys.ROOM_ID, room.id)
                                }
                                context.startActivity(intent)
                            }
                            else -> {
                                coroutineScope.launch {
                                    listState.animateScrollToItem(inquirySectionIndex)
                                }
                            }
                        }
                    },
                    enabled = primaryEnabled
                )
            }
        }
    }
}

@Composable
private fun DetailImagePlaceholder() {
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
            contentDescription = "Room image",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun EssentialInlineCell(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
    ) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun OwnerInfoCard(
    room: RoomModel,
    isSignedIn: Boolean,
    onLogin: () -> Unit,
    onCall: (String) -> Unit
) {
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
            verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)
        ) {
            Text(
                text = "Owner",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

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
                            text = Formatters.initials(room.ownerName),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.xs)) {
                    Text(
                        text = room.ownerName.ifBlank { "Room Owner" },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (room.ownerVerified) {
                        VerifiedOwnerBadge()
                    }
                }
            }

            if (isSignedIn && room.ownerPhone.isNotBlank()) {
                Text(
                    text = "Phone: ${room.ownerPhone}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                KothaButton(
                    text = "Call Owner",
                    onClick = { onCall(room.ownerPhone) },
                    modifier = Modifier.fillMaxWidth(),
                    variant = KothaButtonVariant.SECONDARY,
                    leadingIcon = Icons.Default.Call
                )
            } else if (!isSignedIn) {
                KothaButton(
                    text = "Sign in for contact details",
                    onClick = onLogin,
                    modifier = Modifier.fillMaxWidth(),
                    variant = KothaButtonVariant.OUTLINED
                )
            }
        }
    }
}

@Composable
private fun ViewingInquiryCard(
    room: RoomModel,
    isSignedIn: Boolean,
    signedInUid: String?,
    userRole: String?,
    visitDate: String,
    onVisitDateChange: (String) -> Unit,
    inquiryMessage: String,
    onMessageChange: (String) -> Unit,
    inquiryError: String?,
    inquiryLoading: Boolean,
    inquirySent: Boolean,
    onLogin: () -> Unit,
    onEditListing: () -> Unit,
    onSubmitInquiry: () -> Unit,
    onViewInquiries: () -> Unit
) {
    val semantics = kothaSemanticColors()
    val reducedMotion = rememberReducedMotion()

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
            verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)
        ) {
            Text(
                text = "Request Visit",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            when {
                !isSignedIn -> {
                    Text(
                        text = "Sign in to contact the owner.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    KothaButton(
                        text = "Sign In",
                        onClick = onLogin,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                signedInUid == room.ownerId -> {
                    Text(
                        text = "This is your listing. You can update rent, amenities, or availability anytime.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    KothaButton(
                        text = "Edit Listing",
                        onClick = onEditListing,
                        modifier = Modifier.fillMaxWidth(),
                        variant = KothaButtonVariant.SECONDARY,
                        leadingIcon = Icons.Default.Edit
                    )
                }
                userRole == UserRoles.OWNER -> {
                    Text(
                        text = "Viewing requests are for seeker accounts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else -> {
                    AnimatedContent(
                        targetState = inquirySent,
                        transitionSpec = {
                            fadeIn(
                                animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.standardSpring()
                            ) togetherWith fadeOut(
                                animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.standardSpring()
                            )
                        },
                        label = "inquirySentState"
                    ) { sent ->
                        if (sent) {
                            Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = semantics.successBg,
                                    border = BorderStroke(0.5.dp, semantics.success.copy(alpha = 0.25f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(KothaSpacing.md),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Request sent",
                                            tint = semantics.success
                                        )
                                        Text(
                                            text = "Viewing request sent! The owner will respond soon.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = semantics.success
                                        )
                                    }
                                }
                                KothaButton(
                                    text = "View My Inquiries",
                                    onClick = onViewInquiries,
                                    modifier = Modifier.fillMaxWidth(),
                                    variant = KothaButtonVariant.SECONDARY
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)) {
                                KothaTextField(
                                    value = visitDate,
                                    onValueChange = onVisitDateChange,
                                    label = "Preferred Visit Date (Optional)",
                                    placeholder = "e.g., 2026-12-20 at 10 AM"
                                )
                                KothaTextField(
                                    value = inquiryMessage,
                                    onValueChange = onMessageChange,
                                    label = "Message to Owner",
                                    placeholder = "Hi, I am interested in visiting this room...",
                                    singleLine = false,
                                    minLines = 3,
                                    maxLines = 5,
                                    errorText = inquiryError
                                )
                                KothaButton(
                                    text = "Send Viewing Request",
                                    onClick = onSubmitInquiry,
                                    modifier = Modifier.fillMaxWidth(),
                                    loading = inquiryLoading
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
