package com.toanbb.bankqrwidget.data.update

import com.toanbb.bankqrwidget.domain.update.GitHubRelease
import com.toanbb.bankqrwidget.domain.update.GitHubReleaseMatcher
import com.toanbb.bankqrwidget.domain.update.UpdateCheckResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class GitHubReleaseClient(
    private val json: Json = defaultJson,
    private val fetchJson: (String) -> String = ::httpGetText
) {
    suspend fun checkLatestUpdate(
        githubRepo: String,
        currentVersionName: String
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val repo = githubRepo.trim()
        if (!GitHubReleaseMatcher.isValidGitHubRepo(repo)) {
            return@withContext UpdateCheckResult.Error("GitHub repo không hợp lệ (dạng owner/repo)")
        }

        val apiUrl = "https://api.github.com/repos/$repo/releases/latest"
        return@withContext runCatching {
            val rawJson = fetchJson(apiUrl)
            val release = json.decodeFromString<GitHubRelease>(rawJson)
            GitHubReleaseMatcher.evaluate(currentVersionName, release)
        }.getOrElse { error ->
            UpdateCheckResult.Error("Không kiểm tra được GitHub Release: ${error.message ?: "lỗi mạng"}")
        }
    }

    suspend fun downloadApk(
        downloadUrl: String,
        destinationFile: File,
        onProgress: (Float) -> Unit = {}
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            destinationFile.parentFile?.mkdirs()
            val connection = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/octet-stream")
                setRequestProperty("User-Agent", "BankQRWidget-Android")
            }
            try {
                val code = connection.responseCode
                if (code !in 200..299) {
                    error("HTTP $code khi tải APK")
                }
                val totalBytes = connection.contentLengthLong.coerceAtLeast(-1L)
                connection.inputStream.use { input ->
                    destinationFile.outputStream().use { output ->
                        val buffer = ByteArray(8 * 1024)
                        var downloaded = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalBytes > 0) {
                                onProgress((downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                    }
                }
                onProgress(1f)
                destinationFile
            } finally {
                connection.disconnect()
            }
        }
    }

    companion object {
        private const val TIMEOUT_MS = 15_000

        val defaultJson: Json = Json {
            ignoreUnknownKeys = true
        }

        private fun httpGetText(url: String): String {
            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "BankQRWidget-Android")
            }
            return try {
                val code = connection.responseCode
                if (code !in 200..299) {
                    error("HTTP $code")
                }
                connection.inputStream.bufferedReader().use { it.readText() }
            } finally {
                connection.disconnect()
            }
        }
    }
}
