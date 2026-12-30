package com.example.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesomeMotion
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.AppTab
import com.example.model.PermissionStatus
import com.example.ui.components.CommentsSheet
import com.example.ui.components.TikTokBottomBar
import com.example.ui.components.TikTokCreateButton
import com.example.ui.components.TikTokLoadingSpinner
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PermissionScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.theme.TikTokColors
import com.example.ui.theme.TikTokText

private data class RailDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val RailDestinations = listOf(
    RailDestination(
        tab = AppTab.REELS,
        labelRes = R.string.tab_reels,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "rail_tab_reels",
    ),
    RailDestination(
        tab = AppTab.PHOTOS,
        labelRes = R.string.tab_photos,
        selectedIcon = Icons.Rounded.PhotoLibrary,
        unselectedIcon = Icons.Outlined.PhotoLibrary,
        testTag = "rail_tab_photos",
    ),
    RailDestination(
        tab = AppTab.MIX,
        labelRes = R.string.tab_mix,
        selectedIcon = Icons.Rounded.AutoAwesomeMotion,
        unselectedIcon = Icons.Outlined.AutoAwesomeMotion,
        testTag = "rail_tab_mix",
    ),
    RailDestination(
        tab = AppTab.LIBRARY,
        labelRes = R.string.tab_library,
        selectedIcon = Icons.Rounded.Search,
        unselectedIcon = Icons.Outlined.Search,
        testTag = "rail_tab_library",
    ),
    RailDestination(
        tab = AppTab.SAVED,
        labelRes = R.string.tab_saved,
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "rail_tab_saved",
    ),
)

@Composable
fun ReelzyRoot(viewModel: ReelzyViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activeComments by viewModel.activeComments.collectAsStateWithLifecycle()

    val mediaPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { _ ->
        val updated = evaluateMediaPermission(context)
        viewModel.onPermissionEvaluated(
            status = updated,
            deniedByUser = updated == PermissionStatus.DENIED,
        )
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.onVideosPicked(uris)
        }
    }

    val requestPermissionsAction = {
        mediaPermissionLauncher.launch(requiredMediaPermissions())
    }

    val launchPickerAction: () -> Unit = {
        val mediaType = when (state.currentTab) {
            AppTab.PHOTOS -> ActivityResultContracts.PickVisualMedia.ImageOnly
            AppTab.MIX -> ActivityResultContracts.PickVisualMedia.ImageAndVideo
            else -> ActivityResultContracts.PickVisualMedia.VideoOnly
        }
        photoPickerLauncher.launch(PickVisualMediaRequest(mediaType))
    }

    val openAppSettingsAction = {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        )
        context.startActivity(intent)
    }

    LaunchedEffect(Unit) {
        viewModel.onPermissionEvaluated(evaluateMediaPermission(context))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onPermissionEvaluated(evaluateMediaPermission(context))
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = state.currentTab != AppTab.REELS && state.commentsSheetVideoUri == null) {
        viewModel.selectTab(AppTab.REELS)
    }

    val hasAnyAccess = state.permissionStatus == PermissionStatus.FULL ||
        state.permissionStatus == PermissionStatus.PARTIAL ||
        state.allVideos.isNotEmpty()

    when {
        state.permissionStatus == PermissionStatus.CHECKING -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TikTokColors.Canvas),
                contentAlignment = Alignment.Center,
            ) {
                TikTokLoadingSpinner()
            }
        }

        !hasAnyAccess -> {
            PermissionScreen(
                deniedOnce = state.permissionDeniedOnce,
                onRequestPermission = requestPermissionsAction,
                onPickVideosManually = launchPickerAction,
                onOpenSettings = openAppSettingsAction,
            )
        }

        else -> {
            val isFullscreenFeed = (state.currentTab == AppTab.REELS && state.feedVideos.isNotEmpty()) ||
                (state.currentTab == AppTab.PHOTOS && state.feedPhotos.isNotEmpty()) ||
                (state.currentTab == AppTab.MIX && state.feedMix.isNotEmpty())

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TikTokColors.Canvas),
            ) {
                val useRail = maxWidth >= 700.dp

                if (useRail) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(TikTokColors.Canvas),
                    ) {
                        NavigationRail(
                            containerColor = TikTokColors.Canvas,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            TikTokCreateButton(onClick = launchPickerAction)
                            RailDestinations.forEach { dest ->
                                val selected = state.currentTab == dest.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = TikTokText.Tab,
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = TikTokColors.TextPrimary,
                                        selectedTextColor = TikTokColors.TextPrimary,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = TikTokColors.TextPrimary.copy(alpha = 0.55f),
                                        unselectedTextColor = TikTokColors.TextPrimary.copy(alpha = 0.55f),
                                    ),
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }

                        MainTabContent(
                            state = state,
                            viewModel = viewModel,
                            innerPadding = WindowInsets.navigationBars.asPaddingValues(),
                            onPickVideos = launchPickerAction,
                            onManagePartialAccess = requestPermissionsAction,
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    // 54.dp bottom bar height + system navigation inset
                    val bottomBarContentPadding = PaddingValues(bottom = 54.dp + navBarBottom)

                    Box(modifier = Modifier.fillMaxSize()) {
                        // Content renders edge-to-edge behind the transparent TikTokBottomBar
                        MainTabContent(
                            state = state,
                            viewModel = viewModel,
                            innerPadding = bottomBarContentPadding,
                            onPickVideos = launchPickerAction,
                            onManagePartialAccess = requestPermissionsAction,
                            modifier = Modifier.fillMaxSize(),
                        )

                        TikTokBottomBar(
                            selectedTab = state.currentTab,
                            onSelectTab = viewModel::selectTab,
                            onCreate = launchPickerAction,
                            isOnFeed = isFullscreenFeed,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }

                val commentVideoUri = state.commentsSheetVideoUri
                if (commentVideoUri != null) {
                    val targetVideo = state.allVideos.firstOrNull { it.uri == commentVideoUri }
                    CommentsSheet(
                        videoTitle = targetVideo?.displayName.orEmpty(),
                        comments = activeComments,
                        onAddComment = { text -> viewModel.addComment(commentVideoUri, text) },
                        onDeleteComment = { id -> viewModel.deleteComment(id) },
                        onDismiss = { viewModel.closeCommentsSheet() },
                    )
                }
            }
        }
    }
}

@Composable
private fun MainTabContent(
    state: ReelzyUiState,
    viewModel: ReelzyViewModel,
    innerPadding: PaddingValues,
    onPickVideos: () -> Unit,
    onManagePartialAccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        when (state.currentTab) {
            AppTab.REELS -> key(AppTab.REELS) {
                ReelsScreen(
                    videos = state.feedVideos,
                    currentTab = AppTab.REELS,
                    onSelectTab = viewModel::selectTab,
                    permissionStatus = state.permissionStatus,
                    sortMode = state.sortMode,
                    isMuted = state.isMuted,
                    isZoomCrop = state.isZoomCrop,
                    isTabActive = true,
                    focusedVideoUri = state.focusedVideoUri,
                    focusedRequestToken = state.focusedRequestToken,
                    onFocusedHandled = viewModel::clearFocusedRequest,
                    onSelectSortMode = viewModel::selectSortMode,
                    onToggleMute = viewModel::toggleMute,
                    onToggleZoomCrop = viewModel::toggleZoomCrop,
                    onToggleLike = viewModel::toggleLike,
                    onToggleSave = viewModel::toggleSave,
                    onOpenComments = viewModel::openCommentsSheet,
                    onMediaWatched = viewModel::onMediaWatched,
                    unwatchedCount = state.unwatchedVideoCount,
                    cycleResetBannerToken = state.cycleResetBannerToken,
                    onPickVideos = onPickVideos,
                    onRefresh = viewModel::refreshMedia,
                    onManagePartialAccess = onManagePartialAccess,
                    getCachedThumbnail = viewModel::getCachedThumbnail,
                    loadThumbnail = { uri -> viewModel.loadThumbnail(uri, 270, 480) },
                    bottomPadding = innerPadding,
                    emptyTitleRes = R.string.reels_empty_title,
                    emptySubtitleRes = R.string.reels_empty_subtitle,
                    showSortShortest = true,
                    enableVideoPlayback = true,
                    showMixRatioControl = false,
                )
            }

            AppTab.PHOTOS -> key(AppTab.PHOTOS) {
                ReelsScreen(
                    videos = state.feedPhotos,
                    currentTab = AppTab.PHOTOS,
                    onSelectTab = viewModel::selectTab,
                    permissionStatus = state.permissionStatus,
                    sortMode = state.sortMode,
                    isMuted = state.isMuted,
                    isZoomCrop = state.isZoomCrop,
                    isTabActive = true,
                    focusedVideoUri = state.focusedVideoUri,
                    focusedRequestToken = state.focusedRequestToken,
                    onFocusedHandled = viewModel::clearFocusedRequest,
                    onSelectSortMode = viewModel::selectSortMode,
                    onToggleMute = viewModel::toggleMute,
                    onToggleZoomCrop = viewModel::toggleZoomCrop,
                    onToggleLike = viewModel::toggleLike,
                    onToggleSave = viewModel::toggleSave,
                    onOpenComments = viewModel::openCommentsSheet,
                    onMediaWatched = viewModel::onMediaWatched,
                    unwatchedCount = state.unwatchedPhotoCount,
                    cycleResetBannerToken = state.cycleResetBannerToken,
                    onPickVideos = onPickVideos,
                    onRefresh = viewModel::refreshMedia,
                    onManagePartialAccess = onManagePartialAccess,
                    getCachedThumbnail = viewModel::getCachedThumbnail,
                    loadThumbnail = { uri -> viewModel.loadThumbnail(uri, 270, 480) },
                    bottomPadding = innerPadding,
                    emptyTitleRes = R.string.photos_empty_title,
                    emptySubtitleRes = R.string.photos_empty_subtitle,
                    showSortShortest = false,
                    enableVideoPlayback = false,
                    showMixRatioControl = false,
                )
            }

            AppTab.MIX -> key(AppTab.MIX) {
                ReelsScreen(
                    videos = state.feedMix,
                    currentTab = AppTab.MIX,
                    onSelectTab = viewModel::selectTab,
                    permissionStatus = state.permissionStatus,
                    sortMode = state.sortMode,
                    isMuted = state.isMuted,
                    isZoomCrop = state.isZoomCrop,
                    isTabActive = true,
                    focusedVideoUri = state.focusedVideoUri,
                    focusedRequestToken = state.focusedRequestToken,
                    onFocusedHandled = viewModel::clearFocusedRequest,
                    onSelectSortMode = viewModel::selectSortMode,
                    onToggleMute = viewModel::toggleMute,
                    onToggleZoomCrop = viewModel::toggleZoomCrop,
                    onToggleLike = viewModel::toggleLike,
                    onToggleSave = viewModel::toggleSave,
                    onOpenComments = viewModel::openCommentsSheet,
                    onMediaWatched = viewModel::onMediaWatched,
                    unwatchedCount = state.unwatchedTotalCount,
                    cycleResetBannerToken = state.cycleResetBannerToken,
                    onPickVideos = onPickVideos,
                    onRefresh = viewModel::refreshMedia,
                    onManagePartialAccess = onManagePartialAccess,
                    getCachedThumbnail = viewModel::getCachedThumbnail,
                    loadThumbnail = { uri -> viewModel.loadThumbnail(uri, 270, 480) },
                    bottomPadding = innerPadding,
                    emptyTitleRes = R.string.mix_empty_title,
                    emptySubtitleRes = R.string.mix_empty_subtitle,
                    showSortShortest = true,
                    enableVideoPlayback = true,
                    showMixRatioControl = true,
                    mixVideoPercent = state.mixVideoPercent,
                    onMixVideoPercentChange = viewModel::updateMixVideoPercent,
                )
            }

            AppTab.LIBRARY -> LibraryScreen(
                videos = state.libraryVideos,
                folders = state.folders,
                selectedFolder = state.selectedFolder,
                searchQuery = state.searchQuery,
                onSearchChange = viewModel::updateSearchQuery,
                onSelectFolder = viewModel::selectFolder,
                onVideoClick = viewModel::openVideoInReels,
                onPickVideos = onPickVideos,
                onRefresh = viewModel::refreshMedia,
                getCachedThumbnail = viewModel::getCachedThumbnail,
                loadThumbnail = { uri -> viewModel.loadThumbnail(uri, 220, 330) },
                bottomPadding = innerPadding,
            )

            AppTab.SAVED -> SavedScreen(
                videos = state.savedVideos,
                selectedFilter = state.savedFilter,
                bookmarkedCount = state.bookmarkedCount,
                likedCount = state.likedCount,
                commentedCount = state.commentedCount,
                onSelectFilter = viewModel::selectSavedFilter,
                onVideoClick = viewModel::openVideoInReels,
                onOpenComments = viewModel::openCommentsSheet,
                getCachedThumbnail = viewModel::getCachedThumbnail,
                loadThumbnail = { uri -> viewModel.loadThumbnail(uri, 220, 330) },
                bottomPadding = innerPadding,
            )
        }
    }
}

private fun requiredMediaPermissions(): Array<String> {
    return when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> arrayOf(
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
        )

        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_IMAGES,
        )

        else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
}

private fun evaluateMediaPermission(context: Context): PermissionStatus {
    return when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> {
            val fullVideo = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_MEDIA_VIDEO,
            ) == PackageManager.PERMISSION_GRANTED
            val partial = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
            ) == PackageManager.PERMISSION_GRANTED
            when {
                fullVideo -> PermissionStatus.FULL
                partial -> PermissionStatus.PARTIAL
                else -> PermissionStatus.DENIED
            }
        }

        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
            val video = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_MEDIA_VIDEO,
            ) == PackageManager.PERMISSION_GRANTED
            if (video) PermissionStatus.FULL else PermissionStatus.DENIED
        }

        else -> {
            val storage = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_EXTERNAL_STORAGE,
            ) == PackageManager.PERMISSION_GRANTED
            if (storage) PermissionStatus.FULL else PermissionStatus.DENIED
        }
    }
}
