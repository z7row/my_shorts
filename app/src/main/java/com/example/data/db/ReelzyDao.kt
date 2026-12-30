package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReelzyDao {

    @Query("SELECT * FROM video_meta")
    fun observeAllMeta(): Flow<List<VideoMetaEntity>>

    @Query("SELECT * FROM video_meta WHERE videoUri = :uri LIMIT 1")
    suspend fun getMetaByUri(uri: String): VideoMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeta(meta: VideoMetaEntity)

    @Query("UPDATE video_meta SET lastWatchedAt = 0, updatedAt = :now")
    suspend fun resetAllWatched(now: Long = System.currentTimeMillis())

    @Query("SELECT * FROM video_comments ORDER BY createdAt DESC")
    fun observeAllComments(): Flow<List<VideoCommentEntity>>

    @Query("SELECT * FROM video_comments WHERE videoUri = :uri ORDER BY createdAt DESC")
    fun observeCommentsForVideo(uri: String): Flow<List<VideoCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: VideoCommentEntity): Long

    @Query("DELETE FROM video_comments WHERE id = :commentId")
    suspend fun deleteCommentById(commentId: Long)

    @Query("SELECT * FROM picked_videos ORDER BY dateAddedSec DESC")
    fun observePickedVideos(): Flow<List<PickedVideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPickedVideos(videos: List<PickedVideoEntity>)

    @Query("DELETE FROM picked_videos WHERE videoUri = :uri")
    suspend fun deletePickedVideo(uri: String)
}
