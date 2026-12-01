package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PalletSummary
import com.example.data.local.RowPathInfo
import com.example.data.local.RowReportItem
import com.example.data.local.ShelfPositionFormatter
import com.example.data.local.ShelfSide
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FolderPathBanner
import com.example.ui.components.HierarchyBreadcrumb
import com.example.ui.components.InteractiveRackElevationView
import com.example.ui.components.MovePalletDialog
import com.example.ui.components.OverflowActionMenu
import com.example.ui.components.PalletFormDialog
import com.example.ui.components.SearchBarField
import com.example.ui.components.ShelfPositionBadge
import com.example.ui.components.StatBadge
import com.example.ui.components.ThemeToggleButton
import com.example.ui.icons.IconsaxVectors
import com.example.util.PersianUtils
import com.example.util.PersianUtils.toPersianNumber

private data class PendingSlotAdd(
    val level: Int,
    val sideCode: String,
    val position: Int,
    val suggestedName: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PalletListScreen(
    rowInfo: RowPathInfo?,
    pallets: List<PalletSummary>,
    allRows: List<RowReportItem>,
    isDarkTheme: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenPallet: (Long) -> Unit,
    onQuickCameraPallet: (Long) -> Unit,
    onAddPallet: (
        name: String,
        cartonCount: Int,
        itemCount: Int,
        shelfLevel: Int,
        shelfSide: String,
        shelfPosition: Int,
        onResult: (String?) -> Unit,
    ) -> Unit,
    onUpdatePallet: (
        palletId: Long,
        name: String,
        cartonCount: Int,
        itemCount: Int,
        shelfLevel: Int,
        shelfSide: String,
        shelfPosition: Int,
        onResult: (String?) -> Unit,
    ) -> Unit,
    onMovePallet: (
        palletId: Long,
        targetRowId: Long,
        targetShelfLevel: Int?,
        targetShelfSide: String?,
        targetShelfPosition: Int?,
        onResult: (String?) -> Unit,
    ) -> Unit,
    onDeletePallet: (Long) -> Unit,
) {
    val rowLevelCount = rowInfo?.levelCount ?: 0
    val isRackedRow = rowLevelCount > 0
    val effectiveBays = if (isRackedRow) {
        (rowInfo?.bayCount?.takeIf { it > 0 } ?: 7).coerceIn(1, 30)
    } else {
        0
    }

    var searchQuery by remember { mutableStateOf("") }
    // 0 = Visual Rack Elevation (default for racked rows), 1 = List View
    var viewMode by rememberSaveable(rowInfo?.rowId, isRackedRow) {
        mutableIntStateOf(if (isRackedRow) 0 else 1)
    }
    var filterLevel by rememberSaveable(rowInfo?.rowId) { mutableStateOf<Int?>(null) }
    var filterSide by rememberSaveable(rowInfo?.rowId) { mutableStateOf<String?>(null) }
    var filterPosition by rememberSaveable(rowInfo?.rowId) { mutableStateOf<Int?>(null) }

    var showAddDialog by remember { mutableStateOf(false) }
    var pendingSlotAdd by remember { mutableStateOf<PendingSlotAdd?>(null) }
    var editingPallet by remember { mutableStateOf<PalletSummary?>(null) }
    var movingPallet by remember { mutableStateOf<PalletSummary?>(null) }
    var deletingPallet by remember { mutableStateOf<PalletSummary?>(null) }

    val warehouseName = rowInfo?.warehouseName ?: "انبار"
    val rowName = rowInfo?.rowName ?: if (isRackedRow) "قفسه" else "ردیف"

    val existingPalletNames = remember(pallets) { pallets.map { it.name.trim() }.toSet() }

    val filteredPallets = remember(pallets, searchQuery, filterLevel, filterSide, filterPosition, isRackedRow) {
        pallets.filter { pallet ->
            val matchesQuery = searchQuery.isBlank() ||
                pallet.name.contains(searchQuery.trim(), ignoreCase = true) ||
                ShelfPositionFormatter.formatFull(pallet.shelfLevel, pallet.shelfSide, pallet.shelfPosition)
                    .contains(searchQuery.trim(), ignoreCase = true) ||
                ShelfPositionFormatter.formatCompact(pallet.shelfLevel, pallet.shelfSide, pallet.shelfPosition)
                    .contains(searchQuery.trim(), ignoreCase = true)
            val matchesLevel = !isRackedRow || filterLevel == null || pallet.shelfLevel == filterLevel
            val matchesSide = !isRackedRow || filterSide == null ||
                ShelfSide.fromCode(pallet.shelfSide).code == filterSide
            val matchesPosition = !isRackedRow || filterPosition == null || pallet.shelfPosition == filterPosition
            matchesQuery && matchesLevel && matchesSide && matchesPosition
        }.let { list ->
            if (isRackedRow) {
                list.sortedWith(
                    compareByDescending<PalletSummary> { it.shelfLevel }
                        .thenBy { if (ShelfSide.fromCode(it.shelfSide) == ShelfSide.RIGHT) 0 else 1 }
                        .thenBy { it.shelfPosition }
                        .thenBy { it.name },
                )
            } else {
                list
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isRackedRow) "🏗️ $rowName" else "🗂️ $rowName",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (isRackedRow) {
                                val totalSlots = ShelfPositionFormatter.totalSlots(rowLevelCount, effectiveBays)
                                "قفسه ${rowLevelCount.toPersianNumber()} طبقه × ${effectiveBays.toPersianNumber()} جایگاه (${totalSlots.toPersianNumber()} جایگاه) • ${pallets.size.toPersianNumber()} پالت"
                            } else {
                                "پالت‌های این ردیف (${pallets.size.toPersianNumber()} پالت)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pallets_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت",
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenGallery,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pallets_open_gallery_button"),
                    ) {
                        Icon(
                            imageVector = IconsaxVectors.Gallery,
                            contentDescription = "گالری تصاویر این بخش",
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    ThemeToggleButton(
                        isDarkTheme = isDarkTheme,
                        onToggle = onToggleTheme,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("✨ پالت جدید") },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("add_pallet_fab"),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "breadcrumb") {
                    HierarchyBreadcrumb(segments = listOf(warehouseName, rowName))
                }

                item(key = "folder_path") {
                    FolderPathBanner(
                        folderPath = PersianUtils.buildRowFolderPath(warehouseName, rowName),
                    )
                }

                // Mode Switcher for Multi-Level Racks (Rack Elevation vs List)
                if (isRackedRow) {
                    item(key = "rack_view_switcher") {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = viewMode == 0,
                                onClick = { viewMode = 0 },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                modifier = Modifier.testTag("pallets_mode_rack"),
                            ) {
                                Text("🏗️ نمای قفسه", maxLines = 1)
                            }
                            SegmentedButton(
                                selected = viewMode == 1,
                                onClick = { viewMode = 1 },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                modifier = Modifier.testTag("pallets_mode_list"),
                            ) {
                                Text("📋 فهرست (${pallets.size.toPersianNumber()})", maxLines = 1)
                            }
                        }
                    }
                }

                if (isRackedRow && viewMode == 0) {
                    item(key = "interactive_rack_elevation") {
                        InteractiveRackElevationView(
                            levelCount = rowLevelCount,
                            bayCount = effectiveBays,
                            pallets = pallets,
                            onOpenPallet = onOpenPallet,
                            onQuickCameraPallet = onQuickCameraPallet,
                            onAddPalletAtSlot = { lvl, sideCode, pos ->
                                val suggested = ShelfPositionFormatter.suggestPalletName(
                                    level = lvl,
                                    sideCode = sideCode,
                                    existingNames = existingPalletNames,
                                    position = pos,
                                )
                                pendingSlotAdd = PendingSlotAdd(
                                    level = lvl,
                                    sideCode = sideCode,
                                    position = pos,
                                    suggestedName = suggested,
                                )
                            },
                            onMovePallet = { movingPallet = it },
                            onEditPallet = { editingPallet = it },
                            onDeletePallet = { deletingPallet = it },
                        )
                    }
                } else {
                    if (pallets.isNotEmpty()) {
                        item(key = "search_pallets") {
                            SearchBarField(
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                placeholder = if (isRackedRow) "جست‌وجوی پالت یا طبقه…" else "جست‌وجوی پالت…",
                                testTag = "search_pallets_input",
                            )
                        }
                    }

                    if (isRackedRow && pallets.isNotEmpty()) {
                        item(key = "rack_list_filters") {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    FilterChip(
                                        selected = filterLevel == null,
                                        onClick = { filterLevel = null },
                                        label = { Text("همه طبقات") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        ),
                                        modifier = Modifier.testTag("pallets_filter_level_all"),
                                    )
                                    for (lvl in 1..rowLevelCount) {
                                        FilterChip(
                                            selected = filterLevel == lvl,
                                            onClick = { filterLevel = if (filterLevel == lvl) null else lvl },
                                            label = { Text("طبقه ${lvl.toPersianNumber()}") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                            ),
                                            modifier = Modifier.testTag("pallets_filter_level_$lvl"),
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    FilterChip(
                                        selected = filterSide == null,
                                        onClick = { filterSide = null },
                                        label = { Text("همه سمت‌ها") },
                                        modifier = Modifier.testTag("pallets_filter_side_all"),
                                    )
                                    FilterChip(
                                        selected = filterSide == ShelfSide.RIGHT.code,
                                        onClick = {
                                            filterSide = if (filterSide == ShelfSide.RIGHT.code) null else ShelfSide.RIGHT.code
                                        },
                                        label = { Text("➡️ سمت راست") },
                                        modifier = Modifier.testTag("pallets_filter_side_right"),
                                    )
                                    FilterChip(
                                        selected = filterSide == ShelfSide.LEFT.code,
                                        onClick = {
                                            filterSide = if (filterSide == ShelfSide.LEFT.code) null else ShelfSide.LEFT.code
                                        },
                                        label = { Text("⬅️ سمت چپ") },
                                        modifier = Modifier.testTag("pallets_filter_side_left"),
                                    )
                                }
                                if (effectiveBays > 0) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        FilterChip(
                                            selected = filterPosition == null,
                                            onClick = { filterPosition = null },
                                            label = { Text("همه جایگاه‌ها") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            ),
                                            modifier = Modifier.testTag("pallets_filter_bay_all"),
                                        )
                                        for (pos in 1..effectiveBays) {
                                            FilterChip(
                                                selected = filterPosition == pos,
                                                onClick = { filterPosition = if (filterPosition == pos) null else pos },
                                                label = { Text("جایگاه ${pos.toPersianNumber()}") },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                                ),
                                                modifier = Modifier.testTag("pallets_filter_bay_$pos"),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (pallets.isEmpty()) {
                        item(key = "empty_pallets") {
                            EmptyStatePanel(
                                title = "پالتی در این بخش ثبت نشده است",
                                description = "پالت جدید بسازید، تعداد کارتن و اقلام آن را وارد کنید و سپس عکس تیکت پالت و کارتن‌های روی آن را جداگانه ثبت کنید.",
                                icon = Icons.Filled.Inventory,
                                actionLabel = "ثبت اولین پالت",
                                onAction = { showAddDialog = true },
                                actionTestTag = "empty_add_pallet_button",
                            )
                        }
                    } else if (filteredPallets.isEmpty()) {
                        item(key = "no_pallet_results") {
                            EmptyStatePanel(
                                title = "پالتی مطابق فیلتر انتخابی پیدا نشد",
                                description = "عبارت جست‌وجو یا فیلتر طبقه و سمت را بررسی کنید.",
                                icon = Icons.Filled.Inventory,
                            )
                        }
                    } else {
                        items(filteredPallets, key = { it.id }) { pallet ->
                            PalletSummaryCard(
                                pallet = pallet,
                                isRackedRow = isRackedRow,
                                onClick = { onOpenPallet(pallet.id) },
                                onQuickCamera = { onQuickCameraPallet(pallet.id) },
                                onMove = { movingPallet = pallet },
                                onEdit = { editingPallet = pallet },
                                onDelete = { deletingPallet = pallet },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        PalletFormDialog(
            title = "ثبت پالت جدید",
            rowLevelCount = rowLevelCount,
            rowBayCount = effectiveBays,
            initialShelfLevel = if (isRackedRow) (filterLevel ?: 1) else 0,
            initialShelfSide = if (isRackedRow) (filterSide ?: ShelfSide.RIGHT.code) else "",
            initialShelfPosition = if (isRackedRow) (filterPosition ?: 1) else 0,
            confirmLabel = "ثبت پالت",
            onDismiss = { showAddDialog = false },
            onConfirm = onAddPallet,
        )
    }

    pendingSlotAdd?.let { slot ->
        val slotDesc = ShelfPositionFormatter.formatFull(slot.level, slot.sideCode, slot.position)
        PalletFormDialog(
            title = "ثبت پالت در $slotDesc",
            initialName = slot.suggestedName,
            rowLevelCount = rowLevelCount,
            rowBayCount = effectiveBays,
            initialShelfLevel = slot.level,
            initialShelfSide = slot.sideCode,
            initialShelfPosition = slot.position,
            confirmLabel = "ثبت پالت",
            onDismiss = { pendingSlotAdd = null },
            onConfirm = onAddPallet,
        )
    }

    editingPallet?.let { target ->
        PalletFormDialog(
            title = "ویرایش پالت «${target.name}»",
            initialName = target.name,
            initialCartonCount = target.cartonCount,
            initialItemCount = target.itemCount,
            rowLevelCount = rowLevelCount,
            rowBayCount = effectiveBays,
            initialShelfLevel = target.shelfLevel,
            initialShelfSide = target.shelfSide,
            initialShelfPosition = target.shelfPosition,
            confirmLabel = "ذخیره تغییرات",
            onDismiss = { editingPallet = null },
            onConfirm = { newName, newCartons, newItems, newLevel, newSide, newPos, callback ->
                onUpdatePallet(target.id, newName, newCartons, newItems, newLevel, newSide, newPos, callback)
            },
        )
    }

    movingPallet?.let { target ->
        MovePalletDialog(
            palletName = target.name,
            currentRowId = target.rowId,
            currentWarehouseName = warehouseName,
            currentRowName = rowName,
            allRows = allRows,
            currentShelfLevel = target.shelfLevel,
            currentShelfSide = target.shelfSide,
            currentShelfPosition = target.shelfPosition,
            onDismiss = { movingPallet = null },
            onConfirm = { targetRowId, targetLevel, targetSide, targetPos, callback ->
                onMovePallet(target.id, targetRowId, targetLevel, targetSide, targetPos, callback)
            },
        )
    }

    deletingPallet?.let { target ->
        ConfirmDeleteDialog(
            title = "حذف پالت «${target.name}»",
            message = "با حذف این پالت، تمام کارتن‌های زیرمجموعه و عکس تیکت‌های آن حذف می‌شوند. ادامه می‌دهید؟",
            onDismiss = { deletingPallet = null },
            onConfirm = { onDeletePallet(target.id) },
        )
    }
}

@Composable
private fun PalletSummaryCard(
    pallet: PalletSummary,
    isRackedRow: Boolean,
    onClick: () -> Unit,
    onQuickCamera: () -> Unit,
    onMove: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val displayedCartons = maxOf(pallet.cartonCount, pallet.registeredCartonCount)
    val displayedItems = maxOf(pallet.itemCount, pallet.cartonsTotalItems)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("pallet_card_${pallet.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = IconsaxVectors.Box3D,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "📦 ${pallet.name}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${pallet.registeredCartonCount.toPersianNumber()} پوشه کارتن  •  ${pallet.palletPhotoCount.toPersianNumber()} تیکت پالت",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (pallet.shelfLevel > 0 || pallet.shelfSide.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        ShelfPositionBadge(
                            shelfLevel = pallet.shelfLevel,
                            shelfSide = pallet.shelfSide,
                            shelfPosition = pallet.shelfPosition,
                        )
                    }
                }

                FilledTonalIconButton(
                    onClick = onQuickCamera,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("pallet_quick_camera_${pallet.id}"),
                ) {
                    Icon(
                        imageVector = IconsaxVectors.Camera,
                        contentDescription = "عکاسی سریع از تیکت پالت ${pallet.name}",
                    )
                }

                OverflowActionMenu(
                    onEdit = onEdit,
                    onDelete = onDelete,
                    onMove = onMove,
                    moveLabel = if (isRackedRow) "جابجایی طبقه / قفسه" else "انتقال به ردیف دیگر",
                    testTagPrefix = "pallet_${pallet.id}",
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatBadge(
                    label = "کارتن",
                    value = displayedCartons,
                    icon = IconsaxVectors.Box3D,
                    modifier = Modifier.weight(1f),
                )
                StatBadge(
                    label = "اقلام",
                    value = displayedItems,
                    icon = IconsaxVectors.Layer,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f),
                )
                StatBadge(
                    label = "کل عکس",
                    value = pallet.totalPhotoCount,
                    icon = IconsaxVectors.Gallery,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
