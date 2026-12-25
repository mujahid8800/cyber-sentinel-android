package com.blackcybersecurity.cybersentinel

import android.content.Context
import android.net.Uri
import java.net.HttpURLConnection
import java.net.URL

/**
 * Checks a URL against the public OpenPhish Community Feed.
 * The submitted URL is compared locally and is never sent to OpenPhish.
 */
class LinkThreatFeed(context: Context) {
    enum class Result { PHISHING, NOT_LISTED, UNAVAILABLE }

    private val prefs = context.applicationContext.getSharedPreferences("threat_feed_cache", Context.MODE_PRIVATE)

    fun check(raw: String): Result {
        val candidate = if (raw.trim().contains("://")) raw.trim() else "https://${raw.trim()}"
        val parsed = Uri.parse(candidate)
        val host = parsed.host?.lowercase()?.removePrefix("www.") ?: return Result.UNAVAILABLE

        val now = System.currentTimeMillis()
        var feed = prefs.getString("feed", null)
        val savedAt = prefs.getLong("saved_at", 0L)

        // Refresh at most every six hours. The community feed itself is updated periodically.
        if (feed.isNullOrBlank() || now - savedAt > 6L * 60L * 60L * 1000L) {
            val downloaded = downloadFeed()
            if (!downloaded.isNullOrBlank()) {
                feed = downloaded
                prefs.edit().putString("feed", downloaded).putLong("saved_at", now).apply()
            } else if (feed.isNullOrBlank()) {
                return Result.UNAVAILABLE
            }
        }

        val lines = feed.orEmpty().lineSequence().map { it.trim() }.filter { it.isNotEmpty() }
        for (entry in lines) {
            val entryHost = try {
                val e = if (entry.contains("://")) entry else "https://$entry"
                Uri.parse(e).host?.lowercase()?.removePrefix("www.")
            } catch (_: Exception) { null }
            if (entryHost == host) return Result.PHISHING
        }
        return Result.NOT_LISTED
    }

    private fun downloadFeed(): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL("https://openphish.com/feed.txt").openConnection() as HttpURLConnection).apply {
                connectTimeout = 10000
                readTimeout = 15000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "CyberSentinel-Android/1.0")
                setRequestProperty("Accept", "text/plain")
            }
            if (connection.responseCode !in 200..299) return null
            val text = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (text.isBlank() || text.length > 8_000_000) null else text
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
