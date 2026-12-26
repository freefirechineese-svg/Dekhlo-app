package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SampleData
import com.example.data.VideoItem
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.DekhloBrandLogo
import com.example.ui.components.HomeVideoCard
import com.example.ui.components.PhaseOneBanner
import com.example.ui.components.QuickShortCard
import com.example.ui.components.VideoArtwork
import com.example.ui.components.formatCompactCount
import com.example.ui.components.shareVideoText
import com.example.ui.theme.DekhloRed
import com.example.ui.theme.DekhloRedBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.viewmodel.DekhloUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: DekhloUiState,
    onSelectCategory: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenShortVideo: (String) -> Unit,
    onOpenCreator: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onAddComment: (String, String) -> Unit,
    onMarkNotificationsRead: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var activeCommentVideo by remember { mutableStateOf<VideoItem?>(null) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val unreadCount = uiState.notifications.count { it.isUnread }
    val featuredVideo = uiState.videos.firstOrNull { it.isFeatured } ?: uiState.videos.first()
    val featuredCreator = uiState.creatorById(featuredVideo.creatorId)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isWide = maxWidth >= 700.dp
        val feedVideos = uiState.homeFilteredVideos

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    DekhloBrandLogo()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenCategories,
                            modifier = Modifier.testTag("home_categories_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GridView,
                                contentDescription = stringResource(R.string.categories_title),
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier.testTag("home_search_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = stringResource(R.string.action_search),
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        IconButton(
                            onClick = {
                                showNotificationsSheet = true
                                onMarkNotificationsRead()
                            },
                            modifier = Modifier.testTag("home_notifications_button"),
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Badge(containerColor = DekhloRed) {
                                            Text(unreadCount.toString(), color = PureWhite)
                                        }
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = stringResource(R.string.action_notifications),
                                    tint = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                    }
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(SampleData.homeCategories, key = { it }) { category ->
                        val selected = uiState.selectedHomeCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(category) },
                            label = {
                                Text(
                                    text = category,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            shape = RoundedCornerShape(22.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DekhloRed,
                                selectedLabelColor = PureWhite,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = DekhloRed,
                            ),
                            modifier = Modifier.testTag("home_chip_${category.lowercase().replace(" ", "_")}"),
                        )
                    }
                }
            }

            if (uiState.selectedHomeCategory == "All") {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onOpenShortVideo(featuredVideo.id) }
                            .testTag("home_hero_card"),
                        shape = RoundedCornerShape(22.dp),
                        color = ObsidianBlack,
                        border = BorderStroke(1.dp, DekhloRed.copy(alpha = 0.45f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(if (isWide) 2.35f else 16f / 10.5f),
                        ) {
                            VideoArtwork(
                                drawableRes = featuredVideo.thumbnailRes,
                                contentDescription = featuredVideo.title,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colorStops = arrayOf(
                                                0f to Color.Black.copy(alpha = 0.2f),
                                                0.45f to Color.Black.copy(alpha = 0.25f),
                                                1f to Color.Black.copy(alpha = 0.92f),
                                            ),
                                        ),
                                    ),
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = DekhloRed,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Whatshot,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = "SPOTLIGHT",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = ObsidianBlack.copy(alpha = 0.72f),
                                ) {
                                    Text(
                                        text = "${formatCompactCount(featuredVideo.viewsCount)} views",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = featuredVideo.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PureWhite,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.clickable { onOpenCreator(featuredCreator.id) },
                                    ) {
                                        CreatorAvatar(
                                            initials = featuredCreator.initials,
                                            colorHex = featuredCreator.avatarColorHex,
                                            size = 30.dp,
                                            showRing = true,
                                        )
                                        Column {
                                            Text(
                                                text = featuredCreator.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = PureWhite,
                                            )
                                            Text(
                                                text = "${featuredVideo.category} · ${featuredCreator.city}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PureWhite.copy(alpha = 0.75f),
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { onOpenShortVideo(featuredVideo.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DekhloRed,
                                            contentColor = PureWhite,
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        modifier = Modifier.testTag("hero_watch_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Watch",
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(DekhloRed),
                                )
                                Text(
                                    text = stringResource(R.string.section_quick_shorts),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                            TextButton(
                                onClick = onOpenCategories,
                                modifier = Modifier.testTag("home_all_categories_btn"),
                            ) {
                                Text(
                                    text = stringResource(R.string.action_browse_all),
                                    color = DekhloRedBright,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(uiState.quickShorts, key = { "quick_${it.id}" }) { short ->
                                QuickShortCard(
                                    video = short,
                                    creator = uiState.creatorById(short.creatorId),
                                    onClick = { onOpenShortVideo(short.id) },
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PhaseOneBanner()
                    Text(
                        text = if (uiState.selectedHomeCategory == "All") {
                            stringResource(R.string.section_featured_feed)
                        } else {
                            "${uiState.selectedHomeCategory} (${feedVideos.size})"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            if (isWide) {
                val chunked = feedVideos.chunked(2)
                items(chunked) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        rowItems.forEach { video ->
                            val creator = uiState.creatorById(video.creatorId)
                            HomeVideoCard(
                                video = video,
                                creator = creator,
                                isLiked = uiState.isLiked(video.id),
                                isSaved = uiState.isSaved(video.id),
                                likeCount = uiState.displayLikes(video),
                                commentCount = uiState.displayComments(video),
                                onWatchClick = { onOpenShortVideo(video.id) },
                                onCreatorClick = { onOpenCreator(creator.id) },
                                onLikeClick = { onToggleLike(video.id) },
                                onCommentClick = { activeCommentVideo = video },
                                onSaveClick = { onToggleSave(video.id) },
                                onShareClick = { shareVideoText(context, video, creator) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(feedVideos, key = { it.id }) { video ->
                    val creator = uiState.creatorById(video.creatorId)
                    HomeVideoCard(
                        video = video,
                        creator = creator,
                        isLiked = uiState.isLiked(video.id),
                        isSaved = uiState.isSaved(video.id),
                        likeCount = uiState.displayLikes(video),
                        commentCount = uiState.displayComments(video),
                        onWatchClick = { onOpenShortVideo(video.id) },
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

    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Notifications",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                uiState.notifications.forEachIndexed { idx, item ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = item.timeAgo,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (idx < uiState.notifications.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    }
                }
            }
        }
    }
}
