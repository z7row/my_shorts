package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AutoAwesomeMotion
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import com.example.R
import com.example.model.AppTab
import com.example.ui.theme.TikTokColors
import com.example.ui.theme.TikTokText
import com.example.ui.theme.onVideo
import com.example.ui.theme.tiktokIconShadow
import kotlin.math.roundToInt

/**
 * Chromatic aberration effect — stacks cyan (-x), rose (+x), and white core.
 */
@Composable
fun ChromaticAberration(
    offsetDp: Float = 3f,
    modifier: Modifier = Modifier,
    content: @Composable (color: Color) -> Unit,
) {
    Box(modifier = modifier) {
        Box(Modifier.graphicsLayer { translationX = -offsetDp * density }) { content(TikTokColors.Cyan) }
        Box(Modifier.graphicsLayer { translationX = offsetDp * density }) { content(TikTokColors.Rose) }
        content(TikTokColors.TextPrimary)
    }
}

/**
 * Iconic centered TikTok chromatic Create button (44×30dp visual inside a 48dp accessible hit area).
 */
@Composable
fun TikTokCreateButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f, label = "createScale")
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .scale(scale)
            .clickable(interaction, indication = null) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .testTag("nav_create_button"),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(width = 44.dp, height = 30.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer { translationX = -3f * density }
                    .clip(RoundedCornerShape(8.dp))
                    .background(TikTokColors.Cyan),
            )
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer { translationX = 3f * density }
                    .clip(RoundedCornerShape(8.dp))
                    .background(TikTokColors.Rose),
            )
            Box(
                Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(TikTokColors.TextPrimary),
            )
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.action_add_video),
                tint = TikTokColors.Canvas,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Chromatic 3-arc loading spinner.
 */
@Composable
fun TikTokLoadingSpinner(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "tiktok_spinner")
    val angle by t.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Restart),
        label = "spinner_angle",
    )
    Canvas(modifier.size(34.dp).rotate(angle)) {
        val sw = 3.dp.toPx()
        fun arc(color: Color, dx: Float) = drawArc(
            color = color,
            startAngle = 0f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(dx, 0f),
            size = Size(size.width, size.height),
            style = Stroke(width = sw),
        )
        arc(TikTokColors.Cyan, -2.5.dp.toPx())
        arc(TikTokColors.Rose, 2.5.dp.toPx())
        arc(TikTokColors.TextPrimary, 0f)
    }
}

/**
 * Floating top feed tabs matching TikTok's "Following | For You" underline pattern.
 * Lets users switch instantaneously between Videos, Photos, and Mix right on the feed.
 */
@Composable
fun TikTokTopFeedTabs(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val items = listOf(
        Triple(AppTab.REELS, R.string.tab_reels, "top_tab_reels"),
        Triple(AppTab.PHOTOS, R.string.tab_photos, "top_tab_photos"),
        Triple(AppTab.MIX, R.string.tab_mix, "top_tab_mix"),
    )

    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1f)) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { (tab, labelRes, tag) ->
                val selected = selectedTab == tab
                val textColor by animateColorAsState(
                    targetValue = if (selected) TikTokColors.TextPrimary else TikTokColors.TextPrimary.copy(alpha = 0.62f),
                    animationSpec = tween(160),
                    label = "top_tab_color",
                )
                val indicatorAlpha by animateFloatAsState(
                    targetValue = if (selected) 1f else 0f,
                    animationSpec = tween(160),
                    label = "top_tab_underline",
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelectTab(tab) }
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                        .testTag(tag),
                ) {
                    Text(
                        text = stringResource(labelRes),
                        style = TikTokText.Username.copy(
                            fontSize = 16.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        ).onVideo(),
                        color = textColor,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(2.dp)
                            .alpha(indicatorAlpha)
                            .clip(RoundedCornerShape(1.dp))
                            .background(TikTokColors.TextPrimary),
                    )
                }
            }
        }
    }
}

/**
 * Custom TikTok Bottom Bar:
 * Transparent over fullscreen feed (shadowed glyphs) and Canvas @ 92% with subtle hairline on non-feed screens.
 * Layout: [Home/Videos] [Library] [Chromatic +] [Mix] [Saved]
 */
@Composable
fun TikTokBottomBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onCreate: () -> Unit,
    isOnFeed: Boolean,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current

    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1f)) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(if (isOnFeed) Color.Transparent else TikTokColors.Canvas.copy(alpha = 0.92f))
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            Column {
                if (!isOnFeed) {
                    HorizontalDivider(
                        color = TikTokColors.DividerSubtle,
                        thickness = 0.5.dp,
                    )
                } else {
                    Spacer(modifier = Modifier.height(0.5.dp))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TikTokBarTabItem(
                        icon = if (selectedTab == AppTab.REELS || selectedTab == AppTab.PHOTOS) {
                            Icons.Rounded.Home
                        } else {
                            Icons.Outlined.Home
                        },
                        label = stringResource(R.string.tab_reels),
                        selected = selectedTab == AppTab.REELS || selectedTab == AppTab.PHOTOS,
                        isOnFeed = isOnFeed,
                        onClick = { onSelectTab(AppTab.REELS) },
                        testTag = "nav_tab_reels",
                        modifier = Modifier.weight(1f),
                    )
                    TikTokBarTabItem(
                        icon = if (selectedTab == AppTab.LIBRARY) Icons.Rounded.Search else Icons.Outlined.Search,
                        label = stringResource(R.string.tab_library),
                        selected = selectedTab == AppTab.LIBRARY,
                        isOnFeed = isOnFeed,
                        onClick = { onSelectTab(AppTab.LIBRARY) },
                        testTag = "nav_tab_library",
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(64.dp))
                    TikTokBarTabItem(
                        icon = if (selectedTab == AppTab.MIX) {
                            Icons.Rounded.AutoAwesomeMotion
                        } else {
                            Icons.Outlined.AutoAwesomeMotion
                        },
                        label = stringResource(R.string.tab_mix),
                        selected = selectedTab == AppTab.MIX,
                        isOnFeed = isOnFeed,
                        onClick = { onSelectTab(AppTab.MIX) },
                        testTag = "nav_tab_mix",
                        modifier = Modifier.weight(1f),
                    )
                    TikTokBarTabItem(
                        icon = if (selectedTab == AppTab.SAVED) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        label = stringResource(R.string.tab_saved),
                        selected = selectedTab == AppTab.SAVED,
                        isOnFeed = isOnFeed,
                        onClick = { onSelectTab(AppTab.SAVED) },
                        testTag = "nav_tab_saved",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            TikTokCreateButton(
                onClick = onCreate,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

@Composable
private fun TikTokBarTabItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    isOnFeed: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val tint = if (selected) TikTokColors.TextPrimary else TikTokColors.TextPrimary.copy(alpha = 0.55f)
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier
                .size(24.dp)
                .then(if (isOnFeed) Modifier.tiktokIconShadow() else Modifier),
        )
        Text(
            text = label,
            style = if (isOnFeed) TikTokText.Tab.onVideo() else TikTokText.Tab,
            color = tint,
            maxLines = 1,
        )
    }
}

/**
 * Double-tap heart burst data & view — spawns 120dp Rose heart at exact tap coordinates.
 */
data class HeartBurst(val id: Long, val pos: Offset)

@Composable
fun HeartBurstView(burst: HeartBurst, onDone: () -> Unit) {
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }
    LaunchedEffect(burst.id) {
        scale.animateTo(1.4f, spring(dampingRatio = 0.55f, stiffness = 500f))
        scale.animateTo(1.0f, spring(dampingRatio = 0.7f))
        alpha.animateTo(0f, tween(200))
        onDone()
    }
    Icon(
        imageVector = Icons.Rounded.Favorite,
        contentDescription = null,
        tint = TikTokColors.Rose,
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (burst.pos.x - 60.dp.toPx()).roundToInt(),
                    y = (burst.pos.y - 60.dp.toPx()).roundToInt(),
                )
            }
            .size(120.dp)
            .scale(scale.value)
            .alpha(alpha.value),
    )
}
