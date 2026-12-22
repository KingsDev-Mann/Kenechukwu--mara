package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class PostCategory(val label: String) {
    ARCHITECTURE("Architecture"),
    NATURE("Nature"),
    PORTRAIT("Portrait"),
    STREET("Street"),
    DESIGN("Design"),
    ART("Art"),
    DAILY("Daily");

    companion object {
        fun fromRaw(raw: String?): PostCategory =
            entries.firstOrNull { it.name == raw } ?: DAILY
    }
}

enum class ImageFilter(val label: String, val tagline: String) {
    ORIGINAL("Original", "Natural light"),
    WARM_FILM("Warm Film", "Portra softness"),
    NOIR("Noir", "Classic mono"),
    GOLDEN("Golden", "Late sun amber"),
    SAGE("Sage", "Muted botanical"),
    SEPIA("Sepia", "Archival print"),
    VINTAGE("Vintage", "Faded emulsion");

    companion object {
        fun fromRaw(raw: String?): ImageFilter =
            entries.firstOrNull { it.name == raw } ?: ORIGINAL
    }
}

enum class PostVisibility(val label: String, val subtitle: String) {
    PUBLIC("Public", "Everyone signed in can view and chat"),
    RESTRICTED("Audited", "Only you and approved User IDs can view"),
    PRIVATE("Private", "Visible only to you in your Studio");

    companion object {
        fun fromRaw(raw: String?): PostVisibility =
            entries.firstOrNull { it.name == raw } ?: PUBLIC
    }
}

enum class CollageLayout(val label: String) {
    MASONRY("Masonry"),
    EDITORIAL("Editorial"),
    GRID("Grid"),
    TIMELINE("Timeline")
}

enum class GallerySortOrder(val label: String) {
    NEWEST("Newest"),
    OLDEST("Oldest"),
    MOST_LIKED("Most liked"),
    MOST_DISCUSSED("Most discussed")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val craft: String = "Visual Curator",
    val bio: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GalleryPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val title: String = "",
    val description: String = "",
    val category: String = PostCategory.DAILY.name,
    val filter: String = ImageFilter.ORIGINAL.name,
    val imageData: String? = null,
    val bundledResKey: String? = null,
    val aspectRatio: Double = 0.75,
    val visibility: String = PostVisibility.PUBLIC.name,
    val allowedViewerIds: List<String> = emptyList(),
    val likeCount: Long = 0,
    val commentCount: Long = 0,
    val viewCount: Long = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: PostCategory get() = PostCategory.fromRaw(category)
    val filterEnum: ImageFilter get() = ImageFilter.fromRaw(filter)
    val visibilityEnum: PostVisibility get() = PostVisibility.fromRaw(visibility)
    val createdAtMillis: Long get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    val safeAspectRatio: Float get() = aspectRatio.toFloat().coerceIn(0.56f, 1.85f)
}

@Keep
@IgnoreExtraProperties
data class ChatComment(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val text: String = "",
    val authorReply: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val createdAtMillis: Long get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class ViewerAuditEntry(
    @DocumentId val id: String = "",
    val viewerId: String = "",
    val viewerName: String = "",
    @ServerTimestamp val viewedAt: Timestamp? = null,
    val viewCount: Long = 1
) {
    val viewedAtMillis: Long get() = viewedAt?.toDate()?.time ?: System.currentTimeMillis()
}

fun formatRelativeTime(millis: Long): String {
    val now = System.currentTimeMillis()
    val diff = (now - millis).coerceAtLeast(0L)
    val seconds = diff / 1000L
    val minutes = seconds / 60L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
        seconds < 60 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(millis))
    }
}

fun formatExactTimestamp(millis: Long): String =
    SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault()).format(Date(millis))

fun formatDayHeader(millis: Long): String {
    val today = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
    val target = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date(millis))
    val yesterday = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        .format(Date(System.currentTimeMillis() - 86_400_000L))
    return when (target) {
        today -> "Today"
        yesterday -> "Yesterday"
        else -> SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date(millis))
    }
}

fun formatChatTime(millis: Long): String =
    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
