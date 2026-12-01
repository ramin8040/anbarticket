package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.CartonEntity
import com.example.data.local.PalletOptionItem
import com.example.data.local.RowReportItem
import com.example.data.local.ShelfPositionFormatter
import com.example.data.local.TicketDetailItem
import com.example.data.local.WarehouseSummary
import com.example.ui.components.AppBottomNavigationBar
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EditTicketDialog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SearchBarField
import com.example.ui.components.ThemeToggleButton
import com.example.ui.components.TopLevelTab
import com.example.ui.icons.IconsaxVectors
import com.example.util.PersianUtils
import com.example.util.PersianUtils.toPersianNumber
import com.example.util.TicketShareHelper

private enum class GalleryTypeFilter(val label: String) {
    ALL("همه"),
    PALLET("📦 پالت"),
    CARTON("🗃️ کارتن"),
}

private enum class GallerySortOrder(val label: String) {
    NEWEST_FIRST("جدیدترین"),
    OLDEST_FIRST("قدیمی‌ترین"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketGalleryScreen(
    allTickets: List<TicketDetailItem>,
    warehouses: List<WarehouseSummary>,
    rowReportItems: List<RowReportItem>,
    palletOptions: List<PalletOptionItem>,
    allCartons: List<CartonEntity>,
    initialWarehouseId: Long? = null,
    initialRowId: Long? = null,
    showBottomBar: Boolean = true,
    isDarkTheme: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: (() -> Unit)? = null,
    onToggleTheme: () -> Unit,
    onSelectTab: (TopLevelTab) -> Unit,
    onOpenViewer: (photoIds: List<Long>, initialPhotoId: Long, sectionTitle: String) -> Unit,
    onUpdateTicket: (
        photoId: Long,
        newPalletId: Long,
        newCartonId: Long?,
        jalaliDateStr: String,
        jalaliTimeStr: String,
        note: String,
        updatedPalletCartonCount: Int?,
        updatedPalletItemCount: Int?,
        updatedCartonItemCount: Int?,
        onResult: (String?) -> Unit,
    ) -> Unit,
    onDeletePhoto: (Long) -> Unit,
    onDeletePhotos: (Collection<Long>) -> Unit,
    onGoToWarehouses: () -> Unit,
) {
    val context = LocalContext.current

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var typeFilterName by rememberSaveable { mutableStateOf(GalleryTypeFilter.ALL.name) }
    var sortOrderName by rememberSaveable { mutableStateOf(GallerySortOrder.NEWEST_FIRST.name) }
    var selectedWarehouseId by rememberSaveable(initialWarehouseId) { mutableStateOf(initialWarehouseId) }
    var selectedRowId by rememberSaveable(initialRowId) { mutableStateOf(initialRowId) }
    var gridColumns by rememberSaveable { mutableIntStateOf(2) }

    var isSelectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }

    var editingTicket by remember { mutableStateOf<TicketDetailItem?>(null) }
    var deletingTicket by remember { mutableStateOf<TicketDetailItem?>(null) }
    var showBulkDeleteConfirm by remember { mutableStateOf(false) }

    val typeFilter = remember(typeFilterName) { GalleryTypeFilter.valueOf(typeFilterName) }
    val sortOrder = remember(sortOrderName) { GallerySortOrder.valueOf(sortOrderName) }

    val rowsForSelectedWarehouse = remember(rowReportItems, selectedWarehouseId) {
        if (selectedWarehouseId == null) emptyList()
        else rowReportItems.filter { it.warehouseId == selectedWarehouseId }
    }

    val filteredTickets = remember(
        allTickets,
        searchQuery,
        typeFilter,
        sortOrder,
        selectedWarehouseId,
        selectedRowId,
    ) {
        val normalizedQuery = PersianUtils.toEnglishDigits(searchQuery.trim()).lowercase()
        val matched = allTickets.filter { ticket ->
            val matchesWarehouse = selectedWarehouseId == null || ticket.warehouseId == selectedWarehouseId
            val matchesRow = selectedRowId == null || ticket.rowId == selectedRowId
            val matchesType = when (typeFilter) {
                GalleryTypeFilter.ALL -> true
                GalleryTypeFilter.PALLET -> !ticket.isCartonTicket
                GalleryTypeFilter.CARTON -> ticket.isCartonTicket
            }
            val matchesSearch = if (normalizedQuery.isEmpty()) {
                true
            } else {
                val shelfSearchText = ShelfPositionFormatter.formatFull(ticket.shelfLevel, ticket.shelfSide, ticket.shelfPosition)
                val shelfCompactText = ShelfPositionFormatter.formatCompact(ticket.shelfLevel, ticket.shelfSide, ticket.shelfPosition)
                val combined = PersianUtils.toEnglishDigits(
                    "${ticket.warehouseName} ${ticket.rowName} $shelfSearchText $shelfCompactText ${ticket.palletName} ${ticket.cartonName.orEmpty()} ${ticket.note} ${ticket.jalaliDateTime}",
                ).lowercase()
                combined.contains(normalizedQuery)
            }
            matchesWarehouse && matchesRow && matchesType && matchesSearch
        }
        when (sortOrder) {
            GallerySortOrder.NEWEST_FIRST -> matched.sortedByDescending { it.capturedAt }
            GallerySortOrder.OLDEST_FIRST -> matched.sortedBy { it.capturedAt }
        }
    }

    // Keep selection set valid if tickets are deleted or filtered out
    LaunchedEffect(filteredTickets) {
        val visibleIds = filteredTickets.map { it.id }.toSet()
        val pruned = selectedIds.intersect(visibleIds)
        if (pruned != selectedIds) {
            selectedIds = pruned
            if (pruned.isEmpty() && isSelectionMode && filteredTickets.isEmpty()) {
                isSelectionMode = false
            }
        }
    }

    val exitSelectionMode = {
        isSelectionMode = false
        selectedIds = emptySet()
    }

    BackHandler(enabled = isSelectionMode) {
        exitSelectionMode()
    }

    val hasActiveFilters = searchQuery.isNotBlank() ||
        typeFilter != GalleryTypeFilter.ALL ||
        (selectedWarehouseId != null && selectedWarehouseId != initialWarehouseId) ||
        (selectedRowId != null && selectedRowId != initialRowId)

    val activeWarehouseName = warehouses.firstOrNull { it.id == selectedWarehouseId }?.name
    val activeRowName = rowReportItems.firstOrNull { it.rowId == selectedRowId }?.rowName

    val headerTitle = when {
        initialRowId != null && activeRowName != null -> "🖼️ گالری $activeRowName"
        initialWarehouseId != null && activeWarehouseName != null -> "🖼️ گالری $activeWarehouseName"
        else -> "🖼️ گالری تصاویر تیکت‌ها"
    }

    val viewerSectionTitle = when {
        activeWarehouseName != null && activeRowName != null -> "$activeWarehouseName ← $activeRowName"
        activeWarehouseName != null -> "گالری $activeWarehouseName"
        else -> "گالری تیکت‌ها"
    }

    val totalPalletTickets = remember(filteredTickets) { filteredTickets.count { !it.isCartonTicket } }
    val totalCartonTickets = remember(filteredTickets) { filteredTickets.count { it.isCartonTicket } }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (isSelectionMode) {
                TopAppBar(
                    title = {
                        Text(
                            text = "✅ ${selectedIds.size.toPersianNumber()} انتخاب‌شده",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = exitSelectionMode,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("gallery_exit_select_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "لغو حالت انتخاب",
                            )
                        }
                    },
                    actions = {
                        val allSelected = filteredTickets.isNotEmpty() && selectedIds.size == filteredTickets.size
                        IconButton(
                            onClick = {
                                selectedIds = if (allSelected) {
                                    emptySet()
                                } else {
                                    filteredTickets.map { it.id }.toSet()
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("gallery_select_all_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SelectAll,
                                contentDescription = if (allSelected) "لغو انتخاب همه" else "انتخاب همه تصاویر",
                                tint = if (allSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = {
                                val chosen = filteredTickets.filter { it.id in selectedIds }
                                TicketShareHelper.shareMultipleTickets(context, chosen)
                            },
                            enabled = selectedIds.isNotEmpty(),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("gallery_bulk_share_button"),
                        ) {
                            Icon(
                                imageVector = IconsaxVectors.Share,
                                contentDescription = "اشتراک‌گذاری تصاویر انتخاب‌شده",
                                tint = if (selectedIds.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        IconButton(
                            onClick = { showBulkDeleteConfirm = true },
                            enabled = selectedIds.isNotEmpty(),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("gallery_bulk_delete_button"),
                        ) {
                            Icon(
                                imageVector = IconsaxVectors.Trash,
                                contentDescription = "حذف تصاویر انتخاب‌شده",
                                tint = if (selectedIds.isNotEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                )
            } else {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = headerTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "📸 ${filteredTickets.size.toPersianNumber()} تصویر • مرتب‌سازی: ${sortOrder.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                    navigationIcon = {
                        if (onBack != null) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("gallery_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "بازگشت",
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { gridColumns = if (gridColumns == 2) 3 else 2 },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("gallery_grid_toggle_button"),
                        ) {
                            Icon(
                                imageVector = IconsaxVectors.Element3,
                                contentDescription = if (gridColumns == 2) "نمای ۳ ستونه" else "نمای ۲ ستونه",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        IconButton(
                            onClick = {
                                sortOrderName = if (sortOrder == GallerySortOrder.NEWEST_FIRST) {
                                    GallerySortOrder.OLDEST_FIRST.name
                                } else {
                                    GallerySortOrder.NEWEST_FIRST.name
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("gallery_sort_toggle_button"),
                        ) {
                            Icon(
                                imageVector = IconsaxVectors.Sort,
                                contentDescription = "تغییر ترتیب نمایش",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        if (filteredTickets.isNotEmpty()) {
                            IconButton(
                                onClick = { isSelectionMode = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("gallery_select_mode_button"),
                            ) {
                                Icon(
                                    imageVector = IconsaxVectors.TickCircle,
                                    contentDescription = "انتخاب چندتایی برای مدیریت",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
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
            }
        },
        bottomBar = {
            if (isSelectionMode && selectedIds.isNotEmpty()) {
                GallerySelectionBottomBar(
                    selectedCount = selectedIds.size,
                    onShare = {
                        val chosen = filteredTickets.filter { it.id in selectedIds }
                        TicketShareHelper.shareMultipleTickets(context, chosen)
                    },
                    onDelete = { showBulkDeleteConfirm = true },
                )
            } else if (showBottomBar) {
                AppBottomNavigationBar(
                    selectedTab = TopLevelTab.GALLERY,
                    onSelectTab = onSelectTab,
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(gridColumns),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .testTag("ticket_gallery_grid"),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Hero Stats Banner
                item(
                    key = "gallery_hero_card",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    GalleryStatsHeroCard(
                        totalVisible = filteredTickets.size,
                        palletTicketsCount = totalPalletTickets,
                        cartonTicketsCount = totalCartonTickets,
                        isDarkTheme = isDarkTheme,
                    )
                }

                // Search & Filters Panel
                item(
                    key = "gallery_filters_panel",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SearchBarField(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "جست‌وجو در پالت، کارتن، یادداشت یا تاریخ…",
                            testTag = "gallery_search_input",
                        )

                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            GalleryTypeFilter.entries.forEachIndexed { idx, filter ->
                                SegmentedButton(
                                    selected = typeFilter == filter,
                                    onClick = { typeFilterName = filter.name },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = idx,
                                        count = GalleryTypeFilter.entries.size,
                                    ),
                                    modifier = Modifier.testTag("gallery_type_${filter.name.lowercase()}"),
                                ) {
                                    Text(filter.label, maxLines = 1)
                                }
                            }
                        }

                        // Warehouse filter chips
                        if (warehouses.isNotEmpty() && initialWarehouseId == null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FilterChip(
                                    selected = selectedWarehouseId == null,
                                    onClick = {
                                        selectedWarehouseId = null
                                        selectedRowId = null
                                    },
                                    label = { Text("🏭 همه انبارها") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    ),
                                    modifier = Modifier.testTag("gallery_warehouse_all"),
                                )
                                warehouses.forEach { wh ->
                                    FilterChip(
                                        selected = selectedWarehouseId == wh.id,
                                        onClick = {
                                            selectedWarehouseId = wh.id
                                            selectedRowId = null
                                        },
                                        label = {
                                            Text(
                                                text = "${wh.name} (${wh.photoCount.toPersianNumber()})",
                                                maxLines = 1,
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = IconsaxVectors.Warehouse,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp),
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        ),
                                        modifier = Modifier.testTag("gallery_warehouse_${wh.id}"),
                                    )
                                }
                            }
                        }

                        // Row filter chips when a warehouse is selected
                        if (rowsForSelectedWarehouse.isNotEmpty() && initialRowId == null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FilterChip(
                                    selected = selectedRowId == null,
                                    onClick = { selectedRowId = null },
                                    label = { Text("🗂️ همه ردیف‌ها") },
                                    modifier = Modifier.testTag("gallery_row_all"),
                                )
                                rowsForSelectedWarehouse.forEach { row ->
                                    FilterChip(
                                        selected = selectedRowId == row.rowId,
                                        onClick = { selectedRowId = row.rowId },
                                        label = {
                                            Text(
                                                text = "${row.rowName} (${row.totalTicketCount.toPersianNumber()})",
                                                maxLines = 1,
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = IconsaxVectors.RowVertical,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp),
                                            )
                                        },
                                        modifier = Modifier.testTag("gallery_row_${row.rowId}"),
                                    )
                                }
                            }
                        }

                        // Hint & Clear Filters Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isSelectionMode) {
                                    "👆 روی تصاویر ضربه بزنید تا انتخاب شوند"
                                } else {
                                    "💡 لمس برای مشاهده بزرگ • لمس طولانی برای انتخاب چندتایی"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (hasActiveFilters) {
                                TextButton(
                                    onClick = {
                                        searchQuery = ""
                                        typeFilterName = GalleryTypeFilter.ALL.name
                                        selectedWarehouseId = initialWarehouseId
                                        selectedRowId = initialRowId
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("gallery_clear_filters_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ClearAll,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("پاک‌کردن فیلتر", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                // Content Grid or Empty State
                if (allTickets.isEmpty()) {
                    item(
                        key = "gallery_empty_all",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        EmptyStatePanel(
                            title = "🖼️ هنوز تصویر تیکتی ثبت نشده است",
                            description = "وارد انبار و پالت مورد نظر شوید و از تیکت‌ها عکس بگیرید تا تمام تصاویر اینجا به‌صورت دسته‌بندی‌شده نمایش داده شوند.",
                            icon = IconsaxVectors.Gallery,
                            actionLabel = "رفتن به انبارها",
                            onAction = onGoToWarehouses,
                            actionTestTag = "gallery_empty_go_warehouses",
                        )
                    }
                } else if (filteredTickets.isEmpty()) {
                    item(
                        key = "gallery_empty_filtered",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        EmptyStatePanel(
                            title = "تصویری مطابق فیلتر انتخابی یافت نشد",
                            description = "عبارت جست‌وجو یا فیلتر انبار، ردیف و نوع تیکت را تغییر دهید تا تصاویر بیشتری نمایش داده شوند.",
                            icon = IconsaxVectors.SearchStatus,
                            actionLabel = if (hasActiveFilters) "پاک‌کردن فیلترها" else null,
                            onAction = if (hasActiveFilters) {
                                {
                                    searchQuery = ""
                                    typeFilterName = GalleryTypeFilter.ALL.name
                                    selectedWarehouseId = initialWarehouseId
                                    selectedRowId = initialRowId
                                }
                            } else {
                                null
                            },
                            actionTestTag = "gallery_empty_reset_filters",
                        )
                    }
                } else {
                    items(filteredTickets, key = { it.id }) { ticket ->
                        val isSelected = ticket.id in selectedIds
                        GalleryPhotoCard(
                            ticket = ticket,
                            isCompact = gridColumns >= 3,
                            isSelectionMode = isSelectionMode,
                            isSelected = isSelected,
                            onClick = {
                                if (isSelectionMode) {
                                    selectedIds = if (isSelected) {
                                        selectedIds - ticket.id
                                    } else {
                                        selectedIds + ticket.id
                                    }
                                } else {
                                    onOpenViewer(
                                        filteredTickets.map { it.id },
                                        ticket.id,
                                        viewerSectionTitle,
                                    )
                                }
                            },
                            onLongClick = {
                                if (!isSelectionMode) {
                                    isSelectionMode = true
                                }
                                selectedIds = selectedIds + ticket.id
                            },
                            onEdit = { editingTicket = ticket },
                            onDelete = { deletingTicket = ticket },
                        )
                    }
                }
            }
        }
    }

    editingTicket?.let { target ->
        EditTicketDialog(
            ticket = target,
            palletOptions = palletOptions,
            allCartons = allCartons,
            onDismiss = { editingTicket = null },
            onSave = { newPalletId, newCartonId, dateStr, timeStr, note, pCartons, pItems, cItems, cb ->
                onUpdateTicket(
                    target.id,
                    newPalletId,
                    newCartonId,
                    dateStr,
                    timeStr,
                    note,
                    pCartons,
                    pItems,
                    cItems,
                    cb,
                )
            },
        )
    }

    deletingTicket?.let { target ->
        ConfirmDeleteDialog(
            title = "🗑️ حذف تصویر تیکت",
            message = "آیا از حذف کامل این تصویر تیکت از برنامه و پوشه حافظه گوشی مطمئن هستید؟",
            onDismiss = { deletingTicket = null },
            onConfirm = { onDeletePhoto(target.id) },
        )
    }

    if (showBulkDeleteConfirm) {
        val count = selectedIds.size
        ConfirmDeleteDialog(
            title = "🗑️ حذف ${count.toPersianNumber()} تصویر انتخاب‌شده",
            message = "تمامی ${count.toPersianNumber()} تصویر انتخاب‌شده به‌صورت دائمی از دیتابیس و حافظه گوشی حذف خواهند شد. آیا ادامه می‌دهید؟",
            onDismiss = { showBulkDeleteConfirm = false },
            onConfirm = {
                val idsToDelete = selectedIds.toList()
                exitSelectionMode()
                onDeletePhotos(idsToDelete)
            },
        )
    }
}

@Composable
private fun GalleryStatsHeroCard(
    totalVisible: Int,
    palletTicketsCount: Int,
    cartonTicketsCount: Int,
    isDarkTheme: Boolean,
) {
    val gradient = if (isDarkTheme) {
        listOf(Color(0xFF1E293B), Color(0xFF0F172A))
    } else {
        listOf(Color(0xFF1E293B), Color(0xFF132238))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(gradient))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GalleryMetricPill(
                label = "📸 کل نمایش",
                value = totalVisible.toPersianNumber(),
                accent = Color(0xFFF59E0B),
                modifier = Modifier.weight(1f),
            )
            GalleryMetricPill(
                label = "📦 تیکت پالت",
                value = palletTicketsCount.toPersianNumber(),
                accent = Color(0xFF38BDF8),
                modifier = Modifier.weight(1f),
            )
            GalleryMetricPill(
                label = "🗃️ تیکت کارتن",
                value = cartonTicketsCount.toPersianNumber(),
                accent = Color(0xFF34D399),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun GalleryMetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color(0x1FFFFFFF),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFE2E8F0),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GalleryPhotoCard(
    ticket: TicketDetailItem,
    isCompact: Boolean,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(if (isCompact) 0.92f else 0.78f)
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .testTag("gallery_photo_card_${ticket.id}"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (isSelected) 2.5.dp else 1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = ticket.mediaUri,
                contentDescription = "عکس تیکت ${ticket.palletName} - ${ticket.jalaliDateTime}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            // Selection dim overlay
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)),
                )
            }

            // Top-Start Ticket Type Pill (visible in 2-column mode)
            if (!isCompact) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (ticket.isCartonTicket) Color(0xCC065F46) else Color(0xCC92400E),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
                ) {
                    Text(
                        text = if (ticket.isCartonTicket) "🗃️ کارتن" else "📦 پالت",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }

            // Top-End Selection Checkbox OR Quick Edit/Delete Actions
            if (isSelectionMode) {
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) MaterialTheme.colorScheme.secondary else Color(0x990F172A),
                    border = BorderStroke(1.5.dp, Color.White),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                        .size(28.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "انتخاب‌شده",
                                tint = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            } else if (!isCompact) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xCC0F172A),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onEdit)
                            .testTag("gallery_edit_ticket_${ticket.id}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = IconsaxVectors.Edit2,
                                contentDescription = "ویرایش تیکت",
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xCC7F1D1D),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDelete)
                            .testTag("gallery_delete_ticket_${ticket.id}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = IconsaxVectors.Trash,
                                contentDescription = "حذف تیکت",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }

            // Bottom Metadata Scrim
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC0F172A), Color(0xF00F172A)),
                        ),
                    )
                    .padding(horizontal = if (isCompact) 6.dp else 9.dp, vertical = if (isCompact) 6.dp else 8.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (!ticket.cartonName.isNullOrBlank()) {
                            "${ticket.palletName} ← ${ticket.cartonName}"
                        } else {
                            ticket.palletName
                        },
                        style = if (isCompact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!isCompact) {
                        val shelfTag = ShelfPositionFormatter.formatCompact(ticket.shelfLevel, ticket.shelfSide, ticket.shelfPosition)
                        Text(
                            text = if (shelfTag.isNotEmpty()) {
                                "${ticket.warehouseName} • ${ticket.rowName} ($shelfTag)"
                            } else {
                                "${ticket.warehouseName} • ${ticket.rowName}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFCBD5E1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (ticket.note.isNotBlank()) {
                            Text(
                                text = "📝 ${ticket.note}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFDE68A),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Text(
                        text = ticket.jalaliDateTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFDE68A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun GallerySelectionBottomBar(
    selectedCount: Int,
    onShare: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalButton(
                onClick = onShare,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("gallery_bottom_share_button"),
            ) {
                Icon(
                    imageVector = IconsaxVectors.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("اشتراک‌گذاری (${selectedCount.toPersianNumber()})", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onDelete,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("gallery_bottom_delete_button"),
            ) {
                Icon(
                    imageVector = IconsaxVectors.Trash,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("حذف (${selectedCount.toPersianNumber()})", fontWeight = FontWeight.Bold)
            }
        }
    }
}
