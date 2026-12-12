package com.example.kothafinder.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kothafinder.components.EmptyStateView
import com.example.kothafinder.components.KothaButton
import com.example.kothafinder.components.KothaDropdown
import com.example.kothafinder.components.KothaTextField
import com.example.kothafinder.components.RoomCard
import com.example.kothafinder.model.RoomModel
import com.example.kothafinder.repository.RoomRepoImpl
import com.example.kothafinder.repository.SavedRoomRepoImpl
import com.example.kothafinder.repository.UserRepoImpl
import com.example.kothafinder.ui.theme.KothaFinderTheme
import com.example.kothafinder.ui.theme.KothaHaptics
import com.example.kothafinder.ui.theme.KothaMotion
import com.example.kothafinder.ui.theme.KothaPillChip
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.KothaTopBar
import com.example.kothafinder.ui.theme.kothaPressable
import com.example.kothafinder.ui.theme.kothaSemanticColors
import com.example.kothafinder.ui.theme.rememberHapticPerformer
import com.example.kothafinder.ui.theme.rememberReducedMotion
import com.example.kothafinder.utils.FirebaseStatus
import com.example.kothafinder.utils.Formatters
import com.example.kothafinder.utils.IntentKeys
import com.example.kothafinder.utils.KATHMANDU_AREAS
import com.example.kothafinder.utils.PARKING_OPTIONS
import com.example.kothafinder.utils.ROOM_TYPES
import com.example.kothafinder.utils.RoomStatus
import com.example.kothafinder.utils.SORT_OPTIONS
import com.example.kothafinder.utils.SampleRoomsData
import com.example.kothafinder.utils.WATER_SUPPLY_OPTIONS
import com.example.kothafinder.viewmodel.RoomViewModel
import com.example.kothafinder.viewmodel.SavedRoomViewModel

class SearchScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialArea = intent.getStringExtra(IntentKeys.INITIAL_AREA).orEmpty()
        setContent {
            KothaFinderTheme {
                val context = LocalContext.current
                val roomVM = remember { RoomViewModel(RoomRepoImpl()) }
                val savedVM = remember { SavedRoomViewModel(SavedRoomRepoImpl()) }
                val userRepo = remember { UserRepoImpl() }

                val liveRooms by roomVM.rooms.observeAsState(emptyList())
                val savedIds by savedVM.savedIds.observeAsState(emptySet())
                val isFirebaseReady = remember { FirebaseStatus.isConfigured(context) }

                LaunchedEffect(Unit) {
                    if (isFirebaseReady) {
                        roomVM.getApprovedRooms()
                        val uid = userRepo.getCurrentUserId()
                        if (!uid.isNullOrBlank()) {
                            savedVM.loadSavedIds(uid)
                        }
                    }
                }

                val rooms = if (isFirebaseReady) liveRooms else SampleRoomsData.getPreviewRooms()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        KothaTopBar(
                            title = "Search Rooms",
                            scrolled = false,
                            onBack = { finish() }
                        )
                    }
                ) { innerPadding ->
                    SearchBody(
                        rooms = rooms,
                        savedIds = savedIds,
                        initialArea = initialArea,
                        roomViewModel = roomVM,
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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SearchBody(
    rooms: List<RoomModel>,
    savedIds: Set<String>,
    initialArea: String,
    roomViewModel: RoomViewModel,
    onToggleSave: (RoomModel) -> Unit,
    onOpenRoom: (RoomModel) -> Unit,
    modifier: Modifier = Modifier,
    extraContentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val publicRooms = remember(rooms) {
        rooms.filter { it.status == RoomStatus.APPROVED && it.isAvailable }
    }
    val listState = rememberLazyListState()
    val performHaptic = rememberHapticPerformer()
    val reducedMotion = rememberReducedMotion()
    val semantics = kothaSemanticColors()
    val layoutDirection = LocalLayoutDirection.current

    var query by remember { mutableStateOf("") }
    var selectedArea by remember { mutableStateOf(initialArea.ifBlank { "All Areas" }) }
    var selectedType by remember { mutableStateOf("All Types") }
    var minRentText by remember { mutableStateOf("") }
    var maxRentText by remember { mutableStateOf("") }
    var waterSupply by remember { mutableStateOf("All") }
    var parking by remember { mutableStateOf("All") }
    var sortOption by remember { mutableStateOf(SORT_OPTIONS.first()) }
    var furnishedOnly by remember { mutableStateOf(false) }
    var wifiOnly by remember { mutableStateOf(false) }
    var attachedBathOnly by remember { mutableStateOf(false) }
    var kitchenOnly by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }

    LaunchedEffect(initialArea) {
        selectedArea = initialArea.ifBlank { "All Areas" }
    }

    val clearFilters: () -> Unit = {
        performHaptic(KothaHaptics.TAP)
        query = ""
        selectedArea = "All Areas"
        selectedType = "All Types"
        minRentText = ""
        maxRentText = ""
        waterSupply = "All"
        parking = "All"
        sortOption = SORT_OPTIONS.first()
        furnishedOnly = false
        wifiOnly = false
        attachedBathOnly = false
        kitchenOnly = false
    }

    val activeFilterCount = listOf(
        selectedArea != "All Areas",
        selectedType != "All Types",
        minRentText.isNotBlank(),
        maxRentText.isNotBlank(),
        waterSupply != "All",
        parking != "All",
        furnishedOnly,
        wifiOnly,
        attachedBathOnly,
        kitchenOnly
    ).count { it }

    val filteredRooms = remember(
        publicRooms,
        query,
        selectedArea,
        selectedType,
        minRentText,
        maxRentText,
        waterSupply,
        parking,
        furnishedOnly,
        wifiOnly,
        attachedBathOnly,
        kitchenOnly,
        sortOption
    ) {
        roomViewModel.filterRooms(
            source = publicRooms,
            query = query,
            area = selectedArea,
            roomType = selectedType,
            minRent = Formatters.safePositiveIntOrNull(minRentText),
            maxRent = Formatters.safePositiveIntOrNull(maxRentText),
            waterSupply = waterSupply,
            parking = parking,
            furnishedOnly = furnishedOnly,
            wifiOnly = wifiOnly,
            attachedBathOnly = attachedBathOnly,
            kitchenOnly = kitchenOnly,
            sortOption = sortOption
        )
    }

    if (showFilters) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFilters = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = KothaSpacing.lg, vertical = KothaSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filters",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = clearFilters) {
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                KothaDropdown(
                    label = "Kathmandu Area",
                    options = KATHMANDU_AREAS,
                    selected = selectedArea,
                    onSelected = { selectedArea = it },
                    includeAllOption = "All Areas"
                )

                KothaDropdown(
                    label = "Room Type",
                    options = ROOM_TYPES,
                    selected = selectedType,
                    onSelected = { selectedType = it },
                    includeAllOption = "All Types"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(KothaSpacing.md)
                ) {
                    KothaTextField(
                        value = minRentText,
                        onValueChange = { minRentText = it },
                        label = "Min Rent (NPR)",
                        placeholder = "5000",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    KothaTextField(
                        value = maxRentText,
                        onValueChange = { maxRentText = it },
                        label = "Max Rent (NPR)",
                        placeholder = "30000",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(KothaSpacing.md)
                ) {
                    KothaDropdown(
                        label = "Water Supply",
                        options = WATER_SUPPLY_OPTIONS,
                        selected = waterSupply,
                        onSelected = { waterSupply = it },
                        includeAllOption = "All",
                        modifier = Modifier.weight(1f)
                    )
                    KothaDropdown(
                        label = "Parking",
                        options = PARKING_OPTIONS,
                        selected = parking,
                        onSelected = { parking = it },
                        includeAllOption = "All",
                        modifier = Modifier.weight(1f)
                    )
                }

                KothaDropdown(
                    label = "Sort By",
                    options = SORT_OPTIONS,
                    selected = sortOption,
                    onSelected = { sortOption = it }
                )

                Text(
                    text = "Amenities",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
                ) {
                    KothaPillChip(
                        text = "Furnished",
                        selected = furnishedOnly,
                        onClick = { furnishedOnly = !furnishedOnly }
                    )
                    KothaPillChip(
                        text = "Wi-Fi",
                        selected = wifiOnly,
                        onClick = { wifiOnly = !wifiOnly }
                    )
                    KothaPillChip(
                        text = "Attached Bath",
                        selected = attachedBathOnly,
                        onClick = { attachedBathOnly = !attachedBathOnly }
                    )
                    KothaPillChip(
                        text = "Kitchen",
                        selected = kitchenOnly,
                        onClick = { kitchenOnly = !kitchenOnly }
                    )
                }

                KothaButton(
                    text = "Apply (${filteredRooms.size})",
                    onClick = { showFilters = false },
                    modifier = Modifier.fillMaxWidth()
                )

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
        verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = semantics.inputSurface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            modifier = Modifier.size(19.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (query.isEmpty()) {
                                Text(
                                    text = "Baneshwor, Patan, TU...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    performHaptic(KothaHaptics.TAP)
                                    query = ""
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                val filterInteraction = remember { MutableInteractionSource() }
                val hasActive = activeFilterCount > 0
                val filterBg by animateColorAsState(
                    targetValue = if (hasActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    },
                    animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.snappySpring(),
                    label = "filterButtonBg"
                )
                val filterFg by animateColorAsState(
                    targetValue = if (hasActive) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.snappySpring(),
                    label = "filterButtonFg"
                )

                Surface(
                    onClick = {
                        performHaptic(KothaHaptics.TAP)
                        showFilters = true
                    },
                    interactionSource = filterInteraction,
                    modifier = Modifier
                        .height(48.dp)
                        .kothaPressable(filterInteraction, pressedScale = 0.94f),
                    shape = RoundedCornerShape(14.dp),
                    color = filterBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Filters",
                            modifier = Modifier.size(18.dp),
                            tint = filterFg
                        )
                        Text(
                            text = if (hasActive) "$activeFilterCount" else "Filter",
                            style = MaterialTheme.typography.labelLarge,
                            color = filterFg
                        )
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm)) {
                item {
                    KothaPillChip(
                        text = sortOption,
                        selected = sortOption != SORT_OPTIONS.first(),
                        onClick = {
                            val nextIdx = (SORT_OPTIONS.indexOf(sortOption) + 1) % SORT_OPTIONS.size
                            sortOption = SORT_OPTIONS[nextIdx]
                        },
                        leadingIcon = Icons.Default.SwapVert
                    )
                }
                if (selectedArea != "All Areas") {
                    item {
                        KothaPillChip(
                            text = selectedArea,
                            selected = true,
                            onClick = { selectedArea = "All Areas" },
                            trailingIcon = Icons.Default.Close
                        )
                    }
                }
                item {
                    KothaPillChip(
                        text = "Furnished",
                        selected = furnishedOnly,
                        onClick = { furnishedOnly = !furnishedOnly }
                    )
                }
                item {
                    KothaPillChip(
                        text = "Wi-Fi",
                        selected = wifiOnly,
                        onClick = { wifiOnly = !wifiOnly }
                    )
                }
                item {
                    KothaPillChip(
                        text = "Attached Bath",
                        selected = attachedBathOnly,
                        onClick = { attachedBathOnly = !attachedBathOnly }
                    )
                }
                item {
                    KothaPillChip(
                        text = "Kitchen",
                        selected = kitchenOnly,
                        onClick = { kitchenOnly = !kitchenOnly }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filteredRooms.size} found",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (activeFilterCount > 0 || query.isNotBlank()) {
                    TextButton(onClick = clearFilters) {
                        Text(
                            text = "Clear",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (filteredRooms.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Default.Search,
                    title = "No rooms found",
                    message = "Try a different search or filter.",
                    actionText = "Clear Filters",
                    onAction = clearFilters
                )
            }
        } else {
            items(filteredRooms, key = { it.id }) { room ->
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
