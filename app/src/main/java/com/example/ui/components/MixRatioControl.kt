package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.TikTokColors
import com.example.ui.theme.TikTokText
import com.example.ui.theme.ReelzySpacing
import kotlin.math.roundToInt

private val MixPresetPercents = listOf(0, 25, 50, 75, 100)

@Composable
fun MixRatioTogglePill(
    videoPercent: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val photoPercent = (100 - videoPercent).coerceIn(0, 100)
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(4.dp), // TikTok signature almost-square corner
        color = if (expanded) TikTokColors.Rose else TikTokColors.ScrimHeavy,
        border = BorderStroke(
            width = 1.dp,
            color = if (expanded) TikTokColors.Rose else TikTokColors.FollowerGray,
        ),
        modifier = modifier.testTag("mix_ratio_toggle_button"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = ReelzySpacing.md, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ReelzySpacing.xs),
        ) {
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = stringResource(R.string.mix_ratio_title),
                tint = if (expanded) TikTokColors.TextPrimary else TikTokColors.Cyan,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = stringResource(R.string.mix_ratio_badge, videoPercent, photoPercent),
                style = TikTokText.Chip,
                color = TikTokColors.TextPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun MixRatioControlPanel(
    visible: Boolean,
    videoPercent: Int,
    onApplyPercent: (Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var draftPercent by remember { mutableIntStateOf(videoPercent) }

    LaunchedEffect(videoPercent) {
        draftPercent = videoPercent
    }

    val photoPercent = (100 - draftPercent).coerceIn(0, 100)

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
        modifier = modifier,
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = TikTokColors.Surface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, TikTokColors.DividerSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mix_ratio_panel"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ReelzySpacing.lg, vertical = ReelzySpacing.md),
                verticalArrangement = Arrangement.spacedBy(ReelzySpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.mix_ratio_title),
                        style = TikTokText.SheetTitle,
                        color = TikTokColors.TextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("mix_ratio_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = TikTokColors.TextTertiary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // Dual chromatic ratio bar: Rose (videos) + Cyan (photos)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(TikTokColors.InputField),
                ) {
                    if (draftPercent > 0) {
                        Box(
                            modifier = Modifier
                                .weight(draftPercent.toFloat())
                                .height(6.dp)
                                .background(TikTokColors.Rose),
                        )
                    }
                    if (photoPercent > 0) {
                        Box(
                            modifier = Modifier
                                .weight(photoPercent.toFloat())
                                .height(6.dp)
                                .background(TikTokColors.Cyan),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.mix_videos_label, draftPercent),
                        style = TikTokText.Chip,
                        color = TikTokColors.Rose,
                    )
                    Text(
                        text = stringResource(R.string.mix_photos_label, photoPercent),
                        style = TikTokText.Chip,
                        color = TikTokColors.Cyan,
                    )
                }

                Slider(
                    value = draftPercent.toFloat(),
                    onValueChange = { raw ->
                        draftPercent = ((raw / 5f).roundToInt() * 5).coerceIn(0, 100)
                    },
                    onValueChangeFinished = {
                        onApplyPercent(draftPercent)
                    },
                    valueRange = 0f..100f,
                    steps = 19,
                    colors = SliderDefaults.colors(
                        thumbColor = TikTokColors.Rose,
                        activeTrackColor = TikTokColors.Rose,
                        inactiveTrackColor = TikTokColors.Cyan.copy(alpha = 0.5f),
                        activeTickColor = TikTokColors.Canvas.copy(alpha = 0.35f),
                        inactiveTickColor = TikTokColors.Canvas.copy(alpha = 0.35f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mix_ratio_slider"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ReelzySpacing.xs),
                ) {
                    MixPresetPercents.forEach { preset ->
                        val selected = draftPercent == preset
                        Surface(
                            onClick = {
                                draftPercent = preset
                                onApplyPercent(preset)
                            },
                            shape = RoundedCornerShape(4.dp), // TikTok signature 4dp corner
                            color = if (selected) TikTokColors.Rose else TikTokColors.InputField,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("mix_preset_$preset"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$preset%",
                                    style = TikTokText.Chip.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                    ),
                                    color = TikTokColors.TextPrimary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
