package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class VideoFormat {
    SHORT,
    VIDEO,
}

enum class UploadVisibility(val label: String, val subtitle: String) {
    PUBLIC("Public", "Anyone on DEKHLO can watch"),
    FOLLOWERS("Followers", "Only people who follow you"),
    PRIVATE("Private", "Only visible in your drafts"),
}

data class Creator(
    val id: String,
    val name: String,
    val handle: String,
    val city: String,
    val bio: String,
    val followersCount: Int,
    val followingCount: Int,
    val totalLikesCount: Int,
    val isVerified: Boolean,
    val hasNewDrop: Boolean,
    @param:DrawableRes val bannerRes: Int,
    val avatarColorHex: Long,
    val accentHue: Color,
    val initials: String,
)

data class VideoItem(
    val id: String,
    val title: String,
    val caption: String,
    val creatorId: String,
    val category: String,
    val format: VideoFormat,
    @param:DrawableRes val thumbnailRes: Int,
    val tintOverlay: Color,
    val durationText: String,
    val viewsCount: Int,
    val likesCount: Int,
    val commentsCount: Int,
    val sharesCount: Int,
    val postedAgo: String,
    val audioTrack: String,
    val hashtags: List<String>,
    val isFeatured: Boolean = false,
)

data class CategoryItem(
    val id: String,
    val name: String,
    val tagline: String,
    val videoCountLabel: String,
    @param:DrawableRes val coverRes: Int,
    val accentColor: Color,
    val sampleHashtag: String,
)

data class CommentItem(
    val id: String,
    val videoId: String,
    val authorName: String,
    val authorHandle: String,
    val authorInitials: String,
    val avatarColorHex: Long,
    val text: String,
    val timeAgo: String,
    val likesCount: Int,
    val isLocalPreview: Boolean = false,
)

data class NotificationItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val timeAgo: String,
    val isUnread: Boolean,
)

data class UploadDraft(
    val mediaUri: String? = null,
    val mediaIsVideo: Boolean = true,
    val caption: String = "",
    val selectedCategory: String = "Comedy",
    val aspectIsVertical: Boolean = true,
    val visibility: UploadVisibility = UploadVisibility.PUBLIC,
    val allowComments: Boolean = true,
    val allowDuets: Boolean = true,
    val selectedAudio: String = "Original Sound — DEKHLO Studio",
)
