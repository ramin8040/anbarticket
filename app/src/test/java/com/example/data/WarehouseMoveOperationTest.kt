package com.example.data

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.CartonEntity
import com.example.data.local.PalletEntity
import com.example.data.local.TicketPhotoEntity
import com.example.data.local.UserPreferences
import com.example.util.InternalImageFolderManager
import com.example.util.PersianUtils
import com.example.util.TicketImageStorage
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WarehouseMoveOperationTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase
    private lateinit var testRootDir: File
    private lateinit var folderManager: InternalImageFolderManager
    private lateinit var repository: WarehouseRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        testRootDir = File(context.filesDir, "test_move_tree_${System.nanoTime()}")
        folderManager = InternalImageFolderManager(context, customRootDir = testRootDir)
        val imageStorage = TicketImageStorage(context, folderManager = folderManager)
        val preferences = UserPreferences(context)
        repository = WarehouseRepository(
            dao = database.warehouseDao(),
            imageStorage = imageStorage,
            preferences = preferences,
            folderManager = folderManager,
        )
    }

    @After
    fun tearDown() {
        database.close()
        testRootDir.deleteRecursively()
    }

    @Test
    fun movePalletMovesDatabaseParentPhysicalFoldersAndUpdatesTicketPaths() = runBlocking {
        val dao = database.warehouseDao()
        val wh1Id = (repository.addWarehouse("انبار ۱") as OperationResult.Success).data
        val wh2Id = (repository.addWarehouse("انبار ۲") as OperationResult.Success).data
        val row1Id = (repository.addRow(wh1Id, "ردیف الف") as OperationResult.Success).data
        val row2Id = (repository.addRow(wh2Id, "ردیف ب") as OperationResult.Success).data

        val palletId = (repository.addPallet(row1Id, "پالت ۱۰", cartonCount = 4, itemCount = 80) as OperationResult.Success).data
        val cartonId = (repository.addCarton(palletId, "کارتن ۱", itemCount = 20) as OperationResult.Success).data

        val palletBytes = byteArrayOf(0x01, 0x02, 0x03, 0x04)
        val savedPalletImg = folderManager.saveImageBytes(
            bytes = palletBytes,
            warehouseName = "انبار ۱",
            rowName = "ردیف الف",
            palletName = "پالت ۱۰",
            cartonName = null,
            fileName = "ticket_pallet.jpg",
        )
        val palletPhotoId = dao.insertTicketPhoto(
            TicketPhotoEntity(
                palletId = palletId,
                cartonId = null,
                mediaUri = savedPalletImg.fileUri,
                relativeFolderPath = savedPalletImg.relativeFolderPath,
                fileName = savedPalletImg.fileName,
                capturedAt = 1000L,
                jalaliDateTime = "۱۴۰۵/۰۹/۰۱ - ۱۰:۰۰:۰۰",
            ),
        )

        val cartonBytes = byteArrayOf(0x11, 0x22, 0x33, 0x44)
        val savedCartonImg = folderManager.saveImageBytes(
            bytes = cartonBytes,
            warehouseName = "انبار ۱",
            rowName = "ردیف الف",
            palletName = "پالت ۱۰",
            cartonName = "کارتن ۱",
            fileName = "ticket_carton.jpg",
        )
        val cartonPhotoId = dao.insertTicketPhoto(
            TicketPhotoEntity(
                palletId = palletId,
                cartonId = cartonId,
                mediaUri = savedCartonImg.fileUri,
                relativeFolderPath = savedCartonImg.relativeFolderPath,
                fileName = savedCartonImg.fileName,
                capturedAt = 2000L,
                jalaliDateTime = "۱۴۰۵/۰۹/۰۱ - ۱۰:۰۵:۰۰",
            ),
        )

        // Move پالت ۱۰ from انبار ۱ / ردیف الف -> انبار ۲ / ردیف ب
        val moveResult = repository.movePallet(palletId = palletId, targetRowId = row2Id)
        assertTrue(moveResult is OperationResult.Success)
        val newInfo = (moveResult as OperationResult.Success).data
        assertEquals(wh2Id, newInfo.warehouseId)
        assertEquals("انبار ۲", newInfo.warehouseName)
        assertEquals(row2Id, newInfo.rowId)
        assertEquals("ردیف ب", newInfo.rowName)
        assertEquals("پالت ۱۰", newInfo.palletName)

        // Verify DB parent foreign key updated and carton stayed attached
        val movedPallet: PalletEntity = dao.getAllPalletsOnce().first { it.id == palletId }
        assertEquals(row2Id, movedPallet.rowId)
        val childCarton: CartonEntity = dao.getAllCartonsOnce().first { it.id == cartonId }
        assertEquals(palletId, childCarton.palletId)

        // Old physical images must no longer exist; new physical images must exist with identical bytes
        assertFalse(savedPalletImg.file.exists())
        assertFalse(savedCartonImg.file.exists())
        assertEquals(0, folderManager.listImages("انبار ۱", "ردیف الف", "پالت ۱۰", null).size)
        assertEquals(0, folderManager.listImages("انبار ۱", "ردیف الف", "پالت ۱۰", "کارتن ۱").size)

        val newPalletImages = folderManager.listImages("انبار ۲", "ردیف ب", "پالت ۱۰", null)
        val newCartonImages = folderManager.listImages("انبار ۲", "ردیف ب", "پالت ۱۰", "کارتن ۱")
        assertEquals(1, newPalletImages.size)
        assertEquals(1, newCartonImages.size)
        assertArrayEquals(palletBytes, newPalletImages.first().readBytes())
        assertArrayEquals(cartonBytes, newCartonImages.first().readBytes())

        // Verify ticket_photos mediaUri and relativeFolderPath synced
        val updatedPalletTicket = dao.getTicketPhotoById(palletPhotoId)
        val updatedCartonTicket = dao.getTicketPhotoById(cartonPhotoId)
        assertNotNull(updatedPalletTicket)
        assertNotNull(updatedCartonTicket)
        assertEquals(
            PersianUtils.buildTargetTicketFolderPath("انبار ۲", "ردیف ب", "پالت ۱۰", null),
            updatedPalletTicket!!.relativeFolderPath,
        )
        assertEquals(
            PersianUtils.buildTargetTicketFolderPath("انبار ۲", "ردیف ب", "پالت ۱۰", "کارتن ۱"),
            updatedCartonTicket!!.relativeFolderPath,
        )
        val palletTicketFile = Uri.parse(updatedPalletTicket.mediaUri).path?.let { File(it) }
        val cartonTicketFile = Uri.parse(updatedCartonTicket.mediaUri).path?.let { File(it) }
        assertTrue(palletTicketFile != null && palletTicketFile.exists())
        assertTrue(cartonTicketFile != null && cartonTicketFile.exists())
    }

    @Test
    fun movePalletRejectsDuplicateNameAndSameRow() = runBlocking {
        val whId = (repository.addWarehouse("انبار مرکزی") as OperationResult.Success).data
        val row1Id = (repository.addRow(whId, "ردیف ۱") as OperationResult.Success).data
        val row2Id = (repository.addRow(whId, "ردیف ۲") as OperationResult.Success).data

        val p1 = (repository.addPallet(row1Id, "پالت تکراری", 2, 10) as OperationResult.Success).data
        repository.addPallet(row2Id, "پالت تکراری", 3, 15)

        val sameRowResult = repository.movePallet(p1, row1Id)
        assertTrue(sameRowResult is OperationResult.Error)

        val duplicateResult = repository.movePallet(p1, row2Id)
        assertTrue(duplicateResult is OperationResult.Error)

        val stillInRow1 = database.warehouseDao().getAllPalletsOnce().first { it.id == p1 }
        assertEquals(row1Id, stillInRow1.rowId)
    }

    @Test
    fun moveRowMovesRowSubtreePalletsCartonsAndPhotosToTargetWarehouse() = runBlocking {
        val dao = database.warehouseDao()
        val wh1Id = (repository.addWarehouse("انبار قدیم") as OperationResult.Success).data
        val wh2Id = (repository.addWarehouse("انبار جدید") as OperationResult.Success).data

        val rowId = (repository.addRow(wh1Id, "ردیف ۵") as OperationResult.Success).data
        val palletId = (repository.addPallet(rowId, "پالت A", 5, 50) as OperationResult.Success).data
        val cartonId = (repository.addCarton(palletId, "کارتن ۹", 10) as OperationResult.Success).data

        val photoBytes = byteArrayOf(0x55, 0x66, 0x77, 0x88.toByte())
        val savedImg = folderManager.saveImageBytes(
            bytes = photoBytes,
            warehouseName = "انبار قدیم",
            rowName = "ردیف ۵",
            palletName = "پالت A",
            cartonName = "کارتن ۹",
            fileName = "ticket_row_move.jpg",
        )
        val photoId = dao.insertTicketPhoto(
            TicketPhotoEntity(
                palletId = palletId,
                cartonId = cartonId,
                mediaUri = savedImg.fileUri,
                relativeFolderPath = savedImg.relativeFolderPath,
                fileName = savedImg.fileName,
                capturedAt = 3000L,
                jalaliDateTime = "۱۴۰۵/۰۹/۰۲ - ۱۱:۳۰:۰۰",
            ),
        )

        val result = repository.moveRow(rowId = rowId, targetWarehouseId = wh2Id)
        assertTrue(result is OperationResult.Success)
        val newRowInfo = (result as OperationResult.Success).data
        assertEquals(wh2Id, newRowInfo.warehouseId)
        assertEquals("انبار جدید", newRowInfo.warehouseName)
        assertEquals("ردیف ۵", newRowInfo.rowName)

        // Verify DB row FK updated
        val updatedRowPath = dao.getRowPathInfoOnce(rowId)
        assertEquals(wh2Id, updatedRowPath?.warehouseId)
        assertEquals("انبار جدید", updatedRowPath?.warehouseName)

        // Verify physical folder moved cleanly
        assertFalse(savedImg.file.exists())
        val movedImgs = folderManager.listImages("انبار جدید", "ردیف ۵", "پالت A", "کارتن ۹")
        assertEquals(1, movedImgs.size)
        assertArrayEquals(photoBytes, movedImgs.first().readBytes())

        // Verify ticket path synced
        val updatedPhoto = dao.getTicketPhotoById(photoId)
        assertNotNull(updatedPhoto)
        assertEquals(
            PersianUtils.buildTargetTicketFolderPath("انبار جدید", "ردیف ۵", "پالت A", "کارتن ۹"),
            updatedPhoto!!.relativeFolderPath,
        )
        val resolvedFile = Uri.parse(updatedPhoto.mediaUri).path?.let { File(it) }
        assertTrue(resolvedFile != null && resolvedFile.exists())
    }

    @Test
    fun moveRowRejectsSameWarehouseAndDuplicateRowName() = runBlocking {
        val wh1Id = (repository.addWarehouse("انبار ۱") as OperationResult.Success).data
        val wh2Id = (repository.addWarehouse("انبار ۲") as OperationResult.Success).data

        val row1Id = (repository.addRow(wh1Id, "ردیف مشترک") as OperationResult.Success).data
        repository.addRow(wh2Id, "ردیف مشترک")

        assertTrue(repository.moveRow(row1Id, wh1Id) is OperationResult.Error)
        assertTrue(repository.moveRow(row1Id, wh2Id) is OperationResult.Error)

        val stillInWh1 = database.warehouseDao().getRowPathInfoOnce(row1Id)
        assertEquals(wh1Id, stillInWh1?.warehouseId)
    }
}
