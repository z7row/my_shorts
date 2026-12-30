package com.example.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "video_meta")
data class VideoMetaEntity(
    @PrimaryKey val videoUri: String,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val likedAt: Long = 0L,
    val savedAt: Long = 0L,
    val lastWatchedAt: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "video_comments",
    indices = [Index(value = ["videoUri"])],
)
data class VideoCommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val videoUri: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "picked_videos")
data class PickedVideoEntity(
    @PrimaryKey val videoUri: String,
    val displayName: String,
    val durationMs: Long,
    val dateAddedSec: Long,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
)
