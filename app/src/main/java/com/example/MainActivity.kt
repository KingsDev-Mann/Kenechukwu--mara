package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesomeMosaic
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOutUser
import com.example.data.FirestoreGalleryDataSource
import com.example.data.GalleryPost
import com.example.data.PreviewGalleryDataSource
import com.example.ui.MainViewModel
import com.example.ui.components.CreatePostSheet
import com.example.ui.components.FaqSheet
import com.example.ui.components.ProfileEditSheet
import com.example.ui.components.ViewerAuditSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.AuthorChatScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.PoetryScreen
import com.example.ui.screens.PostDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.KenechukwuTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KenechukwuTheme {
                KenechukwuAppRoot()
            }
        }
    }
}

private enum class AppTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    GALLERY(R.string.nav_gallery, Icons.Rounded.AutoAwesomeMosaic, Icons.Outlined.AutoAwesomeMosaic, "nav_gallery"),
    POETRY(R.string.nav_poetry, Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "nav_poetry"),
    STUDIO(R.string.nav_studio, Icons.Rounded.PhotoLibrary, Icons.Outlined.PhotoLibrary, "nav_studio"),
    PROFILE(R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.PersonOutline, "nav_profile")
}

@Composable
private fun KenechukwuAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    var isPreviewMode by remember { mutableStateOf(false) }
    var authLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showAuthFaq by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                isPreviewMode = false
                authError = null
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = { /* stay on AuthScreen */ },
                scope = scope
            )
        }
    }

    val launchGoogleSignIn: () -> Unit = {
        authLoading = true
        authError = null
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                authLoading = false
                isPreviewMode = false
                currentUser = Firebase.auth.currentUser
            },
            onAuthError = { msg ->
                authLoading = false
                authError = msg
            },
            onAuthCancelled = { authLoading = false },
            scope = scope
        )
    }

    val user = currentUser
    when {
        user != null -> {
            val uid = user.uid
            key(uid) {
                val vm: MainViewModel = viewModel(
                    key = "kenechukwu_$uid",
                    factory = viewModelFactory {
                        initializer {
                            val db = FirebaseFirestore.getInstance(
                                context.getString(R.string.firestore_database_id)
                            )
                            MainViewModel(
                                dataSource = FirestoreGalleryDataSource(db, uid),
                                defaultDisplayName = user.displayName ?: "Creator",
                                defaultEmail = user.email,
                                defaultPhotoUrl = user.photoUrl?.toString()
                            )
                        }
                    }
                )
                KenechukwuWorkspace(
                    viewModel = vm,
                    fallbackName = user.displayName ?: "Creator",
                    onSignOut = {
                        signOutUser(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = {
                                currentUser = null
                                isPreviewMode = false
                            }
                        )
                    },
                    onSignInFromPreview = launchGoogleSignIn
                )
            }
        }
        isPreviewMode -> {
            key("preview_mode") {
                val vm: MainViewModel = viewModel(
                    key = "kenechukwu_preview",
                    factory = viewModelFactory {
                        initializer {
                            MainViewModel(
                                dataSource = PreviewGalleryDataSource(),
                                defaultDisplayName = "Kenechukwu"
                            )
                        }
                    }
                )
                KenechukwuWorkspace(
                    viewModel = vm,
                    fallbackName = "Kenechukwu",
                    onSignOut = { isPreviewMode = false },
                    onSignInFromPreview = launchGoogleSignIn
                )
            }
        }
        else -> {
            AuthScreen(
                isLoading = authLoading,
                errorMessage = authError,
                onGoogleSignIn = launchGoogleSignIn,
                onEnterPreview = { isPreviewMode = true },
                onOpenFaq = { showAuthFaq = true }
            )
            if (showAuthFaq) {
                FaqSheet(onDismiss = { showAuthFaq = false })
            }
        }
    }
}

@Composable
private fun KenechukwuWorkspace(
    viewModel: MainViewModel,
    fallbackName: String,
    onSignOut: () -> Unit,
    onSignInFromPreview: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val comments by viewModel.activeComments.collectAsStateWithLifecycle()
    val auditEntries by viewModel.activeViewerAudit.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var currentTab by remember { mutableStateOf(AppTab.GALLERY) }
    var detailPostId by remember { mutableStateOf<String?>(null) }
    var chatPostId by remember { mutableStateOf<String?>(null) }
    var auditPostId by remember { mutableStateOf<String?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showFaq by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.snackbar.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val openDetail: (GalleryPost) -> Unit = { post ->
        viewModel.openPost(post)
        detailPostId = post.id
    }
    val openChat: (GalleryPost) -> Unit = { post ->
        viewModel.openPost(post)
        chatPostId = post.id
    }
    val openAudit: (GalleryPost) -> Unit = { post ->
        viewModel.openPost(post)
        auditPostId = post.id
    }

    val activeChatPost = remember(state.posts, chatPostId) {
        state.posts.firstOrNull { it.id == chatPostId }
    }
    val activeDetailPost = remember(state.posts, detailPostId) {
        state.posts.firstOrNull { it.id == detailPostId }
    }
    val activeAuditPost = remember(state.posts, auditPostId) {
        state.posts.firstOrNull { it.id == auditPostId }
    }

    when {
        activeChatPost != null -> {
            AuthorChatScreen(
                post = activeChatPost,
                comments = comments,
                currentUserId = viewModel.currentUserId,
                onBack = {
                    chatPostId = null
                    if (detailPostId == null) viewModel.closePost()
                },
                onSendMessage = { text -> viewModel.sendComment(activeChatPost, text) },
                onDeleteComment = { cid -> viewModel.deleteComment(activeChatPost, cid) }
            )
        }
        activeDetailPost != null -> {
            PostDetailScreen(
                post = activeDetailPost,
                isLiked = activeDetailPost.id in state.likedIds,
                isPublisher = activeDetailPost.authorId == viewModel.currentUserId,
                comments = comments,
                onBack = {
                    detailPostId = null
                    viewModel.closePost()
                },
                onToggleLike = { viewModel.toggleLike(activeDetailPost) },
                onOpenChat = { chatPostId = activeDetailPost.id },
                onOpenAudit = { auditPostId = activeDetailPost.id },
                onDelete = {
                    viewModel.deletePost(activeDetailPost.id) {
                        detailPostId = null
                        auditPostId = null
                    }
                }
            )
        }
        else -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 640.dp
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    floatingActionButton = {
                        if (currentTab == AppTab.GALLERY || currentTab == AppTab.STUDIO) {
                            ExtendedFloatingActionButton(
                                onClick = { showCreateSheet = true },
                                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                                text = { Text(stringResource(R.string.fab_post_image)) },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.testTag("fab_post_frame")
                            )
                        }
                    },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                AppTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { padding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                AppTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            when (currentTab) {
                                AppTab.GALLERY -> GalleryScreen(
                                    state = state,
                                    onSearchChange = viewModel::updateSearch,
                                    onSelectCategory = viewModel::selectCategory,
                                    onSelectLayout = viewModel::selectLayout,
                                    onSelectSort = viewModel::selectSort,
                                    onOpenPost = openDetail,
                                    onToggleLike = viewModel::toggleLike,
                                    onOpenChat = openChat,
                                    onSignInFromPreview = onSignInFromPreview,
                                    onOpenPoetry = { currentTab = AppTab.POETRY }
                                )
                                AppTab.POETRY -> PoetryScreen(
                                    onFeedback = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )
                                AppTab.STUDIO -> StudioScreen(
                                    state = state,
                                    currentUserId = viewModel.currentUserId,
                                    onOpenPost = openDetail,
                                    onOpenAudit = openAudit,
                                    onOpenChat = openChat,
                                    onToggleLike = viewModel::toggleLike
                                )
                                AppTab.PROFILE -> ProfileScreen(
                                    state = state,
                                    currentUserId = viewModel.currentUserId,
                                    fallbackName = fallbackName,
                                    onEditProfile = { showEditProfile = true },
                                    onOpenFaq = { showFaq = true },
                                    onCopiedUid = {
                                        scope.launch { snackbarHostState.showSnackbar("User ID copied") }
                                    },
                                    onSignOut = onSignOut,
                                    onSignInFromPreview = onSignInFromPreview
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        CreatePostSheet(
            isBusy = isBusy,
            onPublish = { title, desc, cat, filter, vis, allowed, imgData, bundledKey, aspect ->
                viewModel.createPost(
                    title = title,
                    description = desc,
                    category = cat,
                    filter = filter,
                    visibility = vis,
                    allowedViewerIds = allowed,
                    imageData = imgData,
                    bundledResKey = bundledKey,
                    aspectRatio = aspect
                ) { ok -> if (ok) showCreateSheet = false }
            },
            onDismiss = { showCreateSheet = false }
        )
    }

    if (activeAuditPost != null) {
        ViewerAuditSheet(
            post = activeAuditPost,
            auditEntries = auditEntries,
            isBusy = isBusy,
            onSave = { title, desc, cat, vis, allowed ->
                viewModel.updatePostAudit(
                    postId = activeAuditPost.id,
                    title = title,
                    description = desc,
                    category = cat,
                    visibility = vis,
                    allowedViewerIds = allowed
                ) { ok -> if (ok) auditPostId = null }
            },
            onDismiss = { auditPostId = null }
        )
    }

    if (showEditProfile) {
        ProfileEditSheet(
            profile = state.profile,
            fallbackName = fallbackName,
            isSaving = isBusy,
            onSave = { name, craft, bio ->
                viewModel.saveProfile(name, craft, bio) { showEditProfile = false }
            },
            onDismiss = { showEditProfile = false }
        )
    }

    if (showFaq) {
        FaqSheet(onDismiss = { showFaq = false })
    }
}
