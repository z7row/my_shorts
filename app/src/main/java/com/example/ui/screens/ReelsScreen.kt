package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import android.view.LayoutInflater
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.R
import com.example.model.AppTab
import com.example.model.MediaType
import com.example.model.PermissionStatus
import com.example.model.ReelItem
import com.example.model.SortMode
import com.example.model.formatDuration
import com.example.ui.components.HeartBurst
import com.example.ui.components.HeartBurstView
import com.example.ui.components.MixRatioControlPanel
import com.example.ui.components.MixRatioTogglePill
import com.example.ui.components.TikTokLoadingSpinner
import com.example.ui.components.TikTokTopFeedTabs
import com.example.ui.components.VideoThumbnail
import com.example.ui.theme.ReelzySpacing
import com.example.ui.theme.TikTokColors
import com.example.ui.theme.TikTokText
import com.example.ui.theme.onVideo
import com.example.ui.theme.tiktokIconShadow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(UnstableApi::class)
@Composable
fun ReelsScreen(
    videos: List<ReelItem>,
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    permissionStatus: PermissionStatus,
    sortMode: SortMode,
    isMuted: Boolean,
    isZoomCrop: Boolean,
    isTabActive: Boolean,
    focusedVideoUri: String?,
    focusedRequestToken: Int,
    onFocusedHandled: () -> Unit,
    onSelectSortMode: (SortMode) -> Unit,
    onToggleMute: () -> Unit,
    onToggleZoomCrop: () -> Unit,
    onToggleLike: (String, Boolean) -> Unit,
    onToggleSave: (String) -> Unit,
    onOpenComments: (String) -> Unit,
    onMediaWatched: (String) -> Unit,
    unwatchedCount: Int,
    cycleResetBannerToken: Int,
    onPickVideos: () -> Unit,
    onRefresh: () -> Unit,
    onManagePartialAccess: () -> Unit,
    getCachedThumbnail: (String) -> Bitmap?,
    loadThumbnail: suspend (String) -> Bitmap?,
    bottomPadding: PaddingValues,
    emptyTitleRes: Int = R.string.reels_empty_title,
    emptySubtitleRes: Int = R.string.reels_empty_subtitle,
    showSortShortest: Boolean = true,
    enableVideoPlayback: Boolean = true,
    showMixRatioControl: Boolean = false,
    mixVideoPercent: Int = 50,
    onMixVideoPercentChange: (Int) -> Unit = {},
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current
    val baseDensity = LocalDensity.current

    if (videos.isEmpty()) {
        EmptyReelsState(
            currentTab = currentTab,
            onSelectTab = onSelectTab,
            permissionStatus = permissionStatus,
            titleRes = emptyTitleRes,
            subtitleRes = emptySubtitleRes,
            onPickVideos = onPickVideos,
            onRefresh = onRefresh,
            bottomPadding = bottomPadding,
        )
        return
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { videos.size })
    var mixPanelExpanded by remember { mutableStateOf(false) }
    var lastMixPercent by remember { mutableIntStateOf(mixVideoPercent) }
    val hearts = remember { mutableStateListOf<HeartBurst>() }

    // Scroll back to top smoothly when the user changes Mix ratio
    LaunchedEffect(mixVideoPercent, showMixRatioControl) {
        if (showMixRatioControl && mixVideoPercent != lastMixPercent) {
            lastMixPercent = mixVideoPercent
            if (videos.isNotEmpty()) {
                pagerState.scrollToPage(0)
            }
        }
    }

    // Jump to requested item when tapped from Library or Saved tab
    LaunchedEffect(focusedRequestToken, videos) {
        if (focusedVideoUri != null) {
            val targetIndex = videos.indexOfFirst { it.uri == focusedVideoUri }
            if (targetIndex >= 0) {
                pagerState.scrollToPage(targetIndex)
            }
            onFocusedHandled()
        }
    }

    // Clamp page index if list shrinks
    LaunchedEffect(videos.size) {
        if (pagerState.currentPage >= videos.size && videos.isNotEmpty()) {
            pagerState.scrollToPage(videos.lastIndex)
        }
    }

    // Dual lean ExoPlayer pool (Photos tab allocates ZERO ExoPlayers!)
    val players = remember(enableVideoPlayback) {
        if (enableVideoPlayback) {
            listOf(buildLeanExoPlayer(context), buildLeanExoPlayer(context))
        } else {
            emptyList()
        }
    }
    val slotUri = remember { mutableStateListOf<String?>(null, null) }
    val slotFirstFrame = remember { mutableStateListOf(false, false) }
    val slotError = remember { mutableStateListOf(false, false) }
    val slotBuffering = remember { mutableStateListOf(false, false) }

    var activeSlot by remember { mutableIntStateOf(0) }
    var settledIndex by remember { mutableIntStateOf(pagerState.settledPage.coerceIn(0, videos.lastIndex)) }
    var lastSettledIndex by remember { mutableIntStateOf(settledIndex) }
    var movingForward by remember { mutableStateOf(true) }
    var isLifecycleStarted by remember { mutableStateOf(true) }
    var isUserPaused by remember { mutableStateOf(false) }
    var showCycleBanner by remember { mutableStateOf(false) }

    LaunchedEffect(cycleResetBannerToken) {
        if (cycleResetBannerToken > 0) {
            showCycleBanner = true
            delay(2800L)
            showCycleBanner = false
        }
    }

    LaunchedEffect(pagerState, videos.size) {
        snapshotFlow {
            if (!pagerState.isScrollInProgress) pagerState.currentPage else pagerState.settledPage
        }
            .distinctUntilChanged()
            .collect { target ->
                val clamped = target.coerceIn(0, (videos.size - 1).coerceAtLeast(0))
                if (clamped != settledIndex) {
                    movingForward = clamped >= lastSettledIndex
                    lastSettledIndex = settledIndex
                    settledIndex = clamped
                }
            }
    }

    val settledVideo = videos.getOrNull(settledIndex) ?: videos.first()
    val isCurrentImage = !enableVideoPlayback || settledVideo.mediaType == MediaType.IMAGE

    // Mark item watched silently after 750ms
    LaunchedEffect(settledVideo.uri, isTabActive, isLifecycleStarted, pagerState.isScrollInProgress) {
        if (!isTabActive || !isLifecycleStarted || pagerState.isScrollInProgress) return@LaunchedEffect
        delay(750L)
        onMediaWatched(settledVideo.uri)
    }

    // Instant swap to preloaded player (0ms!) or prepare active slot; pause both on image items
    LaunchedEffect(settledVideo.uri, settledVideo.mediaType, isTabActive, players) {
        if (!isTabActive || players.isEmpty()) return@LaunchedEffect

        isUserPaused = false

        if (settledVideo.mediaType == MediaType.IMAGE) {
            players.forEach {
                it.volume = 0f
                it.playWhenReady = false
                it.pause()
            }
            return@LaunchedEffect
        }

        val targetUri = settledVideo.uri
        val hitSlot = when {
            slotUri[0] == targetUri && !slotError[0] -> 0
            slotUri[1] == targetUri && !slotError[1] -> 1
            else -> -1
        }

        if (hitSlot >= 0) {
            val oldSlot = activeSlot
            val hitPlayer = players[hitSlot]
            if (oldSlot != hitSlot) {
                players[oldSlot].volume = 0f
                players[oldSlot].playWhenReady = false
                players[oldSlot].pause()
            }
            if (hitPlayer.playbackState == Player.STATE_READY) {
                slotFirstFrame[hitSlot] = true
                slotBuffering[hitSlot] = false
            }
            if (hitPlayer.currentPosition > 150L) {
                hitPlayer.seekTo(0L)
            }
            activeSlot = hitSlot
            if (isLifecycleStarted && !pagerState.isScrollInProgress) {
                hitPlayer.volume = if (isMuted) 0f else 1f
                hitPlayer.playWhenReady = true
                hitPlayer.play()
            }
        } else {
            val slot = activeSlot
            val otherSlot = 1 - slot
            players[otherSlot].volume = 0f
            players[otherSlot].playWhenReady = false
            players[otherSlot].pause()

            slotUri[slot] = targetUri
            slotFirstFrame[slot] = false
            slotError[slot] = false
            slotBuffering[slot] = true
            players[slot].setMediaItem(MediaItem.fromUri(Uri.parse(targetUri)))
            players[slot].volume = if (isMuted) 0f else 1f
            players[slot].playWhenReady = isLifecycleStarted && !pagerState.isScrollInProgress
            players[slot].prepare()
        }
    }

    // Play/pause active slot & keep inactive slot muted/paused
    LaunchedEffect(
        players,
        activeSlot,
        isTabActive,
        isLifecycleStarted,
        isUserPaused,
        pagerState.isScrollInProgress,
        isMuted,
        settledVideo.uri,
        settledVideo.mediaType,
        slotUri[activeSlot],
    ) {
        if (players.isEmpty()) return@LaunchedEffect

        val activePlayer = players[activeSlot]
        val inactivePlayer = players[1 - activeSlot]

        inactivePlayer.volume = 0f
        inactivePlayer.playWhenReady = false
        inactivePlayer.pause()

        val shouldPlay = isTabActive &&
            isLifecycleStarted &&
            !isUserPaused &&
            !pagerState.isScrollInProgress &&
            settledVideo.mediaType == MediaType.VIDEO &&
            slotUri[activeSlot] == settledVideo.uri

        activePlayer.volume = if (isMuted) 0f else 1f
        activePlayer.playWhenReady = shouldPlay
        if (!shouldPlay) {
            activePlayer.pause()
        }
    }

    // Direction-aware background preload: skips images in Mix mode so next VIDEO is always hot
    LaunchedEffect(
        players,
        activeSlot,
        settledIndex,
        settledVideo.mediaType,
        movingForward,
        slotFirstFrame[activeSlot],
        slotError[activeSlot],
        isTabActive,
        videos,
    ) {
        if (players.isEmpty() || !isTabActive || videos.isEmpty()) return@LaunchedEffect
        if (settledVideo.mediaType == MediaType.VIDEO && !slotFirstFrame[activeSlot] && !slotError[activeSlot]) {
            return@LaunchedEffect
        }

        val preloadIndex = findNextVideoIndex(videos, settledIndex, movingForward)
        if (preloadIndex < 0) return@LaunchedEffect

        val preloadUri = videos[preloadIndex].uri
        if (slotUri[activeSlot] == preloadUri && !slotError[activeSlot]) return@LaunchedEffect

        val inactiveSlot = 1 - activeSlot
        if (slotUri[inactiveSlot] == preloadUri && !slotError[inactiveSlot]) return@LaunchedEffect

        val inactivePlayer = players[inactiveSlot]
        inactivePlayer.volume = 0f
        inactivePlayer.playWhenReady = false
        inactivePlayer.pause()

        slotUri[inactiveSlot] = preloadUri
        slotFirstFrame[inactiveSlot] = false
        slotError[inactiveSlot] = false
        slotBuffering[inactiveSlot] = false

        runCatching {
            inactivePlayer.setMediaItem(MediaItem.fromUri(Uri.parse(preloadUri)))
            inactivePlayer.prepare()
        }.onFailure {
            slotError[inactiveSlot] = true
        }
    }

    DisposableEffect(players) {
        if (players.isEmpty()) return@DisposableEffect onDispose {}
        val listeners = players.mapIndexed { slot, player ->
            val listener = object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    slotBuffering[slot] = playbackState == Player.STATE_BUFFERING
                }

                override fun onRenderedFirstFrame() {
                    slotFirstFrame[slot] = true
                    slotError[slot] = false
                    slotBuffering[slot] = false
                }

                override fun onPlayerError(error: PlaybackException) {
                    slotError[slot] = true
                    slotBuffering[slot] = false
                }
            }
            player.addListener(listener)
            listener
        }
        onDispose {
            players.forEachIndexed { slot, player ->
                player.removeListener(listeners[slot])
            }
        }
    }

    DisposableEffect(lifecycleOwner, players) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isLifecycleStarted = true
                Lifecycle.Event.ON_PAUSE -> isLifecycleStarted = false
                Lifecycle.Event.ON_STOP -> {
                    isLifecycleStarted = false
                    players.forEach { it.pause() }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            players.forEach { it.release() }
        }
    }

    val activePlayer = players.getOrNull(activeSlot)
    val hasRenderedFirstFrame = !isCurrentImage && slotFirstFrame[activeSlot] && slotUri[activeSlot] == settledVideo.uri
    val playbackError = !isCurrentImage && slotError[activeSlot] && slotUri[activeSlot] == settledVideo.uri
    val isBuffering = !isCurrentImage && slotBuffering[activeSlot] && slotUri[activeSlot] == settledVideo.uri

    val showLiveVideo = !isCurrentImage &&
        hasRenderedFirstFrame &&
        !pagerState.isScrollInProgress &&
        !playbackError
    val hudAlpha by animateFloatAsState(
        targetValue = if (pagerState.isScrollInProgress) 0.55f else 1f,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "hud_alpha",
    )

    val bottomInset = bottomPadding.calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokColors.Canvas),
    ) {
        // LAYER 1 (Back): Persistent reused TextureView PlayerViews behind the pager
        if (players.isNotEmpty()) {
            for (slot in 0..1) {
                key(slot) {
                    val slotVisible = slot == activeSlot && showLiveVideo
                    AndroidView(
                        factory = { ctx ->
                            (LayoutInflater.from(ctx).inflate(R.layout.view_reel_player, null, false) as PlayerView).apply {
                                keepScreenOn = true
                                isClickable = false
                                isFocusable = false
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                                player = players[slot]
                            }
                        },
                        update = { playerView ->
                            if (playerView.player !== players[slot]) {
                                playerView.player = players[slot]
                            }
                            if (playerView.resizeMode != AspectRatioFrameLayout.RESIZE_MODE_FIT) {
                                playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            }
                        },
                        onRelease = { playerView ->
                            playerView.player = null
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = if (slotVisible) 1f else 0f },
                    )
                }
            }
        }

        // LAYER 2 (Middle): Unobstructed VerticalPager receiving 100% of drag & tap gestures
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 1,
            key = { index -> videos.getOrNull(index)?.uri ?: index },
        ) { page ->
            val video = videos[page]
            val isPageImage = video.mediaType == MediaType.IMAGE || !enableVideoPlayback
            val isSettled = page == settledIndex
            val thumbAlpha = if (isSettled && showLiveVideo && !isPageImage) 0f else 1f

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(video.uri, isPageImage) {
                        detectTapGestures(
                            onTap = {
                                if (!isPageImage && !pagerState.isScrollInProgress) {
                                    isUserPaused = !isUserPaused
                                }
                            },
                            onDoubleTap = { pos ->
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleLike(video.uri, true)
                                hearts.add(HeartBurst(System.nanoTime(), pos))
                            },
                        )
                    },
            ) {
                if (isPageImage) {
                    val photoRequest = remember(video.uri, context) {
                        ImageRequest.Builder(context)
                            .data(Uri.parse(video.uri))
                            .size(900, 1600)
                            .crossfade(false)
                            .memoryCachePolicy(CachePolicy.ENABLED)
                            .diskCachePolicy(CachePolicy.DISABLED)
                            .build()
                    }
                    AsyncImage(
                        model = photoRequest,
                        contentDescription = stringResource(R.string.cd_video_thumbnail, video.displayName),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(TikTokColors.Canvas),
                    )
                } else {
                    VideoThumbnail(
                        uri = video.uri,
                        contentDescription = stringResource(R.string.cd_video_thumbnail, video.displayName),
                        getCachedThumbnail = getCachedThumbnail,
                        loadThumbnail = loadThumbnail,
                        contentScale = ContentScale.Fit,
                        darkBackdrop = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = thumbAlpha },
                    )
                }
            }
        }

        // Subtle legibility scrims over true-black Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            TikTokColors.ScrimHeavy,
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            TikTokColors.ScrimMedium,
                            TikTokColors.ScrimHeavy.copy(alpha = 0.85f),
                        ),
                    ),
                ),
        )

        // Tap-position double-tap heart burst layer
        hearts.forEach { burst ->
            key(burst.id) {
                HeartBurstView(burst) { hearts.remove(burst) }
            }
        }

        // Chromatic TikTok loading spinner
        if (isBuffering && !hasRenderedFirstFrame && !pagerState.isScrollInProgress && !playbackError) {
            TikTokLoadingSpinner(
                modifier = Modifier.align(Alignment.Center),
            )
        }

        // Playback error card
        if (playbackError && !pagerState.isScrollInProgress) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = TikTokColors.Surface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, TikTokColors.Rose.copy(alpha = 0.45f)),
                modifier = Modifier.align(Alignment.Center),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = ReelzySpacing.xl, vertical = ReelzySpacing.lg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(ReelzySpacing.sm),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = TikTokColors.Rose,
                        modifier = Modifier.size(30.dp),
                    )
                    Text(
                        text = stringResource(R.string.reels_video_error),
                        style = TikTokText.Body,
                        color = TikTokColors.TextPrimary,
                    )
                }
            }
        }

        // Clean TikTok tap-to-pause glyph (videos only)
        AnimatedVisibility(
            visible = !isCurrentImage && isUserPaused && !pagerState.isScrollInProgress && !playbackError,
            enter = fadeIn(tween(150)) + scaleIn(tween(150), initialScale = 0.9f),
            exit = fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.9f),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = stringResource(R.string.reels_paused),
                tint = TikTokColors.TextPrimary.copy(alpha = 0.85f),
                modifier = Modifier
                    .size(72.dp)
                    .tiktokIconShadow(),
            )
        }

        // LAYER 3: Pin feed overlays fontScale = 1f per TikTok guide accessibility note
        CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 1f)) {
            // Top floating TikTok feed bar: [فيديو | صور | ميكس] underline tabs + refresh
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = ReelzySpacing.xs),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ReelzySpacing.sm),
                ) {
                    TikTokTopFeedTabs(
                        selectedTab = currentTab,
                        onSelectTab = onSelectTab,
                        modifier = Modifier.align(Alignment.Center),
                    )

                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .testTag("reels_refresh_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = stringResource(R.string.action_refresh),
                            tint = TikTokColors.TextPrimary,
                            modifier = Modifier
                                .size(22.dp)
                                .tiktokIconShadow(),
                        )
                    }
                }

                // Sort chips + optional Mix ratio toggle pill
                LazyRow(
                    contentPadding = PaddingValues(horizontal = ReelzySpacing.lg, vertical = ReelzySpacing.xs),
                    horizontalArrangement = Arrangement.spacedBy(ReelzySpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (showMixRatioControl) {
                        item {
                            MixRatioTogglePill(
                                videoPercent = mixVideoPercent,
                                expanded = mixPanelExpanded,
                                onToggle = { mixPanelExpanded = !mixPanelExpanded },
                            )
                        }
                    }

                    val modes = buildList {
                        add(SortMode.NEWEST to R.string.sort_newest)
                        add(SortMode.SHUFFLE to R.string.sort_shuffle)
                        if (showSortShortest) {
                            add(SortMode.SHORTEST to R.string.sort_duration)
                        }
                        add(SortMode.OLDEST to R.string.sort_oldest)
                    }
                    items(modes) { (mode, labelRes) ->
                        val selected = mode == sortMode
                        Surface(
                            onClick = { onSelectSortMode(mode) },
                            shape = RoundedCornerShape(4.dp),
                            color = if (selected) TikTokColors.Rose else TikTokColors.ScrimMedium,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) TikTokColors.Rose else TikTokColors.FollowerGray,
                            ),
                            modifier = Modifier.testTag("sort_chip_${mode.name.lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = ReelzySpacing.md, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(ReelzySpacing.xs),
                            ) {
                                if (mode == SortMode.SHUFFLE) {
                                    Icon(
                                        imageVector = Icons.Outlined.Shuffle,
                                        contentDescription = null,
                                        tint = TikTokColors.TextPrimary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                                Text(
                                    text = stringResource(labelRes),
                                    style = TikTokText.Chip.onVideo(),
                                    color = if (selected) TikTokColors.TextPrimary else TikTokColors.TextSecondary,
                                )
                            }
                        }
                    }
                }

                if (showMixRatioControl) {
                    MixRatioControlPanel(
                        visible = mixPanelExpanded,
                        videoPercent = mixVideoPercent,
                        onApplyPercent = onMixVideoPercentChange,
                        onDismiss = { mixPanelExpanded = false },
                        modifier = Modifier.padding(
                            horizontal = ReelzySpacing.lg,
                            vertical = ReelzySpacing.xs,
                        ),
                    )
                }

                if (permissionStatus == PermissionStatus.PARTIAL) {
                    Surface(
                        onClick = onManagePartialAccess,
                        shape = RoundedCornerShape(4.dp),
                        color = TikTokColors.ScrimHeavy,
                        border = BorderStroke(1.dp, TikTokColors.Cyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .padding(horizontal = ReelzySpacing.lg, vertical = ReelzySpacing.xs)
                            .testTag("manage_partial_access_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = ReelzySpacing.md, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(ReelzySpacing.sm),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VideoLibrary,
                                contentDescription = null,
                                tint = TikTokColors.Cyan,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "${stringResource(R.string.perm_partial_banner)} • ${stringResource(R.string.perm_partial_manage)}",
                                style = TikTokText.Meta.onVideo(),
                                color = TikTokColors.TextPrimary,
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = showCycleBanner,
                    enter = fadeIn(tween(200)),
                    exit = fadeOut(tween(200)),
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = TikTokColors.Rose,
                        modifier = Modifier.padding(horizontal = ReelzySpacing.lg, vertical = ReelzySpacing.xs),
                    ) {
                        Text(
                            text = stringResource(R.string.reels_cycle_reset),
                            style = TikTokText.Chip,
                            color = TikTokColors.TextPrimary,
                            modifier = Modifier.padding(horizontal = ReelzySpacing.md, vertical = 6.dp),
                        )
                    }
                }
            }

            // TikTok floating Right-Side Action Rail: strictly Love & Save ONLY
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .graphicsLayer { alpha = hudAlpha }
                    .padding(end = 12.dp, bottom = bottomInset + 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                TikTokRailIcon(
                    active = settledVideo.isLiked,
                    activeIcon = Icons.Filled.Favorite,
                    inactiveIcon = Icons.Filled.FavoriteBorder,
                    activeTint = TikTokColors.Rose,
                    label = stringResource(R.string.action_like),
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleLike(settledVideo.uri, false)
                    },
                    testTag = "reel_like_button",
                )

                TikTokRailIcon(
                    active = settledVideo.isSaved,
                    activeIcon = Icons.Filled.Bookmark,
                    inactiveIcon = Icons.Filled.BookmarkBorder,
                    activeTint = TikTokColors.Cyan,
                    label = stringResource(R.string.action_save),
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleSave(settledVideo.uri)
                    },
                    testTag = "reel_save_button",
                )
            }

            // Bottom TikTok-style Caption & Meta overlay (with per-glyph text shadow)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .graphicsLayer { alpha = hudAlpha }
                    .padding(
                        start = 16.dp,
                        end = 80.dp,
                        bottom = bottomInset + 22.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (showMixRatioControl) {
                        val isPhoto = settledVideo.mediaType == MediaType.IMAGE
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (isPhoto) Icons.Outlined.Image else Icons.Outlined.PlayCircle,
                                contentDescription = null,
                                tint = if (isPhoto) TikTokColors.Cyan else TikTokColors.Rose,
                                modifier = Modifier
                                    .size(14.dp)
                                    .tiktokIconShadow(),
                            )
                            Text(
                                text = stringResource(if (isPhoto) R.string.media_type_photo else R.string.media_type_video),
                                style = TikTokText.ActionCount.onVideo(),
                                color = if (isPhoto) TikTokColors.Cyan else TikTokColors.Rose,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Folder,
                            contentDescription = null,
                            tint = TikTokColors.TextPrimary,
                            modifier = Modifier
                                .size(13.dp)
                                .tiktokIconShadow(),
                        )
                        Text(
                            text = "@${settledVideo.folderName}",
                            style = TikTokText.ActionCount.onVideo(),
                            color = TikTokColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Text(
                        text = stringResource(R.string.reels_counter, settledIndex + 1, videos.size),
                        style = TikTokText.Meta.onVideo(),
                        color = TikTokColors.TextTertiary,
                    )

                    if (unwatchedCount > 0) {
                        Text(
                            text = "• ${stringResource(R.string.reels_unwatched_remaining, unwatchedCount)}",
                            style = TikTokText.Meta.onVideo(),
                            color = TikTokColors.Cyan,
                        )
                    }
                }

                Text(
                    text = settledVideo.displayName,
                    style = TikTokText.Caption.onVideo(),
                    color = TikTokColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                if (!settledVideo.latestCommentPreview.isNullOrBlank()) {
                    Surface(
                        onClick = { onOpenComments(settledVideo.uri) },
                        shape = RoundedCornerShape(4.dp),
                        color = TikTokColors.ScrimHeavy,
                        border = BorderStroke(1.dp, TikTokColors.FollowerGray),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = ReelzySpacing.md, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = null,
                                tint = TikTokColors.Cyan,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = settledVideo.latestCommentPreview,
                                style = TikTokText.Meta.onVideo(),
                                color = TikTokColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // TikTok Rose thin bottom progress scrubber (grows 2dp -> 4dp with draggable thumb when paused/dragging)
        if (!isCurrentImage && activePlayer != null) {
            TikTokEdgeScrubber(
                exoPlayer = activePlayer,
                videoUri = settledVideo.uri,
                fallbackDurationMs = settledVideo.durationMs,
                isPaused = isUserPaused,
                isActive = isTabActive && isLifecycleStarted && !pagerState.isScrollInProgress,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = bottomInset),
            )
        }
    }
}

private fun findNextVideoIndex(
    items: List<ReelItem>,
    startIndex: Int,
    forward: Boolean,
): Int {
    if (forward) {
        for (i in (startIndex + 1) until items.size) {
            if (items[i].mediaType == MediaType.VIDEO) return i
        }
        for (i in (startIndex - 1) downTo 0) {
            if (items[i].mediaType == MediaType.VIDEO) return i
        }
    } else {
        for (i in (startIndex - 1) downTo 0) {
            if (items[i].mediaType == MediaType.VIDEO) return i
        }
        for (i in (startIndex + 1) until items.size) {
            if (items[i].mediaType == MediaType.VIDEO) return i
        }
    }
    return -1
}

@OptIn(UnstableApi::class)
private fun buildLeanExoPlayer(context: android.content.Context): ExoPlayer {
    val loadControl = DefaultLoadControl.Builder()
        .setBufferDurationsMs(
            /* minBufferMs = */ 1000,
            /* maxBufferMs = */ 4500,
            /* bufferForPlaybackMs = */ 150,
            /* bufferForPlaybackAfterRebufferMs = */ 400,
        )
        .setPrioritizeTimeOverSizeThresholds(true)
        .build()

    val audioAttributes = AudioAttributes.Builder()
        .setUsage(C.USAGE_MEDIA)
        .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
        .build()

    return ExoPlayer.Builder(context)
        .setLoadControl(loadControl)
        .setAudioAttributes(audioAttributes, false)
        .setHandleAudioBecomingNoisy(true)
        .setSeekParameters(SeekParameters.CLOSEST_SYNC)
        .build()
        .apply {
            trackSelectionParameters = trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                .build()
            repeatMode = Player.REPEAT_MODE_ONE
            playWhenReady = false
            volume = 0f
        }
}

@Composable
private fun TikTokRailIcon(
    active: Boolean,
    activeIcon: androidx.compose.ui.graphics.vector.ImageVector,
    inactiveIcon: androidx.compose.ui.graphics.vector.ImageVector,
    activeTint: Color,
    label: String,
    onClick: () -> Unit,
    testTag: String,
) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(active) {
        if (active) {
            scale.animateTo(1.3f, spring(dampingRatio = 0.5f, stiffness = 600f))
            scale.animateTo(1.0f, spring(dampingRatio = 0.7f))
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .testTag(testTag),
    ) {
        Icon(
            imageVector = if (active) activeIcon else inactiveIcon,
            contentDescription = label,
            tint = if (active) activeTint else TikTokColors.TextPrimary,
            modifier = Modifier
                .size(32.dp)
                .scale(scale.value)
                .tiktokIconShadow(),
        )
        Text(
            text = label,
            style = TikTokText.ActionCount.onVideo(),
            color = TikTokColors.TextPrimary,
            maxLines = 1,
        )
    }
}

@Composable
private fun TikTokEdgeScrubber(
    exoPlayer: ExoPlayer,
    videoUri: String,
    fallbackDurationMs: Long,
    isPaused: Boolean,
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    var positionMs by remember(videoUri) { mutableLongStateOf(0L) }
    var durationMs by remember(videoUri) { mutableLongStateOf(fallbackDurationMs) }
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(exoPlayer, videoUri, isActive, isDragging) {
        while (isActive) {
            if (!isDragging) {
                positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                val playerDur = exoPlayer.duration
                if (playerDur > 0L) durationMs = playerDur
            }
            delay(200L)
        }
    }

    val safeDuration = durationMs.coerceAtLeast(1L)
    val fraction = if (isDragging) {
        dragFraction.coerceIn(0f, 1f)
    } else {
        (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    }

    val showThumb = isPaused || isDragging
    val trackHeightDp by animateFloatAsState(
        targetValue = if (showThumb) 4f else 2f,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "edge_track_height",
    )
    val thumbScale by animateFloatAsState(
        targetValue = if (isDragging) 1.25f else if (isPaused) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 460f),
        label = "edge_thumb_scale",
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val density = LocalDensity.current
        val thumbSizePx = with(density) { 14.dp.toPx() }

        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .height(48.dp)
                .pointerInput(videoUri, safeDuration) {
                    detectTapGestures { offset ->
                        val width = size.width.toFloat().coerceAtLeast(1f)
                        val newFraction = (offset.x / width).coerceIn(0f, 1f)
                        val targetMs = (newFraction * safeDuration).toLong()
                        exoPlayer.seekTo(targetMs)
                        positionMs = targetMs
                    }
                }
                .pointerInput(videoUri, safeDuration) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            val width = size.width.toFloat().coerceAtLeast(1f)
                            isDragging = true
                            dragFraction = (offset.x / width).coerceIn(0f, 1f)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val width = size.width.toFloat().coerceAtLeast(1f)
                            dragFraction = (change.position.x / width).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            val targetMs = (dragFraction * safeDuration).toLong()
                            exoPlayer.seekTo(targetMs)
                            positionMs = targetMs
                            isDragging = false
                        },
                        onDragCancel = {
                            isDragging = false
                        },
                    )
                }
                .testTag("reel_edge_progress_bar"),
            contentAlignment = Alignment.BottomStart,
        ) {
            val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
            val thumbCenterX = fraction * widthPx
            val clampedThumbX = (thumbCenterX - thumbSizePx / 2f)
                .coerceIn(0f, (widthPx - thumbSizePx).coerceAtLeast(0f))

            if (showThumb) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = TikTokColors.Surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, TikTokColors.DividerSubtle),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset {
                            val labelWidthApprox = with(density) { 86.dp.toPx() }
                            val x = (thumbCenterX - labelWidthApprox / 2f)
                                .coerceIn(
                                    with(density) { 12.dp.toPx() },
                                    (widthPx - labelWidthApprox - with(density) { 12.dp.toPx() }).coerceAtLeast(0f),
                                )
                            IntOffset(x.toInt(), -with(density) { 20.dp.toPx() }.toInt())
                        },
                ) {
                    Text(
                        text = "${formatDuration((fraction * safeDuration).toLong())} / ${formatDuration(durationMs)}",
                        style = TikTokText.ActionCount,
                        color = TikTokColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = ReelzySpacing.sm, vertical = 2.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeightDp.dp)
                    .background(TikTokColors.ScrubberTrack),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(trackHeightDp.dp)
                        .background(TikTokColors.Rose),
                )
            }

            if (thumbScale > 0.01f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset {
                            IntOffset(
                                x = clampedThumbX.toInt(),
                                y = with(density) { ((14.dp.toPx() - trackHeightDp.dp.toPx()) / 2f).toInt() },
                            )
                        }
                        .size(14.dp)
                        .scale(thumbScale)
                        .clip(CircleShape)
                        .background(TikTokColors.Rose),
                )
            }
        }
    }
}

@Composable
private fun EmptyReelsState(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    permissionStatus: PermissionStatus,
    titleRes: Int,
    subtitleRes: Int,
    onPickVideos: () -> Unit,
    onRefresh: () -> Unit,
    bottomPadding: PaddingValues,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_reels_1798617885672)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokColors.Canvas)
            .padding(bottom = bottomPadding.calculateBottomPadding()),
    ) {
        // Keep top feed tabs reachable even when one media type is empty
        TikTokTopFeedTabs(
            selectedTab = currentTab,
            onSelectTab = onSelectTab,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = ReelzySpacing.xs),
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 360.dp)
                .padding(horizontal = ReelzySpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ReelzySpacing.md),
        ) {
            AsyncImage(
                model = R.drawable.img_empty_reels_1798617885672,
                contentDescription = stringResource(R.string.cd_empty_illustration),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(156.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, TikTokColors.DividerSubtle, RoundedCornerShape(12.dp)),
            )

            Spacer(modifier = Modifier.height(ReelzySpacing.xs))

            Text(
                text = stringResource(titleRes),
                style = TikTokText.DisplayName,
                color = TikTokColors.TextPrimary,
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(subtitleRes),
                style = TikTokText.Body,
                color = TikTokColors.TextTertiary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(ReelzySpacing.sm))

            Button(
                onClick = onPickVideos,
                shape = RoundedCornerShape(4.dp), // TikTok signature 4dp corner CTA
                colors = ButtonDefaults.buttonColors(
                    containerColor = TikTokColors.Rose,
                    contentColor = TikTokColors.TextPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("empty_pick_videos_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddCircleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(ReelzySpacing.sm))
                Text(
                    text = stringResource(R.string.perm_pick_button),
                    style = TikTokText.ButtonPrimary,
                )
            }

            if (permissionStatus == PermissionStatus.FULL || permissionStatus == PermissionStatus.PARTIAL) {
                OutlinedButton(
                    onClick = onRefresh,
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, TikTokColors.FollowerGray),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = null,
                        tint = TikTokColors.TextPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(ReelzySpacing.sm))
                    Text(
                        text = stringResource(R.string.action_refresh),
                        style = TikTokText.ButtonSecondary,
                        color = TikTokColors.TextPrimary,
                    )
                }
            }
        }
    }
}
