package com.example.model

enum class AppTab {
    REELS,
    PHOTOS,
    MIX,
    LIBRARY,
    SAVED,
}

enum class MediaType {
    VIDEO,
    IMAGE,
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class SortMode {
    NEWEST,
    OLDEST,
    SHUFFLE,
    SHORTEST,
}

enum class SavedFilter {
    BOOKMARKS,
    LIKES,
    COMMENTS,
}

enum class PermissionStatus {
    CHECKING,
    DENIED,
    PARTIAL,
    FULL,
}

data class ReelComment(
    val id: Long,
    val videoUri: String,
    val text: String,
    val createdAt: Long,
)

data class ReelItem(
    val uri: String,
    val displayName: String,
    val folderName: String,
    val durationMs: Long,
    val dateAddedSec: Long,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
    val mediaType: MediaType = MediaType.VIDEO,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val likedAt: Long = 0L,
    val savedAt: Long = 0L,
    val lastWatchedAt: Long = 0L,
    val commentCount: Int = 0,
    val latestCommentPreview: String? = null,
    val isPickedManually: Boolean = false,
)

fun formatDuration(durationMs: Long): String {
    if (durationMs <= 0L) return "0:00"
    val totalSeconds = durationMs / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(java.util.Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(java.util.Locale.US, "%d:%02d", minutes, seconds)
    }
}

fun cleanVideoTitle(rawName: String): String {
    val withoutExt = rawName.substringBeforeLast('.').trim()
    return withoutExt.ifBlank { rawName }
}
