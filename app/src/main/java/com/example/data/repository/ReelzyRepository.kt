package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import com.example.data.db.ReelzyDao
import com.example.data.db.VideoCommentEntity
import com.example.data.db.VideoMetaEntity
import com.example.data.media.DeviceVideoScanner
import com.example.model.MediaType
import com.example.model.ReelComment
import com.example.model.ReelItem
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class ReelzyRepository(
    private val context: Context,
    private val dao: ReelzyDao,
    private val scanner: DeviceVideoScanner,
) {
    private val scannedMedia = MutableStateFlow<List<ReelItem>>(emptyList())

    val allReels: Flow<List<ReelItem>> = combine(
        scannedMedia,
        dao.observePickedVideos(),
        dao.observeAllMeta(),
        dao.observeAllComments(),
    ) { deviceItems, pickedEntities, metaList, commentList ->
        val metaByUri = metaList.associateBy { it.videoUri }
        val commentsByUri = commentList.groupBy { it.videoUri }

        val mergedMap = LinkedHashMap<String, ReelItem>(deviceItems.size + pickedEntities.size)
        deviceItems.forEach { mergedMap[it.uri] = it }

        pickedEntities.forEach { entity ->
            if (!mergedMap.containsKey(entity.videoUri)) {
                mergedMap[entity.videoUri] = ReelItem(
                    uri = entity.videoUri,
                    displayName = entity.displayName,
                    folderName = "مختاراتي",
                    durationMs = entity.durationMs,
                    dateAddedSec = entity.dateAddedSec,
                    sizeBytes = entity.sizeBytes,
                    width = entity.width,
                    height = entity.height,
                    mediaType = MediaType.VIDEO,
                    isPickedManually = true,
                )
            }
        }

        mergedMap.values.map { item ->
            val meta = metaByUri[item.uri]
            val comments = commentsByUri[item.uri].orEmpty()
            item.copy(
                isLiked = meta?.isLiked ?: false,
                isSaved = meta?.isSaved ?: false,
                likedAt = meta?.likedAt ?: 0L,
                savedAt = meta?.savedAt ?: 0L,
                lastWatchedAt = meta?.lastWatchedAt ?: 0L,
                commentCount = comments.size,
                latestCommentPreview = comments.firstOrNull()?.text,
            )
        }
    }

    suspend fun refreshDeviceMedia(defaultFolderLabel: String): Int = coroutineScope {
        val videosDeferred = async { scanner.scanDeviceVideos(defaultFolderLabel) }
        val photosDeferred = async { scanner.scanDevicePhotos(defaultFolderLabel) }
        val combined = videosDeferred.await() + photosDeferred.await()
        scannedMedia.value = combined
        combined.size
    }

    fun clearScannedVideos() {
        scannedMedia.value = emptyList()
    }

    suspend fun addPickedVideos(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val entities = uris.mapNotNull { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            scanner.inspectPickedUri(uri)
        }
        if (entities.isNotEmpty()) {
            dao.insertPickedVideos(entities)
        }
    }

    suspend fun toggleLike(videoUri: String, forceLike: Boolean = false) {
        val existing = dao.getMetaByUri(videoUri)
        val now = System.currentTimeMillis()
        val newLiked = if (forceLike) true else !(existing?.isLiked ?: false)
        dao.upsertMeta(
            VideoMetaEntity(
                videoUri = videoUri,
                isLiked = newLiked,
                isSaved = existing?.isSaved ?: false,
                likedAt = if (newLiked) now else 0L,
                savedAt = existing?.savedAt ?: 0L,
                lastWatchedAt = existing?.lastWatchedAt ?: 0L,
                updatedAt = now,
            ),
        )
    }

    suspend fun toggleSave(videoUri: String) {
        val existing = dao.getMetaByUri(videoUri)
        val now = System.currentTimeMillis()
        val newSaved = !(existing?.isSaved ?: false)
        dao.upsertMeta(
            VideoMetaEntity(
                videoUri = videoUri,
                isLiked = existing?.isLiked ?: false,
                isSaved = newSaved,
                likedAt = existing?.likedAt ?: 0L,
                savedAt = if (newSaved) now else 0L,
                lastWatchedAt = existing?.lastWatchedAt ?: 0L,
                updatedAt = now,
            ),
        )
    }

    suspend fun markVideoWatched(videoUri: String) {
        val existing = dao.getMetaByUri(videoUri)
        val now = System.currentTimeMillis()
        dao.upsertMeta(
            VideoMetaEntity(
                videoUri = videoUri,
                isLiked = existing?.isLiked ?: false,
                isSaved = existing?.isSaved ?: false,
                likedAt = existing?.likedAt ?: 0L,
                savedAt = existing?.savedAt ?: 0L,
                lastWatchedAt = now,
                updatedAt = now,
            ),
        )
    }

    suspend fun resetWatchedHistory() {
        dao.resetAllWatched()
    }

    fun observeCommentsForVideo(videoUri: String): Flow<List<ReelComment>> =
        dao.observeCommentsForVideo(videoUri).map { entities ->
            entities.map {
                ReelComment(
                    id = it.id,
                    videoUri = it.videoUri,
                    text = it.text,
                    createdAt = it.createdAt,
                )
            }
        }

    suspend fun addComment(videoUri: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        dao.insertComment(
            VideoCommentEntity(
                videoUri = videoUri,
                text = clean,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteComment(commentId: Long) {
        dao.deleteCommentById(commentId)
    }

    fun getCachedThumbnail(uriString: String): Bitmap? =
        scanner.getCachedThumbnail(uriString)

    suspend fun loadThumbnail(uriString: String, widthPx: Int = 220, heightPx: Int = 330): Bitmap? =
        scanner.loadThumbnail(uriString, widthPx, heightPx)
}
