package com.example.data.update

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GitHubUpdateManagerTest {

    @Test
    fun parseGitHubRepoInputNormalizesSlugsAndUrls() {
        assertEquals("ramin/anbar-ticket", GitHubUpdateManager.parseGitHubRepoInput("ramin/anbar-ticket")?.slug)
        assertEquals(
            "ramin/anbar-ticket",
            GitHubUpdateManager.parseGitHubRepoInput("https://github.com/ramin/anbar-ticket")?.slug,
        )
        assertEquals(
            "ramin/anbar-ticket",
            GitHubUpdateManager.parseGitHubRepoInput("https://github.com/ramin/anbar-ticket.git")?.slug,
        )
        assertEquals(
            "ramin/anbar-ticket",
            GitHubUpdateManager.parseGitHubRepoInput("https://github.com/ramin/anbar-ticket/releases/latest")?.slug,
        )

        assertNull(GitHubUpdateManager.parseGitHubRepoInput(""))
        assertNull(GitHubUpdateManager.parseGitHubRepoInput("just-one-segment"))
        assertNull(GitHubUpdateManager.parseGitHubRepoInput("https://evil.com/ramin/anbar-ticket"))
        assertNull(GitHubUpdateManager.parseGitHubRepoInput("../ramin/anbar-ticket"))
    }

    @Test
    fun compareVersionsHandlesSemanticPersianAndPrereleaseTags() {
        assertTrue(GitHubUpdateManager.compareVersions("v1.0.1", "1.0") > 0)
        assertTrue(GitHubUpdateManager.compareVersions("v2.0.0", "1.9.9") > 0)
        assertTrue(GitHubUpdateManager.compareVersions("۱.۲.۰", "1.0") > 0)
        assertEquals(0, GitHubUpdateManager.compareVersions("v1.0.0", "1.0"))
        assertTrue(GitHubUpdateManager.compareVersions("v1.1.0-beta.1", "1.1.0") < 0)
        assertTrue(GitHubUpdateManager.compareVersions("v1.1.0", "1.1.0-rc1") > 0)
        assertTrue(GitHubUpdateManager.compareVersions("1.0+2", "1.0", currentVersionCode = 1) > 0)
    }

    @Test
    fun checkForUpdateReturnsUpdateAvailableWithApkAssetWhenNewerReleaseExists() = runTest {
        val sampleJson = """
            {
              "tag_name": "v1.2.0",
              "name": "نسخه ۱.۲.۰ - جابجایی پالت‌ها",
              "body": "افزودن قابلیت جابجایی پالت و ردیف و طراحی جدید تب‌بار",
              "html_url": "https://github.com/ramin/anbar-ticket/releases/tag/v1.2.0",
              "published_at": "2026-11-20T10:30:00Z",
              "draft": false,
              "prerelease": false,
              "assets": [
                {
                  "name": "checksums.txt",
                  "browser_download_url": "https://github.com/ramin/anbar-ticket/releases/download/v1.2.0/checksums.txt",
                  "size": 512,
                  "content_type": "text/plain"
                },
                {
                  "name": "anbar-ticket-v1.2.0-release.apk",
                  "browser_download_url": "https://github.com/ramin/anbar-ticket/releases/download/v1.2.0/anbar-ticket-v1.2.0-release.apk",
                  "size": 15728640,
                  "content_type": "application/vnd.android.package-archive"
                }
              ]
            }
        """.trimIndent()

        val manager = GitHubUpdateManager(
            transport = GitHubApiTransport { _, _ -> GitHubHttpResponse(200, sampleJson) },
            currentVersionName = "1.0",
            currentVersionCode = 1,
        )

        val status = manager.checkForUpdate("ramin/anbar-ticket", nowMillis = 123456L)
        assertTrue(status is AppUpdateStatus.UpdateAvailable)
        val available = status as AppUpdateStatus.UpdateAvailable
        assertEquals("v1.2.0", available.release.tagName)
        assertEquals("نسخه ۱.۲.۰ - جابجایی پالت‌ها", available.release.releaseName)
        assertNotNull(available.release.apkAsset)
        assertEquals("anbar-ticket-v1.2.0-release.apk", available.release.apkAsset?.name)
        assertEquals(15728640L, available.release.apkAsset?.sizeBytes)
        assertTrue(available.release.publishedAtMillis > 0L)
    }

    @Test
    fun checkForUpdateReturnsUpToDateWhenVersionMatches() = runTest {
        val sampleJson = """
            {
              "tag_name": "v1.0.0",
              "name": "نسخه اولیه",
              "body": "انتشار پایدار",
              "html_url": "https://github.com/ramin/anbar-ticket/releases/tag/v1.0.0",
              "published_at": "2026-11-01T08:00:00Z",
              "draft": false,
              "prerelease": false,
              "assets": []
            }
        """.trimIndent()

        val manager = GitHubUpdateManager(
            transport = GitHubApiTransport { _, _ -> GitHubHttpResponse(200, sampleJson) },
            currentVersionName = "1.0",
            currentVersionCode = 1,
        )

        val status = manager.checkForUpdate("https://github.com/ramin/anbar-ticket")
        assertTrue(status is AppUpdateStatus.UpToDate)
        val upToDate = status as AppUpdateStatus.UpToDate
        assertEquals("v1.0.0", upToDate.latestTag)
    }

    @Test
    fun checkForUpdateFallsBackToReleasesListOn404AndHandlesRateLimit() = runTest {
        val fallbackListJson = """
            [
              {
                "tag_name": "v1.1.0-rc1",
                "name": "پیش‌انتشار ۱.۱.۰",
                "body": "تست آزمایشی",
                "html_url": "https://github.com/ramin/anbar-ticket/releases/tag/v1.1.0-rc1",
                "published_at": "2026-11-22T12:00:00Z",
                "draft": false,
                "prerelease": true,
                "assets": []
              }
            ]
        """.trimIndent()

        val fallbackManager = GitHubUpdateManager(
            transport = GitHubApiTransport { url, _ ->
                if (url.endsWith("/releases/latest")) {
                    GitHubHttpResponse(404, "{}")
                } else {
                    GitHubHttpResponse(200, fallbackListJson)
                }
            },
            currentVersionName = "1.0",
            currentVersionCode = 1,
        )
        val fallbackStatus = fallbackManager.checkForUpdate("ramin/anbar-ticket")
        assertTrue(fallbackStatus is AppUpdateStatus.UpdateAvailable)
        assertTrue((fallbackStatus as AppUpdateStatus.UpdateAvailable).release.isPreRelease)

        val rateLimitManager = GitHubUpdateManager(
            transport = GitHubApiTransport { _, _ -> GitHubHttpResponse(403, "{}") },
            currentVersionName = "1.0",
            currentVersionCode = 1,
        )
        val errorStatus = rateLimitManager.checkForUpdate("ramin/anbar-ticket")
        assertTrue(errorStatus is AppUpdateStatus.Error)
    }

    @Test
    fun validateExternalUpdateUrlAllowsOnlyHttpsGitHubHosts() {
        assertTrue(
            GitHubUpdateManager.validateExternalUpdateUrl(
                "https://github.com/ramin/anbar-ticket/releases/download/v1.1.0/app.apk",
            ),
        )
        assertTrue(
            GitHubUpdateManager.validateExternalUpdateUrl(
                "https://objects.githubusercontent.com/github-production-release-asset/12345",
            ),
        )
        assertFalse(
            GitHubUpdateManager.validateExternalUpdateUrl(
                "http://github.com/ramin/anbar-ticket/releases",
            ),
        )
        assertFalse(
            GitHubUpdateManager.validateExternalUpdateUrl(
                "https://evil.example.com/payload.apk",
            ),
        )
        assertFalse(GitHubUpdateManager.validateExternalUpdateUrl("file:///sdcard/app.apk"))
    }
}
