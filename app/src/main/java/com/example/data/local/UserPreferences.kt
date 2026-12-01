package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.anbarPreferencesDataStore by preferencesDataStore(name = "anbar_ticket_prefs")

enum class BackupIntervalOption(val minutes: Long, val label: String) {
    EVERY_15_MIN(15L, "هر ۱۵ دقیقه"),
    HOURLY(60L, "هر ۱ ساعت"),
    EVERY_6_HOURS(360L, "هر ۶ ساعت"),
    DAILY(1440L, "روزانه"),
    ;

    companion object {
        fun fromMinutes(minutes: Long): BackupIntervalOption =
            entries.firstOrNull { it.minutes == minutes } ?: HOURLY
    }
}

enum class LastBackupStatus {
    NEVER,
    SUCCESS,
    ERROR,
}

data class CloudBackupPreferences(
    val autoBackupEnabled: Boolean = true,
    val wifiOnly: Boolean = false,
    val interval: BackupIntervalOption = BackupIntervalOption.HOURLY,
    val lastBackupAtMillis: Long = 0L,
    val lastBackupStatus: LastBackupStatus = LastBackupStatus.NEVER,
    val lastBackupMessage: String = "",
    val lastBackupUploadedCount: Int = 0,
)

data class AppUpdatePreferences(
    val repoSlug: String = "",
    val autoCheckOnLaunch: Boolean = true,
    val dismissedTag: String = "",
    val lastCheckedAtMillis: Long = 0L,
)

class UserPreferences(private val context: Context) {

    private object Keys {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val WATERMARK_ENABLED = booleanPreferencesKey("watermark_enabled")
        val AUTO_BACKUP_ENABLED = booleanPreferencesKey("cloud_auto_backup_enabled")
        val BACKUP_WIFI_ONLY = booleanPreferencesKey("cloud_backup_wifi_only")
        val BACKUP_INTERVAL_MINUTES = longPreferencesKey("cloud_backup_interval_minutes")
        val LAST_BACKUP_AT_MILLIS = longPreferencesKey("cloud_last_backup_at_millis")
        val LAST_BACKUP_STATUS = stringPreferencesKey("cloud_last_backup_status")
        val LAST_BACKUP_MESSAGE = stringPreferencesKey("cloud_last_backup_message")
        val LAST_BACKUP_UPLOADED_COUNT = intPreferencesKey("cloud_last_backup_uploaded_count")
        val GITHUB_REPO_SLUG = stringPreferencesKey("github_update_repo_slug")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("github_auto_check_updates")
        val DISMISSED_UPDATE_TAG = stringPreferencesKey("github_dismissed_update_tag")
        val LAST_UPDATE_CHECK_MILLIS = longPreferencesKey("github_last_update_check_millis")
    }

    val isDarkTheme: Flow<Boolean> = context.anbarPreferencesDataStore.data.map { prefs ->
        prefs[Keys.IS_DARK_THEME] ?: false
    }

    val watermarkEnabled: Flow<Boolean> = context.anbarPreferencesDataStore.data.map { prefs ->
        prefs[Keys.WATERMARK_ENABLED] ?: true
    }

    val cloudBackupPreferences: Flow<CloudBackupPreferences> = context.anbarPreferencesDataStore.data.map { prefs ->
        val statusRaw = prefs[Keys.LAST_BACKUP_STATUS] ?: LastBackupStatus.NEVER.name
        val status = runCatching { LastBackupStatus.valueOf(statusRaw) }.getOrDefault(LastBackupStatus.NEVER)
        CloudBackupPreferences(
            autoBackupEnabled = prefs[Keys.AUTO_BACKUP_ENABLED] ?: true,
            wifiOnly = prefs[Keys.BACKUP_WIFI_ONLY] ?: false,
            interval = BackupIntervalOption.fromMinutes(prefs[Keys.BACKUP_INTERVAL_MINUTES] ?: 60L),
            lastBackupAtMillis = prefs[Keys.LAST_BACKUP_AT_MILLIS] ?: 0L,
            lastBackupStatus = status,
            lastBackupMessage = prefs[Keys.LAST_BACKUP_MESSAGE].orEmpty(),
            lastBackupUploadedCount = prefs[Keys.LAST_BACKUP_UPLOADED_COUNT] ?: 0,
        )
    }

    val appUpdatePreferences: Flow<AppUpdatePreferences> = context.anbarPreferencesDataStore.data.map { prefs ->
        val savedSlug = prefs[Keys.GITHUB_REPO_SLUG].orEmpty().trim()
        val effectiveSlug = savedSlug.ifEmpty { BuildConfig.GITHUB_UPDATE_REPO.trim() }
        AppUpdatePreferences(
            repoSlug = effectiveSlug,
            autoCheckOnLaunch = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
            dismissedTag = prefs[Keys.DISMISSED_UPDATE_TAG].orEmpty(),
            lastCheckedAtMillis = prefs[Keys.LAST_UPDATE_CHECK_MILLIS] ?: 0L,
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.anbarPreferencesDataStore.edit { prefs ->
            prefs[Keys.IS_DARK_THEME] = enabled
        }
    }

    suspend fun setWatermarkEnabled(enabled: Boolean) {
        context.anbarPreferencesDataStore.edit { prefs ->
            prefs[Keys.WATERMARK_ENABLED] = enabled
        }
    }

    suspend fun setAutoBackupEnabled(enabled: Boolean) {
        context.anbarPreferencesDataStore.edit { prefs ->
            prefs[Keys.AUTO_BACKUP_ENABLED] = enabled
        }
    }

    suspend fun setBackupWifiOnly(wifiOnly: Boolean) {
        context.anbarPreferencesDataStore.edit { prefs ->
            prefs[Keys.BACKUP_WIFI_ONLY] = wifiOnly
        }
    }

    suspend fun setBackupInterval(interval: BackupIntervalOption) {
        context.anbarPreferencesDataStore.edit { prefs ->
            prefs[Keys.BACKUP_INTERVAL_MINUTES] = interval.minutes
        }
    }

    suspend fun recordBackupOutcome(
        status: LastBackupStatus,
        timestampMillis: Long,
        message: String,
        uploadedCount: Int,
    ) {
        context.anbarPreferencesDataStore.edit { prefs ->
            prefs[Keys.LAST_BACKUP_STATUS] = status.name
            if (status == LastBackupStatus.SUCCESS) {
                prefs[Keys.LAST_BACKUP_AT_MILLIS] = timestampMillis
            }
            prefs[Keys.LAST_BACKUP_MESSAGE] = message
            prefs[Keys.LAST_BACKUP_UPLOADED_COUNT] = uploadedCount
        }
    }

    suspend fun setGitHubRepoSlug(slug: String) {
        context.anbarPreferencesDataStore.edit { prefs ->
            val previous = prefs[Keys.GITHUB_REPO_SLUG].orEmpty()
            prefs[Keys.GITHUB_REPO_SLUG] = slug.trim()
            if (previous != slug.trim()) {
                prefs.remove(Keys.DISMISSED_UPDATE_TAG)
            }
        }
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        context.anbarPreferencesDataStore.edit { prefs ->
            prefs[Keys.AUTO_CHECK_UPDATES] = enabled
        }
    }

    suspend fun setDismissedUpdateTag(tagName: String) {
        context.anbarPreferencesDataStore.edit { prefs ->
            prefs[Keys.DISMISSED_UPDATE_TAG] = tagName
        }
    }

    suspend fun recordUpdateCheckTime(timestampMillis: Long) {
        context.anbarPreferencesDataStore.edit { prefs ->
            prefs[Keys.LAST_UPDATE_CHECK_MILLIS] = timestampMillis
        }
    }
}
