package com.example.ui.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.example.data.local.CartonEntity
import com.example.data.local.PalletEntity
import com.example.data.local.RowReportItem
import com.example.data.local.ShelfSide
import com.example.data.local.TicketDetailItem
import com.example.data.local.WarehouseSummary
import com.example.util.PersianUtils
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

enum class MapViewMode(val label: String, val badgeLabel: String) {
    ISOMETRIC("نقشه ایزومتریک (۳D)", "نمای ایزومتریک ۳۰°"),
    TOP_DOWN_2D("نمای از بالا (۲D)", "پلان دو بعدی از بالا"),
}

enum class PalletMapStatus(val label: String) {
    TICKETED("تیکت ثبت‌شده"),
    COUNTED_NO_TICKET("دارای شمارش (بدون تیکت)"),
    EMPTY("خالی / ثبت اولیه"),
}

data class MapPalletNode(
    val id: Long,
    val rowId: Long,
    val rowName: String,
    val warehouseId: Long,
    val warehouseName: String,
    val name: String,
    val effectiveCartonCount: Int,
    val effectiveItemCount: Int,
    val registeredCartonCount: Int,
    val ticketCount: Int,
    val status: PalletMapStatus,
    val stackTiers: Int,
    val rowIndex: Int,
    val slotIndex: Int,
    val shelfLevel: Int = 0,
    val shelfSide: String = "",
    val shelfPosition: Int = 0,
)

data class MapRowNode(
    val id: Long,
    val warehouseId: Long,
    val name: String,
    val rowIndex: Int,
    val pallets: List<MapPalletNode>,
    val totalCartons: Int,
    val totalItems: Int,
    val totalTickets: Int,
    val levelCount: Int = 0,
    val bayCount: Int = 0,
)

data class WarehouseHallMapData(
    val warehouseId: Long,
    val warehouseName: String,
    val rows: List<MapRowNode>,
    val totalPallets: Int,
    val totalCartons: Int,
    val totalItems: Int,
    val totalTickets: Int,
    val maxPalletsInRow: Int,
    val hasRacks: Boolean = false,
    val maxLevels: Int = 0,
)

sealed interface MapSelection {
    data class Pallet(val pallet: MapPalletNode) : MapSelection
    data class Row(val row: MapRowNode) : MapSelection
}

/**
 * Builds structured, naturally sorted map data strictly from registered Room entities.
 */
object WarehouseMapBuilder {

    private val numberTokenRegex = Regex("(\\d+)")

    /**
     * Compares strings with embedded Persian/English numbers in natural numeric order
     * (e.g., "ردیف ۲" comes before "ردیف ۱۰", "پالت ۰۱" before "پالت ۲").
     */
    fun compareNaturalPersian(a: String, b: String): Int {
        val normA = PersianUtils.toEnglishDigits(a.trim())
        val normB = PersianUtils.toEnglishDigits(b.trim())
        val tokensA = tokenize(normA)
        val tokensB = tokenize(normB)
        val count = min(tokensA.size, tokensB.size)
        for (i in 0 until count) {
            val ta = tokensA[i]
            val tb = tokensB[i]
            val na = ta.toLongOrNull()
            val nb = tb.toLongOrNull()
            val cmp = if (na != null && nb != null) {
                na.compareTo(nb)
            } else {
                ta.compareTo(tb, ignoreCase = true)
            }
            if (cmp != 0) return cmp
        }
        return tokensA.size.compareTo(tokensB.size)
    }

    private fun tokenize(input: String): List<String> {
        val result = mutableListOf<String>()
        var lastIndex = 0
        for (match in numberTokenRegex.findAll(input)) {
            if (match.range.first > lastIndex) {
                result.add(input.substring(lastIndex, match.range.first))
            }
            result.add(match.value)
            lastIndex = match.range.last + 1
        }
        if (lastIndex < input.length) {
            result.add(input.substring(lastIndex))
        }
        return result
    }

    fun buildAllWarehousesMapData(
        warehouses: List<WarehouseSummary>,
        rowReportItems: List<RowReportItem>,
        allPallets: List<PalletEntity>,
        allCartons: List<CartonEntity>,
        allTickets: List<TicketDetailItem>,
    ): List<WarehouseHallMapData> {
        val cartonsByPallet = allCartons.groupBy { it.palletId }
        val ticketsByPallet = allTickets.groupBy { it.palletId }
        val palletsByRow = allPallets.groupBy { it.rowId }
        val rowsByWarehouse = rowReportItems.groupBy { it.warehouseId }

        return warehouses.map { warehouse ->
            val sortedRows = rowsByWarehouse[warehouse.id]
                .orEmpty()
                .sortedWith { r1, r2 -> compareNaturalPersian(r1.rowName, r2.rowName) }

            val rowNodes = sortedRows.mapIndexed { rowIdx, rowItem ->
                val sortedPallets = palletsByRow[rowItem.rowId]
                    .orEmpty()
                    .sortedWith { p1, p2 -> compareNaturalPersian(p1.name, p2.name) }

                val palletNodes = sortedPallets.mapIndexed { slotIdx, pallet ->
                    val palletCartons = cartonsByPallet[pallet.id].orEmpty()
                    val registeredCartonCount = palletCartons.size
                    val cartonsItemSum = palletCartons.sumOf { it.itemCount }
                    val effectiveCartons = max(pallet.cartonCount, registeredCartonCount)
                    val effectiveItems = max(pallet.itemCount, cartonsItemSum)
                    val ticketCount = ticketsByPallet[pallet.id]?.size ?: 0

                    val status = when {
                        ticketCount > 0 -> PalletMapStatus.TICKETED
                        effectiveCartons > 0 || effectiveItems > 0 -> PalletMapStatus.COUNTED_NO_TICKET
                        else -> PalletMapStatus.EMPTY
                    }

                    val stackTiers = when {
                        effectiveCartons == 0 && effectiveItems == 0 -> 0
                        effectiveCartons >= 16 || effectiveItems >= 150 -> 3
                        effectiveCartons >= 5 || effectiveItems >= 40 -> 2
                        else -> 1
                    }

                    MapPalletNode(
                        id = pallet.id,
                        rowId = rowItem.rowId,
                        rowName = rowItem.rowName,
                        warehouseId = warehouse.id,
                        warehouseName = warehouse.name,
                        name = pallet.name,
                        effectiveCartonCount = effectiveCartons,
                        effectiveItemCount = effectiveItems,
                        registeredCartonCount = registeredCartonCount,
                        ticketCount = ticketCount,
                        status = status,
                        stackTiers = stackTiers,
                        rowIndex = rowIdx,
                        slotIndex = slotIdx,
                        shelfLevel = pallet.shelfLevel,
                        shelfSide = pallet.shelfSide,
                        shelfPosition = pallet.shelfPosition,
                    )
                }

                MapRowNode(
                    id = rowItem.rowId,
                    warehouseId = warehouse.id,
                    name = rowItem.rowName,
                    rowIndex = rowIdx,
                    pallets = palletNodes,
                    totalCartons = palletNodes.sumOf { it.effectiveCartonCount },
                    totalItems = palletNodes.sumOf { it.effectiveItemCount },
                    totalTickets = palletNodes.sumOf { it.ticketCount },
                    levelCount = rowItem.levelCount,
                    bayCount = rowItem.bayCount,
                )
            }

            val computedMaxLevels = max(
                if (warehouse.hasRacks) warehouse.defaultShelfLevels else 0,
                rowNodes.maxOfOrNull { it.levelCount } ?: 0,
            )

            WarehouseHallMapData(
                warehouseId = warehouse.id,
                warehouseName = warehouse.name,
                rows = rowNodes,
                totalPallets = rowNodes.sumOf { it.pallets.size },
                totalCartons = rowNodes.sumOf { it.totalCartons },
                totalItems = rowNodes.sumOf { it.totalItems },
                totalTickets = rowNodes.sumOf { it.totalTickets },
                maxPalletsInRow = rowNodes.maxOfOrNull { it.pallets.size } ?: 0,
                hasRacks = warehouse.hasRacks || rowNodes.any { it.levelCount > 0 },
                maxLevels = computedMaxLevels,
            )
        }
    }
}

/**
 * Coordinate geometry for both 2D Top-Down and 30° Isometric warehouse projections.
 * World X runs across rows (left-to-right bays separated by forklift aisles).
 * World Y runs along a row's depth (back wall -> front loading dock).
 * World Z runs vertically upward (0 = floor, +Z = pallet/carton stack height & hall walls).
 */
object WarehouseMapGeometry {
    const val PALLET_WIDTH = 1.0f
    const val PALLET_DEPTH = 0.88f
    const val SLOT_GAP_Y = 0.24f
    const val ROW_BAY_WIDTH = 1.34f
    const val AISLE_WIDTH = 0.92f
    const val HALL_MARGIN_X = 1.15f
    const val HALL_MARGIN_BACK_Y = 1.25f
    const val HALL_MARGIN_FRONT_Y = 1.55f
    const val HALL_WALL_HEIGHT = 2.05f
    const val PALLET_BASE_HEIGHT = 0.14f
    const val TIER_HEIGHT = 0.26f

    // Multi-level warehouse rack dimensions (Left + Right sides per level)
    const val RACK_BAY_WIDTH = 2.18f
    const val RACK_PALLET_WIDTH = 0.88f
    const val RACK_SIDE_GAP_X = 0.16f
    const val RACK_LEVEL_HEIGHT = 1.15f

    private val ISO_ANGLE_RAD = Math.toRadians(30.0)
    val ISO_COS: Float = cos(ISO_ANGLE_RAD).toFloat()
    val ISO_SIN: Float = sin(ISO_ANGLE_RAD).toFloat()

    data class HallWorldLayout(
        val hallWidth: Float,
        val hallDepth: Float,
        val rowCount: Int,
        val maxSlots: Int,
        val rowRects: List<RowWorldBounds>,
        val palletRects: List<PalletWorldBounds>,
        val rackHeightZ: Float = 0f,
    )

    data class RowWorldBounds(
        val row: MapRowNode,
        val xStart: Float,
        val xEnd: Float,
        val yStart: Float,
        val yEnd: Float,
    ) {
        val centerX: Float get() = (xStart + xEnd) * 0.5f
    }

    data class PalletWorldBounds(
        val pallet: MapPalletNode,
        val xStart: Float,
        val xEnd: Float,
        val yStart: Float,
        val yEnd: Float,
        val totalHeightZ: Float,
        val zBase: Float = 0f,
    ) {
        val centerX: Float get() = (xStart + xEnd) * 0.5f
        val centerY: Float get() = (yStart + yEnd) * 0.5f
        val zTop: Float get() = zBase + totalHeightZ
    }

    fun computeHallLayout(
        data: WarehouseHallMapData,
        filterLevel: Int? = null,
    ): HallWorldLayout {
        val hasAnyRack = data.rows.any { it.levelCount > 0 }
        val slotPitchY = PALLET_DEPTH + SLOT_GAP_Y

        if (!hasAnyRack) {
            val effectiveRows = max(data.rows.size, 1)
            val effectiveSlots = max(data.maxPalletsInRow, 2)
            val rowPitchX = ROW_BAY_WIDTH + AISLE_WIDTH

            val contentWidth = if (data.rows.isEmpty()) {
                ROW_BAY_WIDTH * 2f + AISLE_WIDTH
            } else {
                effectiveRows * ROW_BAY_WIDTH + (effectiveRows - 1) * AISLE_WIDTH
            }
            val contentDepth = effectiveSlots * PALLET_DEPTH + (effectiveSlots - 1) * SLOT_GAP_Y

            val hallWidth = contentWidth + HALL_MARGIN_X * 2f
            val hallDepth = contentDepth + HALL_MARGIN_BACK_Y + HALL_MARGIN_FRONT_Y

            val rowRects = mutableListOf<RowWorldBounds>()
            val palletRects = mutableListOf<PalletWorldBounds>()

            data.rows.forEachIndexed { rIdx, row ->
                val bayXStart = HALL_MARGIN_X + rIdx * rowPitchX
                val bayXEnd = bayXStart + ROW_BAY_WIDTH
                val bayYStart = HALL_MARGIN_BACK_Y
                val bayYEnd = HALL_MARGIN_BACK_Y + contentDepth

                rowRects.add(
                    RowWorldBounds(
                        row = row,
                        xStart = bayXStart,
                        xEnd = bayXEnd,
                        yStart = bayYStart,
                        yEnd = bayYEnd,
                    ),
                )

                val palletOffsetX = (ROW_BAY_WIDTH - PALLET_WIDTH) * 0.5f
                row.pallets.forEachIndexed { sIdx, pallet ->
                    val pxStart = bayXStart + palletOffsetX
                    val pxEnd = pxStart + PALLET_WIDTH
                    val pyStart = HALL_MARGIN_BACK_Y + sIdx * slotPitchY
                    val pyEnd = pyStart + PALLET_DEPTH
                    val heightZ = PALLET_BASE_HEIGHT + pallet.stackTiers * TIER_HEIGHT
                    palletRects.add(
                        PalletWorldBounds(
                            pallet = pallet,
                            xStart = pxStart,
                            xEnd = pxEnd,
                            yStart = pyStart,
                            yEnd = pyEnd,
                            totalHeightZ = heightZ,
                            zBase = 0f,
                        ),
                    )
                }
            }

            return HallWorldLayout(
                hallWidth = hallWidth,
                hallDepth = hallDepth,
                rowCount = data.rows.size,
                maxSlots = data.maxPalletsInRow,
                rowRects = rowRects,
                palletRects = palletRects,
                rackHeightZ = 0f,
            )
        }

        // Multi-level racked hall layout (supports mixed standard + racked rows)
        val rowWidths = data.rows.map { if (it.levelCount > 0) RACK_BAY_WIDTH else ROW_BAY_WIDTH }
        val maxRackLevels = data.rows.maxOfOrNull { it.levelCount } ?: 0
        val rackHeightZ = if (maxRackLevels > 0) maxRackLevels * RACK_LEVEL_HEIGHT + 0.12f else 0f

        // Compute required depth slots across both standard rows and racked rows (respecting explicit bayCount)
        var maxDepthSlots = 2
        val rowDepthSlots = data.rows.map { row ->
            if (row.levelCount > 0) {
                val configuredBays = (if (row.bayCount > 0) row.bayCount else 7).coerceIn(1, 30)
                val grouped = row.pallets.groupBy { p ->
                    val lvl = p.shelfLevel.coerceIn(1, row.levelCount)
                    val side = ShelfSide.fromCode(p.shelfSide).let {
                        if (it == ShelfSide.NONE) ShelfSide.RIGHT else it
                    }
                    lvl to side
                }
                val deepestGroup = grouped.values.maxOfOrNull { it.size } ?: 0
                val maxExplicitPos = row.pallets.maxOfOrNull { it.shelfPosition } ?: 0
                val rowSlots = max(configuredBays, max(deepestGroup, maxExplicitPos))
                maxDepthSlots = max(maxDepthSlots, rowSlots)
                rowSlots
            } else {
                val rowSlots = max(row.pallets.size, 2)
                maxDepthSlots = max(maxDepthSlots, rowSlots)
                rowSlots
            }
        }

        val contentWidth = if (rowWidths.isEmpty()) {
            RACK_BAY_WIDTH * 2f + AISLE_WIDTH
        } else {
            rowWidths.sum() + (rowWidths.size - 1) * AISLE_WIDTH
        }
        val contentDepth = maxDepthSlots * PALLET_DEPTH + (maxDepthSlots - 1) * SLOT_GAP_Y

        val hallWidth = contentWidth + HALL_MARGIN_X * 2f
        val hallDepth = contentDepth + HALL_MARGIN_BACK_Y + HALL_MARGIN_FRONT_Y

        val rowRects = mutableListOf<RowWorldBounds>()
        val palletRects = mutableListOf<PalletWorldBounds>()

        var cursorX = HALL_MARGIN_X
        data.rows.forEachIndexed { idx, row ->
            val bayWidth = rowWidths[idx]
            val bayXStart = cursorX
            val bayXEnd = bayXStart + bayWidth
            val bayYStart = HALL_MARGIN_BACK_Y
            val thisRowSlots = rowDepthSlots[idx]
            val thisRowDepth = if (row.levelCount > 0) {
                thisRowSlots * PALLET_DEPTH + (thisRowSlots - 1) * SLOT_GAP_Y
            } else {
                contentDepth
            }
            val bayYEnd = HALL_MARGIN_BACK_Y + thisRowDepth

            rowRects.add(
                RowWorldBounds(
                    row = row,
                    xStart = bayXStart,
                    xEnd = bayXEnd,
                    yStart = bayYStart,
                    yEnd = bayYEnd,
                ),
            )

            if (row.levelCount > 0) {
                val sideMargin = (RACK_BAY_WIDTH - (RACK_PALLET_WIDTH * 2f + RACK_SIDE_GAP_X)) * 0.5f
                val leftXStart = bayXStart + sideMargin
                val rightXStart = leftXStart + RACK_PALLET_WIDTH + RACK_SIDE_GAP_X
                val effectiveBays = thisRowSlots.coerceAtLeast(1)

                val grouped = row.pallets.groupBy { p ->
                    val lvl = if (p.shelfLevel in 1..row.levelCount) p.shelfLevel else 1
                    val side = ShelfSide.fromCode(p.shelfSide).let {
                        if (it == ShelfSide.NONE) ShelfSide.RIGHT else it
                    }
                    lvl to side
                }

                grouped.forEach { (key, slotPallets) ->
                    val (lvl, side) = key
                    if (filterLevel != null && lvl != filterLevel) return@forEach

                    val pxStart = if (side == ShelfSide.LEFT) leftXStart else rightXStart
                    val pxEnd = pxStart + RACK_PALLET_WIDTH
                    val zBase = (lvl - 1) * RACK_LEVEL_HEIGHT

                    // Place pallets with explicit shelfPosition at their exact bay index,
                    // and distribute legacy pallets (shelfPosition == 0) into remaining free bays.
                    val explicitPallets = slotPallets.filter { it.shelfPosition in 1..effectiveBays }
                    val legacyPallets = slotPallets.filter { it.shelfPosition !in 1..effectiveBays }
                    val occupiedBays = explicitPallets.map { it.shelfPosition - 1 }.toMutableSet()

                    for (pallet in explicitPallets) {
                        val depthIdx = pallet.shelfPosition - 1
                        val pyStart = HALL_MARGIN_BACK_Y + depthIdx * slotPitchY
                        val pyEnd = pyStart + PALLET_DEPTH
                        val heightZ = PALLET_BASE_HEIGHT + pallet.stackTiers * TIER_HEIGHT
                        palletRects.add(
                            PalletWorldBounds(
                                pallet = pallet,
                                xStart = pxStart,
                                xEnd = pxEnd,
                                yStart = pyStart,
                                yEnd = pyEnd,
                                totalHeightZ = heightZ,
                                zBase = zBase,
                            ),
                        )
                    }

                    var nextFreeIdx = 0
                    for (pallet in legacyPallets) {
                        while (occupiedBays.contains(nextFreeIdx)) {
                            nextFreeIdx++
                        }
                        occupiedBays.add(nextFreeIdx)
                        val pyStart = HALL_MARGIN_BACK_Y + nextFreeIdx * slotPitchY
                        val pyEnd = pyStart + PALLET_DEPTH
                        val heightZ = PALLET_BASE_HEIGHT + pallet.stackTiers * TIER_HEIGHT
                        palletRects.add(
                            PalletWorldBounds(
                                pallet = pallet,
                                xStart = pxStart,
                                xEnd = pxEnd,
                                yStart = pyStart,
                                yEnd = pyEnd,
                                totalHeightZ = heightZ,
                                zBase = zBase,
                            ),
                        )
                    }
                }
            } else {
                val palletOffsetX = (ROW_BAY_WIDTH - PALLET_WIDTH) * 0.5f
                row.pallets.forEachIndexed { sIdx, pallet ->
                    val pxStart = bayXStart + palletOffsetX
                    val pxEnd = pxStart + PALLET_WIDTH
                    val pyStart = HALL_MARGIN_BACK_Y + sIdx * slotPitchY
                    val pyEnd = pyStart + PALLET_DEPTH
                    val heightZ = PALLET_BASE_HEIGHT + pallet.stackTiers * TIER_HEIGHT
                    palletRects.add(
                        PalletWorldBounds(
                            pallet = pallet,
                            xStart = pxStart,
                            xEnd = pxEnd,
                            yStart = pyStart,
                            yEnd = pyEnd,
                            totalHeightZ = heightZ,
                            zBase = 0f,
                        ),
                    )
                }
            }

            cursorX = bayXEnd + AISLE_WIDTH
        }

        return HallWorldLayout(
            hallWidth = hallWidth,
            hallDepth = hallDepth,
            rowCount = data.rows.size,
            maxSlots = maxDepthSlots,
            rowRects = rowRects,
            palletRects = palletRects,
            rackHeightZ = rackHeightZ,
        )
    }

    /**
     * Projects 3D world coordinates (wx, wy, wz) to raw 2D isometric space.
     */
    fun projectIsoRaw(wx: Float, wy: Float, wz: Float = 0f): Offset {
        val ix = (wx - wy) * ISO_COS
        val iy = (wx + wy) * ISO_SIN - wz
        return Offset(ix, iy)
    }

    /**
     * Computes bounding box of the isometric hall (including walls, racks, and floor slab) in raw iso space.
     */
    fun computeIsoRawBounds(layout: HallWorldLayout): Rect {
        val effectiveWallH = max(HALL_WALL_HEIGHT, layout.rackHeightZ + 0.35f)
        val corners = listOf(
            projectIsoRaw(0f, 0f, effectiveWallH + 0.55f),
            projectIsoRaw(layout.hallWidth, 0f, effectiveWallH + 0.35f),
            projectIsoRaw(0f, layout.hallDepth, effectiveWallH + 0.35f),
            projectIsoRaw(layout.hallWidth, layout.hallDepth, -0.35f),
            projectIsoRaw(layout.hallWidth, 0f, -0.25f),
            projectIsoRaw(0f, layout.hallDepth, -0.25f),
            projectIsoRaw(0f, 0f, -0.25f),
        )
        var minX = Float.POSITIVE_INFINITY
        var maxX = Float.NEGATIVE_INFINITY
        var minY = Float.POSITIVE_INFINITY
        var maxY = Float.NEGATIVE_INFINITY
        for (p in corners) {
            minX = min(minX, p.x)
            maxX = max(maxX, p.x)
            minY = min(minY, p.y)
            maxY = max(maxY, p.y)
        }
        return Rect(minX, minY, maxX, maxY)
    }

    /**
     * Computes base scale and screen center offset to fit a world/iso bounding rect inside a canvas viewport.
     */
    fun computeViewportTransform(
        rawBounds: Rect,
        canvasWidth: Float,
        canvasHeight: Float,
        paddingPx: Float,
        userZoom: Float,
        userPan: Offset,
    ): ViewportTransform {
        val availW = (canvasWidth - paddingPx * 2f).coerceAtLeast(32f)
        val availH = (canvasHeight - paddingPx * 2f).coerceAtLeast(32f)
        val rawW = rawBounds.width.coerceAtLeast(0.1f)
        val rawH = rawBounds.height.coerceAtLeast(0.1f)
        val baseScale = min(availW / rawW, availH / rawH)
        val finalScale = baseScale * userZoom
        val rawCenterX = (rawBounds.left + rawBounds.right) * 0.5f
        val rawCenterY = (rawBounds.top + rawBounds.bottom) * 0.5f
        val originX = canvasWidth * 0.5f - rawCenterX * finalScale + userPan.x
        val originY = canvasHeight * 0.5f - rawCenterY * finalScale + userPan.y
        return ViewportTransform(
            scale = finalScale,
            origin = Offset(originX, originY),
        )
    }

    data class ViewportTransform(
        val scale: Float,
        val origin: Offset,
    ) {
        fun rawToScreen(raw: Offset): Offset = Offset(
            x = origin.x + raw.x * scale,
            y = origin.y + raw.y * scale,
        )

        fun screenToRaw(screen: Offset): Offset = Offset(
            x = (screen.x - origin.x) / scale,
            y = (screen.y - origin.y) / scale,
        )
    }

    /**
     * Performs exact tap hit-testing in 2D top-down mode (highest shelf level first).
     */
    fun hitTestTopDown(
        tapScreen: Offset,
        layout: HallWorldLayout,
        transform: ViewportTransform,
    ): MapSelection? {
        val worldPt = transform.screenToRaw(tapScreen)
        val topFirst = layout.palletRects.sortedByDescending { it.zBase }
        for (pb in topFirst) {
            if (worldPt.x in pb.xStart..pb.xEnd && worldPt.y in pb.yStart..pb.yEnd) {
                return MapSelection.Pallet(pb.pallet)
            }
        }
        for (rb in layout.rowRects) {
            if (worldPt.x in rb.xStart..rb.xEnd && worldPt.y in rb.yStart..(rb.yEnd + 0.65f)) {
                return MapSelection.Row(rb.row)
            }
        }
        return null
    }

    /**
     * Performs exact tap hit-testing in 3D isometric mode by checking visible prism faces
     * in reverse Painter's order (front-most & topmost pallet first).
     */
    fun hitTestIsometric(
        tapScreen: Offset,
        layout: HallWorldLayout,
        transform: ViewportTransform,
    ): MapSelection? {
        val rawPt = transform.screenToRaw(tapScreen)

        val frontToBack = layout.palletRects.sortedWith(
            compareByDescending<PalletWorldBounds> { it.pallet.rowIndex }
                .thenByDescending { it.zBase }
                .thenByDescending { it.centerX + it.centerY },
        )

        for (pb in frontToBack) {
            val zBottom = pb.zBase
            val zTop = pb.zTop
            val topFace = listOf(
                projectIsoRaw(pb.xStart, pb.yStart, zTop),
                projectIsoRaw(pb.xEnd, pb.yStart, zTop),
                projectIsoRaw(pb.xEnd, pb.yEnd, zTop),
                projectIsoRaw(pb.xStart, pb.yEnd, zTop),
            )
            val leftFrontFace = listOf(
                projectIsoRaw(pb.xStart, pb.yEnd, zTop),
                projectIsoRaw(pb.xEnd, pb.yEnd, zTop),
                projectIsoRaw(pb.xEnd, pb.yEnd, zBottom),
                projectIsoRaw(pb.xStart, pb.yEnd, zBottom),
            )
            val rightFrontFace = listOf(
                projectIsoRaw(pb.xEnd, pb.yStart, zTop),
                projectIsoRaw(pb.xEnd, pb.yEnd, zTop),
                projectIsoRaw(pb.xEnd, pb.yEnd, zBottom),
                projectIsoRaw(pb.xEnd, pb.yStart, zBottom),
            )

            if (isPointInPolygon(rawPt, topFace) ||
                isPointInPolygon(rawPt, leftFrontFace) ||
                isPointInPolygon(rawPt, rightFrontFace)
            ) {
                return MapSelection.Pallet(pb.pallet)
            }
        }

        // Fallback: check floor row bays
        for (rb in layout.rowRects) {
            val bayPoly = listOf(
                projectIsoRaw(rb.xStart, rb.yStart, 0f),
                projectIsoRaw(rb.xEnd, rb.yStart, 0f),
                projectIsoRaw(rb.xEnd, rb.yEnd + 0.55f, 0f),
                projectIsoRaw(rb.xStart, rb.yEnd + 0.55f, 0f),
            )
            if (isPointInPolygon(rawPt, bayPoly)) {
                return MapSelection.Row(rb.row)
            }
        }

        return null
    }

    fun isPointInPolygon(point: Offset, polygon: List<Offset>): Boolean {
        if (polygon.size < 3) return false
        var inside = false
        var j = polygon.lastIndex
        for (i in polygon.indices) {
            val pi = polygon[i]
            val pj = polygon[j]
            val intersects = ((pi.y > point.y) != (pj.y > point.y)) &&
                (point.x < (pj.x - pi.x) * (point.y - pi.y) / ((pj.y - pi.y).takeIf { it != 0f } ?: 1e-6f) + pi.x)
            if (intersects) inside = !inside
            j = i
        }
        return inside
    }
}
