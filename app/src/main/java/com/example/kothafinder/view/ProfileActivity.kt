package com.example.kothafinder.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.kothafinder.components.KothaButton
import com.example.kothafinder.components.KothaButtonVariant
import com.example.kothafinder.components.KothaTextField
import com.example.kothafinder.components.StatusBadge
import com.example.kothafinder.components.VerifiedOwnerBadge
import com.example.kothafinder.model.UserModel
import com.example.kothafinder.repository.UserRepoImpl
import com.example.kothafinder.ui.theme.KothaFinderTheme
import com.example.kothafinder.ui.theme.KothaHaptics
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.KothaTopBar
import com.example.kothafinder.ui.theme.kothaPressable
import com.example.kothafinder.ui.theme.kothaSemanticColors
import com.example.kothafinder.ui.theme.rememberHapticPerformer
import com.example.kothafinder.utils.FirebaseStatus
import com.example.kothafinder.utils.Formatters
import com.example.kothafinder.utils.UserRoles
import com.example.kothafinder.utils.Validators
import com.example.kothafinder.viewmodel.UserViewModel

class ProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KothaFinderTheme {
                val context = LocalContext.current
                val lifecycleOwner = LocalLifecycleOwner.current
                val userVM = remember { UserViewModel(UserRepoImpl()) }
                val currentUser by userVM.user.observeAsState(null)
                val isFirebaseReady = remember { FirebaseStatus.isConfigured(context) }
                var hasInitialized by remember { mutableStateOf(false) }

                val refreshProfile: () -> Unit = {
                    if (isFirebaseReady) {
                        userVM.loadCurrentUserProfile()
                    }
                }

                LaunchedEffect(Unit) {
                    refreshProfile()
                    hasInitialized = true
                }

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME && hasInitialized) {
                            refreshProfile()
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
                            title = "Profile",
                            scrolled = false,
                            onBack = { finish() }
                        )
                    }
                ) { innerPadding ->
                    ProfileBody(
                        user = currentUser,
                        onLogin = {
                            context.startActivity(Intent(context, LoginActivity::class.java))
                        },
                        onRegister = {
                            context.startActivity(Intent(context, RegistrationActivity::class.java))
                        },
                        onLogout = {
                            userVM.logout { success, message ->
                                if (success) {
                                    val intent = Intent(context, LoginActivity::class.java).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    }
                                    context.startActivity(intent)
                                    finish()
                                } else {
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onProfileUpdated = refreshProfile,
                        extraContentPadding = innerPadding
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileBody(
    user: UserModel?,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onLogout: () -> Unit,
    onProfileUpdated: () -> Unit,
    modifier: Modifier = Modifier,
    extraContentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    val editVM = remember { UserViewModel(UserRepoImpl()) }
    val editLoading by editVM.loading.observeAsState(false)
    val semantics = kothaSemanticColors()
    val performHaptic = rememberHapticPerformer()
    val listState = rememberLazyListState()
    val layoutDirection = LocalLayoutDirection.current

    var showEditDialog by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf("") }
    var editPhone by remember { mutableStateOf("") }
    var editError by remember { mutableStateOf<String?>(null) }

    if (showEditDialog && user != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                if (!editLoading) {
                    showEditDialog = false
                }
            },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = KothaSpacing.lg, vertical = KothaSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)
            ) {
                Text(
                    text = "Edit Profile",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                KothaTextField(
                    value = editName,
                    onValueChange = {
                        editName = it
                        editError = null
                    },
                    label = "Full Name"
                )
                KothaTextField(
                    value = editPhone,
                    onValueChange = {
                        editPhone = it
                        editError = null
                    },
                    label = "Phone Number",
                    keyboardType = KeyboardType.Phone,
                    errorText = editError
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
                ) {
                    KothaButton(
                        text = "Cancel",
                        onClick = { showEditDialog = false },
                        modifier = Modifier.weight(1f),
                        variant = KothaButtonVariant.OUTLINED,
                        enabled = !editLoading
                    )
                    KothaButton(
                        text = if (editLoading) "Saving..." else "Save Changes",
                        onClick = {
                            val error = Validators.validateProfileEdit(editName, editPhone)
                            if (error != null) {
                                editError = error
                                return@KothaButton
                            }
                            editVM.editProfile(user.id, editName, editPhone) { success, message ->
                                if (success) {
                                    performHaptic(KothaHaptics.CONFIRM)
                                    Toast.makeText(context, "Profile updated.", Toast.LENGTH_SHORT).show()
                                    showEditDialog = false
                                    onProfileUpdated()
                                } else {
                                    editError = message
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        loading = editLoading
                    )
                }
                Spacer(modifier = Modifier.height(KothaSpacing.md))
            }
        }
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
        verticalArrangement = Arrangement.spacedBy(KothaSpacing.lg)
    ) {
        if (user == null) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = KothaSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(KothaSpacing.md)
                    ) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.HomeWork,
                                    contentDescription = "KothaFinder",
                                    modifier = Modifier.size(24.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Sign in to KothaFinder",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Save rooms, send inquiries, and manage listings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    KothaButton(
                        text = "Sign In",
                        onClick = onLogin,
                        modifier = Modifier.fillMaxWidth()
                    )
                    KothaButton(
                        text = "Create Account",
                        onClick = onRegister,
                        modifier = Modifier.fillMaxWidth(),
                        variant = KothaButtonVariant.SECONDARY
                    )
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        0.5.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )
                ) {
                    ProfileActionRow(
                        icon = Icons.Default.Description,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.primary,
                        title = "Terms & Conditions",
                        onClick = {
                            context.startActivity(Intent(context, TermsActivity::class.java))
                        }
                    )
                }
            }
        } else {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = KothaSpacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
                ) {
                    Surface(
                        modifier = Modifier.size(78.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(
                            1.5.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = Formatters.initials(user.name),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Text(
                        text = user.name.ifBlank { "KothaFinder Member" },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    if (user.phone.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Phone",
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = user.phone,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically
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
                        if (user.role == UserRoles.OWNER) {
                            if (user.isVerified) {
                                VerifiedOwnerBadge()
                            } else {
                                StatusBadge(
                                    text = "Verification Pending",
                                    containerColor = semantics.warningBg,
                                    contentColor = semantics.warning,
                                    leadingIcon = Icons.Default.Schedule
                                )
                            }
                        }

                        val editInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                performHaptic(KothaHaptics.TAP)
                                editName = user.name
                                editPhone = user.phone
                                editError = null
                                showEditDialog = true
                            },
                            interactionSource = editInteraction,
                            modifier = Modifier.kothaPressable(editInteraction, pressedScale = 0.94f),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                0.5.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit profile",
                                    modifier = Modifier.size(13.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Edit",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        0.5.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (user.role == UserRoles.ADMIN) {
                            ProfileActionRow(
                                icon = Icons.Default.AdminPanelSettings,
                                iconBg = semantics.infoBg,
                                iconTint = semantics.info,
                                title = "Admin Moderation",
                                onClick = {
                                    context.startActivity(Intent(context, AdminActivity::class.java))
                                }
                            )
                            AccountMenuDivider()
                        }

                        if (user.role == UserRoles.ADMIN || user.role == UserRoles.OWNER) {
                            ProfileActionRow(
                                icon = Icons.Default.Apartment,
                                iconBg = semantics.successBg,
                                iconTint = semantics.success,
                                title = "My Listings",
                                onClick = {
                                    context.startActivity(Intent(context, MyRoomsActivity::class.java))
                                }
                            )
                        } else {
                            ProfileActionRow(
                                icon = Icons.Default.Bookmark,
                                iconBg = semantics.infoBg,
                                iconTint = semantics.info,
                                title = "Saved Rooms",
                                onClick = {
                                    context.startActivity(Intent(context, SavedRoomsActivity::class.java))
                                }
                            )
                        }

                        AccountMenuDivider()
                        ProfileActionRow(
                            icon = Icons.Default.Inbox,
                            iconBg = semantics.warningBg,
                            iconTint = semantics.warning,
                            title = "Viewing Inquiries",
                            onClick = {
                                context.startActivity(Intent(context, InquiriesActivity::class.java))
                            }
                        )
                        AccountMenuDivider()
                        ProfileActionRow(
                            icon = Icons.Default.Description,
                            iconBg = MaterialTheme.colorScheme.secondaryContainer,
                            iconTint = MaterialTheme.colorScheme.secondary,
                            title = "Terms & Conditions",
                            onClick = {
                                context.startActivity(Intent(context, TermsActivity::class.java))
                            }
                        )
                    }
                }
            }

            item {
                KothaButton(
                    text = "Logout",
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(),
                    variant = KothaButtonVariant.DANGER,
                    leadingIcon = Icons.AutoMirrored.Filled.Logout
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(KothaSpacing.md))
        }
    }
}

@Composable
private fun AccountMenuDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 60.dp),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    )
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val performHaptic = rememberHapticPerformer()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .kothaPressable(interactionSource, pressedScale = 0.985f)
            .clickable(interactionSource = interactionSource, indication = null) {
                performHaptic(KothaHaptics.TAP)
                onClick()
            }
            .padding(horizontal = KothaSpacing.lg, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(KothaSpacing.md)
    ) {
        Surface(
            modifier = Modifier.size(32.dp),
            shape = RoundedCornerShape(9.dp),
            color = iconBg
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    modifier = Modifier.size(18.dp),
                    tint = iconTint
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
        )
    }
}
