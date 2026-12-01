package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.CartonEntity
import com.example.data.local.PalletOptionItem
import com.example.data.local.ShelfPositionFormatter
import com.example.data.local.TicketDetailItem
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EditTicketDialog
import com.example.ui.icons.IconsaxVectors
import com.example.util.PersianUtils.toPersianNumber
import com.example.util.TicketShareHelper
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun PhotoViewerScreen(
    tickets: List<TicketDetailItem>,
    initialIndex: Int,
    palletOptions: List<PalletOptionItem>,
    allCartons: List<CartonEntity>,
    sectionTitle: String = "",
    onBack: () -> Unit,
    onOpenLocation: ((TicketDetailItem) -> Unit)? = null,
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
) {
    LaunchedEffect(tickets.size) {
        if (tickets.isEmpty()) {
            onBack()
        }
    }

    if (tickets.isEmpty()) return

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val safeInitial = initialIndex.coerceIn(0, (tickets.size - 1).coerceAtLeast(0))
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { tickets.size })
    val filmstripState = rememberLazyListState()

    var showControls by remember { mutableStateOf(true) }
    var currentPageScale by remember { mutableFloatStateOf(1f) }
    var resetZoomSignal by remember { mutableStateOf(0) }
    var editingTicket by remember { mutableStateOf<TicketDetailItem?>(null) }
    var deletingTicket by remember { mutableStateOf<TicketDetailItem?>(null) }

    val currentIndex = pagerState.currentPage.coerceIn(0, tickets.lastIndex)
    val currentTicket = tickets[currentIndex]
    val hasPrev = currentIndex > 0
    val hasNext = currentIndex < tickets.lastIndex

    // Auto-scroll thumbnail filmstrip and reset zoom indicator when switching pages
    LaunchedEffect(currentIndex, tickets.size) {
        currentPageScale = 1f
        if (tickets.size > 1 && currentIndex in tickets.indices) {
            filmstripState.animateScrollToItem(
                index = (currentIndex - 2).coerceAtLeast(0),
            )
        }
    }

    val goPrev: () -> Unit = {
        if (hasPrev) {
            coroutineScope.launch {
                pagerState.animateScrollToPage(currentIndex - 1)
            }
        }
    }

    val goNext: () -> Unit = {
        if (hasNext) {
            coroutineScope.launch {
                pagerState.animateScrollToPage(currentIndex + 1)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        HorizontalPager(
            state = pagerState,
            key = { index -> tickets.getOrNull(index)?.id ?: index },
            userScrollEnabled = currentPageScale <= 1.02f,
            modifier = Modifier
                .fillMaxSize()
                .testTag("photo_viewer_pager"),
        ) { page ->
            val ticket = tickets[page]
            ZoomableTicketImage(
                mediaUri = ticket.mediaUri,
                contentDescription = "عکس تیکت ${ticket.jalaliDateTime}",
                isCurrentPage = page == currentIndex,
                resetSignal = if (page == currentIndex) resetZoomSignal else 0,
                onTap = { showControls = !showControls },
                onScaleChanged = { newScale ->
                    if (page == currentIndex) {
                        currentPageScale = newScale
                    }
                },
            )
        }

        // Floating Side Previous & Next Buttons (for fast one-handed tapping)
        AnimatedVisibility(
            visible = showControls && tickets.size > 1,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xA60F172A),
                border = BorderStroke(1.dp, Color.White.copy(alpha = if (hasPrev) 0.28f else 0.08f)),
                modifier = Modifier.alpha(if (hasPrev) 1f else 0.35f),
            ) {
                IconButton(
                    onClick = goPrev,
                    enabled = hasPrev,
                    modifier = Modifier
                        .size(48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("photo_viewer_prev_side"),
                ) {
                    Icon(
                        imageVector = IconsaxVectors.ArrowRight2,
                        contentDescription = "تصویر قبلی",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showControls && tickets.size > 1,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xA60F172A),
                border = BorderStroke(1.dp, Color.White.copy(alpha = if (hasNext) 0.28f else 0.08f)),
                modifier = Modifier.alpha(if (hasNext) 1f else 0.35f),
            ) {
                IconButton(
                    onClick = goNext,
                    enabled = hasNext,
                    modifier = Modifier
                        .size(48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("photo_viewer_next_side"),
                ) {
                    Icon(
                        imageVector = IconsaxVectors.ArrowLeft2,
                        contentDescription = "تصویر بعدی",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        // Top bar with Back, Section + Counter, Share, Edit, Delete
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xE6000000), Color(0x88000000), Color.Transparent),
                        ),
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("photo_viewer_back"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = Color.White,
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp),
                    ) {
                        Text(
                            text = "📸 ${(currentIndex + 1).toPersianNumber()} از ${tickets.size.toPersianNumber()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.testTag("photo_viewer_counter"),
                        )
                        if (sectionTitle.isNotBlank()) {
                            Text(
                                text = sectionTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCBD5E1),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { TicketShareHelper.shareSingleTicket(context, currentTicket) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("photo_viewer_share"),
                        ) {
                            Icon(
                                imageVector = IconsaxVectors.Share,
                                contentDescription = "اشتراک‌گذاری تصویر تیکت",
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(21.dp),
                            )
                        }

                        IconButton(
                            onClick = { editingTicket = currentTicket },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("photo_viewer_edit"),
                        ) {
                            Icon(
                                imageVector = IconsaxVectors.Edit2,
                                contentDescription = "ویرایش اطلاعات تیکت",
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(21.dp),
                            )
                        }

                        IconButton(
                            onClick = { deletingTicket = currentTicket },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("photo_viewer_delete"),
                        ) {
                            Icon(
                                imageVector = IconsaxVectors.Trash,
                                contentDescription = "حذف عکس تیکت",
                                tint = Color(0xFFF87171),
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }

                // Active Zoom Pill (only visible while zoomed in)
                if (currentPageScale > 1.05f) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xCC0F172A),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.65f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { resetZoomSignal++ }
                                .testTag("photo_viewer_zoom_reset"),
                        ) {
                            Text(
                                text = "🔍 ${(currentPageScale * 100f).roundToInt().toPersianNumber()}٪  •  بازنشانی بزرگ‌نمایی",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFDE68A),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }

        // Bottom info + Previous/Next Stepper + Thumbnail Filmstrip overlay
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xD90F172A), Color(0xF50F172A)),
                        ),
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Explicit Previous / Next Controls Bar + Filmstrip when section has 2+ photos
                if (tickets.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (hasPrev) Color(0xCC1E293B) else Color(0x4D1E293B),
                            border = BorderStroke(
                                1.dp,
                                if (hasPrev) Color(0xFFF59E0B).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.10f),
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = hasPrev, onClick = goPrev)
                                .minimumInteractiveComponentSize()
                                .testTag("photo_viewer_prev_button"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = IconsaxVectors.ArrowRight2,
                                    contentDescription = null,
                                    tint = if (hasPrev) Color(0xFFFDE68A) else Color(0xFF64748B),
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "قبلی",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (hasPrev) Color.White else Color(0xFF64748B),
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (hasNext) Color(0xCC1E293B) else Color(0x4D1E293B),
                            border = BorderStroke(
                                1.dp,
                                if (hasNext) Color(0xFFF59E0B).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.10f),
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = hasNext, onClick = goNext)
                                .minimumInteractiveComponentSize()
                                .testTag("photo_viewer_next_button"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "بعدی",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (hasNext) Color.White else Color(0xFF64748B),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = IconsaxVectors.ArrowLeft2,
                                    contentDescription = null,
                                    tint = if (hasNext) Color(0xFFFDE68A) else Color(0xFF64748B),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    // Interactive Thumbnail Filmstrip
                    LazyRow(
                        state = filmstripState,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(vertical = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("photo_viewer_filmstrip"),
                    ) {
                        itemsIndexed(tickets, key = { _, item -> item.id }) { idx, item ->
                            val isSelected = idx == currentIndex
                            Box(
                                modifier = Modifier
                                    .size(if (isSelected) 54.dp else 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = if (isSelected) 2.2.dp else 1.dp,
                                        color = if (isSelected) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    .alpha(if (isSelected) 1f else 0.62f)
                                    .clickable {
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(idx)
                                        }
                                    }
                                    .testTag("photo_viewer_filmstrip_item_${item.id}"),
                            ) {
                                AsyncImage(
                                    model = item.mediaUri,
                                    contentDescription = "تصویر ${(idx + 1).toPersianNumber()}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }

                // Location & Ticket Type Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (currentTicket.isCartonTicket) Color(0xFF065F46) else Color(0xFF92400E),
                    ) {
                        Text(
                            text = if (currentTicket.isCartonTicket) "🗃️ تیکت کارتن" else "📦 تیکت پالت",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        text = buildString {
                            val shelfTag = ShelfPositionFormatter.formatCompact(currentTicket.shelfLevel, currentTicket.shelfSide, currentTicket.shelfPosition)
                            append("${currentTicket.warehouseName} ← ${currentTicket.rowName}")
                            if (shelfTag.isNotEmpty()) {
                                append(" ($shelfTag)")
                            }
                            append(" ← ${currentTicket.palletName}")
                            if (!currentTicket.cartonName.isNullOrBlank()) {
                                append(" ← ${currentTicket.cartonName}")
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )

                    if (onOpenLocation != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0x33F59E0B),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenLocation(currentTicket) }
                                .testTag("photo_viewer_open_location"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "مکان",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFDE68A),
                                )
                                Icon(
                                    imageVector = Icons.Filled.OpenInNew,
                                    contentDescription = "باز کردن مکان تیکت",
                                    tint = Color(0xFFFDE68A),
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }
                    }
                }

                if (currentTicket.note.isNotBlank()) {
                    Text(
                        text = "📝 یادداشت: ${currentTicket.note}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFDE68A),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "🕒 زمان ثبت: ${currentTicket.jalaliDateTime}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDE68A),
                    )
                    Text(
                        text = if (currentTicket.isCartonTicket) {
                            "🔢 ${(currentTicket.cartonItemCount ?: 0).toPersianNumber()} قلم"
                        } else {
                            "🗃️ ${currentTicket.palletCartonCount.toPersianNumber()} کارتن • 🔢 ${currentTicket.palletItemCount.toPersianNumber()} قلم"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFCBD5E1),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = IconsaxVectors.FolderOpen,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(16.dp),
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = "${currentTicket.relativeFolderPath}/${currentTicket.fileName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE2E8F0),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                Text(
                    text = "💡 دو بار ضربه یا دو انگشت برای بزرگ‌نمایی • کشیدن یا دکمه‌های قبلی/بعدی برای جابجایی",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8),
                )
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
            title = "🗑️ حذف عکس تیکت",
            message = "آیا از حذف کامل این تیکت و پاک‌شدن عکس آن از پوشه حافظه گوشی مطمئن هستید؟",
            onDismiss = { deletingTicket = null },
            onConfirm = { onDeletePhoto(target.id) },
        )
    }
}

@Composable
private fun ZoomableTicketImage(
    mediaUri: String,
    contentDescription: String,
    isCurrentPage: Boolean,
    resetSignal: Int,
    onTap: () -> Unit,
    onScaleChanged: (Float) -> Unit,
) {
    var scale by remember(mediaUri) { mutableFloatStateOf(1f) }
    var offset by remember(mediaUri) { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(isCurrentPage) {
        if (!isCurrentPage && scale != 1f) {
            scale = 1f
            offset = Offset.Zero
        }
    }

    LaunchedEffect(resetSignal) {
        if (resetSignal > 0) {
            scale = 1f
            offset = Offset.Zero
            onScaleChanged(1f)
        }
    }

    fun clampOffset(raw: Offset, targetScale: Float): Offset {
        if (targetScale <= 1f || containerSize == IntSize.Zero) return Offset.Zero
        val maxX = ((containerSize.width * (targetScale - 1f)) / 2f).coerceAtLeast(0f)
        val maxY = ((containerSize.height * (targetScale - 1f)) / 2f).coerceAtLeast(0f)
        return Offset(
            x = raw.x.coerceIn(-maxX, maxX),
            y = raw.y.coerceIn(-maxY, maxY),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it }
            .pointerInput(mediaUri) {
                detectTapGestures(
                    onTap = { onTap() },
                    onDoubleTap = { tapOffset ->
                        if (scale > 1.25f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            val targetScale = 2.5f
                            val centerX = containerSize.width / 2f
                            val centerY = containerSize.height / 2f
                            val dx = (centerX - tapOffset.x) * (targetScale - 1f)
                            val dy = (centerY - tapOffset.y) * (targetScale - 1f)
                            scale = targetScale
                            offset = clampOffset(Offset(dx, dy), targetScale)
                        }
                        onScaleChanged(scale)
                    },
                )
            }
            .pointerInput(mediaUri) {
                // Custom pinch + zoomed-pan handler that lets HorizontalPager swipe freely at 1x scale!
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var pastTouchSlop = false
                    var zoomAccum = 1f
                    var panAccum = Offset.Zero
                    val touchSlop = viewConfiguration.touchSlop

                    do {
                        val event = awaitPointerEvent()
                        val canceled = event.changes.any { it.isConsumed }
                        if (!canceled) {
                            val pointerCount = event.changes.count { it.pressed }
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()

                            if (!pastTouchSlop) {
                                zoomAccum *= zoomChange
                                panAccum += panChange
                                val centroidSize = event.calculateCentroidSize(useCurrent = false)
                                val zoomMotion = abs(1f - zoomAccum) * centroidSize
                                val panMotion = panAccum.getDistance()

                                if (zoomMotion > touchSlop || (scale > 1.02f && panMotion > touchSlop)) {
                                    pastTouchSlop = true
                                }
                            }

                            if (pastTouchSlop) {
                                val isPinching = pointerCount >= 2 || abs(zoomChange - 1f) > 0.01f
                                if (isPinching || scale > 1.02f) {
                                    val nextScale = (scale * zoomChange).coerceIn(1f, 4f)
                                    scale = nextScale
                                    offset = clampOffset(offset + panChange, nextScale)
                                    onScaleChanged(nextScale)

                                    event.changes.forEach { change ->
                                        if (change.positionChanged()) {
                                            change.consume()
                                        }
                                    }
                                }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = mediaUri,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y,
                ),
        )
    }
}
