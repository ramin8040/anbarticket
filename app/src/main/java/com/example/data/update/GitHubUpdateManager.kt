package com.example.data.update

import com.example.BuildConfig
import com.example.util.PersianUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class GitHubRepoSpec(
    val owner: String,
    val repo: String,
) {
    val slug: String get() = "$owner/$repo"
    val latestReleaseApiUrl: String get() = "https://api.github.com/repos/$owner/$repo/releases/latest"
    val allReleasesApiUrl: String get() = "https://api.github.com/repos/$owner/$repo/releases?per_page=1"
    val releasesWebUrl: String get() = "https://github.com/$owner/$repo/releases"
}

data class GitHubReleaseAsset(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long,
    val contentType: String,
)

data class GitHubReleaseInfo(
    val tagName: String,
    val releaseName: String,
    val body: String,
    val htmlUrl: String,
    val publishedAtIso: String,
    val publishedAtMillis: Long,
    val isPreRelease: Boolean,
    val apkAsset: GitHubReleaseAsset?,
)

sealed class AppUpdateStatus {
    data object Idle : AppUpdateStatus()
    data object NotConfigured : AppUpdateStatus()
    data object Checking : AppUpdateStatus()
    data class UpToDate(
        val currentVersion: String,
        val latestTag: String,
        val checkedAtMillis: Long,
        val release: GitHubReleaseInfo? = null,
    ) : AppUpdateStatus()

    data class UpdateAvailable(
        val currentVersion: String,
        val release: GitHubReleaseInfo,
        val checkedAtMillis: Long,
    ) : AppUpdateStatus()

    data class Error(
        val message: String,
        val checkedAtMillis: Long,
    ) : AppUpdateStatus()
}

data class SemanticVersion(
    val parts: List<Int>,
    val buildNumber: Int? = null,
    val preRelease: String? = null,
)

data class GitHubHttpResponse(
    val code: Int,
    val body: String,
)

fun interface GitHubApiTransport {
    suspend fun get(url: String, userAgent: String): GitHubHttpResponse
}

class OkHttpGitHubApiTransport(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build(),
) : GitHubApiTransport {
    override suspend fun get(url: String, userAgent: String): GitHubHttpResponse = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .header("User-Agent", userAgent)
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            GitHubHttpResponse(
                code = response.code,
                body = response.body?.string().orEmpty(),
            )
        }
    }
}

class GitHubUpdateManager(
    private val transport: GitHubApiTransport = OkHttpGitHubApiTransport(),
    private val currentVersionName: String = BuildConfig.VERSION_NAME,
    private val currentVersionCode: Int = BuildConfig.VERSION_CODE,
) {
    suspend fun checkForUpdate(
        rawRepoInput: String,
        nowMillis: Long = System.currentTimeMillis(),
    ): AppUpdateStatus = withContext(Dispatchers.IO) {
        val repoSpec = parseGitHubRepoInput(rawRepoInput)
            ?: return@withContext if (rawRepoInput.isBlank()) {
                AppUpdateStatus.NotConfigured
            } else {
                AppUpdateStatus.Error(
                    message = "فرمت مخزن گیتهاب معتبر نیست. از قالب owner/repo یا لینک github.com/owner/repo استفاده کنید.",
                    checkedAtMillis = nowMillis,
                )
            }

        val userAgent = "AnbarTicket-Android/$currentVersionName"
        try {
            val latestResponse = transport.get(repoSpec.latestReleaseApiUrl, userAgent)
            val releaseJson: JSONObject? = when (latestResponse.code) {
                in 200..299 -> runCatching { JSONObject(latestResponse.body) }.getOrNull()
                404 -> {
                    // Fallback to all releases list in case only pre-releases exist on the repo
                    val listResponse = transport.get(repoSpec.allReleasesApiUrl, userAgent)
                    if (listResponse.code in 200..299) {
                        val arr = runCatching { JSONArray(listResponse.body) }.getOrNull()
                        if (arr != null && arr.length() > 0) arr.optJSONObject(0) else null
                    } else if (listResponse.code == 403 || listResponse.code == 429) {
                        return@withContext AppUpdateStatus.Error(
                            message = "محدودیت موقت درخواست‌های گیتهاب (Rate Limit) فعال شده است؛ چند دقیقه بعد دوباره تلاش کنید.",
                            checkedAtMillis = nowMillis,
                        )
                    } else {
                        null
                    }
                }
                403, 429 -> {
                    return@withContext AppUpdateStatus.Error(
                        message = "محدودیت موقت درخواست‌های گیتهاب (Rate Limit) فعال شده است؛ چند دقیقه بعد دوباره تلاش کنید.",
                        checkedAtMillis = nowMillis,
                    )
                }
                else -> {
                    return@withContext AppUpdateStatus.Error(
                        message = "خطای سرور گیتهاب (کد ${latestResponse.code}). لطفاً مخزن را بررسی کنید.",
                        checkedAtMillis = nowMillis,
                    )
                }
            }

            if (releaseJson == null) {
                return@withContext AppUpdateStatus.Error(
                    message = "مخزن یا انتشار (Release) معتبری در گیتهاب برای «${repoSpec.slug}» یافت نشد.",
                    checkedAtMillis = nowMillis,
                )
            }

            val releaseInfo = parseReleaseJson(releaseJson, repoSpec)
                ?: return@withContext AppUpdateStatus.Error(
                    message = "اطلاعات نسخه منتشرشده در گیتهاب نامعتبر است.",
                    checkedAtMillis = nowMillis,
                )

            val comparison = compareVersions(
                candidate = releaseInfo.tagName,
                current = currentVersionName,
                currentVersionCode = currentVersionCode,
            )

            if (comparison > 0) {
                AppUpdateStatus.UpdateAvailable(
                    currentVersion = currentVersionName,
                    release = releaseInfo,
                    checkedAtMillis = nowMillis,
                )
            } else {
                AppUpdateStatus.UpToDate(
                    currentVersion = currentVersionName,
                    latestTag = releaseInfo.tagName,
                    checkedAtMillis = nowMillis,
                    release = releaseInfo,
                )
            }
        } catch (e: IOException) {
            AppUpdateStatus.Error(
                message = "خطا در اتصال به گیتهاب. دسترسی اینترنت خود را بررسی کنید.",
                checkedAtMillis = nowMillis,
            )
        } catch (e: Exception) {
            AppUpdateStatus.Error(
                message = e.message ?: "خطای نامشخص هنگام بررسی به‌روزرسانی.",
                checkedAtMillis = nowMillis,
            )
        }
    }

    companion object {
        private val SEGMENT_REGEX = Regex("^[A-Za-z0-9_.-]{1,100}$")
        private val ALLOWED_DOWNLOAD_HOSTS = setOf(
            "github.com",
            "www.github.com",
            "objects.githubusercontent.com",
            "github-releases.githubusercontent.com",
            "release-assets.githubusercontent.com",
        )

        fun parseGitHubRepoInput(raw: String): GitHubRepoSpec? {
            val trimmed = raw.trim().removeSuffix("/")
            if (trimmed.isEmpty()) return null

            val normalizedPath = if (trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true)
            ) {
                val parsed = trimmed.toHttpUrlOrNull() ?: return null
                val host = parsed.host.lowercase(Locale.US)
                if (host != "github.com" && host != "www.github.com") return null
                parsed.encodedPath.trimStart('/')
            } else if (trimmed.startsWith("github.com/", ignoreCase = true)) {
                trimmed.substringAfter("github.com/").trimStart('/')
            } else {
                trimmed
            }

            val segments = normalizedPath
                .split('/')
                .filter { it.isNotBlank() }
            if (segments.size < 2) return null

            val owner = segments[0]
            val repo = segments[1].removeSuffix(".git")
            if (owner == "." || owner == ".." || repo == "." || repo == "..") return null
            if (!SEGMENT_REGEX.matches(owner) || !SEGMENT_REGEX.matches(repo)) return null

            return GitHubRepoSpec(owner = owner, repo = repo)
        }

        fun parseSemanticVersion(raw: String): SemanticVersion? {
            val cleaned = PersianUtils.toEnglishDigits(raw.trim())
                .removePrefix("v")
                .removePrefix("V")
                .trim()
            if (cleaned.isEmpty()) return null

            // Split optional "+build" metadata
            val plusSplit = cleaned.split('+', limit = 2)
            val mainAndPre = plusSplit[0]
            val buildNum = plusSplit.getOrNull(1)?.filter { it.isDigit() }?.toIntOrNull()

            // Split optional "-preRelease" tag
            val dashSplit = mainAndPre.split('-', limit = 2)
            val numericSection = dashSplit[0]
            val preRelease = dashSplit.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }

            val parts = numericSection
                .split('.')
                .mapNotNull { seg -> seg.filter { it.isDigit() }.toIntOrNull() }
            if (parts.isEmpty()) return null

            return SemanticVersion(
                parts = parts,
                buildNumber = buildNum,
                preRelease = preRelease,
            )
        }

        fun compareVersions(
            candidate: String,
            current: String,
            currentVersionCode: Int = 1,
        ): Int {
            val cand = parseSemanticVersion(candidate)
            val curr = parseSemanticVersion(current)
            if (cand == null || curr == null) {
                return if (candidate.trim().equals(current.trim(), ignoreCase = true)) 0 else 1
            }

            val maxLen = maxOf(cand.parts.size, curr.parts.size)
            for (i in 0 until maxLen) {
                val cVal = cand.parts.getOrElse(i) { 0 }
                val curVal = curr.parts.getOrElse(i) { 0 }
                if (cVal != curVal) return cVal.compareTo(curVal)
            }

            // Equal core numeric version: stable > pre-release
            val candPre = cand.preRelease
            val currPre = curr.preRelease
            if (candPre == null && currPre != null) return 1
            if (candPre != null && currPre == null) return -1
            if (candPre != null && currPre != null && candPre != currPre) {
                return candPre.compareTo(currPre, ignoreCase = true)
            }

            // Optional "+buildNumber" vs currentVersionCode
            if (cand.buildNumber != null) {
                val currBuild = curr.buildNumber ?: currentVersionCode
                if (cand.buildNumber != currBuild) {
                    return cand.buildNumber.compareTo(currBuild)
                }
            }

            return 0
        }

        fun validateExternalUpdateUrl(url: String): Boolean {
            val parsed = url.trim().toHttpUrlOrNull() ?: return false
            if (!parsed.scheme.equals("https", ignoreCase = true)) return false
            val host = parsed.host.lowercase(Locale.US)
            return host in ALLOWED_DOWNLOAD_HOSTS || host.endsWith(".githubusercontent.com")
        }

        internal fun parseReleaseJson(
            json: JSONObject,
            repoSpec: GitHubRepoSpec,
        ): GitHubReleaseInfo? {
            if (json.optBoolean("draft", false)) return null
            val tagName = json.optString("tag_name").trim()
            if (tagName.isEmpty()) return null

            val releaseName = json.optString("name").trim().ifEmpty { tagName }
            val body = json.optString("body").trim()
            val rawHtmlUrl = json.optString("html_url").trim()
            val htmlUrl = if (validateExternalUpdateUrl(rawHtmlUrl)) rawHtmlUrl else repoSpec.releasesWebUrl
            val publishedAtIso = json.optString("published_at").trim()
            val publishedAtMillis = parseIsoUtcMillis(publishedAtIso)
            val isPreRelease = json.optBoolean("prerelease", false)

            val assetsJson = json.optJSONArray("assets")
            val apkAssets = mutableListOf<GitHubReleaseAsset>()
            if (assetsJson != null) {
                for (i in 0 until assetsJson.length()) {
                    val obj = assetsJson.optJSONObject(i) ?: continue
                    val name = obj.optString("name").trim()
                    val downloadUrl = obj.optString("browser_download_url").trim()
                    val contentType = obj.optString("content_type").trim()
                    val sizeBytes = obj.optLong("size", 0L).coerceAtLeast(0L)
                    if (name.endsWith(".apk", ignoreCase = true) && validateExternalUpdateUrl(downloadUrl)) {
                        apkAssets.add(
                            GitHubReleaseAsset(
                                name = name,
                                downloadUrl = downloadUrl,
                                sizeBytes = sizeBytes,
                                contentType = contentType,
                            ),
                        )
                    }
                }
            }

            // Prefer release/universal APK if multiple APKs are attached
            val bestApk = apkAssets.firstOrNull {
                it.name.contains("release", ignoreCase = true) ||
                    it.name.contains("universal", ignoreCase = true)
            } ?: apkAssets.firstOrNull()

            return GitHubReleaseInfo(
                tagName = tagName,
                releaseName = releaseName,
                body = body,
                htmlUrl = htmlUrl,
                publishedAtIso = publishedAtIso,
                publishedAtMillis = publishedAtMillis,
                isPreRelease = isPreRelease,
                apkAsset = bestApk,
            )
        }

        private fun parseIsoUtcMillis(iso: String): Long {
            if (iso.isBlank()) return 0L
            return runCatching {
                val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                sdf.parse(iso)?.time ?: 0L
            }.getOrDefault(0L)
        }
    }
}
