package com.toanbb.bankqrwidget.domain.update

object GitHubReleaseMatcher {
    private val APK_NAME_REGEX = Regex("^bankqrwidget-v(\\d+\\.\\d+\\.\\d+)\\.apk$", RegexOption.IGNORE_CASE)

    fun extractApkVersion(fileName: String): SemanticVersion? {
        val match = APK_NAME_REGEX.matchEntire(fileName.trim()) ?: return null
        return SemanticVersion.parse(match.groupValues[1])
    }

    fun isValidGitHubRepo(repo: String): Boolean {
        val trimmed = repo.trim()
        return trimmed.matches(Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$"))
    }

    fun evaluate(currentVersionName: String, release: GitHubRelease): UpdateCheckResult {
        if (release.draft || release.prerelease) {
            return UpdateCheckResult.UpToDate
        }

        val currentVersion = SemanticVersion.parse(currentVersionName)
            ?: return UpdateCheckResult.Error("Phiên bản hiện tại không hợp lệ: $currentVersionName")

        val matchedAsset = release.assets
            .mapNotNull { asset ->
                extractApkVersion(asset.name)?.let { version -> asset to version }
            }
            .maxByOrNull { it.second }

        val targetVersion = matchedAsset?.second ?: SemanticVersion.parse(release.tagName)
            ?: return UpdateCheckResult.Error("Không tìm thấy file APK dạng bankqrwidget-vX.Y.Z.apk")

        if (matchedAsset == null) {
            return UpdateCheckResult.Error("Release ${release.tagName} không có file APK dạng bankqrwidget-vX.Y.Z.apk")
        }

        return if (targetVersion.isNewerThan(currentVersion)) {
            UpdateCheckResult.UpdateAvailable(
                AvailableUpdate(
                    version = targetVersion,
                    apkFileName = matchedAsset.first.name,
                    downloadUrl = matchedAsset.first.browserDownloadUrl,
                    sizeBytes = matchedAsset.first.size,
                    releaseNotes = release.body.trim()
                )
            )
        } else {
            UpdateCheckResult.UpToDate
        }
    }
}
