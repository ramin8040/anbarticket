package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.ManageSearch
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.ManageSearch
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Warehouse
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.CartonEntity
import com.example.data.local.PalletOptionItem
import com.example.data.local.RowReportItem
import com.example.data.local.ShelfPositionFormatter
import com.example.data.local.ShelfSide
import com.example.data.local.TicketDetailItem
import com.example.data.local.TicketPhotoEntity
import com.example.data.local.WarehouseSummary
import com.example.ui.icons.IconsaxVectors
import com.example.util.PersianUtils
import com.example.util.PersianUtils.toPersianNumber

@Composable
fun ThemeToggleButton(
    isDarkTheme: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.padding(horizontal = 2.dp),
    ) {
        IconButton(
            onClick = onToggle,
            modifier = Modifier
                .size(40.dp)
                .minimumInteractiveComponentSize()
                .testTag("theme_toggle_button"),
        ) {
            Icon(
                imageVector = if (isDarkTheme) IconsaxVectors.Sun1 else IconsaxVectors.Moon,
                contentDescription = if (isDarkTheme) "☀️ تغییر به حالت روشن" else "🌙 تغییر به حالت تیره",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun HierarchyBreadcrumb(
    segments: List<String>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        segments.forEachIndexed { index, label ->
            val isLast = index == segments.lastIndex
            val emojiPrefix = when (index) {
                0 -> "🏭 "
                1 -> "🗂️ "
                2 -> "📦 "
                else -> "🗃️ "
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isLast) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                border = if (isLast) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                } else {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                },
            ) {
                Text(
                    text = "$emojiPrefix$label",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isLast) FontWeight.Bold else FontWeight.Medium,
                    color = if (isLast) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                )
            }
            if (!isLast) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun FolderPathBanner(
    folderPath: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = IconsaxVectors.FolderOpen,
                        contentDescription = "مسیر پوشه روی حافظه",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "📁 مسیر پوشه واقعی در حافظه گوشی",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(2.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = folderPath,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
fun SearchBarField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = "🔍 $placeholder",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = IconsaxVectors.SearchStatus,
                contentDescription = "جست‌وجو",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp),
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
    )
}

@Composable
fun StatBadge(
    label: String,
    value: Int,
    icon: ImageVector,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = "${value.toPersianNumber()} $label",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun OverflowActionMenu(
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    testTagPrefix: String,
    onMove: (() -> Unit)? = null,
    moveLabel: String = "جابجایی",
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("${testTagPrefix}_menu_button"),
        ) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = "گزینه‌های بیشتر",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
        if (onMove != null) {
                DropdownMenuItem(
                    text = { Text("🔄 $moveLabel") },
                    leadingIcon = {
                        Icon(
                            imageVector = IconsaxVectors.ArrowSwapHorizontal,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(19.dp),
                        )
                    },
                    onClick = {
                        expanded = false
                        onMove()
                    },
                    modifier = Modifier.testTag("${testTagPrefix}_move_item"),
                )
            }
            DropdownMenuItem(
                text = { Text("✏️ ویرایش") },
                leadingIcon = {
                    Icon(
                        imageVector = IconsaxVectors.Edit2,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                },
                onClick = {
                    expanded = false
                    onEdit()
                },
                modifier = Modifier.testTag("${testTagPrefix}_edit_item"),
            )
            DropdownMenuItem(
                text = {
                    Text(
                        text = "🗑️ حذف",
                        color = MaterialTheme.colorScheme.error,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = IconsaxVectors.Trash,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(19.dp),
                    )
                },
                onClick = {
                    expanded = false
                    onDelete()
                },
                modifier = Modifier.testTag("${testTagPrefix}_delete_item"),
            )
        }
    }
}

@Composable
fun CountStepperField(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier,
) {
    var textValue by remember(value) { mutableStateOf(if (value == 0) "" else value.toPersianNumber()) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalIconButton(
                onClick = {
                    val next = (value - 1).coerceAtLeast(0)
                    onValueChange(next)
                    textValue = if (next == 0) "" else next.toPersianNumber()
                },
                enabled = value > 0,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTagPrefix}_decrement"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = "کاهش $label",
                )
            }

            OutlinedTextField(
                value = textValue,
                onValueChange = { raw ->
                    val englishDigits = PersianUtils.toEnglishDigits(raw).filter { it.isDigit() }
                    val parsed = englishDigits.take(7).toIntOrNull() ?: 0
                    textValue = if (englishDigits.isEmpty()) "" else PersianUtils.toPersianDigits(englishDigits.take(7))
                    onValueChange(parsed)
                },
                placeholder = {
                    Text(
                        text = "۰",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.Center),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_input"),
            )

            FilledTonalIconButton(
                onClick = {
                    val next = value + 1
                    onValueChange(next)
                    textValue = next.toPersianNumber()
                },
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTagPrefix}_increment"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "افزایش $label",
                )
            }
        }
    }
}

@Composable
fun NameInputDialog(
    title: String,
    label: String,
    placeholder: String,
    initialValue: String = "",
    confirmLabel: String = "ذخیره",
    onDismiss: () -> Unit,
    onConfirm: (String, (String?) -> Unit) -> Unit,
) {
    var name by remember { mutableStateOf(initialValue) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text(label) },
                    placeholder = { Text(placeholder) },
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
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(name) { err ->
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
fun PalletFormDialog(
    title: String,
    initialName: String = "",
    initialCartonCount: Int = 0,
    initialItemCount: Int = 0,
    rowLevelCount: Int = 0,
    rowBayCount: Int = 0,
    initialShelfLevel: Int = 0,
    initialShelfSide: String = "",
    initialShelfPosition: Int = 0,
    confirmLabel: String = "ذخیره",
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        cartonCount: Int,
        itemCount: Int,
        shelfLevel: Int,
        shelfSide: String,
        shelfPosition: Int,
        onResult: (String?) -> Unit,
    ) -> Unit,
) {
    val effectiveBays = if (rowLevelCount > 0) (if (rowBayCount > 0) rowBayCount else 7).coerceIn(1, 30) else 0
    var name by remember { mutableStateOf(initialName) }
    var cartonCount by remember { mutableStateOf(initialCartonCount) }
    var itemCount by remember { mutableStateOf(initialItemCount) }
    var shelfLevel by remember {
        mutableStateOf(
            if (rowLevelCount > 0) {
                if (initialShelfLevel in 1..rowLevelCount) initialShelfLevel else 1
            } else {
                0
            },
        )
    }
    var shelfSide by remember {
        mutableStateOf(
            if (rowLevelCount > 0) {
                ShelfSide.fromCode(initialShelfSide).takeIf { it != ShelfSide.NONE }?.code
                    ?: ShelfSide.RIGHT.code
            } else {
                ""
            },
        )
    }
    var shelfPosition by remember {
        mutableStateOf(
            if (effectiveBays > 0) {
                if (initialShelfPosition in 1..effectiveBays) initialShelfPosition else 1
            } else {
                0
            },
        )
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text("نام یا شماره پالت") },
                    placeholder = { Text("مثلاً: پالت ۰۱") },
                    singleLine = true,
                    isError = errorMessage != null,
                    supportingText = errorMessage?.let { msg ->
                        { Text(text = msg, color = MaterialTheme.colorScheme.error) }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pallet_name_input"),
                )

                if (rowLevelCount > 0) {
                    ShelfPositionPickerSection(
                        levelCount = rowLevelCount,
                        selectedLevel = shelfLevel,
                        selectedSide = shelfSide,
                        onLevelChange = { shelfLevel = it },
                        onSideChange = { shelfSide = it },
                        bayCount = effectiveBays,
                        selectedPosition = shelfPosition,
                        onPositionChange = { shelfPosition = it },
                        testTagPrefix = "pallet_form_shelf",
                    )
                }

                CountStepperField(
                    label = "تعداد کارتن",
                    value = cartonCount,
                    onValueChange = { cartonCount = it },
                    testTagPrefix = "pallet_carton_count",
                )

                CountStepperField(
                    label = "تعداد اقلام شمارش‌شده",
                    value = itemCount,
                    onValueChange = { itemCount = it },
                    testTagPrefix = "pallet_item_count",
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val outLevel = if (rowLevelCount > 0) shelfLevel else 0
                    val outSide = if (rowLevelCount > 0 && outLevel > 0) shelfSide else ""
                    val outPos = if (rowLevelCount > 0 && outLevel > 0 && effectiveBays > 0) shelfPosition else 0
                    onConfirm(name, cartonCount, itemCount, outLevel, outSide, outPos) { err ->
                        if (err != null) {
                            errorMessage = err
                        } else {
                            onDismiss()
                        }
                    }
                },
                modifier = Modifier.testTag("pallet_dialog_confirm"),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("pallet_dialog_cancel"),
            ) {
                Text("انصراف")
            }
        },
    )
}

@Composable
fun CartonFormDialog(
    title: String,
    initialName: String = "",
    initialItemCount: Int = 0,
    confirmLabel: String = "ذخیره",
    onDismiss: () -> Unit,
    onConfirm: (name: String, itemCount: Int, onResult: (String?) -> Unit) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var itemCount by remember { mutableStateOf(initialItemCount) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text("نام یا شماره کارتن") },
                    placeholder = { Text("مثلاً: کارتن ۱") },
                    singleLine = true,
                    isError = errorMessage != null,
                    supportingText = errorMessage?.let { msg ->
                        { Text(text = msg, color = MaterialTheme.colorScheme.error) }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("carton_name_input"),
                )

                CountStepperField(
                    label = "تعداد اقلام شمارش‌شده در کارتن",
                    value = itemCount,
                    onValueChange = { itemCount = it },
                    testTagPrefix = "carton_item_count",
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(name, itemCount) { err ->
                        if (err != null) {
                            errorMessage = err
                        } else {
                            onDismiss()
                        }
                    }
                },
                modifier = Modifier.testTag("carton_dialog_confirm"),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("carton_dialog_cancel"),
            ) {
                Text("انصراف")
            }
        },
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.error,
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier.testTag("confirm_delete_button"),
            ) {
                Text("حذف شود")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_delete_button"),
            ) {
                Text("انصراف")
            }
        },
    )
}

@Composable
fun EmptyStatePanel(
    title: String,
    description: String,
    icon: ImageVector? = null,
    illustrationResId: Int? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    actionTestTag: String = "empty_state_action",
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (illustrationResId != null) {
                Image(
                    painter = painterResource(id = illustrationResId),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .clip(RoundedCornerShape(14.dp)),
                )
                Spacer(modifier = Modifier.height(18.dp))
            } else if (icon != null) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(64.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onAction,
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag(actionTestTag),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun TicketPhotoTile(
    photo: TicketPhotoEntity,
    onClick: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.84f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("ticket_photo_${photo.id}"),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = photo.mediaUri,
                contentDescription = "عکس تیکت ${photo.jalaliDateTime}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            if (onEdit != null || onDelete != null) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (onEdit != null) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xCC0F172A),
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onEdit)
                                .testTag("tile_edit_ticket_${photo.id}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = IconsaxVectors.Edit2,
                                    contentDescription = "ویرایش تیکت",
                                    tint = Color(0xFFFDE68A),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                    if (onDelete != null) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xCC7F1D1D),
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onDelete)
                                .testTag("tile_delete_ticket_${photo.id}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = IconsaxVectors.Trash,
                                    contentDescription = "حذف تیکت",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xE60F172A)),
                        ),
                    )
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (photo.note.isNotBlank()) {
                        Text(
                            text = "🏷️ ${photo.note}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFDE68A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = IconsaxVectors.Camera,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = photo.jalaliDateTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

enum class TopLevelTab(val label: String, val emoji: String, val testTag: String) {
    WAREHOUSES("انبارها", "🏭", "nav_tab_warehouses"),
    GALLERY("گالری", "🖼️", "nav_tab_gallery"),
    MAP("نقشه سوله", "🗺️", "nav_tab_map"),
    SEARCH("جست‌وجو", "🔍", "nav_tab_search"),
    REPORTS("گزارش‌گیری", "📊", "nav_tab_reports"),
}

@Composable
fun AppBottomNavigationBar(
    selectedTab: TopLevelTab,
    onSelectTab: (TopLevelTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = remember { TopLevelTab.entries }
    val selectedIndex = selectedTab.ordinal
    val layoutDirection = LocalLayoutDirection.current
    val visualIndex = remember(selectedIndex, layoutDirection, tabs.size) {
        if (layoutDirection == LayoutDirection.Rtl) {
            (tabs.size - 1 - selectedIndex).toFloat()
        } else {
            selectedIndex.toFloat()
        }
    }
    val animatedVisualIndex by animateFloatAsState(
        targetValue = visualIndex,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "bottom_nav_notch_position",
    )

    val colorScheme = MaterialTheme.colorScheme
    val isDarkTheme = colorScheme.background.luminance() < 0.5f

    // Exact app color tokens styled like the floating curved-notch reference bar
    val barFillColor = if (isDarkTheme) colorScheme.surfaceContainer else colorScheme.surface
    val barBorderColor = colorScheme.outlineVariant
    val activeTileColor = if (isDarkTheme) colorScheme.surfaceContainerHigh else colorScheme.secondaryContainer
    val activeTileBorderColor = if (isDarkTheme) {
        colorScheme.primary.copy(alpha = 0.28f)
    } else {
        colorScheme.secondary.copy(alpha = 0.32f)
    }
    val accentColor = if (isDarkTheme) colorScheme.primary else colorScheme.secondary
    val orbHighlightColor = if (isDarkTheme) Color(0xFFFDE68A) else Color(0xFFFBBF24)
    val inactiveTint = colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .height(80.dp),
        ) {
            // Custom curved-notch floating pill background + glowing orb matching reference silhouette
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val barTop = 10.dp.toPx()
                val cornerRadius = 26.dp.toPx().coerceAtMost((height - barTop) * 0.48f)
                val notchHalfWidth = 27.dp.toPx()
                val notchDepth = 12.dp.toPx()
                val tabWidth = width / tabs.size.toFloat()
                val rawCenterX = (animatedVisualIndex + 0.5f) * tabWidth
                val minCenter = cornerRadius + notchHalfWidth * 0.6f
                val maxCenter = (width - cornerRadius - notchHalfWidth * 0.6f).coerceAtLeast(minCenter)
                val cx = rawCenterX.coerceIn(minCenter, maxCenter)

                val notchStart = (cx - notchHalfWidth).coerceAtLeast(cornerRadius)
                val notchEnd = (cx + notchHalfWidth).coerceAtMost(width - cornerRadius)

                val pillPath = Path().apply {
                    moveTo(0f, barTop + cornerRadius)
                    // Top-left corner
                    quadraticTo(0f, barTop, cornerRadius, barTop)
                    // Top edge up to concave dip
                    lineTo(notchStart, barTop)
                    // Smooth downward concave dip into top border
                    cubicTo(
                        cx - notchHalfWidth * 0.46f,
                        barTop,
                        cx - notchHalfWidth * 0.42f,
                        barTop + notchDepth,
                        cx,
                        barTop + notchDepth,
                    )
                    // Smooth upward concave return to top border
                    cubicTo(
                        cx + notchHalfWidth * 0.42f,
                        barTop + notchDepth,
                        cx + notchHalfWidth * 0.46f,
                        barTop,
                        notchEnd,
                        barTop,
                    )
                    // Remaining top edge to top-right corner
                    lineTo(width - cornerRadius, barTop)
                    quadraticTo(width, barTop, width, barTop + cornerRadius)
                    // Right edge & bottom-right corner
                    lineTo(width, height - cornerRadius)
                    quadraticTo(width, height, width - cornerRadius, height)
                    // Bottom edge & bottom-left corner
                    lineTo(cornerRadius, height)
                    quadraticTo(0f, height, 0f, height - cornerRadius)
                    close()
                }

                // Soft ambient shadow beneath floating pill
                drawPath(
                    path = pillPath,
                    color = Color.Black.copy(alpha = if (isDarkTheme) 0.34f else 0.09f),
                    style = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round),
                )

                // Pill body fill
                drawPath(
                    path = pillPath,
                    color = barFillColor,
                )

                // Crisp hairline border
                drawPath(
                    path = pillPath,
                    color = barBorderColor,
                    style = Stroke(
                        width = 1.1.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )

                // Glowing circular indicator orb seated right inside the top concave notch
                val orbCenter = Offset(cx, barTop + notchDepth * 0.08f)
                val orbRadius = 5.6.dp.toPx()
                val glowRadius = orbRadius * 2.6f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = if (isDarkTheme) 0.58f else 0.45f),
                            accentColor.copy(alpha = 0.16f),
                            Color.Transparent,
                        ),
                        center = orbCenter,
                        radius = glowRadius,
                    ),
                    radius = glowRadius,
                    center = orbCenter,
                )

                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(orbHighlightColor, accentColor),
                        startY = orbCenter.y - orbRadius,
                        endY = orbCenter.y + orbRadius,
                    ),
                    radius = orbRadius,
                    center = orbCenter,
                )

                drawCircle(
                    color = Color.White.copy(alpha = if (isDarkTheme) 0.45f else 0.70f),
                    radius = orbRadius - 0.5.dp.toPx(),
                    center = orbCenter,
                    style = Stroke(width = 0.9.dp.toPx()),
                )
            }

            // Tab items row aligned inside the pill body using Iconsax geometric vector icons
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 14.dp, bottom = 6.dp, start = 6.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val iconVector = when (tab) {
                        TopLevelTab.WAREHOUSES -> IconsaxVectors.Warehouse
                        TopLevelTab.GALLERY -> IconsaxVectors.Gallery
                        TopLevelTab.MAP -> IconsaxVectors.Map1
                        TopLevelTab.SEARCH -> IconsaxVectors.SearchStatus
                        TopLevelTab.REPORTS -> IconsaxVectors.ChartSquare
                    }
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) accentColor else inactiveTint,
                        label = "tab_icon_tint_${tab.name}",
                    )
                    val tileBgColor by animateColorAsState(
                        targetValue = if (isSelected) activeTileColor else Color.Transparent,
                        label = "tab_tile_bg_${tab.name}",
                    )
                    val tileBorderColor by animateColorAsState(
                        targetValue = if (isSelected) activeTileBorderColor else Color.Transparent,
                        label = "tab_tile_border_${tab.name}",
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectTab(tab) },
                            )
                            .semantics {
                                role = Role.Tab
                                selected = isSelected
                            }
                            .testTag(tab.testTag),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = tileBgColor,
                            border = if (isSelected) BorderStroke(1.dp, tileBorderColor) else null,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .fillMaxSize(),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = iconVector,
                                    contentDescription = tab.label,
                                    tint = iconTint,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = tab.label,
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = iconTint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoveRowDialog(
    rowName: String,
    currentWarehouseId: Long,
    currentWarehouseName: String,
    warehouses: List<WarehouseSummary>,
    onDismiss: () -> Unit,
    onConfirm: (targetWarehouseId: Long, onResult: (String?) -> Unit) -> Unit,
) {
    val destinationWarehouses = remember(warehouses, currentWarehouseId) {
        warehouses.filter { it.id != currentWarehouseId }
    }
    var selectedWarehouseId by remember(destinationWarehouses) {
        mutableStateOf(destinationWarehouses.firstOrNull()?.id)
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "🔄 انتقال ردیف «$rowName»",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "🏭 انبار فعلی: $currentWarehouseName",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (destinationWarehouses.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "⚠️ هیچ انبار دیگری برای انتقال وجود ندارد. ابتدا از صفحه اصلی یک انبار جدید بسازید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                } else {
                    Text(
                        text = "انبار مقصد را انتخاب کنید (همه پالت‌ها، کارتن‌ها و عکس‌ها نیز منتقل می‌شوند):",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    destinationWarehouses.forEach { wh ->
                        val isSelected = selectedWarehouseId == wh.id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedWarehouseId = wh.id
                                    errorMessage = null
                                }
                                .testTag("move_row_target_warehouse_${wh.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        selectedWarehouseId = wh.id
                                        errorMessage = null
                                    },
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = IconsaxVectors.Warehouse,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(19.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = wh.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "${wh.rowCount.toPersianNumber()} ردیف • ${wh.palletCount.toPersianNumber()} پالت",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val targetId = selectedWarehouseId ?: return@Button
                    onConfirm(targetId) { err ->
                        if (err != null) {
                            errorMessage = err
                        } else {
                            onDismiss()
                        }
                    }
                },
                enabled = selectedWarehouseId != null,
                modifier = Modifier.testTag("confirm_move_row_button"),
            ) {
                Text("انتقال ردیف")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_move_row_button"),
            ) {
                Text("انصراف")
            }
        },
    )
}

@Composable
fun MovePalletDialog(
    palletName: String,
    currentRowId: Long,
    currentWarehouseName: String,
    currentRowName: String,
    allRows: List<RowReportItem>,
    currentShelfLevel: Int = 0,
    currentShelfSide: String = "",
    currentShelfPosition: Int = 0,
    onDismiss: () -> Unit,
    onConfirm: (
        targetRowId: Long,
        targetShelfLevel: Int?,
        targetShelfSide: String?,
        targetShelfPosition: Int?,
        onResult: (String?) -> Unit,
    ) -> Unit,
) {
    val currentRowItem = remember(allRows, currentRowId) {
        allRows.firstOrNull { it.rowId == currentRowId }
    }
    // Include current row if it is a multi-level rack so the user can move between floors/bays/sides in the same rack!
    val destinationRows = remember(allRows, currentRowId, currentRowItem) {
        val others = allRows.filter { it.rowId != currentRowId }
        if (currentRowItem != null && currentRowItem.levelCount > 0) {
            listOf(currentRowItem) + others
        } else {
            others
        }
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedRowId by remember(destinationRows) {
        mutableStateOf(
            destinationRows.firstOrNull { it.rowId == currentRowId }?.rowId
                ?: destinationRows.firstOrNull { it.warehouseName == currentWarehouseName }?.rowId
                ?: destinationRows.firstOrNull()?.rowId,
        )
    }
    val selectedRow = remember(destinationRows, selectedRowId) {
        destinationRows.firstOrNull { it.rowId == selectedRowId }
    }
    val selectedRowBays = remember(selectedRow) {
        if (selectedRow != null && selectedRow.levelCount > 0) {
            (if (selectedRow.bayCount > 0) selectedRow.bayCount else 7).coerceIn(1, 30)
        } else {
            0
        }
    }
    var targetShelfLevel by remember(selectedRowId, selectedRow?.levelCount) {
        val maxLevels = selectedRow?.levelCount ?: 0
        mutableStateOf(
            if (maxLevels > 0) {
                if (currentShelfLevel in 1..maxLevels) currentShelfLevel else 1
            } else {
                0
            },
        )
    }
    var targetShelfSide by remember(selectedRowId, selectedRow?.levelCount) {
        val maxLevels = selectedRow?.levelCount ?: 0
        mutableStateOf(
            if (maxLevels > 0) {
                ShelfSide.fromCode(currentShelfSide).takeIf { it != ShelfSide.NONE }?.code
                    ?: ShelfSide.RIGHT.code
            } else {
                ""
            },
        )
    }
    var targetShelfPosition by remember(selectedRowId, selectedRowBays) {
        mutableStateOf(
            if (selectedRowBays > 0) {
                if (currentShelfPosition in 1..selectedRowBays) currentShelfPosition else 1
            } else {
                0
            },
        )
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val filteredRows = remember(destinationRows, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) destinationRows
        else destinationRows.filter {
            it.rowName.contains(q, ignoreCase = true) ||
                it.warehouseName.contains(q, ignoreCase = true)
        }
    }

    val currentShelfLabel = remember(currentShelfLevel, currentShelfSide, currentShelfPosition) {
        ShelfPositionFormatter.formatFull(currentShelfLevel, currentShelfSide, currentShelfPosition)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "🔄 جابجایی پالت «$palletName»",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = buildString {
                        append("📍 مکان فعلی: $currentWarehouseName ← $currentRowName")
                        if (currentShelfLabel.isNotEmpty()) {
                            append(" ($currentShelfLabel)")
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (destinationRows.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "⚠️ ردیف یا قفسه دیگری برای انتقال این پالت وجود ندارد. ابتدا یک ردیف جدید بسازید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                } else {
                    if (destinationRows.size > 4) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("🔍 جست‌وجوی ردیف، قفسه یا انبار مقصد…") },
                            leadingIcon = { Icon(IconsaxVectors.SearchStatus, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("move_pallet_search_input"),
                        )
                    }

                    Text(
                        text = "ردیف یا قفسه مقصد را انتخاب کنید (کارتن‌ها و عکس‌ها نیز منتقل می‌شوند):",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (filteredRows.isEmpty()) {
                            Text(
                                text = "ردیف یا قفسه‌ای با این عبارت یافت نشد.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp),
                            )
                        } else {
                            filteredRows.forEach { row ->
                                val isSelected = selectedRowId == row.rowId
                                val isSameRack = row.rowId == currentRowId
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            selectedRowId = row.rowId
                                            errorMessage = null
                                        }
                                        .testTag("move_pallet_target_row_${row.rowId}"),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = {
                                                selectedRowId = row.rowId
                                                errorMessage = null
                                            },
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = IconsaxVectors.RowVertical,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isSameRack) "${row.rowName} (همین قفسه)" else row.rowName,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            val rackSuffix = if (row.levelCount > 0) {
                                                val bays = if (row.bayCount > 0) row.bayCount else 7
                                                "  •  🏗️ ${row.levelCount.toPersianNumber()} طبقه × ${bays.toPersianNumber()} جایگاه"
                                            } else {
                                                ""
                                            }
                                            Text(
                                                text = "${row.warehouseName}  •  ${row.palletCount.toPersianNumber()} پالت$rackSuffix",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (selectedRow != null && selectedRow.levelCount > 0) {
                        ShelfPositionPickerSection(
                            levelCount = selectedRow.levelCount,
                            selectedLevel = targetShelfLevel,
                            selectedSide = targetShelfSide,
                            onLevelChange = {
                                targetShelfLevel = it
                                errorMessage = null
                            },
                            onSideChange = {
                                targetShelfSide = it
                                errorMessage = null
                            },
                            bayCount = selectedRowBays,
                            selectedPosition = targetShelfPosition,
                            onPositionChange = {
                                targetShelfPosition = it
                                errorMessage = null
                            },
                            testTagPrefix = "move_pallet_shelf",
                        )
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val targetId = selectedRowId ?: return@Button
                    val isRackedTarget = (selectedRow?.levelCount ?: 0) > 0
                    val outLevel = if (isRackedTarget) targetShelfLevel else 0
                    val outSide = if (isRackedTarget && outLevel > 0) targetShelfSide else ""
                    val outPos = if (isRackedTarget && outLevel > 0 && selectedRowBays > 0) targetShelfPosition else 0
                    onConfirm(targetId, outLevel, outSide, outPos) { err ->
                        if (err != null) {
                            errorMessage = err
                        } else {
                            onDismiss()
                        }
                    }
                },
                enabled = selectedRowId != null,
                modifier = Modifier.testTag("confirm_move_pallet_button"),
            ) {
                Text("انتقال پالت")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_move_pallet_button"),
            ) {
                Text("انصراف")
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTicketDialog(
    ticket: TicketDetailItem,
    palletOptions: List<PalletOptionItem>,
    allCartons: List<CartonEntity>,
    onDismiss: () -> Unit,
    onSave: (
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
) {
    val (initialDate, initialTime) = remember(ticket.jalaliDateTime) {
        PersianUtils.splitJalaliDateTime(ticket.jalaliDateTime)
    }

    var note by remember(ticket.id) { mutableStateOf(ticket.note) }
    var dateText by remember(ticket.id) { mutableStateOf(initialDate) }
    var timeText by remember(ticket.id) { mutableStateOf(initialTime) }

    var selectedPalletId by remember(ticket.id) { mutableStateOf(ticket.palletId) }
    var isCartonMode by remember(ticket.id) { mutableStateOf(ticket.cartonId != null) }
    var selectedCartonId by remember(ticket.id) { mutableStateOf(ticket.cartonId) }

    val availableCartons = remember(allCartons, selectedPalletId) {
        allCartons.filter { it.palletId == selectedPalletId }
    }

    val selectedPalletOption = remember(palletOptions, selectedPalletId) {
        palletOptions.find { it.palletId == selectedPalletId }
    }
    val selectedCartonEntity = remember(availableCartons, selectedCartonId) {
        availableCartons.find { it.id == selectedCartonId }
    }

    var palletCartonCount by remember(selectedPalletId) {
        mutableStateOf(
            if (selectedPalletId == ticket.palletId) ticket.palletCartonCount
            else selectedPalletOption?.cartonCount ?: 0,
        )
    }
    var palletItemCount by remember(selectedPalletId) {
        mutableStateOf(
            if (selectedPalletId == ticket.palletId) ticket.palletItemCount
            else selectedPalletOption?.itemCount ?: 0,
        )
    }
    var cartonItemCount by remember(selectedCartonId) {
        mutableStateOf(
            if (selectedCartonId == ticket.cartonId) (ticket.cartonItemCount ?: 0)
            else selectedCartonEntity?.itemCount ?: 0,
        )
    }

    var palletDropdownExpanded by remember { mutableStateOf(false) }
    var cartonDropdownExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "ویرایش اطلاعات تیکت",
                style = MaterialTheme.typography.titleLarge,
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
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("برچسب یا یادداشت تیکت (اختیاری)") },
                    placeholder = { Text("مثلاً: تیکت شماره ۱۰۴ یا شمارش مجدد") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_ticket_note_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = {
                            dateText = it
                            errorMessage = null
                        },
                        label = { Text("تاریخ شمسی") },
                        placeholder = { Text("۱۴۰۵/۰۹/۰۱") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("edit_ticket_date_input"),
                    )
                    OutlinedTextField(
                        value = timeText,
                        onValueChange = {
                            timeText = it
                            errorMessage = null
                        },
                        label = { Text("ساعت") },
                        placeholder = { Text("۱۴:۳۰") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("edit_ticket_time_input"),
                    )
                }

                // Pallet selector dropdown
                if (palletOptions.isNotEmpty()) {
                    val currentPalletLabel = selectedPalletOption?.let {
                        "${it.warehouseName} > ${it.rowName} > ${it.palletName}"
                    } ?: "${ticket.warehouseName} > ${ticket.rowName} > ${ticket.palletName}"

                    ExposedDropdownMenuBox(
                        expanded = palletDropdownExpanded,
                        onExpandedChange = { palletDropdownExpanded = it },
                    ) {
                        OutlinedTextField(
                            value = currentPalletLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("مکان پالت") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = palletDropdownExpanded)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("edit_ticket_pallet_dropdown"),
                        )
                        ExposedDropdownMenu(
                            expanded = palletDropdownExpanded,
                            onDismissRequest = { palletDropdownExpanded = false },
                        ) {
                            palletOptions.forEach { opt ->
                                DropdownMenuItem(
                                    text = {
                                        Text("${opt.warehouseName} > ${opt.rowName} > ${opt.palletName}")
                                    },
                                    onClick = {
                                        selectedPalletId = opt.palletId
                                        palletDropdownExpanded = false
                                        val cartonsForNew = allCartons.filter { it.palletId == opt.palletId }
                                        if (cartonsForNew.none { it.id == selectedCartonId }) {
                                            selectedCartonId = cartonsForNew.firstOrNull()?.id
                                            if (selectedCartonId == null) isCartonMode = false
                                        }
                                    },
                                )
                            }
                        }
                    }
                }

                // Ticket Type Selector (Pallet vs Carton)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "نوع تیکت",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !isCartonMode,
                            onClick = {
                                isCartonMode = false
                                errorMessage = null
                            },
                            label = { Text("تیکت پالت") },
                            modifier = Modifier.testTag("edit_ticket_type_pallet"),
                        )
                        FilterChip(
                            selected = isCartonMode,
                            enabled = availableCartons.isNotEmpty(),
                            onClick = {
                                isCartonMode = true
                                if (selectedCartonId == null) {
                                    selectedCartonId = availableCartons.firstOrNull()?.id
                                }
                                errorMessage = null
                            },
                            label = {
                                Text(
                                    if (availableCartons.isNotEmpty()) "تیکت کارتن" else "کارتنی ثبت نشده",
                                )
                            },
                            modifier = Modifier.testTag("edit_ticket_type_carton"),
                        )
                    }
                }

                if (isCartonMode && availableCartons.isNotEmpty()) {
                    val currentCartonLabel = selectedCartonEntity?.name ?: availableCartons.first().name
                    ExposedDropdownMenuBox(
                        expanded = cartonDropdownExpanded,
                        onExpandedChange = { cartonDropdownExpanded = it },
                    ) {
                        OutlinedTextField(
                            value = currentCartonLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("کارتن مقصد روی پالت") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = cartonDropdownExpanded)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("edit_ticket_carton_dropdown"),
                        )
                        ExposedDropdownMenu(
                            expanded = cartonDropdownExpanded,
                            onDismissRequest = { cartonDropdownExpanded = false },
                        ) {
                            availableCartons.forEach { carton ->
                                DropdownMenuItem(
                                    text = { Text(carton.name) },
                                    onClick = {
                                        selectedCartonId = carton.id
                                        cartonItemCount = carton.itemCount
                                        cartonDropdownExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    CountStepperField(
                        label = "تعداد اقلام شمارش‌شده کارتن",
                        value = cartonItemCount,
                        onValueChange = { cartonItemCount = it },
                        testTagPrefix = "edit_ticket_carton_items",
                    )
                } else {
                    CountStepperField(
                        label = "تعداد کارتن پالت",
                        value = palletCartonCount,
                        onValueChange = { palletCartonCount = it },
                        testTagPrefix = "edit_ticket_pallet_cartons",
                    )
                    CountStepperField(
                        label = "تعداد اقلام شمارش‌شده پالت",
                        value = palletItemCount,
                        onValueChange = { palletItemCount = it },
                        testTagPrefix = "edit_ticket_pallet_items",
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val targetCartonId = if (isCartonMode) {
                        selectedCartonId ?: availableCartons.firstOrNull()?.id
                    } else {
                        null
                    }
                    onSave(
                        selectedPalletId,
                        targetCartonId,
                        dateText,
                        timeText,
                        note,
                        if (targetCartonId == null) palletCartonCount else null,
                        if (targetCartonId == null) palletItemCount else null,
                        if (targetCartonId != null) cartonItemCount else null,
                    ) { err ->
                        if (err != null) {
                            errorMessage = err
                        } else {
                            onDismiss()
                        }
                    }
                },
                modifier = Modifier.testTag("edit_ticket_confirm_button"),
            ) {
                Text("ذخیره تغییرات")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("edit_ticket_cancel_button"),
            ) {
                Text("انصراف")
            }
        },
    )
}
