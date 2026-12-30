package com.example.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.ReelzyRepository
import com.example.model.AppTab
import com.example.model.MediaType
import com.example.model.PermissionStatus
import com.example.model.ReelComment
import com.example.model.ReelItem
import com.example.model.SavedFilter
import com.example.model.SortMode
import com.example.model.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReelzyUiState(
    val permissionStatus: PermissionStatus = PermissionStatus.CHECKING,
    val permissionDeniedOnce: Boolean = false,
    val currentTab: AppTab = AppTab.REELS,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val sortMode: SortMode = SortMode.NEWEST,
    val shuffleSeed: Int = 1,
    val mixVideoPercent: Int = 50,
    val selectedFolder: String? = null,
    val searchQuery: String = "",
    val savedFilter: SavedFilter = SavedFilter.BOOKMARKS,
    val isMuted: Boolean = false,
    val isZoomCrop: Boolean = true,
    val isRefreshing: Boolean = false,
    val focusedVideoUri: String? = null,
    val focusedRequestToken: Int = 0,
    val commentsSheetVideoUri: String? = null,
    val cycleResetBannerToken: Int = 0,
    val allVideos: List<ReelItem> = emptyList(),
    val feedVideos: List<ReelItem> = emptyList(),
    val feedPhotos: List<ReelItem> = emptyList(),
    val feedMix: List<ReelItem> = emptyList(),
    val libraryVideos: List<ReelItem> = emptyList(),
    val savedVideos: List<ReelItem> = emptyList(),
    val folders: List<String> = emptyList(),
    val bookmarkedCount: Int = 0,
    val likedCount: Int = 0,
    val commentedCount: Int = 0,
    val unwatchedVideoCount: Int = 0,
    val unwatchedPhotoCount: Int = 0,
    val unwatchedTotalCount: Int = 0,
)

private data class ReelzyControls(
    val permissionStatus: PermissionStatus = PermissionStatus.CHECKING,
    val permissionDeniedOnce: Boolean = false,
    val currentTab: AppTab = AppTab.REELS,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val sortMode: SortMode = SortMode.NEWEST,
    val shuffleSeed: Int = 1,
    val mixVideoPercent: Int = 50,
    val selectedFolder: String? = null,
    val searchQuery: String = "",
    val savedFilter: SavedFilter = SavedFilter.BOOKMARKS,
    val isMuted: Boolean = false,
    val isZoomCrop: Boolean = true,
    val isRefreshing: Boolean = false,
    val focusedVideoUri: String? = null,
    val focusedRequestToken: Int = 0,
    val commentsSheetVideoUri: String? = null,
    val videoQueueUris: List<String> = emptyList(),
    val photoQueueUris: List<String> = emptyList(),
    val mixQueueUris: List<String> = emptyList(),
    val queueGeneration: Int = 0,
    val cycleResetBannerToken: Int = 0,
)

@OptIn(ExperimentalCoroutinesApi::class)
class ReelzyViewModel(
    private val repository: ReelzyRepository,
    private val defaultFolderLabel: String,
) : ViewModel() {

    private val controls = MutableStateFlow(ReelzyControls())
    private val queueLock = Any()
    private var lockedVideoQueueUris: List<String> = emptyList()
    private var lockedPhotoQueueUris: List<String> = emptyList()
    private var lockedMixQueueUris: List<String> = emptyList()
    private var latestMediaSnapshot: List<ReelItem> = emptyList()

    private val _activeCommentsUri = MutableStateFlow<String?>(null)
    val activeComments: StateFlow<List<ReelComment>> = _activeCommentsUri
        .flatMapLatest { uri ->
            if (uri == null) flowOf(emptyList()) else repository.observeCommentsForVideo(uri)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val uiState: StateFlow<ReelzyUiState> = combine(
        repository.allReels,
        controls,
    ) { items, ctrl ->
        latestMediaSnapshot = items
        val byUri = items.associateBy { it.uri }
        val videosOnly = items.filter { it.mediaType == MediaType.VIDEO }
        val photosOnly = items.filter { it.mediaType == MediaType.IMAGE }

        // Lock each feed queue ONCE on first non-empty emission so watching an item
        // NEVER removes it from the active VerticalPager mid-session!
        val (videoUris, photoUris, mixUris) = synchronized(queueLock) {
            val vUris = when {
                ctrl.videoQueueUris.isNotEmpty() -> ctrl.videoQueueUris.also { lockedVideoQueueUris = it }
                lockedVideoQueueUris.isNotEmpty() -> lockedVideoQueueUris
                videosOnly.isNotEmpty() -> {
                    val unwatched = videosOnly.filter { it.lastWatchedAt == 0L }
                    val source = if (unwatched.isNotEmpty()) unwatched else videosOnly
                    sortItems(source, ctrl.sortMode, ctrl.shuffleSeed).map { it.uri }.also {
                        lockedVideoQueueUris = it
                    }
                }
                else -> emptyList()
            }

            val pUris = when {
                ctrl.photoQueueUris.isNotEmpty() -> ctrl.photoQueueUris.also { lockedPhotoQueueUris = it }
                lockedPhotoQueueUris.isNotEmpty() -> lockedPhotoQueueUris
                photosOnly.isNotEmpty() -> {
                    val unwatched = photosOnly.filter { it.lastWatchedAt == 0L }
                    val source = if (unwatched.isNotEmpty()) unwatched else photosOnly
                    sortItems(source, ctrl.sortMode, ctrl.shuffleSeed).map { it.uri }.also {
                        lockedPhotoQueueUris = it
                    }
                }
                else -> emptyList()
            }

            val mUris = when {
                ctrl.mixQueueUris.isNotEmpty() -> ctrl.mixQueueUris.also { lockedMixQueueUris = it }
                lockedMixQueueUris.isNotEmpty() -> lockedMixQueueUris
                items.isNotEmpty() -> {
                    val vSource = videosOnly.filter { it.lastWatchedAt == 0L }.ifEmpty { videosOnly }
                    val pSource = photosOnly.filter { it.lastWatchedAt == 0L }.ifEmpty { photosOnly }
                    buildMixQueue(
                        videos = sortItems(vSource, ctrl.sortMode, ctrl.shuffleSeed),
                        photos = sortItems(pSource, ctrl.sortMode, ctrl.shuffleSeed),
                        videoPercent = ctrl.mixVideoPercent,
                    ).map { it.uri }.also {
                        lockedMixQueueUris = it
                    }
                }
                else -> emptyList()
            }

            Triple(vUris, pUris, mUris)
        }

        val feedVideos = videoUris.mapNotNull { byUri[it] }
        val feedPhotos = photoUris.mapNotNull { byUri[it] }
        val feedMix = mixUris.mapNotNull { byUri[it] }

        val folders = items
            .map { it.folderName }
            .distinct()
            .sorted()

        val validFolder = ctrl.selectedFolder?.takeIf { it in folders }
        val normalizedQuery = ctrl.searchQuery.trim()
        val libraryItems = items
            .asSequence()
            .filter { validFolder == null || it.folderName == validFolder }
            .filter {
                normalizedQuery.isEmpty() ||
                    it.displayName.contains(normalizedQuery, ignoreCase = true) ||
                    it.folderName.contains(normalizedQuery, ignoreCase = true)
            }
            .sortedByDescending { it.dateAddedSec }
            .toList()

        val bookmarked = items.filter { it.isSaved }.sortedByDescending { it.savedAt }
        val liked = items.filter { it.isLiked }.sortedByDescending { it.likedAt }
        val commented = items.filter { it.commentCount > 0 }.sortedByDescending { it.commentCount }

        val savedVideos = when (ctrl.savedFilter) {
            SavedFilter.BOOKMARKS -> bookmarked
            SavedFilter.LIKES -> liked
            SavedFilter.COMMENTS -> commented
        }

        ReelzyUiState(
            permissionStatus = ctrl.permissionStatus,
            permissionDeniedOnce = ctrl.permissionDeniedOnce,
            currentTab = ctrl.currentTab,
            themeMode = ctrl.themeMode,
            sortMode = ctrl.sortMode,
            shuffleSeed = ctrl.shuffleSeed,
            mixVideoPercent = ctrl.mixVideoPercent,
            selectedFolder = validFolder,
            searchQuery = ctrl.searchQuery,
            savedFilter = ctrl.savedFilter,
            isMuted = ctrl.isMuted,
            isZoomCrop = ctrl.isZoomCrop,
            isRefreshing = ctrl.isRefreshing,
            focusedVideoUri = ctrl.focusedVideoUri,
            focusedRequestToken = ctrl.focusedRequestToken,
            commentsSheetVideoUri = ctrl.commentsSheetVideoUri,
            cycleResetBannerToken = ctrl.cycleResetBannerToken,
            allVideos = items,
            feedVideos = feedVideos,
            feedPhotos = feedPhotos,
            feedMix = feedMix,
            libraryVideos = libraryItems,
            savedVideos = savedVideos,
            folders = folders,
            bookmarkedCount = bookmarked.size,
            likedCount = liked.size,
            commentedCount = commented.size,
            unwatchedVideoCount = videosOnly.count { it.lastWatchedAt == 0L },
            unwatchedPhotoCount = photosOnly.count { it.lastWatchedAt == 0L },
            unwatchedTotalCount = items.count { it.lastWatchedAt == 0L },
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ReelzyUiState(),
        )

    private fun sortItems(
        source: List<ReelItem>,
        sortMode: SortMode,
        shuffleSeed: Int,
    ): List<ReelItem> {
        return when (sortMode) {
            SortMode.NEWEST -> source.sortedByDescending { it.dateAddedSec }
            SortMode.OLDEST -> source.sortedBy { it.dateAddedSec }
            SortMode.SHORTEST -> source.sortedBy { if (it.durationMs > 0L) it.durationMs else Long.MAX_VALUE }
            SortMode.SHUFFLE -> source.shuffled(kotlin.random.Random(shuffleSeed))
        }
    }

    /**
     * Smoothly interleaves videos and photos across the entire feed according to exact videoPercent (0..100).
     * Example: 75% video / 25% photo -> V, V, V, P, V, V, V, P...
     */
    private fun buildMixQueue(
        videos: List<ReelItem>,
        photos: List<ReelItem>,
        videoPercent: Int,
    ): List<ReelItem> {
        val clamped = videoPercent.coerceIn(0, 100)
        if (clamped == 100 || photos.isEmpty()) return videos
        if (clamped == 0 || videos.isEmpty()) return photos

        val ratio = clamped / 100.0
        val result = ArrayList<ReelItem>(videos.size + photos.size)
        var vIdx = 0
        var pIdx = 0
        var credit = 0.0

        while (vIdx < videos.size || pIdx < photos.size) {
            if (vIdx >= videos.size) {
                result.add(photos[pIdx++])
                continue
            }
            if (pIdx >= photos.size) {
                result.add(videos[vIdx++])
                continue
            }
            credit += ratio
            if (credit >= 1.0) {
                credit -= 1.0
                result.add(videos[vIdx++])
            } else {
                result.add(photos[pIdx++])
            }
        }
        return result
    }

    private fun rebuildLockedQueues(
        items: List<ReelItem>,
        sortMode: SortMode,
        shuffleSeed: Int,
        mixVideoPercent: Int,
    ) {
        viewModelScope.launch {
            val videosOnly = items.filter { it.mediaType == MediaType.VIDEO }
            val photosOnly = items.filter { it.mediaType == MediaType.IMAGE }

            val unwatchedVideos = videosOnly.filter { it.lastWatchedAt == 0L }
            val unwatchedPhotos = photosOnly.filter { it.lastWatchedAt == 0L }

            var resetTriggered = false
            val eligibleVideos = if (unwatchedVideos.isEmpty() && videosOnly.isNotEmpty()) {
                videosOnly
            } else {
                unwatchedVideos
            }
            val eligiblePhotos = if (unwatchedPhotos.isEmpty() && photosOnly.isNotEmpty()) {
                photosOnly
            } else {
                unwatchedPhotos
            }

            if (unwatchedVideos.isEmpty() && unwatchedPhotos.isEmpty() && items.isNotEmpty()) {
                repository.resetWatchedHistory()
                resetTriggered = true
            }

            val sortedV = sortItems(eligibleVideos, sortMode, shuffleSeed)
            val sortedP = sortItems(eligiblePhotos, sortMode, shuffleSeed)
            val mixed = buildMixQueue(sortedV, sortedP, mixVideoPercent)

            val vUris = sortedV.map { it.uri }
            val pUris = sortedP.map { it.uri }
            val mUris = mixed.map { it.uri }

            synchronized(queueLock) {
                lockedVideoQueueUris = vUris
                lockedPhotoQueueUris = pUris
                lockedMixQueueUris = mUris
            }

            controls.update { ctrl ->
                ctrl.copy(
                    videoQueueUris = vUris,
                    photoQueueUris = pUris,
                    mixQueueUris = mUris,
                    queueGeneration = ctrl.queueGeneration + 1,
                    cycleResetBannerToken = if (resetTriggered) {
                        ctrl.cycleResetBannerToken + 1
                    } else {
                        ctrl.cycleResetBannerToken
                    },
                )
            }
        }
    }

    fun updateMixVideoPercent(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        val current = controls.value
        val videosOnly = latestMediaSnapshot.filter { it.mediaType == MediaType.VIDEO }
        val photosOnly = latestMediaSnapshot.filter { it.mediaType == MediaType.IMAGE }
        val vSource = videosOnly.filter { it.lastWatchedAt == 0L }.ifEmpty { videosOnly }
        val pSource = photosOnly.filter { it.lastWatchedAt == 0L }.ifEmpty { photosOnly }
        val newMixUris = buildMixQueue(
            videos = sortItems(vSource, current.sortMode, current.shuffleSeed),
            photos = sortItems(pSource, current.sortMode, current.shuffleSeed),
            videoPercent = clamped,
        ).map { it.uri }

        synchronized(queueLock) {
            lockedMixQueueUris = newMixUris
        }
        controls.update {
            it.copy(
                mixVideoPercent = clamped,
                mixQueueUris = newMixUris,
                queueGeneration = it.queueGeneration + 1,
            )
        }
    }

    fun onPermissionEvaluated(status: PermissionStatus, deniedByUser: Boolean = false) {
        controls.update {
            it.copy(
                permissionStatus = status,
                permissionDeniedOnce = if (deniedByUser) true else it.permissionDeniedOnce,
            )
        }
        if (status == PermissionStatus.FULL || status == PermissionStatus.PARTIAL) {
            refreshMedia()
        } else {
            repository.clearScannedVideos()
        }
    }

    fun refreshMedia() {
        viewModelScope.launch {
            controls.update { it.copy(isRefreshing = true) }
            repository.refreshDeviceMedia(defaultFolderLabel)
            val current = controls.value
            if (latestMediaSnapshot.isNotEmpty()) {
                rebuildLockedQueues(
                    items = latestMediaSnapshot,
                    sortMode = current.sortMode,
                    shuffleSeed = current.shuffleSeed,
                    mixVideoPercent = current.mixVideoPercent,
                )
            } else {
                synchronized(queueLock) {
                    lockedVideoQueueUris = emptyList()
                    lockedPhotoQueueUris = emptyList()
                    lockedMixQueueUris = emptyList()
                }
                controls.update {
                    it.copy(
                        videoQueueUris = emptyList(),
                        photoQueueUris = emptyList(),
                        mixQueueUris = emptyList(),
                    )
                }
            }
            controls.update { it.copy(isRefreshing = false) }
        }
    }

    fun onMediaWatched(uri: String) {
        viewModelScope.launch {
            val target = latestMediaSnapshot.firstOrNull { it.uri == uri } ?: return@launch
            if (target.lastWatchedAt == 0L) {
                repository.markVideoWatched(uri)
                val remaining = latestMediaSnapshot.count {
                    it.uri != uri && it.lastWatchedAt == 0L
                }
                if (remaining == 0 && latestMediaSnapshot.isNotEmpty()) {
                    repository.resetWatchedHistory()
                    controls.update { it.copy(cycleResetBannerToken = it.cycleResetBannerToken + 1) }
                }
            }
        }
    }

    fun onVideosPicked(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            repository.addPickedVideos(uris)
            val firstUri = uris.first().toString()
            val (updatedVideos, updatedMix) = synchronized(queueLock) {
                val baseV = lockedVideoQueueUris.ifEmpty { controls.value.videoQueueUris }
                val baseM = lockedMixQueueUris.ifEmpty { controls.value.mixQueueUris }
                val newV = (listOf(firstUri) + baseV.filterNot { it == firstUri })
                val newM = (listOf(firstUri) + baseM.filterNot { it == firstUri })
                lockedVideoQueueUris = newV
                lockedMixQueueUris = newM
                newV to newM
            }
            controls.update { ctrl ->
                ctrl.copy(
                    currentTab = AppTab.REELS,
                    videoQueueUris = updatedVideos,
                    mixQueueUris = updatedMix,
                    queueGeneration = ctrl.queueGeneration + 1,
                    focusedVideoUri = firstUri,
                    focusedRequestToken = ctrl.focusedRequestToken + 1,
                )
            }
        }
    }

    fun selectTab(tab: AppTab) {
        controls.update { it.copy(currentTab = tab) }
    }

    fun cycleThemeMode(currentlyDark: Boolean) {
        controls.update {
            val next = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
            it.copy(themeMode = next)
        }
    }

    fun selectSortMode(mode: SortMode) {
        val current = controls.value
        val nextSeed = if (mode == SortMode.SHUFFLE) current.shuffleSeed + 1 else current.shuffleSeed
        controls.update { it.copy(sortMode = mode, shuffleSeed = nextSeed) }
        rebuildLockedQueues(
            items = latestMediaSnapshot,
            sortMode = mode,
            shuffleSeed = nextSeed,
            mixVideoPercent = current.mixVideoPercent,
        )
    }

    fun selectFolder(folder: String?) {
        controls.update { it.copy(selectedFolder = folder) }
    }

    fun updateSearchQuery(query: String) {
        controls.update { it.copy(searchQuery = query) }
    }

    fun selectSavedFilter(filter: SavedFilter) {
        controls.update { it.copy(savedFilter = filter) }
    }

    fun toggleMute() {
        controls.update { it.copy(isMuted = !it.isMuted) }
    }

    fun toggleZoomCrop() {
        controls.update { it.copy(isZoomCrop = !it.isZoomCrop) }
    }

    fun toggleLike(uri: String, forceLike: Boolean = false) {
        viewModelScope.launch {
            repository.toggleLike(uri, forceLike = forceLike)
        }
    }

    fun toggleSave(uri: String) {
        viewModelScope.launch {
            repository.toggleSave(uri)
        }
    }

    fun openVideoInReels(uri: String) {
        val item = latestMediaSnapshot.firstOrNull { it.uri == uri }
        if (item?.mediaType == MediaType.IMAGE) {
            controls.update { ctrl ->
                val updatedPhotos = synchronized(queueLock) {
                    val base = lockedPhotoQueueUris.ifEmpty {
                        latestMediaSnapshot.filter { it.mediaType == MediaType.IMAGE }.map { it.uri }
                    }
                    val u = if (uri in base) base else listOf(uri) + base
                    lockedPhotoQueueUris = u
                    u
                }
                ctrl.copy(
                    currentTab = AppTab.PHOTOS,
                    photoQueueUris = updatedPhotos,
                    queueGeneration = ctrl.queueGeneration + 1,
                    focusedVideoUri = uri,
                    focusedRequestToken = ctrl.focusedRequestToken + 1,
                )
            }
        } else {
            controls.update { ctrl ->
                val updatedVideos = synchronized(queueLock) {
                    val base = lockedVideoQueueUris.ifEmpty {
                        latestMediaSnapshot.filter { it.mediaType == MediaType.VIDEO }.map { it.uri }
                    }
                    val u = if (uri in base) base else listOf(uri) + base
                    lockedVideoQueueUris = u
                    u
                }
                ctrl.copy(
                    currentTab = AppTab.REELS,
                    videoQueueUris = updatedVideos,
                    queueGeneration = ctrl.queueGeneration + 1,
                    focusedVideoUri = uri,
                    focusedRequestToken = ctrl.focusedRequestToken + 1,
                )
            }
        }
    }

    fun clearFocusedRequest() {
        controls.update { it.copy(focusedVideoUri = null) }
    }

    fun openCommentsSheet(uri: String) {
        _activeCommentsUri.value = uri
        controls.update { it.copy(commentsSheetVideoUri = uri) }
    }

    fun closeCommentsSheet() {
        _activeCommentsUri.value = null
        controls.update { it.copy(commentsSheetVideoUri = null) }
    }

    fun addComment(uri: String, text: String) {
        viewModelScope.launch {
            repository.addComment(uri, text)
        }
    }

    fun deleteComment(commentId: Long) {
        viewModelScope.launch {
            repository.deleteComment(commentId)
        }
    }

    fun getCachedThumbnail(uri: String): Bitmap? =
        repository.getCachedThumbnail(uri)

    suspend fun loadThumbnail(uri: String, widthPx: Int = 220, heightPx: Int = 330): Bitmap? =
        repository.loadThumbnail(uri, widthPx, heightPx)

    class Factory(
        private val repository: ReelzyRepository,
        private val defaultFolderLabel: String,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReelzyViewModel(repository, defaultFolderLabel) as T
        }
    }
}
