package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.OperationResult
import com.example.data.WarehouseRepository
import com.example.data.backup.LocalBackupPreviewInfo
import com.example.data.backup.LocalBackupZipManager
import com.example.data.backup.LocalRestoreConflictMode
import com.example.data.backup.LocalZipTransferProgress
import com.example.data.cloud.CloudBackupManager
import com.example.data.cloud.CloudBackupScheduler
import com.example.data.cloud.CloudResult
import com.example.data.cloud.CloudStorageConfig
import com.example.data.cloud.CloudTransferProgress
import com.example.data.local.AppDatabase
import com.example.data.local.AppUpdatePreferences
import com.example.data.update.AppUpdateStatus
import com.example.data.update.GitHubUpdateManager
import com.example.data.local.BackupIntervalOption
import com.example.data.local.CartonEntity
import com.example.data.local.CartonPathInfo
import com.example.data.local.CartonSummary
import com.example.data.local.CloudBackupPreferences
import com.example.data.local.GlobalStats
import com.example.data.local.PalletEntity
import com.example.data.local.PalletOptionItem
import com.example.data.local.PalletPathInfo
import com.example.data.local.PalletSummary
import com.example.data.local.RowPathInfo
import com.example.data.local.RowReportItem
import com.example.data.local.RowSummary
import com.example.data.local.ShelfPositionFormatter
import com.example.data.local.TicketDetailItem
import com.example.data.local.TicketPhotoEntity
import com.example.data.local.UserPreferences
import com.example.data.local.WarehouseEntity
import com.example.data.local.WarehouseSummary
import com.example.util.PersianUtils.toPersianNumber
import com.example.util.TicketImageStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class CameraSessionState(
    val pendingSaves: Int = 0,
    val capturedPhotos: List<TicketPhotoEntity> = emptyList(),
    val lastError: String? = null,
)

data class PhotoViewerSession(
    val photoIds: List<Long> = emptyList(),
    val initialPhotoId: Long = -1L,
    val sectionTitle: String = "",
)

class AnbarViewModel(application: Application) : AndroidViewModel(application) {

    private val database: AppDatabase by lazy { AppDatabase.getInstance(application) }
    private val imageStorage: TicketImageStorage by lazy { TicketImageStorage(application) }
    private val userPreferences: UserPreferences by lazy { UserPreferences(application) }

    private val repository: WarehouseRepository by lazy {
        WarehouseRepository(database.warehouseDao(), imageStorage, userPreferences)
    }

    private val cloudBackupManager: CloudBackupManager by lazy {
        CloudBackupManager(
            context = application,
            database = database,
            folderManager = imageStorage.folderManager,
            preferences = userPreferences,
        )
    }

    private val localBackupZipManager: LocalBackupZipManager by lazy {
        LocalBackupZipManager(
            context = application,
            database = database,
            folderManager = imageStorage.folderManager,
        )
    }

    private val gitHubUpdateManager: GitHubUpdateManager by lazy {
        GitHubUpdateManager(
            currentVersionName = BuildConfig.VERSION_NAME,
            currentVersionCode = BuildConfig.VERSION_CODE,
        )
    }

    val currentAppVersionName: String = BuildConfig.VERSION_NAME

    val cloudStorageConfig: CloudStorageConfig
        get() = cloudBackupManager.config

    val isDarkTheme: StateFlow<Boolean> = repository.isDarkTheme.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false,
    )

    val watermarkEnabled: StateFlow<Boolean> = repository.watermarkEnabled.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true,
    )

    val cloudBackupPreferences: StateFlow<CloudBackupPreferences> = repository.cloudBackupPreferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CloudBackupPreferences(),
    )

    val appUpdatePreferences: StateFlow<AppUpdatePreferences> = userPreferences.appUpdatePreferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppUpdatePreferences(),
    )

    val syncedPhotoCount: StateFlow<Int> = repository.syncedPhotoCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0,
    )

    private val _cloudTransferProgress = MutableStateFlow(CloudTransferProgress())
    val cloudTransferProgress: StateFlow<CloudTransferProgress> = _cloudTransferProgress.asStateFlow()

    private val _isTestingCloudConnection = MutableStateFlow(false)
    val isTestingCloudConnection: StateFlow<Boolean> = _isTestingCloudConnection.asStateFlow()

    private val _localZipProgress = MutableStateFlow(LocalZipTransferProgress())
    val localZipProgress: StateFlow<LocalZipTransferProgress> = _localZipProgress.asStateFlow()

    private val _pendingRestorePreview = MutableStateFlow<LocalBackupPreviewInfo?>(null)
    val pendingRestorePreview: StateFlow<LocalBackupPreviewInfo?> = _pendingRestorePreview.asStateFlow()

    private val _updateCheckState = MutableStateFlow<AppUpdateStatus>(AppUpdateStatus.Idle)
    val updateCheckState: StateFlow<AppUpdateStatus> = _updateCheckState.asStateFlow()

    private val _showUpdateDialog = MutableStateFlow(false)
    val showUpdateDialog: StateFlow<Boolean> = _showUpdateDialog.asStateFlow()

    init {
        viewModelScope.launch {
            val prefs = repository.cloudBackupPreferences.first()
            CloudBackupScheduler.applySchedule(
                context = getApplication(),
                enabled = prefs.autoBackupEnabled && cloudBackupManager.config.isConfigured,
                interval = prefs.interval,
                wifiOnly = prefs.wifiOnly,
            )

            val updatePrefs = userPreferences.appUpdatePreferences.first()
            if (updatePrefs.repoSlug.isBlank()) {
                _updateCheckState.value = AppUpdateStatus.NotConfigured
            } else if (updatePrefs.autoCheckOnLaunch) {
                checkForAppUpdate(isUserInitiated = false, overrideRepoSlug = updatePrefs.repoSlug)
            }
        }
    }

    val globalStats: StateFlow<GlobalStats> = repository.globalStats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GlobalStats(),
    )

    val warehouses: StateFlow<List<WarehouseSummary>> = repository.warehouses.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val allTicketDetails: StateFlow<List<TicketDetailItem>> = repository.allTicketDetails.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val rowReportItems: StateFlow<List<RowReportItem>> = repository.rowReportItems.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val allPallets: StateFlow<List<PalletEntity>> = repository.allPallets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val allCartons: StateFlow<List<CartonEntity>> = repository.allCartons.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val allPalletOptions: StateFlow<List<PalletOptionItem>> = repository.allPalletOptions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    fun observeTicketDetailById(photoId: Long): Flow<TicketDetailItem?> = repository.observeTicketDetailById(photoId)

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    private val _cameraSession = MutableStateFlow(CameraSessionState())
    val cameraSession: StateFlow<CameraSessionState> = _cameraSession.asStateFlow()

    private val _isImportingGallery = MutableStateFlow(false)
    val isImportingGallery: StateFlow<Boolean> = _isImportingGallery.asStateFlow()

    private val _photoViewerSession = MutableStateFlow(PhotoViewerSession())
    val photoViewerSession: StateFlow<PhotoViewerSession> = _photoViewerSession.asStateFlow()

    fun openPhotoViewerSession(
        photoIds: List<Long>,
        initialPhotoId: Long,
        sectionTitle: String = "",
    ) {
        _photoViewerSession.value = PhotoViewerSession(
            photoIds = photoIds.distinct(),
            initialPhotoId = initialPhotoId,
            sectionTitle = sectionTitle,
        )
    }

    fun toggleTheme() {
        viewModelScope.launch {
            repository.setDarkTheme(!isDarkTheme.value)
        }
    }

    fun toggleWatermark() {
        viewModelScope.launch {
            repository.setWatermarkEnabled(!watermarkEnabled.value)
        }
    }

    fun resetCameraSession() {
        _cameraSession.value = CameraSessionState()
    }

    fun clearCameraError() {
        _cameraSession.update { it.copy(lastError = null) }
    }

    // --- Observe Flows ---
    fun observeWarehouse(warehouseId: Long): Flow<WarehouseEntity?> = repository.observeWarehouse(warehouseId)

    fun observeRows(warehouseId: Long): Flow<List<RowSummary>> = repository.observeRows(warehouseId)

    fun observeRowPathInfo(rowId: Long): Flow<RowPathInfo?> = repository.observeRowPathInfo(rowId)

    fun observePallets(rowId: Long): Flow<List<PalletSummary>> = repository.observePallets(rowId)

    fun observePalletSummary(palletId: Long): Flow<PalletSummary?> = repository.observePalletSummary(palletId)

    fun observePalletPathInfo(palletId: Long): Flow<PalletPathInfo?> = repository.observePalletPathInfo(palletId)

    fun observeCartons(palletId: Long): Flow<List<CartonSummary>> = repository.observeCartons(palletId)

    fun observeCartonPathInfo(cartonId: Long): Flow<CartonPathInfo?> = repository.observeCartonPathInfo(cartonId)

    fun observePalletTickets(palletId: Long): Flow<List<TicketPhotoEntity>> = repository.observePalletTickets(palletId)

    fun observeCartonTickets(cartonId: Long): Flow<List<TicketPhotoEntity>> = repository.observeCartonTickets(cartonId)

    // --- Warehouses CRUD ---
    fun addWarehouse(
        name: String,
        hasRacks: Boolean = false,
        defaultShelfLevels: Int = 4,
        defaultBayCount: Int = 7,
        onResult: (String?) -> Unit,
    ) {
        viewModelScope.launch {
            when (val res = repository.addWarehouse(name, hasRacks, defaultShelfLevels, defaultBayCount)) {
                is OperationResult.Success -> {
                    onResult(null)
                    val msg = if (hasRacks) {
                        "انبار قفسه‌ای «${name.trim()}» (${defaultShelfLevels.toPersianNumber()} طبقه × ${defaultBayCount.toPersianNumber()} جایگاه) ایجاد شد."
                    } else {
                        "انبار «${name.trim()}» ایجاد شد."
                    }
                    _snackbarMessages.tryEmit(msg)
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> onResult(res.message)
            }
        }
    }

    fun renameWarehouse(id: Long, name: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            when (val res = repository.renameWarehouse(id, name)) {
                is OperationResult.Success -> {
                    onResult(null)
                    _snackbarMessages.tryEmit("نام انبار به‌روزرسانی شد.")
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> onResult(res.message)
            }
        }
    }

    fun updateWarehouse(
        id: Long,
        name: String,
        hasRacks: Boolean,
        defaultShelfLevels: Int,
        defaultBayCount: Int = 7,
        onResult: (String?) -> Unit,
    ) {
        viewModelScope.launch {
            when (val res = repository.updateWarehouse(id, name, hasRacks, defaultShelfLevels, defaultBayCount)) {
                is OperationResult.Success -> {
                    onResult(null)
                    _snackbarMessages.tryEmit("تنظیمات انبار «${name.trim()}» ذخیره شد.")
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> onResult(res.message)
            }
        }
    }

    fun deleteWarehouse(id: Long) {
        viewModelScope.launch {
            repository.deleteWarehouse(id)
            _snackbarMessages.tryEmit("انبار و تمام تیکت‌های مرتبط حذف شدند.")
            scheduleDebouncedAutoBackupIfEnabled()
        }
    }

    // --- Rows CRUD ---
    fun addRow(
        warehouseId: Long,
        name: String,
        levelCount: Int? = null,
        bayCount: Int? = null,
        onResult: (String?) -> Unit,
    ) {
        viewModelScope.launch {
            when (val res = repository.addRow(warehouseId, name, levelCount, bayCount)) {
                is OperationResult.Success -> {
                    onResult(null)
                    val msg = if ((levelCount ?: 0) > 0) {
                        val bays = (bayCount ?: 7).coerceIn(1, 30)
                        "قفسه «${name.trim()}» (${(levelCount ?: 4).toPersianNumber()} طبقه × ${bays.toPersianNumber()} جایگاه) اضافه شد."
                    } else {
                        "ردیف «${name.trim()}» اضافه شد."
                    }
                    _snackbarMessages.tryEmit(msg)
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> onResult(res.message)
            }
        }
    }

    fun renameRow(warehouseId: Long, rowId: Long, name: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            when (val res = repository.renameRow(warehouseId, rowId, name)) {
                is OperationResult.Success -> {
                    onResult(null)
                    _snackbarMessages.tryEmit("نام ردیف ویرایش شد.")
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> onResult(res.message)
            }
        }
    }

    fun updateRow(
        warehouseId: Long,
        rowId: Long,
        name: String,
        levelCount: Int,
        bayCount: Int = 7,
        onResult: (String?) -> Unit,
    ) {
        viewModelScope.launch {
            when (val res = repository.updateRow(warehouseId, rowId, name, levelCount, bayCount)) {
                is OperationResult.Success -> {
                    onResult(null)
                    _snackbarMessages.tryEmit("تنظیمات ردیف / قفسه «${name.trim()}» ذخیره شد.")
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> onResult(res.message)
            }
        }
    }

    fun moveRow(rowId: Long, targetWarehouseId: Long, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            when (val res = repository.moveRow(rowId, targetWarehouseId)) {
                is OperationResult.Success -> {
                    onResult(null)
                    _snackbarMessages.tryEmit(
                        "ردیف «${res.data.rowName}» به انبار «${res.data.warehouseName}» منتقل شد.",
                    )
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> onResult(res.message)
            }
        }
    }

    fun deleteRow(rowId: Long) {
        viewModelScope.launch {
            repository.deleteRow(rowId)
            _snackbarMessages.tryEmit("ردیف و پالت‌های زیرمجموعه حذف شدند.")
            scheduleDebouncedAutoBackupIfEnabled()
        }
    }

    // --- Pallets CRUD ---
    fun addPallet(
        rowId: Long,
        name: String,
        cartonCount: Int,
        itemCount: Int,
        shelfLevel: Int = 0,
        shelfSide: String = "",
        shelfPosition: Int = 0,
        onResult: (String?) -> Unit,
    ) {
        viewModelScope.launch {
            when (val res = repository.addPallet(rowId, name, cartonCount, itemCount, shelfLevel, shelfSide, shelfPosition)) {
                is OperationResult.Success -> {
                    onResult(null)
                    val posLabel = ShelfPositionFormatter.formatFull(shelfLevel, shelfSide, shelfPosition)
                    val msg = if (posLabel.isNotEmpty()) {
                        "پالت «${name.trim()}» در $posLabel ثبت شد."
                    } else {
                        "پالت «${name.trim()}» ثبت شد."
                    }
                    _snackbarMessages.tryEmit(msg)
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> onResult(res.message)
            }
        }
    }

    fun updatePallet(
        rowId: Long,
        palletId: Long,
        name: String,
        cartonCount: Int,
        itemCount: Int,
        shelfLevel: Int? = null,
        shelfSide: String? = null,
        shelfPosition: Int? = null,
        onResult: (String?) -> Unit,
    ) {
        viewModelScope.launch {
            when (
                val res = repository.updatePallet(
                    rowId = rowId,
                    palletId = palletId,
                    rawName = name,
                    cartonCount = cartonCount,
                    itemCount = itemCount,
                    shelfLevel = shelfLevel,
                    shelfSide = shelfSide,
                    shelfPosition = shelfPosition,
                )
            ) {
                is OperationResult.Success -> {
                    onResult(null)
                    _snackbarMessages.tryEmit("اطلاعات پالت ذخیره شد.")
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> onResult(res.message)
            }
        }
    }

    fun movePallet(
        palletId: Long,
        targetRowId: Long,
        targetShelfLevel: Int? = null,
        targetShelfSide: String? = null,
        targetShelfPosition: Int? = null,
        onResult: (String?) -> Unit,
    ) {
        viewModelScope.launch {
            when (val res = repository.movePallet(palletId, targetRowId, targetShelfLevel, targetShelfSide, targetShelfPosition)) {
                is OperationResult.Success -> {
                    onResult(null)
                    val shelfText = ShelfPositionFormatter.formatFull(res.data.shelfLevel, res.data.shelfSide, res.data.shelfPosition)
                    val targetDesc = buildString {
                        append("${res.data.warehouseName} ← ${res.data.rowName}")
                        if (shelfText.isNotEmpty()) {
                            append(" ($shelfText)")
                        }
                    }
                    _snackbarMessages.tryEmit("پالت «${res.data.palletName}» به «$targetDesc» منتقل شد.")
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> onResult(res.message)
            }
        }
    }

    fun deletePallet(palletId: Long) {
        viewModelScope.launch {
            repository.deletePallet(palletId)
            _snackbarMessages.tryEmit("پالت و عکس‌های آن حذف شدند.")
            scheduleDebouncedAutoBackupIfEnabled()
        }
    }

    // --- Cartons CRUD ---
    fun addCarton(
        palletId: Long,
        name: String,
        itemCount: Int,
        onResult: (String?) -> Unit,
    ) {
        viewModelScope.launch {
            when (val res = repository.addCarton(palletId, name, itemCount)) {
                is OperationResult.Success -> {
                    onResult(null)
                    _snackbarMessages.tryEmit("پوشه کارتن «${name.trim()}» اضافه شد.")
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> onResult(res.message)
            }
        }
    }

    fun updateCarton(
        palletId: Long,
        cartonId: Long,
        name: String,
        itemCount: Int,
        onResult: (String?) -> Unit,
    ) {
        viewModelScope.launch {
            when (val res = repository.updateCarton(palletId, cartonId, name, itemCount)) {
                is OperationResult.Success -> {
                    onResult(null)
                    _snackbarMessages.tryEmit("اطلاعات کارتن ذخیره شد.")
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> onResult(res.message)
            }
        }
    }

    fun deleteCarton(cartonId: Long) {
        viewModelScope.launch {
            repository.deleteCarton(cartonId)
            _snackbarMessages.tryEmit("کارتن و تیکت‌های آن حذف شدند.")
            scheduleDebouncedAutoBackupIfEnabled()
        }
    }

    // --- Photos ---
    fun saveCapturedTicketFile(tempFile: File, palletId: Long, cartonId: Long?) {
        _cameraSession.update { it.copy(pendingSaves = it.pendingSaves + 1, lastError = null) }
        viewModelScope.launch {
            when (val res = repository.saveCapturedTicketFile(tempFile, palletId, cartonId)) {
                is OperationResult.Success -> {
                    _cameraSession.update { state ->
                        state.copy(
                            pendingSaves = (state.pendingSaves - 1).coerceAtLeast(0),
                            capturedPhotos = listOf(res.data) + state.capturedPhotos,
                        )
                    }
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> {
                    _cameraSession.update { state ->
                        state.copy(
                            pendingSaves = (state.pendingSaves - 1).coerceAtLeast(0),
                            lastError = res.message,
                        )
                    }
                }
            }
        }
    }

    fun importGalleryTickets(
        uris: List<Uri>,
        palletId: Long,
        cartonId: Long?,
        updateCameraSession: Boolean = false,
    ) {
        if (uris.isEmpty()) return
        _isImportingGallery.value = true
        if (updateCameraSession) {
            _cameraSession.update { it.copy(pendingSaves = it.pendingSaves + uris.size, lastError = null) }
        }
        viewModelScope.launch {
            when (val res = repository.importGalleryTickets(uris, palletId, cartonId)) {
                is OperationResult.Success -> {
                    if (updateCameraSession) {
                        _cameraSession.update { state ->
                            state.copy(
                                pendingSaves = (state.pendingSaves - uris.size).coerceAtLeast(0),
                                capturedPhotos = res.data.reversed() + state.capturedPhotos,
                            )
                        }
                    }
                    _snackbarMessages.tryEmit("${res.data.size.toPersianNumber()} عکس در پوشه تفکیک‌شده ذخیره شد.")
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> {
                    if (updateCameraSession) {
                        _cameraSession.update { state ->
                            state.copy(
                                pendingSaves = (state.pendingSaves - uris.size).coerceAtLeast(0),
                                lastError = res.message,
                            )
                        }
                    }
                    _snackbarMessages.tryEmit(res.message)
                }
            }
            _isImportingGallery.value = false
        }
    }

    fun deletePhoto(photoId: Long) {
        viewModelScope.launch {
            repository.deletePhoto(photoId)
            _snackbarMessages.tryEmit("عکس تیکت از پوشه حافظه حذف شد.")
            scheduleDebouncedAutoBackupIfEnabled()
        }
    }

    fun deletePhotos(photoIds: Collection<Long>) {
        val uniqueIds = photoIds.distinct()
        if (uniqueIds.isEmpty()) return
        viewModelScope.launch {
            uniqueIds.forEach { id ->
                repository.deletePhoto(id)
            }
            _snackbarMessages.tryEmit(
                if (uniqueIds.size == 1) {
                    "عکس تیکت از پوشه حافظه حذف شد."
                } else {
                    "${uniqueIds.size.toPersianNumber()} تصویر تیکت از پوشه حافظه حذف شدند."
                },
            )
            scheduleDebouncedAutoBackupIfEnabled()
        }
    }

    fun updateTicket(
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
    ) {
        viewModelScope.launch {
            when (
                val res = repository.updateTicket(
                    photoId = photoId,
                    newPalletId = newPalletId,
                    newCartonId = newCartonId,
                    jalaliDateStr = jalaliDateStr,
                    jalaliTimeStr = jalaliTimeStr,
                    note = note,
                    updatedPalletCartonCount = updatedPalletCartonCount,
                    updatedPalletItemCount = updatedPalletItemCount,
                    updatedCartonItemCount = updatedCartonItemCount,
                )
            ) {
                is OperationResult.Success -> {
                    onResult(null)
                    _snackbarMessages.tryEmit("اطلاعات تیکت با موفقیت ویرایش شد.")
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> onResult(res.message)
            }
        }
    }

    // --- Cloud Backup & Restore (ArvanCloud / S3) ---
    fun setAutoBackupEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoBackupEnabled(enabled)
            val prefs = repository.cloudBackupPreferences.first()
            CloudBackupScheduler.applySchedule(
                context = getApplication(),
                enabled = enabled && cloudBackupManager.config.isConfigured,
                interval = prefs.interval,
                wifiOnly = prefs.wifiOnly,
            )
            _snackbarMessages.tryEmit(
                if (enabled) "پشتیبان‌گیری خودکار ابری فعال شد." else "پشتیبان‌گیری خودکار ابری غیرفعال شد.",
            )
        }
    }

    fun setBackupWifiOnly(wifiOnly: Boolean) {
        viewModelScope.launch {
            repository.setBackupWifiOnly(wifiOnly)
            val prefs = repository.cloudBackupPreferences.first()
            CloudBackupScheduler.applySchedule(
                context = getApplication(),
                enabled = prefs.autoBackupEnabled && cloudBackupManager.config.isConfigured,
                interval = prefs.interval,
                wifiOnly = wifiOnly,
            )
        }
    }

    fun setBackupInterval(interval: BackupIntervalOption) {
        viewModelScope.launch {
            repository.setBackupInterval(interval)
            val prefs = repository.cloudBackupPreferences.first()
            CloudBackupScheduler.applySchedule(
                context = getApplication(),
                enabled = prefs.autoBackupEnabled && cloudBackupManager.config.isConfigured,
                interval = interval,
                wifiOnly = prefs.wifiOnly,
            )
            _snackbarMessages.tryEmit("بازه پشتیبان‌گیری خودکار به «${interval.label}» تغییر یافت.")
        }
    }

    fun testCloudConnection() {
        if (_isTestingCloudConnection.value || _cloudTransferProgress.value.isRunning) return
        _isTestingCloudConnection.value = true
        viewModelScope.launch {
            when (val res = cloudBackupManager.testConnection()) {
                is CloudResult.Success -> {
                    _snackbarMessages.tryEmit("اتصال به فضای ابری با موفقیت برقرار شد.")
                }
                is CloudResult.Error -> {
                    _snackbarMessages.tryEmit(res.message)
                }
            }
            _isTestingCloudConnection.value = false
        }
    }

    fun backupNowToCloud() {
        if (_cloudTransferProgress.value.isRunning) return
        viewModelScope.launch {
            _cloudTransferProgress.value = CloudTransferProgress(
                isRunning = true,
                isRestore = false,
                statusText = "شروع پشتیبان‌گیری ابری…",
            )
            when (
                val res = cloudBackupManager.backupNow { progress ->
                    _cloudTransferProgress.value = progress
                }
            ) {
                is CloudResult.Success -> {
                    val info = res.data
                    _snackbarMessages.tryEmit(
                        "پشتیبان‌گیری کامل شد (${info.uploadedImagesCount.toPersianNumber()} تصویر جدید ارسال شد).",
                    )
                }
                is CloudResult.Error -> {
                    _snackbarMessages.tryEmit(res.message)
                }
            }
            _cloudTransferProgress.value = CloudTransferProgress()
        }
    }

    fun restoreFromCloud() {
        if (_cloudTransferProgress.value.isRunning) return
        viewModelScope.launch {
            _cloudTransferProgress.value = CloudTransferProgress(
                isRunning = true,
                isRestore = true,
                statusText = "شروع بازیابی اطلاعات از فضای ابری…",
            )
            when (
                val res = cloudBackupManager.restoreFromCloud { progress ->
                    _cloudTransferProgress.value = progress
                }
            ) {
                is CloudResult.Success -> {
                    val info = res.data
                    _snackbarMessages.tryEmit(
                        "بازیابی انجام شد: ${info.restoredWarehouses.toPersianNumber()} انبار و ${info.downloadedImages.toPersianNumber()} تصویر بازیابی شدند.",
                    )
                }
                is CloudResult.Error -> {
                    _snackbarMessages.tryEmit(res.message)
                }
            }
            _cloudTransferProgress.value = CloudTransferProgress()
        }
    }

    private fun scheduleDebouncedAutoBackupIfEnabled() {
        viewModelScope.launch {
            val prefs = repository.cloudBackupPreferences.first()
            if (prefs.autoBackupEnabled && cloudBackupManager.config.isConfigured) {
                CloudBackupScheduler.triggerDebouncedAutoBackup(
                    context = getApplication(),
                    wifiOnly = prefs.wifiOnly,
                )
            }
        }
    }

    // --- Full Local ZIP Backup & Restore (with Photos) ---
    fun suggestedBackupFileName(): String = localBackupZipManager.buildSuggestedBackupFileName()

    fun exportLocalBackupZip(targetUri: Uri) {
        if (_localZipProgress.value.isRunning || _cloudTransferProgress.value.isRunning) return
        viewModelScope.launch {
            _localZipProgress.value = LocalZipTransferProgress(
                isRunning = true,
                isRestore = false,
                statusText = "در حال ساخت فایل پشتیبان کامل (ZIP)…",
            )
            when (
                val res = localBackupZipManager.exportBackupToUri(targetUri) { progress ->
                    _localZipProgress.value = progress
                }
            ) {
                is OperationResult.Success -> {
                    val info = res.data
                    _snackbarMessages.tryEmit(
                        "بکاپ کامل با موفقیت ذخیره شد (${info.exportedWarehouses.toPersianNumber()} انبار و ${info.exportedImages.toPersianNumber()} عکس).",
                    )
                }
                is OperationResult.Error -> {
                    _snackbarMessages.tryEmit(res.message)
                }
            }
            _localZipProgress.value = LocalZipTransferProgress()
        }
    }

    fun shareLocalBackupZip(onReadyToShare: (Uri, String) -> Unit) {
        if (_localZipProgress.value.isRunning || _cloudTransferProgress.value.isRunning) return
        viewModelScope.launch {
            _localZipProgress.value = LocalZipTransferProgress(
                isRunning = true,
                isRestore = false,
                statusText = "در حال آماده‌سازی فایل بکاپ برای اشتراک‌گذاری…",
            )
            when (
                val res = localBackupZipManager.prepareShareableBackupZip { progress ->
                    _localZipProgress.value = progress
                }
            ) {
                is OperationResult.Success -> {
                    val (shareUri, summary) = res.data
                    _localZipProgress.value = LocalZipTransferProgress()
                    onReadyToShare(shareUri, summary.fileName)
                }
                is OperationResult.Error -> {
                    _localZipProgress.value = LocalZipTransferProgress()
                    _snackbarMessages.tryEmit(res.message)
                }
            }
        }
    }

    fun onBackupFilePickedForRestore(sourceUri: Uri) {
        if (_localZipProgress.value.isRunning || _cloudTransferProgress.value.isRunning) return
        viewModelScope.launch {
            _localZipProgress.value = LocalZipTransferProgress(
                isRunning = true,
                isRestore = true,
                statusText = "در حال بررسی محتویات فایل بکاپ انتخاب‌شده…",
            )
            when (val res = localBackupZipManager.inspectBackupZip(sourceUri)) {
                is OperationResult.Success -> {
                    _pendingRestorePreview.value = res.data
                }
                is OperationResult.Error -> {
                    _snackbarMessages.tryEmit(res.message)
                }
            }
            _localZipProgress.value = LocalZipTransferProgress()
        }
    }

    fun dismissRestorePreview() {
        _pendingRestorePreview.value = null
    }

    fun confirmLocalRestore(mode: LocalRestoreConflictMode) {
        val preview = _pendingRestorePreview.value ?: return
        if (_localZipProgress.value.isRunning || _cloudTransferProgress.value.isRunning) return
        _pendingRestorePreview.value = null
        viewModelScope.launch {
            _localZipProgress.value = LocalZipTransferProgress(
                isRunning = true,
                isRestore = true,
                statusText = "در حال بازیابی اطلاعات و عکس‌ها از فایل بکاپ…",
            )
            when (
                val res = localBackupZipManager.restoreFromBackupZip(
                    sourceUri = preview.sourceUri,
                    mode = mode,
                    onProgress = { progress ->
                        _localZipProgress.value = progress
                    },
                )
            ) {
                is OperationResult.Success -> {
                    val info = res.data
                    val modeText = if (info.mode == LocalRestoreConflictMode.MERGE) "ادغام" else "جایگزینی"
                    _snackbarMessages.tryEmit(
                        "بازیابی ($modeText) انجام شد: ${info.restoredWarehouses.toPersianNumber()} انبار و ${info.restoredImages.toPersianNumber()} عکس بازیابی شدند.",
                    )
                    scheduleDebouncedAutoBackupIfEnabled()
                }
                is OperationResult.Error -> {
                    _snackbarMessages.tryEmit(res.message)
                }
            }
            _localZipProgress.value = LocalZipTransferProgress()
        }
    }

    // --- GitHub In-App Update Checking ---
    fun openUpdateDialog() {
        _showUpdateDialog.value = true
    }

    fun dismissUpdateDialog(ignoreThisVersion: Boolean = false) {
        if (ignoreThisVersion) {
            val current = _updateCheckState.value
            if (current is AppUpdateStatus.UpdateAvailable) {
                viewModelScope.launch {
                    userPreferences.setDismissedUpdateTag(current.release.tagName)
                }
            }
        }
        _showUpdateDialog.value = false
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setAutoCheckUpdates(enabled)
        }
    }

    fun saveGitHubRepoSlug(rawInput: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val trimmed = rawInput.trim()
            if (trimmed.isEmpty()) {
                userPreferences.setGitHubRepoSlug("")
                _updateCheckState.value = AppUpdateStatus.NotConfigured
                onResult(null)
                _snackbarMessages.tryEmit("آدرس مخزن گیتهاب پاک شد.")
                return@launch
            }
            val parsed = GitHubUpdateManager.parseGitHubRepoInput(trimmed)
            if (parsed == null) {
                onResult("فرمت مخزن نامعتبر است؛ مثلاً owner/repo یا لینک کامل github.com/owner/repo را وارد کنید.")
                return@launch
            }
            userPreferences.setGitHubRepoSlug(parsed.slug)
            onResult(null)
            checkForAppUpdate(isUserInitiated = true, overrideRepoSlug = parsed.slug)
        }
    }

    fun checkForAppUpdate(
        isUserInitiated: Boolean = true,
        overrideRepoSlug: String? = null,
    ) {
        if (_updateCheckState.value is AppUpdateStatus.Checking) return
        viewModelScope.launch {
            val prefs = userPreferences.appUpdatePreferences.first()
            val repoSlug = (overrideRepoSlug ?: prefs.repoSlug).trim()
            if (repoSlug.isBlank()) {
                _updateCheckState.value = AppUpdateStatus.NotConfigured
                if (isUserInitiated) {
                    _showUpdateDialog.value = true
                }
                return@launch
            }

            _updateCheckState.value = AppUpdateStatus.Checking
            val result = gitHubUpdateManager.checkForUpdate(repoSlug)
            _updateCheckState.value = result
            userPreferences.recordUpdateCheckTime(System.currentTimeMillis())

            when (result) {
                is AppUpdateStatus.UpdateAvailable -> {
                    val shouldNotifyDialog = isUserInitiated || result.release.tagName != prefs.dismissedTag
                    if (shouldNotifyDialog) {
                        _showUpdateDialog.value = true
                    }
                    _snackbarMessages.tryEmit(
                        "نسخه جدید ${result.release.tagName} در گیتهاب موجود است.",
                    )
                }
                is AppUpdateStatus.UpToDate -> {
                    if (isUserInitiated) {
                        _snackbarMessages.tryEmit(
                            "برنامه روی آخرین نسخه (${result.currentVersion}) به‌روز است.",
                        )
                    }
                }
                is AppUpdateStatus.Error -> {
                    if (isUserInitiated) {
                        _snackbarMessages.tryEmit(result.message)
                    }
                }
                else -> Unit
            }
        }
    }
}
