package com.mymock.app.core

object AppVersionComparator {

    /**
     * Membandingkan dua string versi SemVer (mis. "v1.0.0" vs "0.9.0").
     * Mengembalikan true jika [remoteVersion] lebih baru dari [currentVersion].
     */
    fun isNewer(remoteVersion: String, currentVersion: String): Boolean {
        val remote = parseParts(remoteVersion)
        val current = parseParts(currentVersion)

        val maxLen = maxOf(remote.numbers.size, current.numbers.size)
        for (i in 0 until maxLen) {
            val r = remote.numbers.getOrElse(i) { 0 }
            val c = current.numbers.getOrElse(i) { 0 }
            if (r != c) return r > c
        }

        // Rilis stabil (tanpa pre-release) lebih baru daripada pre-release dengan angka sama
        if (remote.preRelease == null && current.preRelease != null) return true
        if (remote.preRelease != null && current.preRelease == null) return false
        if (remote.preRelease != null && current.preRelease != null) {
            return remote.preRelease > current.preRelease
        }
        return false
    }

    fun normalize(raw: String): String = raw.trim().removePrefix("v").removePrefix("V")

    private data class ParsedVersion(
        val numbers: List<Int>,
        val preRelease: String?
    )

    private fun parseParts(raw: String): ParsedVersion {
        val clean = normalize(raw)
        val split = clean.split("-", limit = 2)
        val nums = split[0]
            .split(".")
            .map { part -> part.filter { it.isDigit() }.toIntOrNull() ?: 0 }
        val pre = split.getOrNull(1)?.takeIf { it.isNotBlank() }
        return ParsedVersion(nums, pre)
    }
}
