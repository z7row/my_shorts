package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwipeVertical
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.ChromaticAberration
import com.example.ui.theme.ReelzySpacing
import com.example.ui.theme.TikTokColors
import com.example.ui.theme.TikTokText

@Composable
fun PermissionScreen(
    deniedOnce: Boolean,
    onRequestPermission: () -> Unit,
    onPickVideosManually: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_reels_permission_hero_1798617862402)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokColors.Canvas),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .padding(horizontal = ReelzySpacing.lg, vertical = ReelzySpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar with chromatic brand badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = TikTokColors.Surface,
                    border = BorderStroke(1.dp, TikTokColors.DividerSubtle),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = ReelzySpacing.md, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ReelzySpacing.xs),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = TikTokColors.Cyan,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = stringResource(R.string.perm_badge),
                            style = TikTokText.Meta,
                            color = TikTokColors.TextPrimary,
                        )
                    }
                }

                ChromaticAberration(offsetDp = 1.5f) { color ->
                    Text(
                        text = stringResource(R.string.app_name),
                        style = TikTokText.Username.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                        color = color,
                    )
                }
            }

            Spacer(modifier = Modifier.height(ReelzySpacing.xl))

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.66f)
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, TikTokColors.DividerSubtle, RoundedCornerShape(12.dp)),
            ) {
                AsyncImage(
                    model = R.drawable.img_reels_permission_hero_1798617862402,
                    contentDescription = stringResource(R.string.cd_permission_hero),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(modifier = Modifier.height(ReelzySpacing.xl))

            Text(
                text = stringResource(R.string.perm_title),
                style = TikTokText.DisplayName,
                color = TikTokColors.TextPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(ReelzySpacing.sm))

            Text(
                text = stringResource(R.string.perm_subtitle),
                style = TikTokText.Caption,
                color = TikTokColors.TextTertiary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(ReelzySpacing.xl))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = TikTokColors.Surface,
                border = BorderStroke(1.dp, TikTokColors.DividerSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(ReelzySpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(ReelzySpacing.md),
                ) {
                    PermissionFeatureRow(
                        icon = Icons.Outlined.SwipeVertical,
                        tint = TikTokColors.Rose,
                        text = stringResource(R.string.perm_feature_swipe),
                    )
                    PermissionFeatureRow(
                        icon = Icons.Outlined.BookmarkBorder,
                        tint = TikTokColors.Cyan,
                        text = stringResource(R.string.perm_feature_interact),
                    )
                    PermissionFeatureRow(
                        icon = Icons.Outlined.Lock,
                        tint = TikTokColors.TextPrimary,
                        text = stringResource(R.string.perm_feature_local),
                    )
                }
            }

            Spacer(modifier = Modifier.height(ReelzySpacing.xl))

            Button(
                onClick = onRequestPermission,
                shape = RoundedCornerShape(4.dp), // TikTok signature 4dp corner CTA
                colors = ButtonDefaults.buttonColors(
                    containerColor = TikTokColors.Rose,
                    contentColor = TikTokColors.TextPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("grant_permission_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.VideoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(ReelzySpacing.sm))
                Text(
                    text = stringResource(R.string.perm_allow_button),
                    style = TikTokText.ButtonPrimary,
                )
            }

            Spacer(modifier = Modifier.height(ReelzySpacing.sm))

            OutlinedButton(
                onClick = onPickVideosManually,
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, TikTokColors.FollowerGray),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pick_videos_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.FolderOpen,
                    contentDescription = null,
                    tint = TikTokColors.TextPrimary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(ReelzySpacing.sm))
                Text(
                    text = stringResource(R.string.perm_pick_button),
                    style = TikTokText.ButtonSecondary,
                    color = TikTokColors.TextPrimary,
                )
            }

            if (deniedOnce) {
                Spacer(modifier = Modifier.height(ReelzySpacing.md))
                Text(
                    text = stringResource(R.string.perm_denied_hint),
                    style = TikTokText.Meta,
                    color = TikTokColors.TextTertiary,
                    textAlign = TextAlign.Center,
                )
                TextButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("open_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = null,
                        tint = TikTokColors.Cyan,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(ReelzySpacing.xs))
                    Text(
                        text = stringResource(R.string.perm_open_settings),
                        style = TikTokText.ButtonSecondary,
                        color = TikTokColors.Cyan,
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionFeatureRow(
    icon: ImageVector,
    tint: Color,
    text: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ReelzySpacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = text,
            style = TikTokText.Body,
            color = TikTokColors.TextPrimary,
        )
    }
}
