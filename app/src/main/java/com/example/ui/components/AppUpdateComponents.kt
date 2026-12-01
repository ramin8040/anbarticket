package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.local.AppUpdatePreferences
import com.example.data.update.AppUpdateStatus
import com.example.data.update.GitHubReleaseInfo
import com.example.data.update.GitHubUpdateManager
import com.example.ui.icons.IconsaxVectors
import com.example.util.PersianUtils
import com.example.util.PersianUtils.toPersianNumber

@Composable
fun AppUpdateStatusBanner(
    updateStatus: AppUpdateStatus,
    onOpenUpdateDialog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (updateStatus !is AppUpdateStatus.UpdateAvailable) return
    val release = updateStatus.release
    val sizeText = release.apkAsset?.let { asset ->
        if (asset.sizeBytes > 0L) " • ${PersianUtils.formatReadableSize(asset.sizeBytes)}" else ""
    }.orEmpty()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenUpdateDialog)
            .testTag("app_update_available_banner"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = IconsaxVectors.RefreshSquare,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🚀 نسخه جدید ${release.tagName} آماده دریافت است",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${release.releaseName}$sizeText — برای دریافت و نصب لمس کنید",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondary,
            ) {
                Text(
                    text = "✨ آپدیت",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
fun AppUpdateDialog(
    currentVersionName: String,
    updatePreferences: AppUpdatePreferences,
    updateStatus: AppUpdateStatus,
    onDismiss: (ignoreThisVersion: Boolean) -> Unit,
    onSaveRepoSlug: (String, (String?) -> Unit) -> Unit,
    onSetAutoCheckUpdates: (Boolean) -> Unit,
    onCheckNow: () -> Unit,
) {
    val context = LocalContext.current
    var isEditingRepo by remember(updatePreferences.repoSlug) {
        mutableStateOf(updatePreferences.repoSlug.isBlank())
    }
    var repoInput by remember(updatePreferences.repoSlug) {
        mutableStateOf(updatePreferences.repoSlug)
    }
    var repoError by remember { mutableStateOf<String?>(null) }

    val isChecking = updateStatus is AppUpdateStatus.Checking

    AlertDialog(
        onDismissRequest = { onDismiss(false) },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = IconsaxVectors.RefreshSquare,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = "🚀 به‌روزرسانی برنامه (گیتهاب)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Version & Current Status Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "نسخه نصب‌شده فعلی",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "v${PersianUtils.toPersianDigits(currentVersionName)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }

                        UpdateStatusBadgeRow(
                            updateStatus = updateStatus,
                            lastCheckedAtMillis = updatePreferences.lastCheckedAtMillis,
                        )
                    }
                }

                // Release Notes & Update Actions when UpdateAvailable (or latest info on UpToDate)
                when (updateStatus) {
                    is AppUpdateStatus.UpdateAvailable -> {
                        ReleaseDetailsCard(
                            release = updateStatus.release,
                            isNewUpdate = true,
                        )

                        Button(
                            onClick = {
                                val targetUrl = updateStatus.release.apkAsset?.downloadUrl
                                    ?: updateStatus.release.htmlUrl
                                openGitHubUrl(context, targetUrl)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                            ),
                            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("update_download_install_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (updateStatus.release.apkAsset != null) {
                                    "دریافت و نصب نسخه جدید (APK)"
                                } else {
                                    "دریافت نسخه جدید از گیتهاب"
                                },
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        OutlinedButton(
                            onClick = { openGitHubUrl(context, updateStatus.release.htmlUrl) },
                            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("update_open_release_page_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("مشاهده صفحه انتشار در گیتهاب")
                        }

                        Text(
                            text = "برای رعایت استانداردهای امنیتی اندروید، دریافت و نصب فایل APK مستقیماً از لینک رسمی گیتهاب توسط مرورگر و نصب‌کننده سیستم انجام می‌شود.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    is AppUpdateStatus.UpToDate -> {
                        updateStatus.release?.let { latest ->
                            ReleaseDetailsCard(
                                release = latest,
                                isNewUpdate = false,
                            )
                        }
                    }

                    is AppUpdateStatus.Error -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = updateStatus.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                    }

                    else -> Unit
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // GitHub Repository Configuration Section
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "مخزن گیتهاب برنامه",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        if (!isEditingRepo && updatePreferences.repoSlug.isNotBlank()) {
                            TextButton(
                                onClick = { isEditingRepo = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("edit_github_repo_button"),
                            ) {
                                Icon(
                                    imageVector = IconsaxVectors.Edit2,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("تغییر مخزن", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    if (isEditingRepo) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            OutlinedTextField(
                                value = repoInput,
                                onValueChange = {
                                    repoInput = it
                                    repoError = null
                                },
                                label = { Text("owner/repo یا لینک GitHub") },
                                placeholder = { Text("username/anbar-ticket") },
                                singleLine = true,
                                isError = repoError != null,
                                supportingText = repoError?.let { msg ->
                                    { Text(text = msg, color = MaterialTheme.colorScheme.error) }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("github_repo_input"),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = {
                                    onSaveRepoSlug(repoInput) { err ->
                                        if (err != null) {
                                            repoError = err
                                        } else {
                                            isEditingRepo = false
                                        }
                                    }
                                },
                                enabled = !isChecking,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_github_repo_button"),
                            ) {
                                Text("ذخیره و بررسی")
                            }
                            if (updatePreferences.repoSlug.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        repoInput = updatePreferences.repoSlug
                                        repoError = null
                                        isEditingRepo = false
                                    },
                                ) {
                                    Text("انصراف")
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = "https://github.com/${updatePreferences.repoSlug}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "بررسی خودکار هنگام باز شدن برنامه",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = "در صورت وجود نسخه جدید، اعلان نمایش داده می‌شود",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = updatePreferences.autoCheckOnLaunch,
                            onCheckedChange = onSetAutoCheckUpdates,
                            modifier = Modifier.testTag("auto_check_updates_switch"),
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (!isEditingRepo && updatePreferences.repoSlug.isNotBlank()) {
                Button(
                    onClick = onCheckNow,
                    enabled = !isChecking,
                    modifier = Modifier.testTag("check_update_now_button"),
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("در حال بررسی…")
                    } else {
                        Icon(
                            imageVector = IconsaxVectors.RefreshSquare,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("بررسی مجدد")
                    }
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (updateStatus is AppUpdateStatus.UpdateAvailable) {
                    TextButton(
                        onClick = { onDismiss(true) },
                        modifier = Modifier.testTag("update_ignore_version_button"),
                    ) {
                        Text("نادیده گرفتن")
                    }
                }
                TextButton(
                    onClick = { onDismiss(false) },
                    modifier = Modifier.testTag("close_update_dialog_button"),
                ) {
                    Text("بستن")
                }
            }
        },
    )
}

@Composable
private fun UpdateStatusBadgeRow(
    updateStatus: AppUpdateStatus,
    lastCheckedAtMillis: Long,
) {
    val (statusText, icon, tint) = when (updateStatus) {
        AppUpdateStatus.Checking -> Triple(
            "در حال استعلام آخرین انتشار از گیتهاب…",
            Icons.Filled.Refresh,
            MaterialTheme.colorScheme.secondary,
        )
        AppUpdateStatus.NotConfigured -> Triple(
            "مخزن گیتهاب هنوز تنظیم نشده است.",
            Icons.Filled.SystemUpdate,
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
        is AppUpdateStatus.UpdateAvailable -> Triple(
            "نسخه جدید ${updateStatus.release.tagName} منتشر شده است!",
            Icons.Filled.NewReleases,
            MaterialTheme.colorScheme.secondary,
        )
        is AppUpdateStatus.UpToDate -> Triple(
            "برنامه به‌روز است (آخرین نسخه: ${updateStatus.latestTag})",
            Icons.Filled.CheckCircle,
            MaterialTheme.colorScheme.tertiary,
        )
        is AppUpdateStatus.Error -> Triple(
            "خطا در آخرین بررسی به‌روزرسانی",
            Icons.Filled.ErrorOutline,
            MaterialTheme.colorScheme.error,
        )
        AppUpdateStatus.Idle -> Triple(
            "آماده بررسی آخرین نسخه در گیتهاب",
            Icons.Filled.SystemUpdate,
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (updateStatus is AppUpdateStatus.Checking) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = tint,
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(17.dp),
            )
        }
        Text(
            text = statusText,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = tint,
        )
    }

    if (lastCheckedAtMillis > 0L) {
        Text(
            text = "آخرین بررسی: ${PersianUtils.formatJalaliDateTime(lastCheckedAtMillis)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ReleaseDetailsCard(
    release: GitHubReleaseInfo,
    isNewUpdate: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isNewUpdate) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            1.dp,
            if (isNewUpdate) MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = release.releaseName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isNewUpdate) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                    Text(
                        text = release.tagName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isNewUpdate) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            if (release.publishedAtMillis > 0L) {
                Text(
                    text = "تاریخ انتشار: ${PersianUtils.formatJalaliDateTime(release.publishedAtMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (release.body.isNotBlank()) {
                Text(
                    text = release.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 8,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            release.apkAsset?.let { asset ->
                val sizeLabel = if (asset.sizeBytes > 0L) {
                    " (${PersianUtils.formatReadableSize(asset.sizeBytes)})"
                } else {
                    ""
                }
                Text(
                    text = "فایل نصبی: ${asset.name}$sizeLabel",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun openGitHubUrl(context: Context, url: String) {
    if (!GitHubUpdateManager.validateExternalUpdateUrl(url)) {
        Toast.makeText(context, "آدرس انتشار گیتهاب معتبر نیست.", Toast.LENGTH_SHORT).show()
        return
    }
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "مرورگری برای باز کردن لینک گیتهاب یافت نشد.", Toast.LENGTH_SHORT).show()
    }
}
