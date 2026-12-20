package com.toanbb.bankqrwidget.data

import com.toanbb.bankqrwidget.data.update.GitHubReleaseClient
import com.toanbb.bankqrwidget.domain.update.UpdateCheckResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubReleaseClientTest {
    @Test
    fun `checkLatestUpdate parses GitHub release JSON and finds bankqrwidget-v0_1_2_apk`() = runTest {
        val sampleJson = """
            {
              "tag_name": "v0.1.2",
              "name": "BankQRWidget v0.1.2",
              "body": "Thêm tự động cập nhật",
              "draft": false,
              "prerelease": false,
              "assets": [
                {
                  "name": "bankqrwidget-v0.1.2.apk",
                  "browser_download_url": "https://github.com/toanbb/BankQRWidget/releases/download/v0.1.2/bankqrwidget-v0.1.2.apk",
                  "size": 18500000
                }
              ]
            }
        """.trimIndent()

        val client = GitHubReleaseClient(fetchJson = { sampleJson })
        val result = client.checkLatestUpdate("toanbb/BankQRWidget", "0.1.0")

        assertTrue(result is UpdateCheckResult.UpdateAvailable)
        val update = (result as UpdateCheckResult.UpdateAvailable).update
        assertEquals("bankqrwidget-v0.1.2.apk", update.apkFileName)
        assertEquals("v0.1.2", update.version.toString())
    }

    @Test
    fun `checkLatestUpdate rejects invalid repo format`() = runTest {
        val client = GitHubReleaseClient(fetchJson = { error("should not be called") })
        val result = client.checkLatestUpdate("not-valid", "0.1.0")
        assertTrue(result is UpdateCheckResult.Error)
    }

    @Test
    fun `checkLatestUpdate wraps network exception as Error`() = runTest {
        val client = GitHubReleaseClient(fetchJson = { throw IllegalStateException("offline") })
        val result = client.checkLatestUpdate("toanbb/BankQRWidget", "0.1.0")
        assertTrue(result is UpdateCheckResult.Error)
        assertTrue((result as UpdateCheckResult.Error).message.contains("offline"))
    }
}
