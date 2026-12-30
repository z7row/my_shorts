package com.example.data.media

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.media.ThumbnailUtils
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.LruCache
import android.util.Size
import com.example.data.db.PickedVideoEntity
import com.example.model.ReelItem
import com.example.model.cleanVideoTitle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

class DeviceVideoScanner(private val context: Context) {

    // Limit concurrent thumbnail decodes so fast scrolling never spikes CPU/RAM
    private val thumbnailSemaphore = Semaphore(permits = 3)

    private val thumbnailCache: LruCache<String, Bitmap> =
        object : LruCache<String, Bitmap>(maxCacheSizeKb()) {
            override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
        }

    fun getCachedThumbnail(uriString: String): Bitmap? = thumbnailCache.get(uriString)

    suspend fun scanDeviceVideos(defaultFolderLabel: String): List<ReelItem> =
        withContext(Dispatchers.IO) {
            val results = mutableListOf<ReelItem>()
            val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } else {
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            }

            val projection = buildList {
                add(MediaStore.Video.Media._ID)
                add(MediaStore.Video.Media.DISPLAY_NAME)
                add(MediaStore.Video.Media.DURATION)
                add(MediaStore.Video.Media.DATE_ADDED)
                add(MediaStore.Video.Media.SIZE)
                add(MediaStore.Video.Media.WIDTH)
                add(MediaStore.Video.Media.HEIGHT)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    add(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                }
            }.toTypedArray()

            val sortOrder = "${MediaStore.Video.Media.DATE_ADDED} DESC"

            runCatching {
                context.contentResolver.query(
                    collection,
                    projection,
                    null,
                    null,
                    sortOrder,
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                    val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                    val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
                    val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                    val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
                    val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
                    val bucketCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        cursor.getColumnIndex(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                    } else {
                        -1
                    }

                    while (cursor.moveToNext()) {
                        coroutineContext.ensureActive()
                        val id = cursor.getLong(idCol)
                        val contentUri = ContentUris.withAppendedId(collection, id)
                        val rawName = cursor.getString(nameCol).orEmpty().ifBlank { "فيديو $id" }
                        val duration = cursor.getLong(durationCol).coerceAtLeast(0L)
                        val dateAdded = cursor.getLong(dateCol).coerceAtLeast(0L)
                        val size = cursor.getLong(sizeCol).coerceAtLeast(0L)
                        val width = cursor.getInt(widthCol).coerceAtLeast(0)
                        val height = cursor.getInt(heightCol).coerceAtLeast(0)
                        val folder = if (bucketCol >= 0) {
                            cursor.getString(bucketCol)?.takeIf { it.isNotBlank() } ?: defaultFolderLabel
                        } else {
                            defaultFolderLabel
                        }

                        if (size == 0L && duration == 0L) continue

                        results.add(
                            ReelItem(
                                uri = contentUri.toString(),
                                displayName = cleanVideoTitle(rawName),
                                folderName = folder,
                                durationMs = duration,
                                dateAddedSec = dateAdded,
                                sizeBytes = size,
                                width = width,
                                height = height,
                            ),
                        )
                    }
                }
            }
            results
        }

    suspend fun scanDevicePhotos(defaultFolderLabel: String): List<ReelItem> =
        withContext(Dispatchers.IO) {
            val results = mutableListOf<ReelItem>()
            val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }

            val projection = buildList {
                add(MediaStore.Images.Media._ID)
                add(MediaStore.Images.Media.DISPLAY_NAME)
                add(MediaStore.Images.Media.DATE_ADDED)
                add(MediaStore.Images.Media.SIZE)
                add(MediaStore.Images.Media.WIDTH)
                add(MediaStore.Images.Media.HEIGHT)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    add(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
                }
            }.toTypedArray()

            val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

            runCatching {
                context.contentResolver.query(
                    collection,
                    projection,
                    null,
                    null,
                    sortOrder,
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                    val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
                    val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                    val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
                    val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
                    val bucketCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        cursor.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
                    } else {
                        -1
                    }

                    while (cursor.moveToNext()) {
                        coroutineContext.ensureActive()
                        val id = cursor.getLong(idCol)
                        val contentUri = ContentUris.withAppendedId(collection, id)
                        val rawName = cursor.getString(nameCol).orEmpty().ifBlank { "صورة $id" }
                        val dateAdded = cursor.getLong(dateCol).coerceAtLeast(0L)
                        val size = cursor.getLong(sizeCol).coerceAtLeast(0L)
                        val width = cursor.getInt(widthCol).coerceAtLeast(0)
                        val height = cursor.getInt(heightCol).coerceAtLeast(0)
                        val folder = if (bucketCol >= 0) {
                            cursor.getString(bucketCol)?.takeIf { it.isNotBlank() } ?: defaultFolderLabel
                        } else {
                            defaultFolderLabel
                        }

                        if (size == 0L) continue

                        results.add(
                            ReelItem(
                                uri = contentUri.toString(),
                                displayName = cleanVideoTitle(rawName),
                                folderName = folder,
                                durationMs = 0L,
                                dateAddedSec = dateAdded,
                                sizeBytes = size,
                                width = width,
                                height = height,
                                mediaType = com.example.model.MediaType.IMAGE,
                            ),
                        )
                    }
                }
            }
            results
        }

    suspend fun inspectPickedUri(uri: Uri): PickedVideoEntity? = withContext(Dispatchers.IO) {
        runCatching {
            var displayName = "فيديو"
            var sizeBytes = 0L
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) {
                        cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let {
                            displayName = cleanVideoTitle(it)
                        }
                    }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        sizeBytes = cursor.getLong(sizeIdx).coerceAtLeast(0L)
                    }
                }
            }

            var durationMs = 0L
            var width = 0
            var height = 0
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                durationMs = retriever
                    .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L
                width = retriever
                    .extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                    ?.toIntOrNull() ?: 0
                height = retriever
                    .extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                    ?.toIntOrNull() ?: 0
            } catch (_: Exception) {
                // Keep defaults when metadata is unavailable
            } finally {
                runCatching { retriever.release() }
            }

            PickedVideoEntity(
                videoUri = uri.toString(),
                displayName = displayName,
                durationMs = durationMs,
                dateAddedSec = System.currentTimeMillis() / 1000L,
                sizeBytes = sizeBytes,
                width = width,
                height = height,
            )
        }.getOrNull()
    }

    suspend fun loadThumbnail(
        uriString: String,
        widthPx: Int = 300,
        heightPx: Int = 450,
    ): Bitmap? = withContext(Dispatchers.IO) {
        thumbnailCache.get(uriString)?.let { return@withContext it }

        thumbnailSemaphore.withPermit {
            // Re-check cache after acquiring permit
            thumbnailCache.get(uriString)?.let { return@withPermit it }
            coroutineContext.ensureActive()

            val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return@withPermit null
            val rawBitmap = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    context.contentResolver.loadThumbnail(uri, Size(widthPx, heightPx), null)
                } else if (uriString.contains("/images/")) {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val options = android.graphics.BitmapFactory.Options().apply {
                            inSampleSize = 4
                        }
                        android.graphics.BitmapFactory.decodeStream(stream, null, options)
                    }
                } else {
                    val retriever = MediaMetadataRetriever()
                    try {
                        retriever.setDataSource(context, uri)
                        retriever.getFrameAtTime(500_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                            ?.let { frame ->
                                ThumbnailUtils.extractThumbnail(
                                    frame,
                                    widthPx,
                                    heightPx,
                                    ThumbnailUtils.OPTIONS_RECYCLE_INPUT,
                                )
                            }
                    } finally {
                        runCatching { retriever.release() }
                    }
                }
            }.getOrNull() ?: return@withPermit null

            // Cap oversized bitmaps returned by some OEM ContentResolvers to keep RAM low
            val compactBitmap = downscaleIfNeeded(rawBitmap, maxDimension = maxOf(widthPx, heightPx))
            thumbnailCache.put(uriString, compactBitmap)
            compactBitmap
        }
    }

    private fun downscaleIfNeeded(source: Bitmap, maxDimension: Int): Bitmap {
        val largest = maxOf(source.width, source.height)
        if (largest <= maxDimension || largest <= 0) return source
        val scale = maxDimension.toFloat() / largest.toFloat()
        val targetW = (source.width * scale).toInt().coerceAtLeast(1)
        val targetH = (source.height * scale).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(source, targetW, targetH, true)
        if (scaled !== source) {
            source.recycle()
        }
        return scaled
    }

    private fun maxCacheSizeKb(): Int {
        val maxMemoryKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
        return (maxMemoryKb / 12).coerceIn(4 * 1024, 24 * 1024)
    }
}
