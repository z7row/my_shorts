package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.MediaType
import com.example.model.ReelItem
import com.example.model.formatDuration
import com.example.ui.components.VideoThumbnail
import com.example.ui.theme.ReelzySpacing
import com.example.ui.theme.TikTokColors
import com.example.ui.theme.TikTokText
import com.example.ui.theme.onVideo

@Composable
fun LibraryScreen(
    videos: List<ReelItem>,
    folders: List<String>,
    selectedFolder: String?,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onSelectFolder: (String?) -> Unit,
    onVideoClick: (String) -> Unit,
    onPickVideos: () -> Unit,
    onRefresh: () -> Unit,
    getCachedThumbnail: (String) -> Bitmap?,
    loadThumbnail: suspend (String) -> Bitmap?,
    bottomPadding: PaddingValues,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokColors.Canvas)
            .statusBarsPadding(),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ReelzySpacing.lg, vertical = ReelzySpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.library_title),
                    style = TikTokText.DisplayName,
                    color = TikTokColors.TextPrimary,
                )
                Text(
                    text = stringResource(R.string.library_count, videos.size),
                    style = TikTokText.Meta,
                    color = TikTokColors.TextTertiary,
                )
            }
            IconButton(
                onClick = onPickVideos,
                modifier = Modifier.testTag("library_add_video_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddCircleOutline,
                    contentDescription = stringResource(R.string.action_add_video),
                    tint = TikTokColors.TextPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("library_refresh_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = stringResource(R.string.action_refresh),
                    tint = TikTokColors.TextPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        // TikTok #2F2F2F search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            singleLine = true,
            textStyle = TikTokText.Body.copy(color = TikTokColors.TextPrimary),
            placeholder = {
                Text(
                    text = stringResource(R.string.library_search_hint),
                    style = TikTokText.Body,
                    color = TikTokColors.TextTertiary,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = TikTokColors.TextTertiary,
                    modifier = Modifier.size(20.dp),
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.library_clear_search),
                            tint = TikTokColors.TextTertiary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            },
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = TikTokColors.InputField,
                unfocusedContainerColor = TikTokColors.InputField,
                focusedBorderColor = TikTokColors.Rose,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = TikTokColors.Rose,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ReelzySpacing.lg)
                .testTag("library_search_input"),
        )

        // Folder chips (TikTok 4dp almost-square style)
        if (folders.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(
                    horizontal = ReelzySpacing.lg,
                    vertical = ReelzySpacing.sm,
                ),
                horizontalArrangement = Arrangement.spacedBy(ReelzySpacing.sm),
            ) {
                item {
                    TikTokFolderChip(
                        label = stringResource(R.string.library_all_folders),
                        selected = selectedFolder == null,
                        onClick = { onSelectFolder(null) },
                    )
                }
                items(folders) { folder ->
                    TikTokFolderChip(
                        label = folder,
                        selected = selectedFolder == folder,
                        onClick = { onSelectFolder(folder) },
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(ReelzySpacing.md))
        }

        if (videos.isEmpty()) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_empty_reels_1798617885672)
            } else {
                null
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = bottomPadding.calculateBottomPadding()),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(ReelzySpacing.md),
                    modifier = Modifier.padding(ReelzySpacing.xxl),
                ) {
                    AsyncImage(
                        model = R.drawable.img_empty_reels_1798617885672,
                        contentDescription = stringResource(R.string.cd_empty_illustration),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(136.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, TikTokColors.DividerSubtle, RoundedCornerShape(12.dp)),
                    )
                    Text(
                        text = if (searchQuery.isNotBlank()) {
                            stringResource(R.string.library_empty_search)
                        } else {
                            stringResource(R.string.library_no_videos)
                        },
                        style = TikTokText.SheetTitle,
                        color = TikTokColors.TextTertiary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 118.dp),
                contentPadding = PaddingValues(
                    start = 2.dp,
                    end = 2.dp,
                    top = 2.dp,
                    bottom = bottomPadding.calculateBottomPadding() + ReelzySpacing.md,
                ),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(videos, key = { it.uri }) { video ->
                    VideoGridCard(
                        video = video,
                        onClick = { onVideoClick(video.uri) },
                        getCachedThumbnail = getCachedThumbnail,
                        loadThumbnail = loadThumbnail,
                    )
                }
            }
        }
    }
}

@Composable
private fun TikTokFolderChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(4.dp),
        color = if (selected) TikTokColors.Rose else TikTokColors.Surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) TikTokColors.Rose else TikTokColors.DividerSubtle,
        ),
    ) {
        Text(
            text = label,
            style = TikTokText.Chip,
            color = if (selected) TikTokColors.TextPrimary else TikTokColors.TextSecondary,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = ReelzySpacing.md, vertical = 7.dp),
        )
    }
}

@Composable
fun VideoGridCard(
    video: ReelItem,
    onClick: () -> Unit,
    getCachedThumbnail: (String) -> Bitmap?,
    loadThumbnail: suspend (String) -> Bitmap?,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "card_press_scale",
    )
    val isPhoto = video.mediaType == MediaType.IMAGE

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(3f / 4f)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .background(TikTokColors.Surface)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .testTag("video_grid_card"),
    ) {
        VideoThumbnail(
            uri = video.uri,
            contentDescription = stringResource(R.string.cd_video_thumbnail, video.displayName),
            getCachedThumbnail = getCachedThumbnail,
            loadThumbnail = loadThumbnail,
            darkBackdrop = true,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, TikTokColors.ScrimHeavy),
                    ),
                ),
        )

        // Status badges (Rose heart & Cyan bookmark)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (video.isLiked) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = stringResource(R.string.action_like),
                    tint = TikTokColors.Rose,
                    modifier = Modifier.size(16.dp),
                )
            }
            if (video.isSaved) {
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = stringResource(R.string.action_save),
                    tint = TikTokColors.Cyan,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        // Photo badge or video duration at bottom-start (TikTok tight grid style)
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (isPhoto) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = TikTokColors.Cyan,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = stringResource(R.string.media_type_photo),
                        style = TikTokText.ActionCount.onVideo(),
                        color = TikTokColors.TextPrimary,
                    )
                }
            } else {
                Text(
                    text = formatDuration(video.durationMs),
                    style = TikTokText.ActionCount.onVideo(),
                    color = TikTokColors.TextPrimary,
                )
            }

            if (video.commentCount > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = stringResource(R.string.action_comments),
                        tint = TikTokColors.TextPrimary,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = video.commentCount.toString(),
                        style = TikTokText.ActionCount.copy(fontWeight = FontWeight.Bold).onVideo(),
                        color = TikTokColors.TextPrimary,
                    )
                }
            }
        }
    }
}
