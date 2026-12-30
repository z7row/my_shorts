package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.model.SavedFilter
import com.example.model.formatDuration
import com.example.ui.components.VideoThumbnail
import com.example.ui.theme.ReelzySpacing
import com.example.ui.theme.TikTokColors
import com.example.ui.theme.TikTokText

@Composable
fun SavedScreen(
    videos: List<ReelItem>,
    selectedFilter: SavedFilter,
    bookmarkedCount: Int,
    likedCount: Int,
    commentedCount: Int,
    onSelectFilter: (SavedFilter) -> Unit,
    onVideoClick: (String) -> Unit,
    onOpenComments: (String) -> Unit,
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
        Text(
            text = stringResource(R.string.saved_title),
            style = TikTokText.DisplayName,
            color = TikTokColors.TextPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ReelzySpacing.lg, vertical = ReelzySpacing.md),
        )

        // TikTok Profile-style underline tab bar
        Row(
            modifier = Modifier.fillMaxWidth(),
        ) {
            SavedUnderlineTab(
                label = stringResource(R.string.saved_tab_bookmarks),
                count = bookmarkedCount,
                icon = Icons.Outlined.BookmarkBorder,
                selected = selectedFilter == SavedFilter.BOOKMARKS,
                activeColor = TikTokColors.Cyan,
                onClick = { onSelectFilter(SavedFilter.BOOKMARKS) },
                testTag = "saved_tab_bookmarks",
                modifier = Modifier.weight(1f),
            )
            SavedUnderlineTab(
                label = stringResource(R.string.saved_tab_likes),
                count = likedCount,
                icon = Icons.Outlined.FavoriteBorder,
                selected = selectedFilter == SavedFilter.LIKES,
                activeColor = TikTokColors.Rose,
                onClick = { onSelectFilter(SavedFilter.LIKES) },
                testTag = "saved_tab_likes",
                modifier = Modifier.weight(1f),
            )
            SavedUnderlineTab(
                label = stringResource(R.string.saved_tab_comments),
                count = commentedCount,
                icon = Icons.Outlined.ChatBubbleOutline,
                selected = selectedFilter == SavedFilter.COMMENTS,
                activeColor = TikTokColors.TextPrimary,
                onClick = { onSelectFilter(SavedFilter.COMMENTS) },
                testTag = "saved_tab_comments",
                modifier = Modifier.weight(1f),
            )
        }
        HorizontalDivider(color = TikTokColors.DividerSubtle, thickness = 0.5.dp)

        if (videos.isEmpty()) {
            SavedEmptyState(
                filter = selectedFilter,
                bottomPadding = bottomPadding,
            )
        } else if (selectedFilter == SavedFilter.COMMENTS) {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = ReelzySpacing.lg,
                    end = ReelzySpacing.lg,
                    top = ReelzySpacing.md,
                    bottom = bottomPadding.calculateBottomPadding() + ReelzySpacing.lg,
                ),
                verticalArrangement = Arrangement.spacedBy(ReelzySpacing.md),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(videos, key = { it.uri }) { video ->
                    CommentedVideoRow(
                        video = video,
                        onOpenVideo = { onVideoClick(video.uri) },
                        onOpenComments = { onOpenComments(video.uri) },
                        getCachedThumbnail = getCachedThumbnail,
                        loadThumbnail = loadThumbnail,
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
private fun SavedUnderlineTab(
    label: String,
    count: Int,
    icon: ImageVector,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val contentColor = if (selected) TikTokColors.TextPrimary else TikTokColors.TextTertiary
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.padding(vertical = ReelzySpacing.sm, horizontal = ReelzySpacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) activeColor else contentColor,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = count.toString(),
                    style = TikTokText.ActionCount.copy(fontWeight = FontWeight.Bold),
                    color = contentColor,
                )
            }
            Text(
                text = label,
                style = TikTokText.Meta,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(2.dp)
                .background(if (selected) activeColor else Color.Transparent),
        )
    }
}

@Composable
private fun CommentedVideoRow(
    video: ReelItem,
    onOpenVideo: () -> Unit,
    onOpenComments: () -> Unit,
    getCachedThumbnail: (String) -> Bitmap?,
    loadThumbnail: suspend (String) -> Bitmap?,
) {
    val isPhoto = video.mediaType == MediaType.IMAGE
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = TikTokColors.Surface,
        border = BorderStroke(1.dp, TikTokColors.DividerSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenVideo)
            .testTag("commented_video_row"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ReelzySpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(8.dp)),
            ) {
                VideoThumbnail(
                    uri = video.uri,
                    contentDescription = stringResource(R.string.cd_video_thumbnail, video.displayName),
                    getCachedThumbnail = getCachedThumbnail,
                    loadThumbnail = loadThumbnail,
                    darkBackdrop = true,
                    modifier = Modifier.fillMaxSize(),
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = TikTokColors.ScrimHeavy,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(ReelzySpacing.xs),
                ) {
                    if (isPhoto) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = stringResource(R.string.media_type_photo),
                            tint = TikTokColors.Cyan,
                            modifier = Modifier
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .size(12.dp),
                        )
                    } else {
                        Text(
                            text = formatDuration(video.durationMs),
                            style = TikTokText.Tab,
                            color = TikTokColors.TextPrimary,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(ReelzySpacing.md))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(ReelzySpacing.xs),
            ) {
                Text(
                    text = video.displayName,
                    style = TikTokText.UsernameList,
                    color = TikTokColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!video.latestCommentPreview.isNullOrBlank()) {
                    Text(
                        text = "«${video.latestCommentPreview}»",
                        style = TikTokText.Body,
                        color = TikTokColors.TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ReelzySpacing.sm),
                ) {
                    Surface(
                        onClick = onOpenComments,
                        shape = RoundedCornerShape(4.dp),
                        color = TikTokColors.InputField,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = ReelzySpacing.sm, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(ReelzySpacing.xs),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = null,
                                tint = TikTokColors.Cyan,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = stringResource(R.string.saved_comments_count, video.commentCount),
                                style = TikTokText.Meta,
                                color = TikTokColors.TextPrimary,
                            )
                        }
                    }
                    Text(
                        text = "@${video.folderName}",
                        style = TikTokText.Meta,
                        color = TikTokColors.TextTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedEmptyState(
    filter: SavedFilter,
    bottomPadding: PaddingValues,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_reels_1798617885672)
    } else {
        null
    }

    val (titleRes, subtitleRes) = when (filter) {
        SavedFilter.BOOKMARKS -> R.string.saved_empty_bookmarks_title to R.string.saved_empty_bookmarks_subtitle
        SavedFilter.LIKES -> R.string.saved_empty_likes_title to R.string.saved_empty_likes_subtitle
        SavedFilter.COMMENTS -> R.string.saved_empty_comments_title to R.string.saved_empty_comments_subtitle
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = bottomPadding.calculateBottomPadding()),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = ReelzySpacing.xxl),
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
                    .size(140.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, TikTokColors.DividerSubtle, RoundedCornerShape(12.dp)),
            )
            Text(
                text = stringResource(titleRes),
                style = TikTokText.SheetTitle,
                color = TikTokColors.TextPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(subtitleRes),
                style = TikTokText.Body,
                color = TikTokColors.TextTertiary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
