package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.VideoFormat
import com.example.data.VideoItem
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.HomeVideoCard
import com.example.ui.components.shareVideoText
import com.example.ui.theme.DekhloRed
import com.example.ui.theme.PureWhite
import com.example.viewmodel.DekhloUiState

@Composable
fun FollowingScreen(
    uiState: DekhloUiState,
    onSetFilter: (VideoFormat?) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenCreator: (String) -> Unit,
    onOpenVideo: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onAddComment: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var activeCommentVideo by remember { mutableStateOf<VideoItem?>(null) }

    val followedCreators = uiState.followedCreators
    val feed = uiState.followingFeedVideos

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = stringResource(R.string.nav_following),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "${followedCreators.size} creators followed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onOpenSearch,
                modifier = Modifier.testTag("following_search_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = stringResource(R.string.action_search),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        if (followedCreators.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Outlined.GroupAdd,
                    contentDescription = null,
                    tint = DekhloRed,
                    modifier = Modifier.size(64.dp),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.empty_following_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.empty_following_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onOpenSearch,
                    colors = ButtonDefaults.buttonColors(containerColor = DekhloRed, contentColor = PureWhite),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(stringResource(R.string.discover_creators))
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.section_following_creators),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(followedCreators, key = { it.id }) { creator ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(68.dp)
                                        .clickable { onOpenCreator(creator.id) }
                                        .testTag("following_avatar_${creator.id}"),
                                ) {
                                    CreatorAvatar(
                                        initials = creator.initials,
                                        colorHex = creator.avatarColorHex,
                                        size = 58.dp,
                                        showRing = creator.hasNewDrop,
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = creator.name.substringBefore(" "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val chips: List<Pair<String, VideoFormat?>> = listOf(
                            "All Updates" to null,
                            "Shorts" to VideoFormat.SHORT,
                            "Videos" to VideoFormat.VIDEO,
                        )
                        chips.forEach { (label, format) ->
                            val selected = uiState.followingFilter == format
                            FilterChip(
                                selected = selected,
                                onClick = { onSetFilter(format) },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DekhloRed,
                                    selectedLabelColor = PureWhite,
                                ),
                            )
                        }
                    }
                }

                items(feed, key = { it.id }) { video ->
                    val creator = uiState.creatorById(video.creatorId)
                    HomeVideoCard(
                        video = video,
                        creator = creator,
                        isLiked = uiState.isLiked(video.id),
                        isSaved = uiState.isSaved(video.id),
                        likeCount = uiState.displayLikes(video),
                        commentCount = uiState.displayComments(video),
                        onWatchClick = { onOpenVideo(video.id) },
                        onCreatorClick = { onOpenCreator(creator.id) },
                        onLikeClick = { onToggleLike(video.id) },
                        onCommentClick = { activeCommentVideo = video },
                        onSaveClick = { onToggleSave(video.id) },
                        onShareClick = { shareVideoText(context, video, creator) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }

    activeCommentVideo?.let { video ->
        CommentsBottomSheet(
            video = video,
            totalComments = uiState.displayComments(video),
            comments = uiState.commentsFor(video.id),
            onDismiss = { activeCommentVideo = null },
            onAddComment = { text -> onAddComment(video.id, text) },
        )
    }
}
