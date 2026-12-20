package com.toanbb.bankqrwidget.domain

import com.toanbb.bankqrwidget.domain.update.GitHubAsset
import com.toanbb.bankqrwidget.domain.update.GitHubRelease
import com.toanbb.bankqrwidget.domain.update.GitHubReleaseMatcher
import com.toanbb.bankqrwidget.domain.update.SemanticVersion
import com.toanbb.bankqrwidget.domain.update.UpdateCheckResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubReleaseMatcherTest {
    @Test
    fun `extractApkVersion matches bankqrwidget-vX_Y_Z_apk pattern`() {
        assertEquals(SemanticVersion(0, 1, 2), GitHubReleaseMatcher.extractApkVersion("bankqrwidget-v0.1.2.apk"))
        assertEquals(SemanticVersion(1, 0, 0), GitHubReleaseMatcher.extractApkVersion("BankQRWidget-v1.0.0.apk"))
        assertNull(GitHubReleaseMatcher.extractApkVersion("app-debug.apk"))
        assertNull(GitHubReleaseMatcher.extractApkVersion("bankqrwidget-0.1.2.apk"))
    }

    @Test
    fun `isValidGitHubRepo validates owner slash repo`() {
        assertTrue(GitHubReleaseMatcher.isValidGitHubRepo("toanbb/BankQRWidget"))
        assertFalse(GitHubReleaseMatcher.isValidGitHubRepo("invalid-repo"))
        assertFalse(GitHubReleaseMatcher.isValidGitHubRepo("a/b/c"))
    }

    @Test
    fun `evaluate detects newer matching APK release`() {
        val release = GitHubRelease(
            tagName = "v0.1.2",
            body = "Sửa lỗi và cải thiện giao diện",
            assets = listOf(
                GitHubAsset("checksums.txt", "https://example.com/checksums.txt", 120),
                GitHubAsset("bankqrwidget-v0.1.2.apk", "https://example.com/bankqrwidget-v0.1.2.apk", 19_000_000)
            )
        )
        val result = GitHubReleaseMatcher.evaluate("0.1.0", release)
        assertTrue(result is UpdateCheckResult.UpdateAvailable)
        val update = (result as UpdateCheckResult.UpdateAvailable).update
        assertEquals(SemanticVersion(0, 1, 2), update.version)
        assertEquals("bankqrwidget-v0.1.2.apk", update.apkFileName)
        assertEquals("Sửa lỗi và cải thiện giao diện", update.releaseNotes)
    }

    @Test
    fun `evaluate returns UpToDate for same version draft or prerelease`() {
        val same = GitHubRelease(
            tagName = "v0.1.0",
            assets = listOf(GitHubAsset("bankqrwidget-v0.1.0.apk", "https://example.com/a.apk"))
        )
        assertTrue(GitHubReleaseMatcher.evaluate("0.1.0", same) is UpdateCheckResult.UpToDate)
        assertTrue(GitHubReleaseMatcher.evaluate("0.1.0", same.copy(draft = true)) is UpdateCheckResult.UpToDate)
        assertTrue(GitHubReleaseMatcher.evaluate("0.1.0", same.copy(prerelease = true)) is UpdateCheckResult.UpToDate)
    }

    @Test
    fun `evaluate returns Error when release has no matching APK asset`() {
        val release = GitHubRelease(
            tagName = "v0.2.0",
            assets = listOf(GitHubAsset("wrong-name.apk", "https://example.com/wrong.apk"))
        )
        assertTrue(GitHubReleaseMatcher.evaluate("0.1.0", release) is UpdateCheckResult.Error)
    }
}
