package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.util.PersianUtils.toPersianNumber

enum class ShelfSide(val code: String, val persianLabel: String, val shortLabel: String) {
    NONE("", "تعیین‌نشده", ""),
    RIGHT("RIGHT", "سمت راست", "راست"),
    LEFT("LEFT", "سمت چپ", "چپ"),
    ;

    companion object {
        fun fromCode(code: String?): ShelfSide {
            val normalized = code?.trim()?.uppercase().orEmpty()
            return entries.firstOrNull { it.code == normalized } ?: NONE
        }
    }
}

object ShelfPositionFormatter {
    fun formatFull(level: Int, sideCode: String, position: Int = 0): String {
        val side = ShelfSide.fromCode(sideCode)
        val parts = buildList {
            if (level > 0) add("طبقه ${level.toPersianNumber()}")
            if (position > 0) add("جایگاه ${position.toPersianNumber()}")
            if (side != ShelfSide.NONE) add(side.persianLabel)
        }
        return parts.joinToString(" • ")
    }

    fun formatCompact(level: Int, sideCode: String, position: Int = 0): String {
        val side = ShelfSide.fromCode(sideCode)
        return when {
            level > 0 && position > 0 && side != ShelfSide.NONE ->
                "ط${level.toPersianNumber()}-ج${position.toPersianNumber()}-${side.shortLabel}"
            level > 0 && position > 0 ->
                "ط${level.toPersianNumber()}-ج${position.toPersianNumber()}"
            level > 0 && side != ShelfSide.NONE ->
                "ط${level.toPersianNumber()}-${side.shortLabel}"
            level > 0 ->
                "طبقه ${level.toPersianNumber()}"
            position > 0 && side != ShelfSide.NONE ->
                "ج${position.toPersianNumber()}-${side.shortLabel}"
            position > 0 ->
                "جایگاه ${position.toPersianNumber()}"
            side != ShelfSide.NONE ->
                side.shortLabel
            else -> ""
        }
    }

    fun formatRackSpec(levelCount: Int, bayCount: Int): String {
        return when {
            levelCount > 0 && bayCount > 0 ->
                "${levelCount.toPersianNumber()} طبقه × ${bayCount.toPersianNumber()} جایگاه"
            levelCount > 0 ->
                "${levelCount.toPersianNumber()} طبقه"
            else -> ""
        }
    }

    fun totalSlots(levelCount: Int, bayCount: Int): Int {
        return if (levelCount > 0 && bayCount > 0) levelCount * bayCount * 2 else 0
    }

    fun suggestPalletName(
        level: Int,
        sideCode: String,
        existingNames: Set<String>,
        position: Int = 0,
    ): String {
        val side = ShelfSide.fromCode(sideCode)
        val base = when {
            level > 0 && position > 0 && side != ShelfSide.NONE ->
                "پالت ط${level.toPersianNumber()}-ج${position.toPersianNumber()}-${side.shortLabel}"
            level > 0 && position > 0 ->
                "پالت ط${level.toPersianNumber()}-ج${position.toPersianNumber()}"
            level > 0 && side != ShelfSide.NONE ->
                "پالت ط${level.toPersianNumber()}-${side.shortLabel}"
            level > 0 ->
                "پالت طبقه ${level.toPersianNumber()}"
            else -> "پالت ۱"
        }
        if (base !in existingNames) return base
        var idx = 2
        while (idx <= 99) {
            val candidate = "$base (${idx.toPersianNumber()})"
            if (candidate !in existingNames) return candidate
            idx++
        }
        return base
    }
}

@Entity(tableName = "warehouses")
data class WarehouseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val hasRacks: Boolean = false,
    val defaultShelfLevels: Int = 4,
    val defaultBayCount: Int = 7,
)

@Entity(
    tableName = "rows",
    foreignKeys = [
        ForeignKey(
            entity = WarehouseEntity::class,
            parentColumns = ["id"],
            childColumns = ["warehouseId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("warehouseId")],
)
data class RowEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val warehouseId: Long,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val levelCount: Int = 0,
    val bayCount: Int = 0,
)

@Entity(
    tableName = "pallets",
    foreignKeys = [
        ForeignKey(
            entity = RowEntity::class,
            parentColumns = ["id"],
            childColumns = ["rowId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("rowId")],
)
data class PalletEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val rowId: Long,
    val name: String,
    val cartonCount: Int = 0,
    val itemCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val shelfLevel: Int = 0,
    val shelfSide: String = "",
    val shelfPosition: Int = 0,
)

@Entity(
    tableName = "cartons",
    foreignKeys = [
        ForeignKey(
            entity = PalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["palletId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("palletId")],
)
data class CartonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val palletId: Long,
    val name: String,
    val itemCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "ticket_photos",
    foreignKeys = [
        ForeignKey(
            entity = PalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["palletId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = CartonEntity::class,
            parentColumns = ["id"],
            childColumns = ["cartonId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("palletId"), Index("cartonId")],
)
data class TicketPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val palletId: Long,
    val cartonId: Long? = null,
    val mediaUri: String,
    val relativeFolderPath: String,
    val fileName: String,
    val capturedAt: Long = System.currentTimeMillis(),
    val jalaliDateTime: String,
    val note: String = "",
)

@Entity(
    tableName = "cloud_synced_objects",
    foreignKeys = [
        ForeignKey(
            entity = TicketPhotoEntity::class,
            parentColumns = ["id"],
            childColumns = ["photoId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("photoId")],
)
data class CloudSyncedObjectEntity(
    @PrimaryKey val photoId: Long,
    val objectKey: String,
    val fileSizeBytes: Long,
    val syncedAt: Long = System.currentTimeMillis(),
)

data class GlobalStats(
    val warehouseCount: Int = 0,
    val palletCount: Int = 0,
    val totalCartons: Int = 0,
    val totalItems: Int = 0,
    val totalPhotos: Int = 0,
)

data class WarehouseSummary(
    val id: Long,
    val name: String,
    val createdAt: Long,
    val rowCount: Int,
    val palletCount: Int,
    val totalCartons: Int,
    val totalItems: Int,
    val photoCount: Int,
    val hasRacks: Boolean = false,
    val defaultShelfLevels: Int = 4,
    val defaultBayCount: Int = 7,
)

data class RowSummary(
    val id: Long,
    val warehouseId: Long,
    val name: String,
    val createdAt: Long,
    val palletCount: Int,
    val totalCartons: Int,
    val totalItems: Int,
    val photoCount: Int,
    val levelCount: Int = 0,
    val bayCount: Int = 0,
)

data class PalletSummary(
    val id: Long,
    val rowId: Long,
    val name: String,
    val cartonCount: Int,
    val itemCount: Int,
    val createdAt: Long,
    val registeredCartonCount: Int,
    val cartonsTotalItems: Int,
    val palletPhotoCount: Int,
    val totalPhotoCount: Int,
    val shelfLevel: Int = 0,
    val shelfSide: String = "",
    val shelfPosition: Int = 0,
)

data class CartonSummary(
    val id: Long,
    val palletId: Long,
    val name: String,
    val itemCount: Int,
    val createdAt: Long,
    val photoCount: Int,
)

data class PalletPathInfo(
    val warehouseId: Long,
    val warehouseName: String,
    val rowId: Long,
    val rowName: String,
    val palletId: Long,
    val palletName: String,
    val cartonCount: Int,
    val itemCount: Int,
    val rowLevelCount: Int = 0,
    val rowBayCount: Int = 0,
    val shelfLevel: Int = 0,
    val shelfSide: String = "",
    val shelfPosition: Int = 0,
)

data class CartonPathInfo(
    val warehouseId: Long,
    val warehouseName: String,
    val rowId: Long,
    val rowName: String,
    val palletId: Long,
    val palletName: String,
    val cartonId: Long,
    val cartonName: String,
    val itemCount: Int,
    val shelfLevel: Int = 0,
    val shelfSide: String = "",
    val shelfPosition: Int = 0,
)

data class RowPathInfo(
    val warehouseId: Long,
    val warehouseName: String,
    val rowId: Long,
    val rowName: String,
    val warehouseHasRacks: Boolean = false,
    val levelCount: Int = 0,
    val bayCount: Int = 0,
)

data class TicketDetailItem(
    val id: Long,
    val palletId: Long,
    val cartonId: Long?,
    val warehouseId: Long,
    val warehouseName: String,
    val rowId: Long,
    val rowName: String,
    val palletName: String,
    val cartonName: String?,
    val palletCartonCount: Int,
    val palletItemCount: Int,
    val cartonItemCount: Int?,
    val mediaUri: String,
    val relativeFolderPath: String,
    val fileName: String,
    val capturedAt: Long,
    val jalaliDateTime: String,
    val note: String,
    val shelfLevel: Int = 0,
    val shelfSide: String = "",
    val shelfPosition: Int = 0,
) {
    val isCartonTicket: Boolean get() = cartonId != null
}

data class RowReportItem(
    val warehouseId: Long,
    val warehouseName: String,
    val rowId: Long,
    val rowName: String,
    val palletCount: Int,
    val totalCartons: Int,
    val registeredCartonFolders: Int,
    val totalItems: Int,
    val palletTicketCount: Int,
    val cartonTicketCount: Int,
    val totalTicketCount: Int,
    val levelCount: Int = 0,
    val bayCount: Int = 0,
)

data class PalletOptionItem(
    val warehouseId: Long,
    val warehouseName: String,
    val rowId: Long,
    val rowName: String,
    val palletId: Long,
    val palletName: String,
    val cartonCount: Int,
    val itemCount: Int,
    val shelfLevel: Int = 0,
    val shelfSide: String = "",
    val shelfPosition: Int = 0,
)
