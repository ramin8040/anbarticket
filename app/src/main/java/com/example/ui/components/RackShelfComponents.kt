package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PalletSummary
import com.example.data.local.ShelfPositionFormatter
import com.example.data.local.ShelfSide
import com.example.ui.icons.IconsaxVectors
import com.example.util.PersianUtils.toPersianNumber

private data class RackSlotKey(
    val level: Int,
    val side: ShelfSide,
    val position: Int,
)

@Composable
fun ShelfPositionBadge(
    shelfLevel: Int,
    shelfSide: String,
    shelfPosition: Int = 0,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val label = if (compact) {
        ShelfPositionFormatter.formatCompact(shelfLevel, shelfSide, shelfPosition)
    } else {
        ShelfPositionFormatter.formatFull(shelfLevel, shelfSide, shelfPosition)
    }
    if (label.isEmpty()) return

    val side = ShelfSide.fromCode(shelfSide)
    val bgColor = when (side) {
        ShelfSide.RIGHT -> MaterialTheme.colorScheme.secondaryContainer
        ShelfSide.LEFT -> MaterialTheme.colorScheme.primaryContainer
        ShelfSide.NONE -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val fgColor = when (side) {
        ShelfSide.RIGHT -> MaterialTheme.colorScheme.onSecondaryContainer
        ShelfSide.LEFT -> MaterialTheme.colorScheme.onPrimaryContainer
        ShelfSide.NONE -> MaterialTheme.colorScheme.onSurface
    }
    val borderColor = when (side) {
        ShelfSide.RIGHT -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
        ShelfSide.LEFT -> MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
        ShelfSide.NONE -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(9.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Text(
            text = "🏗️ $label",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fgColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun ShelfPositionPickerSection(
    levelCount: Int,
    selectedLevel: Int,
    selectedSide: String,
    onLevelChange: (Int) -> Unit,
    onSideChange: (String) -> Unit,
    bayCount: Int = 0,
    selectedPosition: Int = 0,
    onPositionChange: (Int) -> Unit = {},
    testTagPrefix: String = "shelf_picker",
    modifier: Modifier = Modifier,
) {
    val safeLevels = levelCount.coerceIn(1, 6)
    val safeBays = bayCount.coerceIn(0, 30)
    val activeSide = ShelfSide.fromCode(selectedSide)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "🏗️ جایگاه روی قفسه",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (selectedLevel > 0) {
                    ShelfPositionBadge(
                        shelfLevel = selectedLevel,
                        shelfSide = activeSide.code,
                        shelfPosition = if (safeBays > 0) selectedPosition else 0,
                        compact = true,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "انتخاب طبقه (۱ = پایین‌ترین، ${safeLevels.toPersianNumber()} = بالاترین):",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (lvl in 1..safeLevels) {
                        val isSelected = selectedLevel == lvl
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                onLevelChange(lvl)
                                if (activeSide == ShelfSide.NONE) {
                                    onSideChange(ShelfSide.RIGHT.code)
                                }
                                if (safeBays > 0 && selectedPosition !in 1..safeBays) {
                                    onPositionChange(1)
                                }
                            },
                            label = {
                                Text(
                                    text = "طبقه ${lvl.toPersianNumber()}",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ),
                            modifier = Modifier.testTag("${testTagPrefix}_level_$lvl"),
                        )
                    }
                }
            }

            if (safeBays > 0) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "انتخاب شماره جایگاه در طول قفسه (۱ تا ${safeBays.toPersianNumber()}):",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        for (pos in 1..safeBays) {
                            val isSelected = selectedPosition == pos
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (selectedLevel <= 0) onLevelChange(1)
                                    if (activeSide == ShelfSide.NONE) {
                                        onSideChange(ShelfSide.RIGHT.code)
                                    }
                                    onPositionChange(pos)
                                },
                                label = {
                                    Text(
                                        text = "جایگاه ${pos.toPersianNumber()}",
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                modifier = Modifier.testTag("${testTagPrefix}_bay_$pos"),
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "انتخاب سمت قفسه:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                // In RTL Row, first item renders physically on the RIGHT, second on the LEFT.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ShelfSideOptionTile(
                        title = "➡️ سمت راست",
                        selected = activeSide == ShelfSide.RIGHT,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        selectedContainer = MaterialTheme.colorScheme.secondaryContainer,
                        selectedContent = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = {
                            if (selectedLevel <= 0) onLevelChange(1)
                            if (safeBays > 0 && selectedPosition !in 1..safeBays) onPositionChange(1)
                            onSideChange(ShelfSide.RIGHT.code)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${testTagPrefix}_side_right"),
                    )
                    ShelfSideOptionTile(
                        title = "⬅️ سمت چپ",
                        selected = activeSide == ShelfSide.LEFT,
                        accentColor = MaterialTheme.colorScheme.primary,
                        selectedContainer = MaterialTheme.colorScheme.primaryContainer,
                        selectedContent = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = {
                            if (selectedLevel <= 0) onLevelChange(1)
                            if (safeBays > 0 && selectedPosition !in 1..safeBays) onPositionChange(1)
                            onSideChange(ShelfSide.LEFT.code)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${testTagPrefix}_side_left"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ShelfSideOptionTile(
    title: String,
    selected: Boolean,
    accentColor: Color,
    selectedContainer: Color,
    selectedContent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) selectedContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) selectedContent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RackBayCountSelector(
    label: String,
    bayCount: Int,
    onBayCountChange: (Int) -> Unit,
    testTagPrefix: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FilledTonalIconButton(
                    onClick = { onBayCountChange((bayCount - 1).coerceAtLeast(1)) },
                    enabled = bayCount > 1,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("${testTagPrefix}_bay_dec"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = "کاهش تعداد جایگاه",
                        modifier = Modifier.size(16.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = "${bayCount.toPersianNumber()} جایگاه",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                FilledTonalIconButton(
                    onClick = { onBayCountChange((bayCount + 1).coerceAtMost(30)) },
                    enabled = bayCount < 30,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("${testTagPrefix}_bay_inc"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "افزایش تعداد جایگاه",
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(4, 5, 6, 7, 8, 10, 12).forEach { count ->
                FilterChip(
                    selected = bayCount == count,
                    onClick = { onBayCountChange(count) },
                    label = {
                        Text(
                            text = "${count.toPersianNumber()} جایگاه",
                            fontWeight = if (bayCount == count) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier.testTag("${testTagPrefix}_bays_$count"),
                )
            }
        }
    }
}

@Composable
fun WarehouseFormDialog(
    title: String,
    initialName: String = "",
    initialHasRacks: Boolean = false,
    initialDefaultShelfLevels: Int = 4,
    initialDefaultBayCount: Int = 7,
    confirmLabel: String = "ذخیره",
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        hasRacks: Boolean,
        defaultShelfLevels: Int,
        defaultBayCount: Int,
        onResult: (String?) -> Unit,
    ) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var hasRacks by remember { mutableStateOf(initialHasRacks) }
    var defaultLevels by remember { mutableIntStateOf(initialDefaultShelfLevels.coerceIn(2, 6)) }
    var defaultBays by remember { mutableIntStateOf(initialDefaultBayCount.coerceIn(1, 30)) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text("نام یا کد انبار") },
                    placeholder = { Text("مثلاً: انبار قفسه‌ای یا سالن ۱") },
                    singleLine = true,
                    isError = errorMessage != null,
                    supportingText = errorMessage?.let { msg ->
                        { Text(text = msg, color = MaterialTheme.colorScheme.error) }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_name_input"),
                )

                Text(
                    text = "نوع چیدمان انبار:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                StructureOptionCard(
                    title = "🏭 انبار ردیفی (معمولی)",
                    subtitle = "چیدمان مستقیم پالت‌ها در ردیف‌های زمینی",
                    selected = !hasRacks,
                    onClick = { hasRacks = false },
                    modifier = Modifier.testTag("warehouse_mode_standard"),
                )

                StructureOptionCard(
                    title = "🏗️ انبار قفسه‌بندی طبقاتی",
                    subtitle = "هر قفسه چند طبقه و چند جایگاه در طول (چپ و راست پالت)",
                    selected = hasRacks,
                    onClick = { hasRacks = true },
                    modifier = Modifier.testTag("warehouse_mode_racked"),
                )

                if (hasRacks) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "تعداد طبقات پیش‌فرض هر قفسه:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                listOf(2, 3, 4, 5, 6).forEach { count ->
                                    FilterChip(
                                        selected = defaultLevels == count,
                                        onClick = { defaultLevels = count },
                                        label = {
                                            Text(
                                                text = "${count.toPersianNumber()} طبقه",
                                                fontWeight = if (defaultLevels == count) FontWeight.Bold else FontWeight.Medium,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        ),
                                        modifier = Modifier.testTag("warehouse_levels_$count"),
                                    )
                                }
                            }

                            RackBayCountSelector(
                                label = "طول هر قفسه (تعداد جایگاه):",
                                bayCount = defaultBays,
                                onBayCountChange = { defaultBays = it },
                                testTagPrefix = "warehouse",
                            )

                            val totalSlots = ShelfPositionFormatter.totalSlots(defaultLevels, defaultBays)
                            Text(
                                text = "💡 هر قفسه ${defaultLevels.toPersianNumber()} طبقه × ${defaultBays.toPersianNumber()} جایگاه × ۲ سمت (راست و چپ) = ${totalSlots.toPersianNumber()} جایگاه پالت دارد.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(name, hasRacks, defaultLevels, defaultBays) { err ->
                        if (err != null) {
                            errorMessage = err
                        } else {
                            onDismiss()
                        }
                    }
                },
                modifier = Modifier.testTag("dialog_confirm_button"),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dialog_cancel_button"),
            ) {
                Text("انصراف")
            }
        },
    )
}

@Composable
fun RowFormDialog(
    title: String,
    initialName: String = "",
    initialLevelCount: Int = 0,
    initialBayCount: Int = 0,
    defaultRackLevels: Int = 4,
    defaultRackBayCount: Int = 7,
    confirmLabel: String = "ذخیره",
    onDismiss: () -> Unit,
    onConfirm: (name: String, levelCount: Int, bayCount: Int, onResult: (String?) -> Unit) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var isRacked by remember { mutableStateOf(initialLevelCount > 0) }
    var levelCount by remember {
        mutableIntStateOf(
            if (initialLevelCount > 0) initialLevelCount.coerceIn(2, 6)
            else defaultRackLevels.coerceIn(2, 6),
        )
    }
    var bayCount by remember {
        mutableIntStateOf(
            if (initialBayCount > 0) initialBayCount.coerceIn(1, 30)
            else defaultRackBayCount.coerceIn(1, 30),
        )
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text(if (isRacked) "نام یا شماره قفسه" else "نام یا شماره ردیف") },
                    placeholder = { Text(if (isRacked) "مثلاً: قفسه ۱ یا راهرو A" else "مثلاً: ردیف ۱ یا ردیف A") },
                    singleLine = true,
                    isError = errorMessage != null,
                    supportingText = errorMessage?.let { msg ->
                        { Text(text = msg, color = MaterialTheme.colorScheme.error) }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_name_input"),
                )

                Text(
                    text = "ساختار این بخش:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )

                StructureOptionCard(
                    title = "🗂️ ردیف ساده (زمینی)",
                    subtitle = "پالت‌ها بدون طبقه‌بندی در کنار هم چیده می‌شوند",
                    selected = !isRacked,
                    onClick = { isRacked = false },
                    modifier = Modifier.testTag("row_mode_standard"),
                )

                StructureOptionCard(
                    title = "🏗️ قفسه طبقاتی (چپ و راست)",
                    subtitle = "دارای طبقات عمودی و جایگاه‌های مشخص در طول قفسه (سمت راست و چپ)",
                    selected = isRacked,
                    onClick = { isRacked = true },
                    modifier = Modifier.testTag("row_mode_racked"),
                )

                if (isRacked) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "تعداد طبقات این قفسه:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                listOf(2, 3, 4, 5, 6).forEach { count ->
                                    FilterChip(
                                        selected = levelCount == count,
                                        onClick = { levelCount = count },
                                        label = {
                                            Text(
                                                text = "${count.toPersianNumber()} طبقه",
                                                fontWeight = if (levelCount == count) FontWeight.Bold else FontWeight.Medium,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        ),
                                        modifier = Modifier.testTag("row_levels_$count"),
                                    )
                                }
                            }

                            RackBayCountSelector(
                                label = "طول این قفسه (تعداد جایگاه):",
                                bayCount = bayCount,
                                onBayCountChange = { bayCount = it },
                                testTagPrefix = "row",
                            )

                            val totalSlots = ShelfPositionFormatter.totalSlots(levelCount, bayCount)
                            Text(
                                text = "ظرفیت قفسه: ${totalSlots.toPersianNumber()} جایگاه (${levelCount.toPersianNumber()} طبقه × ${bayCount.toPersianNumber()} جایگاه × ۲ سمت راست و چپ)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val resolvedLevels = if (isRacked) levelCount else 0
                    val resolvedBays = if (isRacked) bayCount else 0
                    onConfirm(name, resolvedLevels, resolvedBays) { err ->
                        if (err != null) {
                            errorMessage = err
                        } else {
                            onDismiss()
                        }
                    }
                },
                modifier = Modifier.testTag("dialog_confirm_button"),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dialog_cancel_button"),
            ) {
                Text("انصراف")
            }
        },
    )
}

@Composable
private fun StructureOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Filled.Layers,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Interactive visual industrial rack elevation supporting explicit Levels × Bays × 2 Sides (Right & Left).
 * Includes two interactive views:
 * 1) Full Rack Length Matrix (Levels × Bays) with quick Right/Left face toggle.
 * 2) Cross-Section Left vs Right comparison bay-by-bay (Bay 1..N selector).
 */
@Composable
fun InteractiveRackElevationView(
    levelCount: Int,
    bayCount: Int = 7,
    pallets: List<PalletSummary>,
    onOpenPallet: (Long) -> Unit,
    onQuickCameraPallet: (Long) -> Unit,
    onAddPalletAtSlot: (level: Int, sideCode: String, position: Int) -> Unit,
    onMovePallet: (PalletSummary) -> Unit,
    onEditPallet: (PalletSummary) -> Unit,
    onDeletePallet: (PalletSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeLevels = levelCount.coerceIn(1, 6)
    val safeBays = (if (bayCount > 0) bayCount else 7).coerceIn(1, 30)
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val steelPostColor = if (isDark) Color(0xFF475569) else Color(0xFF334155)
    val steelPostHighlight = if (isDark) Color(0xFF64748B) else Color(0xFF475569)
    val beamGradient = listOf(Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFD97706))

    // 0 = Full Rack Matrix (Levels x Bays, flip Right/Left), 1 = Bay Cross-Section (Right vs Left per Bay)
    var rackSubMode by rememberSaveable(safeLevels, safeBays) { mutableIntStateOf(0) }
    var selectedSideCode by rememberSaveable(safeLevels, safeBays) { mutableStateOf(ShelfSide.RIGHT.code) }
    var selectedBay by rememberSaveable(safeLevels, safeBays) { mutableIntStateOf(1) }
    val activeSide = ShelfSide.fromCode(selectedSideCode).let {
        if (it == ShelfSide.NONE) ShelfSide.RIGHT else it
    }
    val activeBay = selectedBay.coerceIn(1, safeBays)

    val assignedPallets = remember(pallets, safeLevels, safeBays) {
        pallets.filter {
            it.shelfLevel in 1..safeLevels &&
                ShelfSide.fromCode(it.shelfSide) != ShelfSide.NONE &&
                it.shelfPosition in 1..safeBays
        }
    }
    val unassignedPallets = remember(pallets, safeLevels, safeBays) {
        pallets.filter {
            it.shelfLevel !in 1..safeLevels ||
                ShelfSide.fromCode(it.shelfSide) == ShelfSide.NONE ||
                it.shelfPosition !in 1..safeBays
        }
    }

    val slotsMap = remember(assignedPallets) {
        assignedPallets.groupBy {
            RackSlotKey(
                level = it.shelfLevel,
                side = ShelfSide.fromCode(it.shelfSide),
                position = it.shelfPosition,
            )
        }
    }
    val totalSlots = safeLevels * safeBays * 2
    val slotsPerSide = safeLevels * safeBays
    val occupiedSlots = remember(slotsMap) { slotsMap.keys.size }
    val rightOccupiedCount = remember(slotsMap) { slotsMap.keys.count { it.side == ShelfSide.RIGHT } }
    val leftOccupiedCount = remember(slotsMap) { slotsMap.keys.count { it.side == ShelfSide.LEFT } }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Rack Summary Header Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🏗️ قفسه ${safeLevels.toPersianNumber()} طبقه × ${safeBays.toPersianNumber()} جایگاه (چپ و راست)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "روی هر جایگاه خالی بزنید تا پالت دقیقاً در همان طبقه، جایگاه و سمت ثبت شود",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = "${occupiedSlots.toPersianNumber()} از ${totalSlots.toPersianNumber()} پر",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }

        // Sub-view switcher: Full Length Matrix (Levels × Bays) vs Left-Right Bay Cross-Section
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = rackSubMode == 0,
                onClick = { rackSubMode = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("rack_submode_matrix"),
            ) {
                Text(
                    text = "📐 طول قفسه (${safeLevels.toPersianNumber()}×${safeBays.toPersianNumber()})",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            SegmentedButton(
                selected = rackSubMode == 1,
                onClick = { rackSubMode = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("rack_submode_cross_section"),
            ) {
                Text(
                    text = "🔀 مقطع چپ و راست",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (rackSubMode == 0) {
            // Side switcher (Right Face vs Left Face of the rack)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ShelfSideOptionTile(
                    title = "➡️ سمت راست (${rightOccupiedCount.toPersianNumber()}/${slotsPerSide.toPersianNumber()})",
                    selected = activeSide == ShelfSide.RIGHT,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    selectedContainer = MaterialTheme.colorScheme.secondaryContainer,
                    selectedContent = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = { selectedSideCode = ShelfSide.RIGHT.code },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rack_face_right_tab"),
                )
                ShelfSideOptionTile(
                    title = "⬅️ سمت چپ (${leftOccupiedCount.toPersianNumber()}/${slotsPerSide.toPersianNumber()})",
                    selected = activeSide == ShelfSide.LEFT,
                    accentColor = MaterialTheme.colorScheme.primary,
                    selectedContainer = MaterialTheme.colorScheme.primaryContainer,
                    selectedContent = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = { selectedSideCode = ShelfSide.LEFT.code },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rack_face_left_tab"),
                )
            }

            // Full Length Horizontally Scrollable Steel Rack Elevation (safeLevels × safeBays)
            val matrixScrollState = rememberScrollState()
            val bayColumnWidth = 128.dp
            val uprightWidth = 5.dp

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rack_elevation_container"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, steelPostColor.copy(alpha = 0.55f)),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Matrix Banner Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(steelPostColor)
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (activeSide == ShelfSide.RIGHT) {
                                "➡️ نمای روبه‌روی سمت راست (${safeBays.toPersianNumber()} جایگاه)"
                            } else {
                                "⬅️ نمای روبه‌روی سمت چپ (${safeBays.toPersianNumber()} جایگاه)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (activeSide == ShelfSide.RIGHT) Color(0xFFFDE68A) else Color(0xFFBAE6FD),
                        )
                        Text(
                            text = "← اسکرول افقی →",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = Color(0xFFCBD5E1),
                        )
                    }

                    // Scrollable Bay Grid with sticky-feel Floor Labels on the start side
                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Start Fixed Floor Label Column
                        Column(
                            modifier = Modifier
                                .width(44.dp)
                                .background(steelPostColor.copy(alpha = 0.92f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "طبقه",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = Color.White,
                                )
                            }
                        }

                        // Header bar + matrix body scrolled together horizontally
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(matrixScrollState),
                        ) {
                            // Bay Column Numbers Header Row (جایگاه ۱ .. جایگاه N)
                            Row(
                                modifier = Modifier
                                    .height(34.dp)
                                    .background(steelPostHighlight.copy(alpha = 0.9f)),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(uprightWidth)
                                        .fillMaxHeight()
                                        .background(steelPostColor),
                                )
                                for (bay in 1..safeBays) {
                                    val bayOccupiedOnSide = (1..safeLevels).count { lvl ->
                                        !slotsMap[RackSlotKey(lvl, activeSide, bay)].isNullOrEmpty()
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(bayColumnWidth)
                                            .fillMaxHeight(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "جایگاه ${bay.toPersianNumber()} (${bayOccupiedOnSide.toPersianNumber()}/${safeLevels.toPersianNumber()})",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(uprightWidth)
                                            .fillMaxHeight()
                                            .background(steelPostColor),
                                    )
                                }
                            }
                        }
                    }

                    // Floors from Top (safeLevels) down to Bottom (1)
                    for (level in safeLevels downTo 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.Top,
                        ) {
                            // Fixed Floor Badge Column
                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .fillMaxHeight()
                                    .background(steelPostColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = steelPostColor,
                                    border = BorderStroke(1.5.dp, Color(0xFFF59E0B)),
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "ط${level.toPersianNumber()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            color = Color(0xFFFDE68A),
                                        )
                                    }
                                }
                            }

                            // Synchronized horizontal bay row for this floor
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .horizontalScroll(matrixScrollState)
                                    .height(IntrinsicSize.Min),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(uprightWidth)
                                        .fillMaxHeight()
                                        .background(steelPostColor),
                                )
                                for (bay in 1..safeBays) {
                                    val cellPallets = slotsMap[RackSlotKey(level, activeSide, bay)].orEmpty()
                                    RackBaySlotColumn(
                                        level = level,
                                        side = activeSide,
                                        position = bay,
                                        pallets = cellPallets,
                                        compact = true,
                                        onOpenPallet = onOpenPallet,
                                        onQuickCameraPallet = onQuickCameraPallet,
                                        onAddHere = { onAddPalletAtSlot(level, activeSide.code, bay) },
                                        onMovePallet = onMovePallet,
                                        onEditPallet = onEditPallet,
                                        onDeletePallet = onDeletePallet,
                                        modifier = Modifier
                                            .width(bayColumnWidth)
                                            .padding(horizontal = 5.dp, vertical = 6.dp),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(uprightWidth)
                                            .fillMaxHeight()
                                            .background(steelPostColor),
                                    )
                                }
                            }
                        }

                        // Amber-Orange Horizontal Industrial Steel Beam beneath each level
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .background(Brush.horizontalGradient(beamGradient)),
                        )
                    }

                    // Ground Floor Base Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "⬇️ کف سالن • طبقه ۱ پایین‌ترین تا طبقه ${safeLevels.toPersianNumber()} بالاترین • ${safeBays.toPersianNumber()} جایگاه در طول",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            // Sub-mode 1: Bay-by-Bay Cross-Section (Right | Floor | Left)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (bay in 1..safeBays) {
                        val bayUsed = (1..safeLevels).sumOf { lvl ->
                            val r = if (!slotsMap[RackSlotKey(lvl, ShelfSide.RIGHT, bay)].isNullOrEmpty()) 1 else 0
                            val l = if (!slotsMap[RackSlotKey(lvl, ShelfSide.LEFT, bay)].isNullOrEmpty()) 1 else 0
                            r + l
                        }
                        val bayCap = safeLevels * 2
                        val isSelected = activeBay == bay
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedBay = bay },
                            label = {
                                Text(
                                    text = "جایگاه ${bay.toPersianNumber()} (${bayUsed.toPersianNumber()}/${bayCap.toPersianNumber()})",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ),
                            modifier = Modifier.testTag("rack_cross_bay_$bay"),
                        )
                    }
                }

                // Cross-Section Steel Rack Frame for activeBay
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rack_elevation_container"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, steelPostColor.copy(alpha = 0.5f)),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Top Steel Header: RIGHT | BAY | LEFT (RTL order: first = Right, last = Left)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(steelPostColor)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "➡️ سمت راست",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFDE68A),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0x33FFFFFF),
                            ) {
                                Text(
                                    text = "جایگاه ${activeBay.toPersianNumber()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                            Text(
                                text = "⬅️ سمت چپ",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFBAE6FD),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        // Floors from Top (safeLevels) down to Bottom (1)
                        for (level in safeLevels downTo 1) {
                            val rightPallets = slotsMap[RackSlotKey(level, ShelfSide.RIGHT, activeBay)].orEmpty()
                            val leftPallets = slotsMap[RackSlotKey(level, ShelfSide.LEFT, activeBay)].orEmpty()

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                                verticalAlignment = Alignment.Top,
                            ) {
                                // Outer Right Steel Upright
                                Box(
                                    modifier = Modifier
                                        .width(7.dp)
                                        .fillMaxHeight()
                                        .background(steelPostColor),
                                )

                                // Right Bay Slot (First in RTL -> physically on Right)
                                RackBaySlotColumn(
                                    level = level,
                                    side = ShelfSide.RIGHT,
                                    position = activeBay,
                                    pallets = rightPallets,
                                    compact = false,
                                    onOpenPallet = onOpenPallet,
                                    onQuickCameraPallet = onQuickCameraPallet,
                                    onAddHere = { onAddPalletAtSlot(level, ShelfSide.RIGHT.code, activeBay) },
                                    onMovePallet = onMovePallet,
                                    onEditPallet = onEditPallet,
                                    onDeletePallet = onDeletePallet,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp, vertical = 8.dp),
                                )

                                // Center Steel Upright + Floor Number Badge
                                Box(
                                    modifier = Modifier
                                        .width(34.dp)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(5.dp)
                                            .fillMaxHeight()
                                            .background(steelPostHighlight.copy(alpha = 0.6f)),
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = steelPostColor,
                                        border = BorderStroke(1.5.dp, Color(0xFFF59E0B)),
                                        modifier = Modifier.size(30.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "ط${level.toPersianNumber()}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                color = Color(0xFFFDE68A),
                                            )
                                        }
                                    }
                                }

                                // Left Bay Slot (Second in RTL -> physically on Left)
                                RackBaySlotColumn(
                                    level = level,
                                    side = ShelfSide.LEFT,
                                    position = activeBay,
                                    pallets = leftPallets,
                                    compact = false,
                                    onOpenPallet = onOpenPallet,
                                    onQuickCameraPallet = onQuickCameraPallet,
                                    onAddHere = { onAddPalletAtSlot(level, ShelfSide.LEFT.code, activeBay) },
                                    onMovePallet = onMovePallet,
                                    onEditPallet = onEditPallet,
                                    onDeletePallet = onDeletePallet,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp, vertical = 8.dp),
                                )

                                // Outer Left Steel Upright
                                Box(
                                    modifier = Modifier
                                        .width(7.dp)
                                        .fillMaxHeight()
                                        .background(steelPostColor),
                                )
                            }

                            // Amber-Orange Horizontal Industrial Steel Beam beneath each level
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .background(Brush.horizontalGradient(beamGradient)),
                            )
                        }

                        // Ground Floor Base Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "⬇️ کف سالن • مقطع جایگاه ${activeBay.toPersianNumber()} از ${safeBays.toPersianNumber()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Unassigned / Legacy Pallets Section (missing floor, side, or bay number)
        if (unassignedPallets.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "⚠️ پالت‌های بدون جایگاه دقیق (${unassignedPallets.size.toPersianNumber()})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "برای قرار دادن این پالت‌ها در طبقه و شماره جایگاه دقیق قفسه، گزینه ویرایش یا جابجایی را بزنید.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    unassignedPallets.forEach { pallet ->
                        RackPalletSlotCard(
                            pallet = pallet,
                            side = ShelfSide.fromCode(pallet.shelfSide),
                            compact = false,
                            onClick = { onOpenPallet(pallet.id) },
                            onQuickCamera = { onQuickCameraPallet(pallet.id) },
                            onMove = { onMovePallet(pallet) },
                            onEdit = { onEditPallet(pallet) },
                            onDelete = { onDeletePallet(pallet) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RackBaySlotColumn(
    level: Int,
    side: ShelfSide,
    position: Int,
    pallets: List<PalletSummary>,
    compact: Boolean,
    onOpenPallet: (Long) -> Unit,
    onQuickCameraPallet: (Long) -> Unit,
    onAddHere: () -> Unit,
    onMovePallet: (PalletSummary) -> Unit,
    onEditPallet: (PalletSummary) -> Unit,
    onDeletePallet: (PalletSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (pallets.isEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (compact) 76.dp else 86.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onAddHere)
                    .minimumInteractiveComponentSize()
                    .testTag("rack_empty_slot_${level}_${side.code.lowercase()}_$position"),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = if (compact) 8.dp else 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.size(if (compact) 26.dp else 30.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "افزودن پالت در طبقه $level جایگاه $position ${side.persianLabel}",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(if (compact) 15.dp else 18.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (compact) "خالی" else "جایگاه خالی",
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = if (compact) 11.sp else 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                    Text(
                        text = "ط${level.toPersianNumber()}-ج${position.toPersianNumber()} • ${side.shortLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = if (compact) 9.5.sp else 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        maxLines = 1,
                    )
                }
            }
        } else {
            pallets.forEach { pallet ->
                RackPalletSlotCard(
                    pallet = pallet,
                    side = side,
                    compact = compact,
                    onClick = { onOpenPallet(pallet.id) },
                    onQuickCamera = { onQuickCameraPallet(pallet.id) },
                    onMove = { onMovePallet(pallet) },
                    onEdit = { onEditPallet(pallet) },
                    onDelete = { onDeletePallet(pallet) },
                )
            }
            // Subtle button to allow adding an extra pallet to the same shelf slot if needed
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .clickable(onClick = onAddHere)
                    .testTag("rack_add_extra_${level}_${side.code.lowercase()}_$position"),
                shape = RoundedCornerShape(9.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "افزودن پالت دیگر در همین جایگاه",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp),
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = if (compact) "پالت دیگر" else "پالت دیگر در این جایگاه",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun RackPalletSlotCard(
    pallet: PalletSummary,
    side: ShelfSide,
    compact: Boolean,
    onClick: () -> Unit,
    onQuickCamera: () -> Unit,
    onMove: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val displayedCartons = maxOf(pallet.cartonCount, pallet.registeredCartonCount)
    val displayedItems = maxOf(pallet.itemCount, pallet.cartonsTotalItems)
    val accentBorder = when (side) {
        ShelfSide.RIGHT -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
        ShelfSide.LEFT -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        ShelfSide.NONE -> MaterialTheme.colorScheme.outlineVariant
    }
    val cardBg = when (side) {
        ShelfSide.RIGHT -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.36f)
        ShelfSide.LEFT -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f)
        ShelfSide.NONE -> MaterialTheme.colorScheme.surface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("rack_pallet_card_${pallet.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.2.dp, accentBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (compact) 6.dp else 8.dp, end = 2.dp, top = 5.dp, bottom = 5.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "📦 ${pallet.name}",
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = if (compact) 11.5.sp else 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                OverflowActionMenu(
                    onEdit = onEdit,
                    onDelete = onDelete,
                    onMove = onMove,
                    moveLabel = "جابجایی طبقه / جایگاه",
                    testTagPrefix = "rack_pallet_${pallet.id}",
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (compact) {
                            "🗃️${displayedCartons.toPersianNumber()} • 🔢${displayedItems.toPersianNumber()}"
                        } else {
                            "🗃️ ${displayedCartons.toPersianNumber()} کارتن  •  🔢 ${displayedItems.toPersianNumber()}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "📸 ${pallet.totalPhotoCount.toPersianNumber()} تیکت",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                    )
                }

                IconButton(
                    onClick = onQuickCamera,
                    modifier = Modifier
                        .size(30.dp)
                        .testTag("rack_pallet_camera_${pallet.id}"),
                ) {
                    Icon(
                        imageVector = IconsaxVectors.Camera,
                        contentDescription = "عکاسی سریع از ${pallet.name}",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
