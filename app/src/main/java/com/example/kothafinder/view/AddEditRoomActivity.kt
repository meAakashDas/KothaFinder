package com.example.kothafinder.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.kothafinder.components.EmptyStateView
import com.example.kothafinder.components.KothaButton
import com.example.kothafinder.components.KothaDropdown
import com.example.kothafinder.components.KothaTextField
import com.example.kothafinder.components.LoadingView
import com.example.kothafinder.model.RoomModel
import com.example.kothafinder.repository.RoomRepoImpl
import com.example.kothafinder.repository.UserRepoImpl
import com.example.kothafinder.ui.theme.KothaFinderTheme
import com.example.kothafinder.ui.theme.KothaHaptics
import com.example.kothafinder.ui.theme.KothaMotion
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.KothaTopBar
import com.example.kothafinder.ui.theme.kothaSemanticColors
import com.example.kothafinder.ui.theme.rememberHapticPerformer
import com.example.kothafinder.ui.theme.rememberReducedMotion
import com.example.kothafinder.utils.FirebaseStatus
import com.example.kothafinder.utils.Formatters
import com.example.kothafinder.utils.IntentKeys
import com.example.kothafinder.utils.KATHMANDU_AREAS
import com.example.kothafinder.utils.PARKING_OPTIONS
import com.example.kothafinder.utils.ROOM_TYPES
import com.example.kothafinder.utils.UserRoles
import com.example.kothafinder.utils.Validators
import com.example.kothafinder.utils.WATER_SUPPLY_OPTIONS
import com.example.kothafinder.viewmodel.RoomViewModel
import com.example.kothafinder.viewmodel.UserViewModel

class AddEditRoomActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val editRoomId = intent.getStringExtra(IntentKeys.ROOM_ID).orEmpty()
        setContent {
            KothaFinderTheme {
                AddEditRoomScreen(
                    editRoomId = editRoomId,
                    onClose = { finish() }
                )
            }
        }
    }
}

@Composable
private fun AddEditRoomScreen(
    editRoomId: String,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val isEditMode = editRoomId.isNotBlank()
    val semantics = kothaSemanticColors()
    val performHaptic = rememberHapticPerformer()
    val reducedMotion = rememberReducedMotion()
    val listState = rememberLazyListState()

    val userVM = remember { UserViewModel(UserRepoImpl()) }
    val roomVM = remember { RoomViewModel(RoomRepoImpl()) }

    val currentUser by userVM.user.observeAsState(null)
    val userLoading by userVM.loading.observeAsState(false)
    val roomLoading by roomVM.loading.observeAsState(false)

    val isFirebaseReady = remember { FirebaseStatus.isConfigured(context) }

    var existingRoom by remember { mutableStateOf<RoomModel?>(null) }
    var title by remember { mutableStateOf("") }
    var area by remember { mutableStateOf(KATHMANDU_AREAS.first()) }
    var address by remember { mutableStateOf("") }
    var nearbyLandmark by remember { mutableStateOf("") }
    var roomType by remember { mutableStateOf(ROOM_TYPES.first()) }
    var monthlyRent by remember { mutableStateOf("") }
    var deposit by remember { mutableStateOf("") }
    var estimatedUtilities by remember { mutableStateOf("") }
    var waterSupply by remember { mutableStateOf(WATER_SUPPLY_OPTIONS.first()) }
    var parking by remember { mutableStateOf(PARKING_OPTIONS.first()) }
    var furnished by remember { mutableStateOf(false) }
    var wifiAvailable by remember { mutableStateOf(false) }
    var attachedBathroom by remember { mutableStateOf(false) }
    var kitchenAvailable by remember { mutableStateOf(false) }
    var imageUrl by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }
    var editFetchAttempted by remember { mutableStateOf(!isEditMode) }

    LaunchedEffect(Unit) {
        if (isFirebaseReady) {
            userVM.loadCurrentUserProfile()
        }
    }

    LaunchedEffect(editRoomId) {
        if (isEditMode && isFirebaseReady) {
            roomVM.getRoomById(editRoomId) { success, _, loaded ->
                editFetchAttempted = true
                if (success && loaded != null) {
                    existingRoom = loaded
                    title = loaded.title
                    area = if (loaded.area in KATHMANDU_AREAS) loaded.area else KATHMANDU_AREAS.first()
                    address = loaded.address
                    nearbyLandmark = loaded.nearbyLandmark
                    roomType = if (loaded.roomType in ROOM_TYPES) loaded.roomType else ROOM_TYPES.first()
                    monthlyRent = if (loaded.monthlyRent > 0) loaded.monthlyRent.toString() else ""
                    deposit = if (loaded.deposit > 0) loaded.deposit.toString() else ""
                    estimatedUtilities = if (loaded.estimatedUtilities > 0) loaded.estimatedUtilities.toString() else ""
                    waterSupply = if (loaded.waterSupply in WATER_SUPPLY_OPTIONS) {
                        loaded.waterSupply
                    } else {
                        WATER_SUPPLY_OPTIONS.first()
                    }
                    parking = if (loaded.parking in PARKING_OPTIONS) loaded.parking else PARKING_OPTIONS.first()
                    furnished = loaded.furnished
                    wifiAvailable = loaded.wifiAvailable
                    attachedBathroom = loaded.attachedBathroom
                    kitchenAvailable = loaded.kitchenAvailable
                    imageUrl = loaded.imageUrl
                    description = loaded.description
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            KothaTopBar(
                title = if (isEditMode) "Edit Room Listing" else "Post a Room",
                scrolled = listState.canScrollBackward,
                onBack = onClose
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
                onAction = onClose
            )
            return@Scaffold
        }

        if ((userLoading && currentUser == null) || (!editFetchAttempted && roomLoading)) {
            LoadingView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                message = "Loading account details..."
            )
            return@Scaffold
        }

        val user = currentUser
        val isAuthorizedRole = user != null &&
            (user.role == UserRoles.OWNER || user.role == UserRoles.ADMIN)

        if (!isAuthorizedRole) {
            EmptyStateView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                icon = Icons.Default.Lock,
                title = "Owner Account Required",
                message = "Only owner or admin accounts can create or edit room listings.",
                actionText = "Go Back",
                onAction = onClose
            )
            return@Scaffold
        }

        if (isEditMode && editFetchAttempted && existingRoom == null) {
            EmptyStateView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                icon = Icons.Default.Lock,
                title = "Room Not Found",
                message = "This listing could not be loaded for editing.",
                actionText = "Go Back",
                onAction = onClose
            )
            return@Scaffold
        }

        val loadedForEdit = existingRoom
        if (isEditMode && loadedForEdit != null &&
            loadedForEdit.ownerId != user.id &&
            user.role != UserRoles.ADMIN
        ) {
            EmptyStateView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                icon = Icons.Default.Lock,
                title = "Permission Denied",
                message = "You can only edit your own room listings.",
                actionText = "Go Back",
                onAction = onClose
            )
            return@Scaffold
        }

        val previewTotal = Formatters.safeInt(monthlyRent).toLong() +
            Formatters.safeInt(deposit).toLong() +
            Formatters.safeInt(estimatedUtilities).toLong()

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + KothaSpacing.sm,
                bottom = innerPadding.calculateBottomPadding() + KothaSpacing.xl,
                start = KothaSpacing.lg,
                end = KothaSpacing.lg
            ),
            verticalArrangement = Arrangement.spacedBy(KothaSpacing.lg)
        ) {
            item {
                FormSectionCard(title = "Property Details") {
                    KothaTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            validationError = null
                        },
                        label = "Listing Title",
                        placeholder = "Sunny Single Room near Baneshwor Chowk"
                    )

                    KothaDropdown(
                        label = "Kathmandu Area",
                        options = KATHMANDU_AREAS,
                        selected = area,
                        onSelected = {
                            area = it
                            validationError = null
                        }
                    )

                    KothaTextField(
                        value = address,
                        onValueChange = {
                            address = it
                            validationError = null
                        },
                        label = "Street Address",
                        placeholder = "Shantinagar Marga, Ward 31, Kathmandu"
                    )

                    KothaTextField(
                        value = nearbyLandmark,
                        onValueChange = {
                            nearbyLandmark = it
                            validationError = null
                        },
                        label = "Nearby Landmark (Optional)",
                        placeholder = "3 min walk from Everest Hospital"
                    )

                    KothaDropdown(
                        label = "Room Type",
                        options = ROOM_TYPES,
                        selected = roomType,
                        onSelected = {
                            roomType = it
                            validationError = null
                        }
                    )
                }
            }

            item {
                FormSectionCard(title = "Pricing & Utilities") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(KothaSpacing.md)
                    ) {
                        KothaTextField(
                            value = monthlyRent,
                            onValueChange = {
                                monthlyRent = it
                                validationError = null
                            },
                            label = "Monthly Rent (NPR)",
                            placeholder = "9500",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                        KothaTextField(
                            value = deposit,
                            onValueChange = {
                                deposit = it
                                validationError = null
                            },
                            label = "Deposit (NPR)",
                            placeholder = "9500",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    KothaTextField(
                        value = estimatedUtilities,
                        onValueChange = {
                            estimatedUtilities = it
                            validationError = null
                        },
                        label = "Est. Monthly Utilities (NPR)",
                        placeholder = "1200",
                        keyboardType = KeyboardType.Number
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(KothaSpacing.md),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Estimated First Month Total",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = Formatters.formatNpr(previewTotal),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item {
                FormSectionCard(title = "Essentials & Amenities") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(KothaSpacing.md)
                    ) {
                        KothaDropdown(
                            label = "Water Supply",
                            options = WATER_SUPPLY_OPTIONS,
                            selected = waterSupply,
                            onSelected = {
                                waterSupply = it
                                validationError = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                        KothaDropdown(
                            label = "Parking",
                            options = PARKING_OPTIONS,
                            selected = parking,
                            onSelected = {
                                parking = it
                                validationError = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )

                    AmenitySwitchRow(
                        label = "Furnished",
                        checked = furnished,
                        onCheckedChange = {
                            performHaptic(KothaHaptics.TAP)
                            furnished = it
                        }
                    )
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    AmenitySwitchRow(
                        label = "Wi-Fi Available",
                        checked = wifiAvailable,
                        onCheckedChange = {
                            performHaptic(KothaHaptics.TAP)
                            wifiAvailable = it
                        }
                    )
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    AmenitySwitchRow(
                        label = "Attached Bathroom",
                        checked = attachedBathroom,
                        onCheckedChange = {
                            performHaptic(KothaHaptics.TAP)
                            attachedBathroom = it
                        }
                    )
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    AmenitySwitchRow(
                        label = "Kitchen Access",
                        checked = kitchenAvailable,
                        onCheckedChange = {
                            performHaptic(KothaHaptics.TAP)
                            kitchenAvailable = it
                        }
                    )
                }
            }

            item {
                FormSectionCard(title = "Media & Description") {
                    KothaTextField(
                        value = imageUrl,
                        onValueChange = {
                            imageUrl = it
                            validationError = null
                        },
                        label = "Photo URL (Optional)",
                        placeholder = "https://images.unsplash.com/...",
                        keyboardType = KeyboardType.Uri
                    )

                    val cleanPreviewUrl = imageUrl.trim()
                    if (Validators.isValidHttpUrl(cleanPreviewUrl)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            SubcomposeAsyncImage(
                                model = cleanPreviewUrl,
                                contentDescription = "Room photo preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    KothaTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            validationError = null
                        },
                        label = "Description",
                        placeholder = "Describe floor level, sunlight, water timings, rules...",
                        singleLine = false,
                        minLines = 3,
                        maxLines = 6
                    )
                }
            }

            item {
                AnimatedVisibility(
                    visible = !validationError.isNullOrBlank(),
                    enter = if (reducedMotion) {
                        fadeIn(KothaMotion.reducedTween())
                    } else {
                        fadeIn(KothaMotion.snappySpring()) + expandVertically(KothaMotion.standardSpring())
                    },
                    exit = if (reducedMotion) {
                        fadeOut(KothaMotion.reducedTween())
                    } else {
                        fadeOut(KothaMotion.snappySpring()) + shrinkVertically(KothaMotion.standardSpring())
                    }
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = semantics.dangerBg,
                        border = BorderStroke(0.5.dp, semantics.danger.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = validationError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = semantics.danger,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(KothaSpacing.md)
                        )
                    }
                }
            }

            item {
                KothaButton(
                    text = if (isEditMode) "Update Listing" else "Submit Listing for Review",
                    onClick = {
                        val error = Validators.validateRoom(
                            title = title,
                            area = area,
                            address = address,
                            roomType = roomType,
                            monthlyRent = monthlyRent,
                            deposit = deposit,
                            utilities = estimatedUtilities,
                            waterSupply = waterSupply,
                            parking = parking,
                            description = description,
                            imageUrl = imageUrl
                        )
                        if (error != null) {
                            validationError = error
                            return@KothaButton
                        }

                        val rentInt = Formatters.safeInt(monthlyRent)
                        val depositInt = Formatters.safeInt(deposit)
                        val utilitiesInt = Formatters.safeInt(estimatedUtilities)

                        if (isEditMode && loadedForEdit != null) {
                            val updatedModel = loadedForEdit.copy(
                                title = title.trim(),
                                area = area.trim(),
                                address = address.trim(),
                                nearbyLandmark = nearbyLandmark.trim(),
                                roomType = roomType,
                                monthlyRent = rentInt,
                                deposit = depositInt,
                                estimatedUtilities = utilitiesInt,
                                waterSupply = waterSupply,
                                parking = parking,
                                furnished = furnished,
                                wifiAvailable = wifiAvailable,
                                attachedBathroom = attachedBathroom,
                                kitchenAvailable = kitchenAvailable,
                                description = description.trim(),
                                imageUrl = imageUrl.trim()
                            )
                            roomVM.updateRoom(
                                id = editRoomId,
                                model = updatedModel,
                                resetIfRejected = true
                            ) { success, message ->
                                if (success) {
                                    performHaptic(KothaHaptics.CONFIRM)
                                    Toast.makeText(context, "Listing updated!", Toast.LENGTH_SHORT).show()
                                    onClose()
                                } else {
                                    validationError = message
                                }
                            }
                        } else {
                            val newModel = RoomModel(
                                ownerId = user.id,
                                ownerName = user.name,
                                ownerPhone = user.phone,
                                ownerVerified = user.isVerified,
                                title = title.trim(),
                                area = area.trim(),
                                address = address.trim(),
                                nearbyLandmark = nearbyLandmark.trim(),
                                roomType = roomType,
                                monthlyRent = rentInt,
                                deposit = depositInt,
                                estimatedUtilities = utilitiesInt,
                                waterSupply = waterSupply,
                                parking = parking,
                                furnished = furnished,
                                wifiAvailable = wifiAvailable,
                                attachedBathroom = attachedBathroom,
                                kitchenAvailable = kitchenAvailable,
                                description = description.trim(),
                                imageUrl = imageUrl.trim()
                            )
                            roomVM.addRoom(newModel) { success, message ->
                                if (success) {
                                    performHaptic(KothaHaptics.CONFIRM)
                                    Toast.makeText(
                                        context,
                                        "Listing submitted for admin review!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    onClose()
                                } else {
                                    validationError = message
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    loading = roomLoading
                )
            }

            item {
                Spacer(modifier = Modifier.height(KothaSpacing.md))
            }
        }
    }
}

@Composable
private fun FormSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.sm)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = KothaSpacing.xs)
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
                content()
            }
        }
    }
}

@Composable
private fun AmenitySwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
