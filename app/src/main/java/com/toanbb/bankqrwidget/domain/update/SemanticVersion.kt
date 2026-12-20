package com.toanbb.bankqrwidget.domain.update

data class SemanticVersion(
    val major: Int,
    val minor: Int,
    val patch: Int
) : Comparable<SemanticVersion> {
    override fun compareTo(other: SemanticVersion): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        return patch.compareTo(other.patch)
    }

    fun isNewerThan(other: SemanticVersion): Boolean = this > other

    override fun toString(): String = "v$major.$minor.$patch"

    companion object {
        private val VERSION_REGEX = Regex("^v?(\\d+)\\.(\\d+)\\.(\\d+)$", RegexOption.IGNORE_CASE)

        fun parse(raw: String): SemanticVersion? {
            val match = VERSION_REGEX.matchEntire(raw.trim()) ?: return null
            val (major, minor, patch) = match.destructured
            return SemanticVersion(
                major = major.toInt(),
                minor = minor.toInt(),
                patch = patch.toInt()
            )
        }
    }
}
