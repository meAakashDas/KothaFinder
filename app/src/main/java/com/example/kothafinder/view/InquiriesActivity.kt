package com.example.kothafinder.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.core.net.toUri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kothafinder.components.EmptyStateView
import com.example.kothafinder.components.InquiryStatusBadge
import com.example.kothafinder.components.KothaButton
import com.example.kothafinder.components.KothaButtonVariant
import com.example.kothafinder.components.KothaTextField
import com.example.kothafinder.components.LoadingView
import com.example.kothafinder.model.InquiryModel
import com.example.kothafinder.repository.InquiryRepoImpl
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
import com.example.kothafinder.utils.InquiryStatus
import com.example.kothafinder.utils.IntentKeys
import com.example.kothafinder.utils.UserRoles
import com.example.kothafinder.viewmodel.InquiryViewModel
import com.example.kothafinder.viewmodel.UserViewModel

class InquiriesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KothaFinderTheme {
                InquiriesScreen(onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InquiriesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val userVM = remember { UserViewModel(UserRepoImpl()) }
    val inquiryVM = remember { InquiryViewModel(InquiryRepoImpl()) }
    val performHaptic = rememberHapticPerformer()
    val listState = rememberLazyListState()

    val currentUser by userVM.user.observeAsState(null)
    val userLoading by userVM.loading.observeAsState(false)
    val sentInquiries by inquiryVM.sentInquiries.observeAsState(emptyList())
    val receivedInquiries by inquiryVM.receivedInquiries.observeAsState(emptyList())
    val inquiryLoading by inquiryVM.loading.observeAsState(false)

    val isFirebaseReady = remember { FirebaseStatus.isConfigured(context) }
    val signedInUid = if (isFirebaseReady) userVM.repo.getCurrentUserId() else null

    var adminTab by remember { mutableIntStateOf(0) }
    var selectedStatusFilter by remember { mutableStateOf("All") }
    val replyMap = remember { mutableStateMapOf<String, String>() }

    val refreshInquiries: () -> Unit = {
        val user = currentUser
        if (isFirebaseReady && user != null) {
            when (user.role) {
                UserRoles.OWNER -> inquiryVM.getReceivedInquiries(user.id)
                UserRoles.ADMIN -> {
                    inquiryVM.getReceivedInquiries(user.id)
                    inquiryVM.getSentInquiries(user.id)
                }
                else -> inquiryVM.getSentInquiries(user.id)
            }
        }
    }

    LaunchedEffect(Unit) {
        if (isFirebaseReady) {
            userVM.loadCurrentUserProfile()
        }
    }

    LaunchedEffect(currentUser?.id, currentUser?.role) {
        refreshInquiries()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            KothaTopBar(
                title = "Inquiries",
                scrolled = listState.canScrollBackward,
                onBack = onBack,
                actions = {
                    if (isFirebaseReady && !signedInUid.isNullOrBlank()) {
                        IconButton(onClick = {
                            performHaptic(KothaHaptics.TAP)
                            refreshInquiries()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh inquiries",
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
                icon = Icons.Default.Lock,
                title = "Firebase Not Connected",
                message = FirebaseStatus.NOT_CONFIGURED_MESSAGE,
                actionText = "Go Back",
                onAction = onBack
            )
            return@Scaffold
        }

        if (signedInUid.isNullOrBlank()) {
            EmptyStateView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                icon = Icons.Default.Lock,
                title = "Sign In Required",
                message = "Please sign in to view or respond to room viewing inquiries.",
                actionText = "Sign In",
                onAction = {
                    context.startActivity(Intent(context, LoginActivity::class.java))
                }
            )
            return@Scaffold
        }

        val user = currentUser
        if (user == null && userLoading) {
            LoadingView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                message = "Loading inquiries..."
            )
            return@Scaffold
        }

        if (user == null) {
            EmptyStateView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                icon = Icons.Default.Inbox,
                title = "Profile Unavailable",
                message = "Unable to load your account details right now.",
                actionText = "Retry",
                onAction = { userVM.loadCurrentUserProfile() }
            )
            return@Scaffold
        }

        val isOwnerView = when (user.role) {
            UserRoles.OWNER -> true
            UserRoles.ADMIN -> adminTab == 0
            else -> false
        }

        val baseList = if (isOwnerView) receivedInquiries else sentInquiries
        val filteredList = remember(baseList, selectedStatusFilter) {
            when (selectedStatusFilter) {
                "Pending" -> baseList.filter { it.status == InquiryStatus.PENDING }
                "Accepted" -> baseList.filter { it.status == InquiryStatus.ACCEPTED }
                "Declined" -> baseList.filter { it.status == InquiryStatus.DECLINED }
                else -> baseList
            }
        }

        PullToRefreshBox(
            isRefreshing = inquiryLoading && baseList.isNotEmpty(),
            onRefresh = {
                performHaptic(KothaHaptics.TAP)
                refreshInquiries()
            },
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + KothaSpacing.sm,
                    bottom = innerPadding.calculateBottomPadding() + KothaSpacing.xl,
                    start = KothaSpacing.lg,
                    end = KothaSpacing.lg
                ),
                verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)
            ) {
                if (user.role == UserRoles.ADMIN) {
                    item {
                        KothaSegmentedControl(
                            options = listOf(
                                "Received (${receivedInquiries.size})",
                                "Sent (${sentInquiries.size})"
                            ),
                            selectedIndex = adminTab,
                            onSelected = { adminTab = it }
                        )
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm)) {
                        items(listOf("All", "Pending", "Accepted", "Declined")) { statusOption ->
                            KothaPillChip(
                                text = statusOption,
                                selected = selectedStatusFilter == statusOption,
                                onClick = { selectedStatusFilter = statusOption }
                            )
                        }
                    }
                }

                if (inquiryLoading && baseList.isEmpty()) {
                    item {
                        LoadingView(message = "Loading inquiries...")
                    }
                } else if (filteredList.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Default.Inbox,
                            title = "No inquiries",
                            message = if (isOwnerView) {
                                "Visit requests from seekers appear here."
                            } else {
                                "Send a request from a room page to track replies."
                            }
                        )
                    }
                } else {
                    items(filteredList, key = { it.id }) { inquiry ->
                        InquiryCard(
                            inquiry = inquiry,
                            isOwnerView = isOwnerView,
                            replyText = replyMap[inquiry.id].orEmpty(),
                            loading = inquiryLoading,
                            onReplyChange = { replyMap[inquiry.id] = it },
                            onOpenRoom = {
                                val intent = Intent(context, RoomDetailActivity::class.java).apply {
                                    putExtra(IntentKeys.ROOM_ID, inquiry.roomId)
                                }
                                context.startActivity(intent)
                            },
                            onCallPhone = { phone ->
                                val dialIntent = Intent(Intent.ACTION_DIAL, "tel:$phone".toUri())
                                context.startActivity(dialIntent)
                            },
                            onRespond = { status ->
                                val reply = replyMap[inquiry.id].orEmpty()
                                inquiryVM.respondToInquiry(inquiry.id, status, reply) { ok, msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    if (ok) {
                                        performHaptic(KothaHaptics.CONFIRM)
                                        replyMap.remove(inquiry.id)
                                        refreshInquiries()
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

@Composable
private fun InquiryCard(
    inquiry: InquiryModel,
    isOwnerView: Boolean,
    replyText: String,
    loading: Boolean,
    onReplyChange: (String) -> Unit,
    onOpenRoom: () -> Unit,
    onCallPhone: (String) -> Unit,
    onRespond: (String) -> Unit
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenRoom),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = inquiry.roomTitle.ifBlank { "Room Listing" },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${inquiry.roomArea} • ${Formatters.formatNpr(inquiry.monthlyRent)}/mo",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                InquiryStatusBadge(status = inquiry.status)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (inquiry.preferredVisitDate.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = semantics.infoBg
                    ) {
                        Text(
                            text = "Visit: ${inquiry.preferredVisitDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = semantics.info,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = Formatters.formatTimestamp(inquiry.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = semantics.inputSurface
            ) {
                Text(
                    text = inquiry.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(KothaSpacing.md)
                )
            }

            if (inquiry.ownerReply.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(KothaSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(KothaSpacing.xs)
                    ) {
                        Text(
                            text = "Owner Reply",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = inquiry.ownerReply,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            )

            if (isOwnerView) {
                Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.xs)) {
                    Text(
                        text = "Seeker: ${inquiry.seekerName.ifBlank { "KothaFinder User" }}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (inquiry.seekerEmail.isNotBlank()) {
                        Text(
                            text = inquiry.seekerEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (inquiry.seekerPhone.isNotBlank()) {
                        KothaButton(
                            text = "Call Seeker (${inquiry.seekerPhone})",
                            onClick = { onCallPhone(inquiry.seekerPhone) },
                            modifier = Modifier.fillMaxWidth(),
                            variant = KothaButtonVariant.SECONDARY,
                            leadingIcon = Icons.Default.Call
                        )
                    }
                }

                if (inquiry.status == InquiryStatus.PENDING) {
                    KothaTextField(
                        value = replyText,
                        onValueChange = onReplyChange,
                        label = "Owner Reply (Optional)",
                        placeholder = "Confirm visit time or share instructions..."
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
                    ) {
                        KothaButton(
                            text = "Accept Visit",
                            onClick = { onRespond(InquiryStatus.ACCEPTED) },
                            modifier = Modifier.weight(1f),
                            variant = KothaButtonVariant.PRIMARY,
                            enabled = !loading
                        )
                        KothaButton(
                            text = "Decline",
                            onClick = { onRespond(InquiryStatus.DECLINED) },
                            modifier = Modifier.weight(1f),
                            variant = KothaButtonVariant.DANGER,
                            enabled = !loading
                        )
                    }
                }
            } else {
                Text(
                    text = "Owner: ${inquiry.ownerName.ifBlank { "Room Owner" }}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (inquiry.status == InquiryStatus.ACCEPTED && inquiry.ownerPhone.isNotBlank()) {
                    KothaButton(
                        text = "Call Owner (${inquiry.ownerPhone})",
                        onClick = { onCallPhone(inquiry.ownerPhone) },
                        modifier = Modifier.fillMaxWidth(),
                        variant = KothaButtonVariant.PRIMARY,
                        leadingIcon = Icons.Default.Call
                    )
                }
            }
        }
    }
}
