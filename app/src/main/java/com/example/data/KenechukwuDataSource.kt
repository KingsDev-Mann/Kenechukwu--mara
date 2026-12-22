package com.example.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import java.util.Date
import java.util.UUID

data class MaraSeedFrame(
    val id: String,
    val resKey: String,
    val title: String,
    val description: String,
    val category: PostCategory,
    val filter: ImageFilter,
    val aspectRatio: Double,
    val hoursAgo: Long,
    val sampleLikes: Long,
    val sampleViews: Long
)

object MaraCollectionCatalog {
    val frames: List<MaraSeedFrame> = listOf(
        MaraSeedFrame(
            id = "mara_01",
            resKey = "mara_terracotta",
            title = "Golden Hour in Terracotta",
            description = "Warm amber walls, effortless poise, and that signature radiant smile that brightens every room she walks into.",
            category = PostCategory.PORTRAIT,
            filter = ImageFilter.ORIGINAL,
            aspectRatio = 0.56,
            hoursAgo = 1,
            sampleLikes = 94,
            sampleViews = 214
        ),
        MaraSeedFrame(
            id = "mara_02",
            resKey = "mara_serene",
            title = "Peaceful & Radiant",
            description = "Eyes gently closed, softest smile, and pure calm. One of those quiet frames that reminds you what grace looks like.",
            category = PostCategory.PORTRAIT,
            filter = ImageFilter.WARM_FILM,
            aspectRatio = 0.89,
            hoursAgo = 4,
            sampleLikes = 112,
            sampleViews = 248
        ),
        MaraSeedFrame(
            id = "mara_03",
            resKey = "mara_black_dress",
            title = "Pure Joy in Black",
            description = "Caught mid-laugh in the ruffled black dress and sneakers — confident, playful, and completely unforgettable.",
            category = PostCategory.STREET,
            filter = ImageFilter.ORIGINAL,
            aspectRatio = 0.56,
            hoursAgo = 9,
            sampleLikes = 108,
            sampleViews = 236
        ),
        MaraSeedFrame(
            id = "mara_04",
            resKey = "mara_rust_chic",
            title = "Rust & Blush Afternoon",
            description = "Looking back over her shoulder in warm rust tones and blush trousers — sunshine couldn't pick a better subject.",
            category = PostCategory.DESIGN,
            filter = ImageFilter.GOLDEN,
            aspectRatio = 0.57,
            hoursAgo = 16,
            sampleLikes = 89,
            sampleViews = 197
        ),
        MaraSeedFrame(
            id = "mara_05",
            resKey = "mara_cobalt",
            title = "Royal Blue Glow",
            description = "Pleated cobalt blue from head to toe with a smile bright enough to stop the clock.",
            category = PostCategory.PORTRAIT,
            filter = ImageFilter.ORIGINAL,
            aspectRatio = 0.56,
            hoursAgo = 27,
            sampleLikes = 97,
            sampleViews = 205
        ),
        MaraSeedFrame(
            id = "mara_06",
            resKey = "mara_floral",
            title = "Blooming in Color",
            description = "Vibrant floral prints, cascading curls, and golden outdoor warmth — celebrating every bright hue of Mara.",
            category = PostCategory.ART,
            filter = ImageFilter.ORIGINAL,
            aspectRatio = 0.56,
            hoursAgo = 39,
            sampleLikes = 86,
            sampleViews = 183
        ),
        MaraSeedFrame(
            id = "mara_07",
            resKey = "mara_soft_glow",
            title = "Quiet Sunshine",
            description = "A tender close-up filled with warmth, softness, and the gentle spark in her eyes.",
            category = PostCategory.PORTRAIT,
            filter = ImageFilter.WARM_FILM,
            aspectRatio = 0.73,
            hoursAgo = 52,
            sampleLikes = 105,
            sampleViews = 229
        ),
        MaraSeedFrame(
            id = "mara_08",
            resKey = "mara_doorway",
            title = "Classic Stripes & Shades",
            description = "Standing proud at the doorway in crisp blue stripes, copper braids, and cool effortless style.",
            category = PostCategory.STREET,
            filter = ImageFilter.ORIGINAL,
            aspectRatio = 0.56,
            hoursAgo = 68,
            sampleLikes = 78,
            sampleViews = 164
        ),
        MaraSeedFrame(
            id = "mara_09",
            resKey = "mara_striped_turn",
            title = "Over the Shoulder",
            description = "Turning back on the sunlit steps with a playful grin — crisp denim, bold frames, timeless energy.",
            category = PostCategory.ARCHITECTURE,
            filter = ImageFilter.VINTAGE,
            aspectRatio = 0.56,
            hoursAgo = 82,
            sampleLikes = 74,
            sampleViews = 158
        ),
        MaraSeedFrame(
            id = "mara_10",
            resKey = "mara_denim_smile",
            title = "Steps in Blue",
            description = "Star-kissed denim, striped shirt, and that calm confidence that turns everyday steps into a cover shoot.",
            category = PostCategory.DAILY,
            filter = ImageFilter.ORIGINAL,
            aspectRatio = 0.56,
            hoursAgo = 98,
            sampleLikes = 81,
            sampleViews = 171
        ),
        MaraSeedFrame(
            id = "mara_11",
            resKey = "mara_blue_stripe",
            title = "Easy Weekend Smile",
            description = "Light blue stripes, relaxed sandals, and a spontaneous glance back that makes you smile right back.",
            category = PostCategory.DAILY,
            filter = ImageFilter.SAGE,
            aspectRatio = 0.56,
            hoursAgo = 118,
            sampleLikes = 69,
            sampleViews = 145
        ),
        MaraSeedFrame(
            id = "mara_12",
            resKey = "mara_puffs",
            title = "Sweet & Natural",
            description = "Two satin puffs, natural beauty, and a gentle smile — honoring the warmth in every simple moment.",
            category = PostCategory.PORTRAIT,
            filter = ImageFilter.ORIGINAL,
            aspectRatio = 0.75,
            hoursAgo = 142,
            sampleLikes = 91,
            sampleViews = 194
        )
    )
}

interface KenechukwuDataSource {
    val isPreviewMode: Boolean
    val currentUserId: String

    fun observeProfile(): Flow<UserProfile?>
    fun observeVisiblePosts(): Flow<List<GalleryPost>>
    fun observeLikedPostIds(): Flow<Set<String>>
    fun observeComments(postId: String): Flow<List<ChatComment>>
    fun observeViewerAudit(postId: String): Flow<List<ViewerAuditEntry>>

    suspend fun upsertProfile(
        displayName: String,
        craft: String,
        bio: String?,
        email: String? = null,
        photoUrl: String? = null
    ): Result<Unit>

    suspend fun seedMaraCollectionIfNeeded(
        authorName: String,
        authorPhotoUrl: String?
    ): Result<Int>

    suspend fun createPost(
        title: String,
        description: String,
        category: PostCategory,
        filter: ImageFilter,
        visibility: PostVisibility,
        allowedViewerIds: List<String>,
        imageData: String?,
        bundledResKey: String?,
        aspectRatio: Double,
        authorName: String,
        authorPhotoUrl: String?
    ): Result<String>

    suspend fun updatePostAudit(
        postId: String,
        title: String,
        description: String,
        category: PostCategory,
        visibility: PostVisibility,
        allowedViewerIds: List<String>
    ): Result<Unit>

    suspend fun deletePost(postId: String): Result<Unit>

    suspend fun toggleLike(post: GalleryPost, currentlyLiked: Boolean): Result<Unit>

    suspend fun addComment(
        post: GalleryPost,
        text: String,
        senderName: String,
        senderPhotoUrl: String?
    ): Result<Unit>

    suspend fun deleteComment(post: GalleryPost, commentId: String): Result<Unit>

    suspend fun recordView(post: GalleryPost, viewerName: String): Result<Unit>
}

class FirestoreGalleryDataSource(
    private val db: FirebaseFirestore,
    override val currentUserId: String
) : KenechukwuDataSource {

    override val isPreviewMode: Boolean = false

    private val usersCol get() = db.collection("users")
    private val postsCol get() = db.collection("posts")

    private fun requireUid(): String {
        check(currentUserId.isNotBlank()) { "Authentication required." }
        return currentUserId
    }

    override fun observeProfile(): Flow<UserProfile?> {
        val uid = requireUid()
        return usersCol.document(uid).snapshots().map { snap ->
            snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
    }

    override fun observeVisiblePosts(): Flow<List<GalleryPost>> {
        val uid = requireUid()
        val publicFlow = postsCol
            .whereEqualTo("visibility", PostVisibility.PUBLIC.name)
            .snapshots()
            .map { it.toPosts() }

        val mineFlow = postsCol
            .whereEqualTo("authorId", uid)
            .snapshots()
            .map { it.toPosts() }

        val allowlistedFlow = postsCol
            .whereArrayContains("allowedViewerIds", uid)
            .snapshots()
            .map { it.toPosts() }

        return combine(publicFlow, mineFlow, allowlistedFlow) { pub, mine, allowed ->
            val merged = LinkedHashMap<String, GalleryPost>()
            (pub + allowed + mine).forEach { post ->
                if (post.id.isNotBlank()) {
                    merged[post.id] = post
                }
            }
            merged.values.sortedByDescending { it.createdAtMillis }
        }
    }

    override fun observeLikedPostIds(): Flow<Set<String>> {
        val uid = requireUid()
        return usersCol.document(uid).collection("likedPosts").snapshots().map { snap ->
            snap.documents.map { it.id }.toSet()
        }
    }

    override fun observeComments(postId: String): Flow<List<ChatComment>> =
        postsCol.document(postId)
            .collection("comments")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    doc.toObject(ChatComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }

    override fun observeViewerAudit(postId: String): Flow<List<ViewerAuditEntry>> =
        postsCol.document(postId)
            .collection("views")
            .orderBy("viewedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    doc.toObject(ViewerAuditEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }

    override suspend fun upsertProfile(
        displayName: String,
        craft: String,
        bio: String?,
        email: String?,
        photoUrl: String?
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val cleanName = displayName.trim().take(80).ifBlank { "Creator" }
        val cleanCraft = craft.trim().take(50).ifBlank { "Visual Curator" }
        val docRef = usersCol.document(uid)
        val snap = docRef.get().await()
        val payload = mutableMapOf<String, Any>(
            "userId" to uid,
            "displayName" to cleanName,
            "craft" to cleanCraft,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!bio.isNullOrBlank()) payload["bio"] = bio.trim().take(180)
        if (!email.isNullOrBlank()) payload["email"] = email.trim().take(120)
        if (!photoUrl.isNullOrBlank() && photoUrl.startsWith("https://")) {
            payload["photoUrl"] = photoUrl.trim().take(500)
        }
        if (!snap.exists()) {
            payload["createdAt"] = FieldValue.serverTimestamp()
            docRef.set(payload).await()
        } else {
            val updateMap = payload.filterKeys { it != "userId" }
            docRef.set(updateMap, SetOptions.merge()).await()
        }
        Unit
    }.onFailure { if (it is CancellationException) throw it; handleFirestoreError(it, OperationType.WRITE, "users/$currentUserId") }

    override suspend fun seedMaraCollectionIfNeeded(
        authorName: String,
        authorPhotoUrl: String?
    ): Result<Int> = runCatching {
        val uid = requireUid()
        val existingCheck = postsCol.whereEqualTo("visibility", PostVisibility.PUBLIC.name).limit(1).get().await()
        if (!existingCheck.isEmpty) {
            return@runCatching 0
        }
        val cleanAuthor = authorName.trim().take(80).ifBlank { "Kenechukwu" }
        val batch = db.batch()
        MaraCollectionCatalog.frames.forEach { frame ->
            val docRef = postsCol.document(frame.id)
            val payload = mutableMapOf<String, Any>(
                "authorId" to uid,
                "authorName" to cleanAuthor,
                "title" to frame.title,
                "description" to frame.description,
                "category" to frame.category.name,
                "filter" to frame.filter.name,
                "bundledResKey" to frame.resKey,
                "aspectRatio" to frame.aspectRatio,
                "visibility" to PostVisibility.PUBLIC.name,
                "allowedViewerIds" to emptyList<String>(),
                "likeCount" to 0L,
                "commentCount" to 0L,
                "viewCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!authorPhotoUrl.isNullOrBlank() && authorPhotoUrl.startsWith("https://")) {
                payload["authorPhotoUrl"] = authorPhotoUrl.take(500)
            }
            batch.set(docRef, payload)
        }
        batch.commit().await()
        MaraCollectionCatalog.frames.size
    }.onFailure { if (it is CancellationException) throw it; handleFirestoreError(it, OperationType.CREATE, "posts") }

    override suspend fun createPost(
        title: String,
        description: String,
        category: PostCategory,
        filter: ImageFilter,
        visibility: PostVisibility,
        allowedViewerIds: List<String>,
        imageData: String?,
        bundledResKey: String?,
        aspectRatio: Double,
        authorName: String,
        authorPhotoUrl: String?
    ): Result<String> = runCatching {
        val uid = requireUid()
        val postId = "p_${UUID.randomUUID().toString().replace("-", "").take(18)}"
        val cleanAllowlist = allowedViewerIds.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(50)
        val payload = mutableMapOf<String, Any>(
            "authorId" to uid,
            "authorName" to authorName.trim().take(80).ifBlank { "Creator" },
            "title" to title.trim().take(80).ifBlank { "Untitled Frame" },
            "description" to description.trim().take(600),
            "category" to category.name,
            "filter" to filter.name,
            "aspectRatio" to aspectRatio.coerceIn(0.45, 2.2),
            "visibility" to visibility.name,
            "allowedViewerIds" to cleanAllowlist,
            "likeCount" to 0L,
            "commentCount" to 0L,
            "viewCount" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!authorPhotoUrl.isNullOrBlank() && authorPhotoUrl.startsWith("https://")) {
            payload["authorPhotoUrl"] = authorPhotoUrl.take(500)
        }
        if (!imageData.isNullOrBlank()) {
            payload["imageData"] = imageData
        } else {
            payload["bundledResKey"] = bundledResKey ?: "mara_terracotta"
        }
        postsCol.document(postId).set(payload).await()
        postId
    }.onFailure { if (it is CancellationException) throw it; handleFirestoreError(it, OperationType.CREATE, "posts") }

    override suspend fun updatePostAudit(
        postId: String,
        title: String,
        description: String,
        category: PostCategory,
        visibility: PostVisibility,
        allowedViewerIds: List<String>
    ): Result<Unit> = runCatching {
        requireUid()
        val cleanAllowlist = allowedViewerIds.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(50)
        postsCol.document(postId).update(
            mapOf(
                "title" to title.trim().take(80).ifBlank { "Untitled Frame" },
                "description" to description.trim().take(600),
                "category" to category.name,
                "visibility" to visibility.name,
                "allowedViewerIds" to cleanAllowlist,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }.onFailure { if (it is CancellationException) throw it; handleFirestoreError(it, OperationType.UPDATE, "posts/$postId") }

    override suspend fun deletePost(postId: String): Result<Unit> = runCatching {
        requireUid()
        postsCol.document(postId).delete().await()
        Unit
    }.onFailure { if (it is CancellationException) throw it; handleFirestoreError(it, OperationType.DELETE, "posts/$postId") }

    override suspend fun toggleLike(post: GalleryPost, currentlyLiked: Boolean): Result<Unit> = runCatching {
        val uid = requireUid()
        val postRef = postsCol.document(post.id)
        val likeRef = postRef.collection("likes").document(uid)
        val mirrorRef = usersCol.document(uid).collection("likedPosts").document(post.id)
        val batch = db.batch()
        if (currentlyLiked) {
            batch.delete(likeRef)
            batch.delete(mirrorRef)
            if (post.likeCount > 0) {
                batch.update(
                    postRef,
                    mapOf(
                        "likeCount" to FieldValue.increment(-1),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        } else {
            batch.set(
                likeRef,
                mapOf(
                    "userId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                mirrorRef,
                mapOf(
                    "postId" to post.id,
                    "likedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                postRef,
                mapOf(
                    "likeCount" to FieldValue.increment(1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
        Unit
    }.onFailure { if (it is CancellationException) throw it; handleFirestoreError(it, OperationType.WRITE, "posts/${post.id}/likes") }

    override suspend fun addComment(
        post: GalleryPost,
        text: String,
        senderName: String,
        senderPhotoUrl: String?
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val cleanText = text.trim().take(600)
        require(cleanText.isNotEmpty()) { "Message cannot be empty." }
        val commentId = "c_${UUID.randomUUID().toString().replace("-", "").take(18)}"
        val postRef = postsCol.document(post.id)
        val commentRef = postRef.collection("comments").document(commentId)
        val payload = mutableMapOf<String, Any>(
            "authorId" to uid,
            "authorName" to senderName.trim().take(80).ifBlank { "Viewer" },
            "text" to cleanText,
            "authorReply" to (uid == post.authorId),
            "createdAt" to FieldValue.serverTimestamp()
        )
        if (!senderPhotoUrl.isNullOrBlank() && senderPhotoUrl.startsWith("https://")) {
            payload["authorPhotoUrl"] = senderPhotoUrl.take(500)
        }
        val batch = db.batch()
        batch.set(commentRef, payload)
        batch.update(
            postRef,
            mapOf(
                "commentCount" to FieldValue.increment(1),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        Unit
    }.onFailure { if (it is CancellationException) throw it; handleFirestoreError(it, OperationType.CREATE, "posts/${post.id}/comments") }

    override suspend fun deleteComment(post: GalleryPost, commentId: String): Result<Unit> = runCatching {
        requireUid()
        val postRef = postsCol.document(post.id)
        val batch = db.batch()
        batch.delete(postRef.collection("comments").document(commentId))
        if (post.commentCount > 0) {
            batch.update(
                postRef,
                mapOf(
                    "commentCount" to FieldValue.increment(-1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
        Unit
    }.onFailure { if (it is CancellationException) throw it; handleFirestoreError(it, OperationType.DELETE, "posts/${post.id}/comments/$commentId") }

    override suspend fun recordView(post: GalleryPost, viewerName: String): Result<Unit> = runCatching {
        val uid = requireUid()
        val postRef = postsCol.document(post.id)
        val viewRef = postRef.collection("views").document(uid)
        val snap = viewRef.get().await()
        val cleanName = viewerName.trim().take(80).ifBlank { "Gallery Viewer" }
        val batch = db.batch()
        if (!snap.exists()) {
            batch.set(
                viewRef,
                mapOf(
                    "viewerId" to uid,
                    "viewerName" to cleanName,
                    "viewedAt" to FieldValue.serverTimestamp(),
                    "viewCount" to 1L
                )
            )
            batch.update(
                postRef,
                mapOf(
                    "viewCount" to FieldValue.increment(1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        } else {
            batch.update(
                viewRef,
                mapOf(
                    "viewerName" to cleanName,
                    "viewedAt" to FieldValue.serverTimestamp(),
                    "viewCount" to FieldValue.increment(1)
                )
            )
        }
        batch.commit().await()
        Unit
    }.onFailure { if (it is CancellationException) throw it; handleFirestoreError(it, OperationType.WRITE, "posts/${post.id}/views") }

    private fun com.google.firebase.firestore.QuerySnapshot.toPosts(): List<GalleryPost> =
        documents.mapNotNull { doc ->
            doc.toObject(GalleryPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
}

class PreviewGalleryDataSource : KenechukwuDataSource {
    override val isPreviewMode: Boolean = true
    override val currentUserId: String = "preview_curator"

    private fun tsHoursAgo(hours: Long): Timestamp =
        Timestamp(Date(System.currentTimeMillis() - hours * 3_600_000L))

    private val profileFlow = MutableStateFlow(
        UserProfile(
            id = currentUserId,
            userId = currentUserId,
            displayName = "Kenechukwu",
            email = null,
            craft = "Curator & Storyteller",
            bio = "A gallery built to celebrate Mara — every smile, color, and quiet moment in between.",
            createdAt = tsHoursAgo(240),
            updatedAt = tsHoursAgo(2)
        )
    )

    private val initialComments = mapOf(
        "mara_01" to listOf(
            ChatComment("c1", "viewer_ada", "Ada E.", null, "Terracotta really is her color! She looks glowing.", false, tsHoursAgo(1)),
            ChatComment("c2", currentUserId, "Kenechukwu", null, "Right? The afternoon wall matched her outfit like it was planned.", true, tsHoursAgo(1)),
            ChatComment("c3", "author_mara", "Mara", null, "Making me blush over here ❤️ thank you both!", false, tsHoursAgo(0))
        ),
        "mara_02" to listOf(
            ChatComment("c4", currentUserId, "Kenechukwu", null, "Always my favorite calm smile.", true, tsHoursAgo(3)),
            ChatComment("c5", "author_mara", "Mara", null, "I love the Warm Film touch on this one!", false, tsHoursAgo(2))
        ),
        "mara_03" to listOf(
            ChatComment("c6", "viewer_tunde", "Tunde O.", null, "Pure energy! That smile lights up the whole collage.", false, tsHoursAgo(6)),
            ChatComment("c7", currentUserId, "Kenechukwu", null, "Caught mid-laugh — impossible not to keep at the top.", true, tsHoursAgo(5))
        ),
        "mara_04" to listOf(
            ChatComment("c8", "viewer_chidi", "Chidi N.", null, "Golden filter makes the rust blouse pop so nicely!", false, tsHoursAgo(12))
        ),
        "mara_05" to listOf(
            ChatComment("c9", "viewer_ada", "Ada E.", null, "Royal blue on her is 10/10.", false, tsHoursAgo(20))
        )
    )

    private val postsFlow = MutableStateFlow(
        MaraCollectionCatalog.frames.map { frame ->
            GalleryPost(
                id = frame.id,
                authorId = currentUserId,
                authorName = "Kenechukwu",
                title = frame.title,
                description = frame.description,
                category = frame.category.name,
                filter = frame.filter.name,
                bundledResKey = frame.resKey,
                aspectRatio = frame.aspectRatio,
                visibility = PostVisibility.PUBLIC.name,
                allowedViewerIds = emptyList(),
                likeCount = frame.sampleLikes,
                commentCount = initialComments[frame.id]?.size?.toLong() ?: 0L,
                viewCount = frame.sampleViews,
                createdAt = tsHoursAgo(frame.hoursAgo),
                updatedAt = tsHoursAgo(frame.hoursAgo)
            )
        }
    )

    private val likedIdsFlow = MutableStateFlow(setOf("mara_01", "mara_02", "mara_03", "mara_07"))

    private val commentsFlow = MutableStateFlow(initialComments)

    private val auditFlow = MutableStateFlow(
        mapOf(
            "mara_01" to listOf(
                ViewerAuditEntry("author_mara", "author_mara", "Mara", tsHoursAgo(0), 6),
                ViewerAuditEntry("viewer_ada", "viewer_ada", "Ada E.", tsHoursAgo(1), 2),
                ViewerAuditEntry("viewer_tunde", "viewer_tunde", "Tunde O.", tsHoursAgo(1), 1)
            ),
            "mara_02" to listOf(
                ViewerAuditEntry("author_mara", "author_mara", "Mara", tsHoursAgo(2), 4),
                ViewerAuditEntry("viewer_chidi", "viewer_chidi", "Chidi N.", tsHoursAgo(3), 1)
            )
        )
    )

    override fun observeProfile(): Flow<UserProfile?> = profileFlow

    override fun observeVisiblePosts(): Flow<List<GalleryPost>> = postsFlow

    override fun observeLikedPostIds(): Flow<Set<String>> = likedIdsFlow

    override fun observeComments(postId: String): Flow<List<ChatComment>> =
        commentsFlow.map { it[postId].orEmpty() }

    override fun observeViewerAudit(postId: String): Flow<List<ViewerAuditEntry>> =
        auditFlow.map { it[postId].orEmpty() }

    override suspend fun upsertProfile(
        displayName: String,
        craft: String,
        bio: String?,
        email: String?,
        photoUrl: String?
    ): Result<Unit> {
        profileFlow.update { current ->
            current.copy(
                displayName = displayName.trim().take(80).ifBlank { current.displayName },
                craft = craft.trim().take(50).ifBlank { current.craft },
                bio = bio?.trim()?.take(180),
                updatedAt = Timestamp.now()
            )
        }
        return Result.success(Unit)
    }

    override suspend fun seedMaraCollectionIfNeeded(
        authorName: String,
        authorPhotoUrl: String?
    ): Result<Int> = Result.success(0)

    override suspend fun createPost(
        title: String,
        description: String,
        category: PostCategory,
        filter: ImageFilter,
        visibility: PostVisibility,
        allowedViewerIds: List<String>,
        imageData: String?,
        bundledResKey: String?,
        aspectRatio: Double,
        authorName: String,
        authorPhotoUrl: String?
    ): Result<String> {
        val id = "demo_${UUID.randomUUID().toString().take(8)}"
        val post = GalleryPost(
            id = id,
            authorId = currentUserId,
            authorName = authorName,
            title = title.trim().take(80).ifBlank { "Untitled Frame" },
            description = description.trim().take(600),
            category = category.name,
            filter = filter.name,
            imageData = imageData,
            bundledResKey = if (imageData == null) bundledResKey ?: "mara_terracotta" else null,
            aspectRatio = aspectRatio.coerceIn(0.45, 2.2),
            visibility = visibility.name,
            allowedViewerIds = allowedViewerIds.distinct().take(50),
            likeCount = 0,
            commentCount = 0,
            viewCount = 1,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        postsFlow.update { listOf(post) + it }
        return Result.success(id)
    }

    override suspend fun updatePostAudit(
        postId: String,
        title: String,
        description: String,
        category: PostCategory,
        visibility: PostVisibility,
        allowedViewerIds: List<String>
    ): Result<Unit> {
        postsFlow.update { list ->
            list.map { post ->
                if (post.id == postId) post.copy(
                    title = title.trim().take(80).ifBlank { post.title },
                    description = description.trim().take(600),
                    category = category.name,
                    visibility = visibility.name,
                    allowedViewerIds = allowedViewerIds.distinct().take(50),
                    updatedAt = Timestamp.now()
                ) else post
            }
        }
        return Result.success(Unit)
    }

    override suspend fun deletePost(postId: String): Result<Unit> {
        postsFlow.update { list -> list.filterNot { it.id == postId } }
        return Result.success(Unit)
    }

    override suspend fun toggleLike(post: GalleryPost, currentlyLiked: Boolean): Result<Unit> {
        likedIdsFlow.update { set ->
            if (currentlyLiked) set - post.id else set + post.id
        }
        postsFlow.update { list ->
            list.map { item ->
                if (item.id == post.id) {
                    item.copy(likeCount = (item.likeCount + if (currentlyLiked) -1 else 1).coerceAtLeast(0))
                } else item
            }
        }
        return Result.success(Unit)
    }

    override suspend fun addComment(
        post: GalleryPost,
        text: String,
        senderName: String,
        senderPhotoUrl: String?
    ): Result<Unit> {
        val comment = ChatComment(
            id = "c_${UUID.randomUUID().toString().take(8)}",
            authorId = currentUserId,
            authorName = senderName,
            text = text.trim().take(600),
            authorReply = currentUserId == post.authorId,
            createdAt = Timestamp.now()
        )
        commentsFlow.update { map ->
            val current = map[post.id].orEmpty()
            map + (post.id to (current + comment))
        }
        postsFlow.update { list ->
            list.map { item ->
                if (item.id == post.id) item.copy(commentCount = item.commentCount + 1) else item
            }
        }
        return Result.success(Unit)
    }

    override suspend fun deleteComment(post: GalleryPost, commentId: String): Result<Unit> {
        commentsFlow.update { map ->
            val updated = map[post.id].orEmpty().filterNot { it.id == commentId }
            map + (post.id to updated)
        }
        postsFlow.update { list ->
            list.map { item ->
                if (item.id == post.id) item.copy(commentCount = (item.commentCount - 1).coerceAtLeast(0)) else item
            }
        }
        return Result.success(Unit)
    }

    override suspend fun recordView(post: GalleryPost, viewerName: String): Result<Unit> {
        auditFlow.update { map ->
            val existing = map[post.id].orEmpty().toMutableList()
            val idx = existing.indexOfFirst { it.viewerId == currentUserId }
            if (idx >= 0) {
                existing[idx] = existing[idx].copy(
                    viewedAt = Timestamp.now(),
                    viewCount = existing[idx].viewCount + 1
                )
            } else {
                existing.add(0, ViewerAuditEntry(currentUserId, currentUserId, viewerName, Timestamp.now(), 1))
                postsFlow.update { list ->
                    list.map { if (it.id == post.id) it.copy(viewCount = it.viewCount + 1) else it }
                }
            }
            map + (post.id to existing)
        }
        return Result.success(Unit)
    }
}
