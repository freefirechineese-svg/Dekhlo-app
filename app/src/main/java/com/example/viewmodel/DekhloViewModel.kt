package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.CategoryItem
import com.example.data.CommentItem
import com.example.data.Creator
import com.example.data.NotificationItem
import com.example.data.SampleData
import com.example.data.UploadDraft
import com.example.data.UploadVisibility
import com.example.data.VideoFormat
import com.example.data.VideoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class DekhloUiState(
    val creators: List<Creator> = SampleData.creators,
    val currentUser: Creator = SampleData.currentUser,
    val videos: List<VideoItem> = SampleData.videos,
    val categories: List<CategoryItem> = SampleData.categories,
    val comments: List<CommentItem> = SampleData.initialComments,
    val notifications: List<NotificationItem> = SampleData.initialNotifications,
    val likedVideoIds: Set<String> = setOf("v2", "v4"),
    val savedVideoIds: Set<String> = setOf("v1", "v3"),
    val followedCreatorIds: Set<String> = SampleData.initialFollowedCreatorIds,
    val selectedHomeCategory: String = "All",
    val followingFilter: VideoFormat? = null,
    val shortsFeedMode: ShortsFeedMode = ShortsFeedMode.FOR_YOU,
    val searchQuery: String = "",
    val recentSearches: List<String> = listOf("Pav Bhaji", "Jaipur", "Cricket", "Rooftop Dance"),
    val uploadDraft: UploadDraft = UploadDraft(),
    val isDarkTheme: Boolean = true,
) {
    fun creatorById(id: String): Creator =
        if (id == currentUser.id) currentUser
        else creators.find { it.id == id } ?: creators.first()

    fun isFollowed(creatorId: String): Boolean = followedCreatorIds.contains(creatorId)

    fun isLiked(videoId: String): Boolean = likedVideoIds.contains(videoId)

    fun isSaved(videoId: String): Boolean = savedVideoIds.contains(videoId)

    fun commentsFor(videoId: String): List<CommentItem> =
        comments.filter { it.videoId == videoId }

    fun displayLikes(video: VideoItem): Int =
        video.likesCount + (if (isLiked(video.id)) 1 else 0)

    fun displayComments(video: VideoItem): Int =
        video.commentsCount + comments.count { it.videoId == video.id && it.isLocalPreview }

    val homeFilteredVideos: List<VideoItem>
        get() = when (selectedHomeCategory) {
            "All" -> videos
            "Trending" -> videos.sortedByDescending { it.viewsCount }
            else -> videos.filter { it.category.equals(selectedHomeCategory, ignoreCase = true) }
        }

    val quickShorts: List<VideoItem>
        get() = videos.filter { it.format == VideoFormat.SHORT }

    val shortsFeedVideos: List<VideoItem>
        get() {
            val base = videos.filter { it.format == VideoFormat.SHORT } + videos.filter { it.format == VideoFormat.VIDEO }
            return when (shortsFeedMode) {
                ShortsFeedMode.FOR_YOU -> base
                ShortsFeedMode.FOLLOWING -> base.filter { followedCreatorIds.contains(it.creatorId) }
                    .ifEmpty { base }
            }
        }

    val followedCreators: List<Creator>
        get() = creators.filter { followedCreatorIds.contains(it.id) }

    val followingFeedVideos: List<VideoItem>
        get() = videos.filter { video ->
            followedCreatorIds.contains(video.creatorId) &&
                (followingFilter == null || video.format == followingFilter)
        }
}

enum class ShortsFeedMode(val label: String) {
    FOR_YOU("For You"),
    FOLLOWING("Following"),
}

class DekhloViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(DekhloUiState())
    val uiState: StateFlow<DekhloUiState> = _uiState.asStateFlow()

    fun selectHomeCategory(category: String) {
        _uiState.update { it.copy(selectedHomeCategory = category) }
    }

    fun setFollowingFilter(format: VideoFormat?) {
        _uiState.update { it.copy(followingFilter = format) }
    }

    fun setShortsFeedMode(mode: ShortsFeedMode) {
        _uiState.update { it.copy(shortsFeedMode = mode) }
    }

    fun toggleLike(videoId: String) {
        _uiState.update { state ->
            val updated = if (state.likedVideoIds.contains(videoId)) {
                state.likedVideoIds - videoId
            } else {
                state.likedVideoIds + videoId
            }
            state.copy(likedVideoIds = updated)
        }
    }

    fun setLiked(videoId: String) {
        _uiState.update { state ->
            state.copy(likedVideoIds = state.likedVideoIds + videoId)
        }
    }

    fun toggleSave(videoId: String) {
        _uiState.update { state ->
            val updated = if (state.savedVideoIds.contains(videoId)) {
                state.savedVideoIds - videoId
            } else {
                state.savedVideoIds + videoId
            }
            state.copy(savedVideoIds = updated)
        }
    }

    fun toggleFollow(creatorId: String) {
        if (creatorId == SampleData.currentUser.id) return
        _uiState.update { state ->
            val next = if (state.followedCreatorIds.contains(creatorId)) {
                state.followedCreatorIds - creatorId
            } else {
                state.followedCreatorIds + creatorId
            }
            state.copy(
                followedCreatorIds = next,
                currentUser = state.currentUser.copy(followingCount = next.size),
            )
        }
    }

    fun addLocalComment(videoId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val newComment = CommentItem(
            id = "local_${UUID.randomUUID()}",
            videoId = videoId,
            authorName = _uiState.value.currentUser.name,
            authorHandle = _uiState.value.currentUser.handle,
            authorInitials = _uiState.value.currentUser.initials,
            avatarColorHex = _uiState.value.currentUser.avatarColorHex,
            text = trimmed,
            timeAgo = "Just now",
            likesCount = 1,
            isLocalPreview = true,
        )
        _uiState.update { state ->
            state.copy(comments = listOf(newComment) + state.comments)
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun commitRecentSearch(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            val updated = (listOf(clean) + state.recentSearches.filterNot { it.equals(clean, ignoreCase = true) }).take(8)
            state.copy(recentSearches = updated, searchQuery = clean)
        }
    }

    fun removeRecentSearch(term: String) {
        _uiState.update { state ->
            state.copy(recentSearches = state.recentSearches.filterNot { it == term })
        }
    }

    fun clearNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isUnread = false) })
        }
    }

    fun updateUploadMedia(uriString: String?, isVideo: Boolean) {
        _uiState.update { state ->
            state.copy(uploadDraft = state.uploadDraft.copy(mediaUri = uriString, mediaIsVideo = isVideo))
        }
    }

    fun updateUploadCaption(caption: String) {
        _uiState.update { state ->
            state.copy(uploadDraft = state.uploadDraft.copy(caption = caption.take(220)))
        }
    }

    fun updateUploadCategory(category: String) {
        _uiState.update { state ->
            state.copy(uploadDraft = state.uploadDraft.copy(selectedCategory = category))
        }
    }

    fun updateUploadAspect(vertical: Boolean) {
        _uiState.update { state ->
            state.copy(uploadDraft = state.uploadDraft.copy(aspectIsVertical = vertical))
        }
    }

    fun updateUploadVisibility(visibility: UploadVisibility) {
        _uiState.update { state ->
            state.copy(uploadDraft = state.uploadDraft.copy(visibility = visibility))
        }
    }

    fun updateUploadAudio(audio: String) {
        _uiState.update { state ->
            state.copy(uploadDraft = state.uploadDraft.copy(selectedAudio = audio))
        }
    }

    fun toggleUploadComments(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(uploadDraft = state.uploadDraft.copy(allowComments = enabled))
        }
    }

    fun toggleUploadDuets(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(uploadDraft = state.uploadDraft.copy(allowDuets = enabled))
        }
    }

    fun resetUploadDraft() {
        _uiState.update { it.copy(uploadDraft = UploadDraft()) }
    }

    fun toggleTheme() {
        _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }
}
