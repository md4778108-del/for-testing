package com.virtualcam.app

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import java.io.File

enum class FeedMediaType {
    NONE, PHOTO, VIDEO
}

/**
 * Holds this app's own state: the chosen preview media, mirror setting and theme
 * preference. VirtualCam only ever reads/writes its own SharedPreferences and
 * its own files directory — it never reaches into another app's process,
 * permissions, or storage.
 */
class VirtualCamController(private val context: Context) {

    companion object {
        private const val PREFS_NAME = "virtualcam_state"
        private const val KEY_MEDIA_URI = "custom_media_uri"
        private const val KEY_MEDIA_TYPE = "custom_media_type"
        private const val KEY_MIRROR_FEED = "mirror_feed"
        private const val KEY_FOLLOW_SYSTEM_THEME = "follow_system_theme"
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveCustomMedia(uri: Uri, type: FeedMediaType) {
        prefs.edit()
            .putString(KEY_MEDIA_URI, uri.toString())
            .putString(KEY_MEDIA_TYPE, type.name)
            .apply()
    }

    fun getCustomMediaUri(): Uri? =
        prefs.getString(KEY_MEDIA_URI, null)?.let { Uri.parse(it) }

    fun getCustomMediaType(): FeedMediaType =
        prefs.getString(KEY_MEDIA_TYPE, FeedMediaType.NONE.name)
            ?.let { runCatching { FeedMediaType.valueOf(it) }.getOrDefault(FeedMediaType.NONE) }
            ?: FeedMediaType.NONE

    fun setMirrorFeed(mirror: Boolean) {
        prefs.edit().putBoolean(KEY_MIRROR_FEED, mirror).apply()
    }

    fun isMirrorFeed(): Boolean = prefs.getBoolean(KEY_MIRROR_FEED, false)

    fun setFollowSystemTheme(follow: Boolean) {
        prefs.edit().putBoolean(KEY_FOLLOW_SYSTEM_THEME, follow).apply()
    }

    fun isFollowSystemTheme(): Boolean = prefs.getBoolean(KEY_FOLLOW_SYSTEM_THEME, true)

    /** Cache file used only for this app's own floating reference overlay. */
    fun localMediaCacheFile(ext: String): File =
        File(context.filesDir, "virtualcam_preview.$ext")
}
