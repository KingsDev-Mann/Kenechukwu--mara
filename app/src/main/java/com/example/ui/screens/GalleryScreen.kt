package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items as staggeredItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.ViewQuilt
import androidx.compose.material.icons.outlined.ViewTimeline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CollageLayout
import com.example.data.GalleryPost
import com.example.data.GallerySortOrder
import com.example.data.PostCategory
import com.example.data.PostVisibility
import com.example.data.formatDayHeader
import com.example.data.formatExactTimestamp
import com.example.data.formatRelativeTime
import com.example.ui.GalleryUiState
import com.example.ui.components.AuthorAvatar
import com.example.ui.components.FilterTagPill
import com.example.ui.components.GalleryPostImage
import com.example.ui.components.KenechukwuLogoMark
import com.example.ui.components.VisibilityBadge
import com.example.ui.theme.HeartRose

@Composable
fun GalleryScreen(
    state: GalleryUiState,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (PostCategory?) -> Unit,
    onSelectLayout: (CollageLayout) -> Unit,
    onSelectSort: (GallerySortOrder) -> Unit,
    onOpenPost: (GalleryPost) -> Unit,
    onToggleLike: (GalleryPost) -> Unit,
    onOpenChat: (GalleryPost) -> Unit,
    onSignInFromPreview: () -> Unit,
    onOpenPoetry: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var sortMenuOpen by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
        ) {
            if (state.isPreviewMode) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.preview_banner_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier
                                .clickable(onClick = onSignInFromPreview)
                                .testTag("preview_sign_in_chip")
                        ) {
                            Text(
                                text = stringResource(R.string.preview_banner_action),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Editorial Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    KenechukwuLogoMark(size = 34.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${state.filteredPosts.size} curated frames",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Sort Button
                Box {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .clickable { sortMenuOpen = true }
                            .testTag("gallery_sort_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sort,
                                contentDescription = stringResource(R.string.cd_sort_frames),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = state.sortOrder.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = sortMenuOpen,
                        onDismissRequest = { sortMenuOpen = false }
                    ) {
                        GallerySortOrder.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.label,
                                        fontWeight = if (state.sortOrder == option) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    onSelectSort(option)
                                    sortMenuOpen = false
                                }
                            )
                        }
                    }
                }
            }

            // Search Input
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(stringResource(R.string.search_placeholder)) },
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_clear_search))
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("gallery_search_input")
            )

            Spacer(Modifier.height(8.dp))

            DailyPoemTeaserStrip(
                onClick = onOpenPoetry,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(8.dp))

            // Collage Layout Switcher Strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CollageLayout.entries, key = { it.name }) { layout ->
                    val selected = state.collageLayout == layout
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectLayout(layout) },
                        label = { Text(layout.label) },
                        leadingIcon = {
                            Icon(
                                imageVector = layout.icon(),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("layout_${layout.name.lowercase()}")
                    )
                }
            }

            // Category Filter Pills
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item(key = "cat_all") {
                    FilterChip(
                        selected = state.selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("All") }
                    )
                }
                items(PostCategory.entries, key = { it.name }) { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.label) }
                    )
                }
            }

            if (state.filteredPosts.isEmpty()) {
                GalleryEmptyState(
                    hasFilter = state.selectedCategory != null || state.searchQuery.isNotBlank()
                )
            } else {
                when (state.collageLayout) {
                    CollageLayout.MASONRY -> MasonryCollage(
                        posts = state.filteredPosts,
                        likedIds = state.likedIds,
                        onOpenPost = onOpenPost,
                        onToggleLike = onToggleLike,
                        onOpenChat = onOpenChat
                    )
                    CollageLayout.EDITORIAL -> EditorialCollage(
                        posts = state.filteredPosts,
                        likedIds = state.likedIds,
                        onOpenPost = onOpenPost,
                        onToggleLike = onToggleLike,
                        onOpenChat = onOpenChat
                    )
                    CollageLayout.GRID -> UniformGridCollage(
                        posts = state.filteredPosts,
                        likedIds = state.likedIds,
                        onOpenPost = onOpenPost
                    )
                    CollageLayout.TIMELINE -> TimestampTimeline(
                        posts = state.filteredPosts,
                        likedIds = state.likedIds,
                        onOpenPost = onOpenPost,
                        onToggleLike = onToggleLike,
                        onOpenChat = onOpenChat
                    )
                }
            }
        }
    }
}

private fun CollageLayout.icon(): ImageVector = when (this) {
    CollageLayout.MASONRY -> Icons.Outlined.ViewQuilt
    CollageLayout.EDITORIAL -> Icons.Outlined.ViewAgenda
    CollageLayout.GRID -> Icons.Outlined.GridView
    CollageLayout.TIMELINE -> Icons.Outlined.ViewTimeline
}

@Composable
private fun MasonryCollage(
    posts: List<GalleryPost>,
    likedIds: Set<String>,
    onOpenPost: (GalleryPost) -> Unit,
    onToggleLike: (GalleryPost) -> Unit,
    onOpenChat: (GalleryPost) -> Unit
) {
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(minSize = 165.dp),
        verticalItemSpacing = 12.dp,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        staggeredItems(posts, key = { it.id }) { post ->
            MasonryPinCard(
                post = post,
                liked = post.id in likedIds,
                onOpen = { onOpenPost(post) },
                onToggleLike = { onToggleLike(post) },
                onOpenChat = { onOpenChat(post) }
            )
        }
        item(span = StaggeredGridItemSpan.FullLine) {
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MasonryPinCard(
    post: GalleryPost,
    liked: Boolean,
    onOpen: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenChat: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("pin_card_${post.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(post.safeAspectRatio)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            ) {
                GalleryPostImage(
                    post = post,
                    contentDescription = post.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.34f), Color.Transparent))
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterTagPill(filter = post.filterEnum, onDarkScrim = true)
                    if (post.visibilityEnum != PostVisibility.PUBLIC) {
                        VisibilityBadge(visibility = post.visibilityEnum, compact = true)
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp)) {
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${post.authorName} · ${formatRelativeTime(post.createdAtMillis)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onToggleLike)
                            .padding(end = 6.dp)
                    ) {
                        IconButton(
                            onClick = onToggleLike,
                            modifier = Modifier.testTag("like_pin_${post.id}")
                        ) {
                            Icon(
                                imageVector = if (liked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = stringResource(
                                    if (liked) R.string.detail_unlike_action else R.string.detail_like_action
                                ),
                                tint = if (liked) HeartRose else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Text(
                            text = post.likeCount.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onOpenChat) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = stringResource(R.string.detail_open_chat),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = post.commentCount.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialCollage(
    posts: List<GalleryPost>,
    likedIds: Set<String>,
    onOpenPost: (GalleryPost) -> Unit,
    onToggleLike: (GalleryPost) -> Unit,
    onOpenChat: (GalleryPost) -> Unit
) {
    // Alternate 1 wide feature card with paired side-by-side cards
    val blocks = remember(posts) {
        val result = mutableListOf<List<GalleryPost>>()
        var i = 0
        var single = true
        while (i < posts.size) {
            if (single || i + 1 >= posts.size) {
                result.add(listOf(posts[i]))
                i += 1
            } else {
                result.add(listOf(posts[i], posts[i + 1]))
                i += 2
            }
            single = !single
        }
        result
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(blocks.size, key = { idx -> blocks[idx].joinToString("_") { it.id } }) { idx ->
            val group = blocks[idx]
            if (group.size == 1) {
                val post = group[0]
                EditorialHeroCard(
                    post = post,
                    liked = post.id in likedIds,
                    onOpen = { onOpenPost(post) },
                    onToggleLike = { onToggleLike(post) },
                    onOpenChat = { onOpenChat(post) }
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    group.forEach { post ->
                        Box(modifier = Modifier.weight(1f)) {
                            MasonryPinCard(
                                post = post.copy(aspectRatio = 0.8),
                                liked = post.id in likedIds,
                                onOpen = { onOpenPost(post) },
                                onToggleLike = { onToggleLike(post) },
                                onOpenChat = { onOpenChat(post) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialHeroCard(
    post: GalleryPost,
    liked: Boolean,
    onOpen: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenChat: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.92f)
            ) {
                GalleryPostImage(
                    post = post,
                    contentDescription = post.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.58f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterTagPill(filter = post.filterEnum, onDarkScrim = true)
                    VisibilityBadge(visibility = post.visibilityEnum, compact = true)
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = formatExactTimestamp(post.createdAtMillis),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.86f)
                    )
                }
            }
            Column(modifier = Modifier.padding(14.dp)) {
                if (post.description.isNotBlank()) {
                    Text(
                        text = post.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(10.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AuthorAvatar(name = post.authorName, photoUrl = post.authorPhotoUrl, size = 28.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onToggleLike) {
                            Icon(
                                imageVector = if (liked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = stringResource(R.string.detail_like_action),
                                tint = if (liked) HeartRose else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(post.likeCount.toString(), style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.width(6.dp))
                        IconButton(onClick = onOpenChat) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = stringResource(R.string.detail_open_chat),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(post.commentCount.toString(), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun UniformGridCollage(
    posts: List<GalleryPost>,
    likedIds: Set<String>,
    onOpenPost: (GalleryPost) -> Unit
) {
    val rows = remember(posts) { posts.chunked(3) }
    LazyColumn(
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(rows.size, key = { rows[it].joinToString("_") { p -> p.id } }) { idx ->
            val chunk = rows[idx]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                chunk.forEach { post ->
                    val liked = post.id in likedIds
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenPost(post) }
                    ) {
                        GalleryPostImage(
                            post = post,
                            contentDescription = post.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)))
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatRelativeTime(post.createdAtMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1
                            )
                            if (liked) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = HeartRose,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
                repeat(3 - chunk.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TimestampTimeline(
    posts: List<GalleryPost>,
    likedIds: Set<String>,
    onOpenPost: (GalleryPost) -> Unit,
    onToggleLike: (GalleryPost) -> Unit,
    onOpenChat: (GalleryPost) -> Unit
) {
    val grouped = remember(posts) {
        posts.groupBy { formatDayHeader(it.createdAtMillis) }
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        grouped.forEach { (dayLabel, dayPosts) ->
            item(key = "header_$dayLabel") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            items(dayPosts, key = { it.id }) { post ->
                EditorialHeroCard(
                    post = post,
                    liked = post.id in likedIds,
                    onOpen = { onOpenPost(post) },
                    onToggleLike = { onToggleLike(post) },
                    onOpenChat = { onOpenChat(post) }
                )
            }
        }
    }
}

@Composable
private fun GalleryEmptyState(hasFilter: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.PhotoLibrary,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(if (hasFilter) R.string.empty_filtered_title else R.string.empty_gallery_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(if (hasFilter) R.string.empty_filtered_subtitle else R.string.empty_gallery_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
