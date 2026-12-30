package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ReelComment
import com.example.ui.theme.ReelzySpacing
import com.example.ui.theme.TikTokColors
import com.example.ui.theme.TikTokText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsSheet(
    videoTitle: String,
    comments: List<ReelComment>,
    onAddComment: (String) -> Unit,
    onDeleteComment: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var inputText by rememberSaveable { mutableStateOf("") }

    val quickSuggestions = listOf(
        stringResource(R.string.quick_comment_1),
        stringResource(R.string.quick_comment_2),
        stringResource(R.string.quick_comment_3),
        stringResource(R.string.quick_comment_4),
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TikTokColors.Surface,
        contentColor = TikTokColors.TextPrimary,
        scrimColor = TikTokColors.ScrimHeavy,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ReelzySpacing.lg, vertical = ReelzySpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ReelzySpacing.sm),
                    ) {
                        Text(
                            text = stringResource(R.string.comments_title),
                            style = TikTokText.SheetTitle,
                            color = TikTokColors.TextPrimary,
                        )
                        Text(
                            text = stringResource(R.string.comments_count_label, comments.size),
                            style = TikTokText.ActionCount,
                            color = TikTokColors.Rose,
                        )
                    }
                    Text(
                        text = videoTitle,
                        style = TikTokText.Meta,
                        color = TikTokColors.TextTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_comments_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = TikTokColors.TextPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(top = ReelzySpacing.sm),
                color = TikTokColors.DividerSubtle,
                thickness = 0.5.dp,
            )

            // Comments list
            if (comments.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ReelzySpacing.xxl, vertical = ReelzySpacing.xxl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(ReelzySpacing.sm),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(TikTokColors.InputField),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = null,
                            tint = TikTokColors.Rose,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(ReelzySpacing.xs))
                    Text(
                        text = stringResource(R.string.comments_empty_title),
                        style = TikTokText.UsernameList,
                        color = TikTokColors.TextPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.comments_empty_subtitle),
                        style = TikTokText.Meta,
                        color = TikTokColors.TextTertiary,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 160.dp, max = 340.dp),
                    contentPadding = PaddingValues(
                        horizontal = ReelzySpacing.lg,
                        vertical = ReelzySpacing.md,
                    ),
                    verticalArrangement = Arrangement.spacedBy(ReelzySpacing.md),
                ) {
                    items(comments, key = { it.id }) { comment ->
                        CommentItemRow(
                            comment = comment,
                            onDelete = { onDeleteComment(comment.id) },
                        )
                    }
                }
            }

            // Quick suggestion chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = ReelzySpacing.lg, vertical = ReelzySpacing.xs),
                horizontalArrangement = Arrangement.spacedBy(ReelzySpacing.sm),
            ) {
                items(quickSuggestions) { suggestion ->
                    Surface(
                        onClick = { onAddComment(suggestion) },
                        shape = RoundedCornerShape(4.dp),
                        color = TikTokColors.InputField,
                        border = BorderStroke(1.dp, TikTokColors.DividerSubtle),
                    ) {
                        Text(
                            text = suggestion,
                            style = TikTokText.Chip,
                            color = TikTokColors.TextSecondary,
                            modifier = Modifier.padding(horizontal = ReelzySpacing.md, vertical = 7.dp),
                        )
                    }
                }
            }

            // TikTok #2F2F2F input bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ReelzySpacing.lg, vertical = ReelzySpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ReelzySpacing.sm),
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    textStyle = TikTokText.Body.copy(color = TikTokColors.TextPrimary),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.comments_input_hint),
                            style = TikTokText.Body,
                            color = TikTokColors.TextTertiary,
                        )
                    },
                    singleLine = false,
                    maxLines = 3,
                    shape = RoundedCornerShape(20.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputText.isNotBlank()) {
                                onAddComment(inputText)
                                inputText = ""
                            }
                        },
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = TikTokColors.InputField,
                        unfocusedContainerColor = TikTokColors.InputField,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = TikTokColors.Rose,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input"),
                )

                val canSend = inputText.isNotBlank()
                IconButton(
                    onClick = {
                        if (canSend) {
                            onAddComment(inputText)
                            inputText = ""
                        }
                    },
                    enabled = canSend,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = TikTokColors.Rose,
                        contentColor = TikTokColors.TextPrimary,
                        disabledContainerColor = TikTokColors.InputField,
                        disabledContentColor = TikTokColors.TextDisabled,
                    ),
                    modifier = Modifier.testTag("send_comment_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = stringResource(R.string.comments_send),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentItemRow(
    comment: ReelComment,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(TikTokColors.InputField),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = null,
                tint = TikTokColors.Cyan,
                modifier = Modifier.size(18.dp),
            )
        }

        Spacer(modifier = Modifier.width(ReelzySpacing.md))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ReelzySpacing.sm),
            ) {
                Text(
                    text = stringResource(R.string.comments_author_me),
                    style = TikTokText.Meta,
                    color = TikTokColors.TextTertiary,
                )
                Text(
                    text = formatRelativeTime(comment.createdAt),
                    style = TikTokText.Meta,
                    color = TikTokColors.TextDisabled,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = comment.text,
                style = TikTokText.Body,
                color = TikTokColors.TextPrimary,
            )
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_comment_button"),
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = stringResource(R.string.comments_delete),
                tint = TikTokColors.TextTertiary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun formatRelativeTime(timestampMs: Long): String {
    val diffMs = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    val minutes = diffMs / 60_000L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
        minutes < 1L -> stringResource(R.string.time_now)
        minutes < 60L -> stringResource(R.string.time_minutes, minutes.toInt())
        hours < 24L -> stringResource(R.string.time_hours, hours.toInt())
        else -> stringResource(R.string.time_days, days.toInt())
    }
}
