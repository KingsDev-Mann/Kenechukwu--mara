package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChatComment
import com.example.data.CollageLayout
import com.example.data.GalleryPost
import com.example.data.GallerySortOrder
import com.example.data.ImageFilter
import com.example.data.KenechukwuDataSource
import com.example.data.PostCategory
import com.example.data.PostVisibility
import com.example.data.UserProfile
import com.example.data.ViewerAuditEntry
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GalleryUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val posts: List<GalleryPost> = emptyList(),
    val filteredPosts: List<GalleryPost> = emptyList(),
    val likedIds: Set<String> = emptySet(),
    val profile: UserProfile? = null,
    val selectedCategory: PostCategory? = null,
    val searchQuery: String = "",
    val collageLayout: CollageLayout = CollageLayout.MASONRY,
    val sortOrder: GallerySortOrder = GallerySortOrder.NEWEST,
    val isPreviewMode: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val dataSource: KenechukwuDataSource,
    private val defaultDisplayName: String = "Creator",
    private val defaultEmail: String? = null,
    private val defaultPhotoUrl: String? = null
) : ViewModel() {

    val currentUserId: String get() = dataSource.currentUserId
    val isPreviewMode: Boolean get() = dataSource.isPreviewMode

    private val _selectedCategory = MutableStateFlow<PostCategory?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _collageLayout = MutableStateFlow(CollageLayout.MASONRY)
    private val _sortOrder = MutableStateFlow(GallerySortOrder.NEWEST)
    private val _activePostId = MutableStateFlow<String?>(null)
    private val _errorBanner = MutableStateFlow<String?>(null)
    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _snackbar = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbar: SharedFlow<String> = _snackbar.asSharedFlow()

    private val profileFlow: StateFlow<UserProfile?> = dataSource.observeProfile()
        .catch { e -> unwrapFlowError(e); emit(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val postsFlow: StateFlow<List<GalleryPost>> = dataSource.observeVisiblePosts()
        .catch { e -> unwrapFlowError(e); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val likedFlow: StateFlow<Set<String>> = dataSource.observeLikedPostIds()
        .catch { e -> unwrapFlowError(e); emit(emptySet()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private val filterControlsFlow = combine(
        _selectedCategory,
        _searchQuery,
        _collageLayout,
        _sortOrder
    ) { category, query, layout, sort ->
        FilterControls(category, query, layout, sort)
    }

    val uiState: StateFlow<GalleryUiState> = combine(
        postsFlow,
        likedFlow,
        profileFlow,
        filterControlsFlow,
        _errorBanner
    ) { posts, liked, profile, controls, err ->
        val query = controls.query.trim().lowercase()
        val filtered = posts.filter { post ->
            val catMatch = controls.category == null || post.categoryEnum == controls.category
            val searchMatch = query.isEmpty() ||
                post.title.lowercase().contains(query) ||
                post.description.lowercase().contains(query) ||
                post.authorName.lowercase().contains(query) ||
                post.filterEnum.label.lowercase().contains(query) ||
                post.categoryEnum.label.lowercase().contains(query)
            catMatch && searchMatch
        }.let { list ->
            when (controls.sort) {
                GallerySortOrder.NEWEST -> list.sortedByDescending { it.createdAtMillis }
                GallerySortOrder.OLDEST -> list.sortedBy { it.createdAtMillis }
                GallerySortOrder.MOST_LIKED -> list.sortedWith(
                    compareByDescending<GalleryPost> { it.likeCount }.thenByDescending { it.createdAtMillis }
                )
                GallerySortOrder.MOST_DISCUSSED -> list.sortedWith(
                    compareByDescending<GalleryPost> { it.commentCount }.thenByDescending { it.createdAtMillis }
                )
            }
        }
        GalleryUiState(
            isLoading = false,
            error = err,
            posts = posts,
            filteredPosts = filtered,
            likedIds = liked,
            profile = profile,
            selectedCategory = controls.category,
            searchQuery = controls.query,
            collageLayout = controls.layout,
            sortOrder = controls.sort,
            isPreviewMode = dataSource.isPreviewMode
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GalleryUiState())

    val activeComments: StateFlow<List<ChatComment>> = _activePostId
        .flatMapLatest { postId ->
            if (postId.isNullOrBlank()) flowOf(emptyList())
            else dataSource.observeComments(postId).catch { e ->
                unwrapFlowError(e)
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val activeViewerAudit: StateFlow<List<ViewerAuditEntry>> = combine(
        _activePostId,
        postsFlow
    ) { postId, posts ->
        val post = posts.firstOrNull { it.id == postId }
        if (post != null && post.authorId == dataSource.currentUserId) post.id else null
    }.flatMapLatest { ownedPostId ->
        if (ownedPostId.isNullOrBlank()) flowOf(emptyList())
        else dataSource.observeViewerAudit(ownedPostId).catch { e ->
            unwrapFlowError(e)
            emit(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        if (!dataSource.isPreviewMode) {
            viewModelScope.launch {
                dataSource.upsertProfile(
                    displayName = defaultDisplayName,
                    craft = "Visual Curator",
                    bio = null,
                    email = defaultEmail,
                    photoUrl = defaultPhotoUrl
                )
                dataSource.seedMaraCollectionIfNeeded(
                    authorName = defaultDisplayName,
                    authorPhotoUrl = defaultPhotoUrl
                ).onSuccess { count ->
                    if (count > 0) {
                        _snackbar.tryEmit("Loaded Mara's $count celebration frames")
                    }
                }
            }
        }
    }

    fun selectCategory(category: PostCategory?) {
        _selectedCategory.value = category
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun selectLayout(layout: CollageLayout) {
        _collageLayout.value = layout
    }

    fun selectSort(sort: GallerySortOrder) {
        _sortOrder.value = sort
    }

    fun openPost(post: GalleryPost) {
        _activePostId.value = post.id
        viewModelScope.launch {
            dataSource.recordView(post, resolvedDisplayName())
        }
    }

    fun closePost() {
        _activePostId.value = null
    }

    fun resolvedDisplayName(): String =
        profileFlow.value?.displayName?.takeIf { it.isNotBlank() } ?: defaultDisplayName

    fun toggleLike(post: GalleryPost) {
        val currentlyLiked = post.id in likedFlow.value
        viewModelScope.launch {
            dataSource.toggleLike(post, currentlyLiked)
                .onFailure { _snackbar.tryEmit("Couldn't update like. Please try again.") }
        }
    }

    fun sendComment(post: GalleryPost, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            dataSource.addComment(
                post = post,
                text = trimmed,
                senderName = resolvedDisplayName(),
                senderPhotoUrl = profileFlow.value?.photoUrl ?: defaultPhotoUrl
            ).onFailure { _snackbar.tryEmit("Message couldn't be sent. Please retry.") }
        }
    }

    fun deleteComment(post: GalleryPost, commentId: String) {
        viewModelScope.launch {
            dataSource.deleteComment(post, commentId)
                .onFailure { _snackbar.tryEmit("Couldn't remove comment.") }
        }
    }

    fun createPost(
        title: String,
        description: String,
        category: PostCategory,
        filter: ImageFilter,
        visibility: PostVisibility,
        allowedViewerIds: List<String>,
        imageData: String?,
        bundledResKey: String?,
        aspectRatio: Double,
        onComplete: (Boolean) -> Unit
    ) {
        if (title.isBlank()) {
            _snackbar.tryEmit("Please add a title for your frame.")
            onComplete(false)
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = dataSource.createPost(
                title = title,
                description = description,
                category = category,
                filter = filter,
                visibility = visibility,
                allowedViewerIds = allowedViewerIds,
                imageData = imageData,
                bundledResKey = bundledResKey,
                aspectRatio = aspectRatio,
                authorName = resolvedDisplayName(),
                authorPhotoUrl = profileFlow.value?.photoUrl ?: defaultPhotoUrl
            )
            _isBusy.value = false
            result.onSuccess {
                _snackbar.tryEmit("Frame published to Kenechukwu")
                onComplete(true)
            }.onFailure {
                _snackbar.tryEmit("Couldn't publish frame: ${it.localizedMessage ?: "try again"}")
                onComplete(false)
            }
        }
    }

    fun updatePostAudit(
        postId: String,
        title: String,
        description: String,
        category: PostCategory,
        visibility: PostVisibility,
        allowedViewerIds: List<String>,
        onComplete: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = dataSource.updatePostAudit(
                postId = postId,
                title = title,
                description = description,
                category = category,
                visibility = visibility,
                allowedViewerIds = allowedViewerIds
            )
            _isBusy.value = false
            res.onSuccess {
                _snackbar.tryEmit("Viewer access & details updated")
                onComplete(true)
            }.onFailure {
                _snackbar.tryEmit("Couldn't update visibility settings.")
                onComplete(false)
            }
        }
    }

    fun deletePost(postId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            dataSource.deletePost(postId)
                .onSuccess {
                    _snackbar.tryEmit("Frame removed")
                    if (_activePostId.value == postId) _activePostId.value = null
                    onDone()
                }
                .onFailure { _snackbar.tryEmit("Couldn't delete frame.") }
        }
    }

    fun saveProfile(displayName: String, craft: String, bio: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            dataSource.upsertProfile(
                displayName = displayName,
                craft = craft,
                bio = bio.ifBlank { null },
                email = profileFlow.value?.email ?: defaultEmail,
                photoUrl = profileFlow.value?.photoUrl ?: defaultPhotoUrl
            ).onSuccess {
                _snackbar.tryEmit("Profile saved")
                onDone()
            }.onFailure {
                _snackbar.tryEmit("Couldn't update profile.")
            }
            _isBusy.value = false
        }
    }

    fun dismissError() {
        _errorBanner.value = null
    }

    private fun unwrapFlowError(error: Throwable) {
        if (error is CancellationException && error.cause !is FirebaseFirestoreException) {
            throw error
        }
        val root = generateSequence(error) { it.cause }
            .firstOrNull { it is FirebaseFirestoreException } ?: error
        _errorBanner.value = root.localizedMessage ?: "Unable to sync gallery right now."
    }

    private data class FilterControls(
        val category: PostCategory?,
        val query: String,
        val layout: CollageLayout,
        val sort: GallerySortOrder
    )
}
