package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Creator
import com.example.data.VideoItem
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.VideoArtwork
import com.example.ui.components.formatCompactCount
import com.example.ui.components.shareVideoText
import com.example.ui.theme.DekhloRed
import com.example.ui.theme.DekhloRedBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VerifiedBlue
import com.example.viewmodel.DekhloUiState
import com.example.viewmodel.ShortsFeedMode
import kotlinx.coroutines.delay

@Composable
fun ShortsScreen(
    uiState: DekhloUiState,
    initialVideoId: String?,
    onFeedModeChange: (ShortsFeedMode) -> Unit,
    onToggleLike: (String) -> Unit,
    onSetLiked: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onToggleFollow: (String) -> Unit,
    onAddComment: (String, String) -> Unit,
    onOpenCreator: (String) -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val videos = uiState.shortsFeedVideos
    val startIndex = remember(initialVideoId, videos) {
        if (initialVideoId == null) 0
        else videos.indexOfFirst { it.id == initialVideoId }.coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(
        initialPage = startIndex,
        pageCount = { videos.size.coerceAtLeast(1) },
    )

    var activeCommentVideo by remember { mutableStateOf<VideoItem?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("shorts_pager_container"),
    ) {
        if (videos.isNotEmpty()) {
            VerticalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("shorts_vertical_pager"),
            ) { page ->
                val video = videos[page]
                val creator = uiState.creatorById(video.creatorId)
                val isCurrentPage = pagerState.currentPage == page
                ShortReelPage(
                    video = video,
                    creator = creator,
                    isActive = isCurrentPage,
                    isLiked = uiState.isLiked(video.id),
                    isSaved = uiState.isSaved(video.id),
                    isFollowed = uiState.isFollowed(creator.id),
                    likeCount = uiState.displayLikes(video),
                    commentCount = uiState.displayComments(video),
                    onDoubleTapLike = { onSetLiked(video.id) },
                    onToggleLike = { onToggleLike(video.id) },
                    onOpenComments = { activeCommentVideo = video },
                    onShare = { shareVideoText(context, video, creator) },
                    onToggleSave = { onToggleSave(video.id) },
                    onToggleFollow = { onToggleFollow(creator.id) },
                    onOpenCreator = { onOpenCreator(creator.id) },
                )
            }
        }

        // Top overlay switcher (Following / For You + Search)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent),
                    ),
                )
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = CircleShape,
                color = ObsidianBlack.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, DekhloRed.copy(alpha = 0.55f)),
            ) {
                Text(
                    text = "PREVIEW",
                    color = PureWhite,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ShortsFeedMode.entries.forEach { mode ->
                    val active = uiState.shortsFeedMode == mode
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onFeedModeChange(mode) }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .testTag("shorts_mode_${mode.name.lowercase()}"),
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) PureWhite else PureWhite.copy(alpha = 0.62f),
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .width(if (active) 24.dp else 0.dp)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(DekhloRed),
                        )
                    }
                }
            }

            IconButton(
                onClick = onOpenSearch,
                modifier = Modifier.testTag("shorts_search_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = stringResource(R.string.action_search),
                    tint = PureWhite,
                )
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

@Composable
private fun ShortReelPage(
    video: VideoItem,
    creator: Creator,
    isActive: Boolean,
    isLiked: Boolean,
    isSaved: Boolean,
    isFollowed: Boolean,
    likeCount: Int,
    commentCount: Int,
    onDoubleTapLike: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onShare: () -> Unit,
    onToggleSave: () -> Unit,
    onToggleFollow: () -> Unit,
    onOpenCreator: () -> Unit,
) {
    var isPaused by remember(video.id) { mutableStateOf(false) }
    var showPauseIndicator by remember { mutableStateOf(false) }
    var showHeartBurst by remember { mutableStateOf(false) }
    var captionExpanded by remember(video.id) { mutableStateOf(false) }
    var progress by remember(video.id) { mutableFloatStateOf(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "shorts_ambient")
    val ambientScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ken_burns_scale",
    )
    val discRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "disc_rotation",
    )

    val likePopScale by animateFloatAsState(
        targetValue = if (isLiked) 1.18f else 1.0f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = 400f),
        label = "like_pop",
    )

    LaunchedEffect(isActive, isPaused, video.id) {
        if (isActive && !isPaused) {
            while (true) {
                delay(100L)
                progress = (progress + 0.009f).let { if (it >= 1f) 0f else it }
            }
        }
    }

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(650L)
            showHeartBurst = false
        }
    }

    LaunchedEffect(showPauseIndicator) {
        if (showPauseIndicator) {
            delay(700L)
            showPauseIndicator = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .pointerInput(video.id) {
                detectTapGestures(
                    onTap = {
                        isPaused = !isPaused
                        showPauseIndicator = true
                    },
                    onDoubleTap = {
                        onDoubleTapLike()
                        showHeartBurst = true
                    },
                )
            },
    ) {
        VideoArtwork(
            drawableRes = video.thumbnailRes,
            contentDescription = video.title,
            tintOverlay = video.tintOverlay,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val activeScale = if (isActive && !isPaused) ambientScale else 1.02f
                    scaleX = activeScale
                    scaleY = activeScale
                },
        )

        // Contrast scrims top and bottom
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to Color.Black.copy(alpha = 0.45f),
                            0.28f to Color.Transparent,
                            0.55f to Color.Black.copy(alpha = 0.12f),
                            0.85f to Color.Black.copy(alpha = 0.78f),
                            1f to Color.Black.copy(alpha = 0.94f),
                        ),
                    ),
                ),
        )

        // Center double-tap heart burst
        AnimatedVisibility(
            visible = showHeartBurst,
            enter = scaleIn(spring(dampingRatio = 0.45f)) + fadeIn(),
            exit = scaleOut(tween(220)) + fadeOut(tween(220)),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = DekhloRedBright,
                modifier = Modifier.size(110.dp),
            )
        }

        // Tap pause/play feedback indicator
        AnimatedVisibility(
            visible = showPauseIndicator,
            enter = fadeIn() + scaleIn(initialScale = 0.8f),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(ObsidianBlack.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isPaused) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPaused) "Paused" else "Playing",
                    tint = PureWhite,
                    modifier = Modifier.size(38.dp),
                )
            }
        }

        // Right-side social action rail
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Creator avatar with follow badge
            Box(
                modifier = Modifier.padding(bottom = 6.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                CreatorAvatar(
                    initials = creator.initials,
                    colorHex = creator.avatarColorHex,
                    size = 50.dp,
                    showRing = true,
                    onClick = onOpenCreator,
                )
                Box(
                    modifier = Modifier
                        .offset(y = 10.dp)
                        .clip(CircleShape)
                        .background(if (isFollowed) PureWhite else DekhloRed)
                        .border(2.dp, ObsidianBlack, CircleShape)
                        .clickable(onClick = onToggleFollow)
                        .size(24.dp)
                        .testTag("shorts_follow_badge_${video.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isFollowed) Icons.Filled.Check else Icons.Filled.Add,
                        contentDescription = if (isFollowed) "Following" else "Follow creator",
                        tint = if (isFollowed) ObsidianBlack else PureWhite,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }

            ShortActionRailItem(
                icon = {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.action_like),
                        tint = if (isLiked) DekhloRedBright else PureWhite,
                        modifier = Modifier
                            .size(30.dp)
                            .scale(likePopScale),
                    )
                },
                label = formatCompactCount(likeCount),
                onClick = onToggleLike,
                tag = "shorts_like_${video.id}",
            )

            ShortActionRailItem(
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = stringResource(R.string.action_comment),
                        tint = PureWhite,
                        modifier = Modifier.size(28.dp),
                    )
                },
                label = formatCompactCount(commentCount),
                onClick = onOpenComments,
                tag = "shorts_comment_${video.id}",
            )

            ShortActionRailItem(
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.action_share),
                        tint = PureWhite,
                        modifier = Modifier.size(28.dp),
                    )
                },
                label = formatCompactCount(video.sharesCount),
                onClick = onShare,
                tag = "shorts_share_${video.id}",
            )

            ShortActionRailItem(
                icon = {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.action_save),
                        tint = if (isSaved) DekhloRedBright else PureWhite,
                        modifier = Modifier.size(28.dp),
                    )
                },
                label = if (isSaved) "Saved" else "Save",
                onClick = onToggleSave,
                tag = "shorts_save_${video.id}",
            )

            // Rotating audio disc
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .size(44.dp)
                    .rotate(if (isActive && !isPaused) discRotation else 0f)
                    .clip(CircleShape)
                    .background(
                        Brush.sweepGradient(
                            listOf(Color(0xFF1F1F26), DekhloRed, Color(0xFF1F1F26), PureWhite.copy(alpha = 0.25f), Color(0xFF1F1F26)),
                        ),
                    )
                    .border(2.dp, ObsidianBlack, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(PureWhite),
                )
            }
        }

        // Bottom left creator info, caption & audio ticker
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 86.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable(onClick = onOpenCreator),
                ) {
                    Text(
                        text = creator.handle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                    )
                    if (creator.isVerified) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Verified",
                            tint = VerifiedBlue,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isFollowed) PureWhite.copy(alpha = 0.22f) else DekhloRed,
                    border = if (isFollowed) BorderStroke(1.dp, PureWhite.copy(alpha = 0.6f)) else null,
                    modifier = Modifier
                        .clickable(onClick = onToggleFollow)
                        .testTag("shorts_follow_pill_${video.id}"),
                ) {
                    Text(
                        text = if (isFollowed) stringResource(R.string.action_following) else stringResource(R.string.action_follow),
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }

            Text(
                text = video.title,
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = "${video.caption} ${video.hashtags.joinToString(" ")}",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.88f),
                maxLines = if (captionExpanded) 5 else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable { captionExpanded = !captionExpanded },
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ObsidianBlack.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
                ) {
                    Text(
                        text = video.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = video.audioTrack,
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Thin animated red playback progress bar
        LinearProgressIndicator(
            progress = { progress },
            color = DekhloRed,
            trackColor = PureWhite.copy(alpha = 0.24f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(2.5.dp),
        )
    }
}

@Composable
private fun ShortActionRailItem(
    icon: @Composable () -> Unit,
    label: String,
    onClick: () -> Unit,
    tag: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.testTag(tag),
    ) {
        IconButton(onClick = onClick) {
            icon()
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PureWhite,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
