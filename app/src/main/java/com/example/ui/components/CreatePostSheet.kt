package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ImageFilter
import com.example.data.ImageFilterEngine
import com.example.data.PostCategory
import com.example.data.PostVisibility
import kotlinx.coroutines.launch

private val studioPresets = listOf(
    "mara_terracotta" to "Terracotta",
    "mara_rust_chic" to "Rust & Blush",
    "mara_black_dress" to "Black Dress",
    "mara_cobalt" to "Royal Blue",
    "mara_floral" to "Floral",
    "mara_serene" to "Serene",
    "mara_soft_glow" to "Soft Glow"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostSheet(
    isBusy: Boolean,
    onPublish: (
        title: String,
        description: String,
        category: PostCategory,
        filter: ImageFilter,
        visibility: PostVisibility,
        allowedViewerIds: List<String>,
        imageData: String?,
        bundledResKey: String?,
        aspectRatio: Double
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedBundledKey by remember { mutableStateOf("mara_terracotta") }
    var selectedFilter by remember { mutableStateOf(ImageFilter.ORIGINAL) }
    var selectedCategory by remember { mutableStateOf(PostCategory.PORTRAIT) }
    var selectedVisibility by remember { mutableStateOf(PostVisibility.PUBLIC) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var allowInput by remember { mutableStateOf("") }
    var allowedIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var isEncoding by remember { mutableStateOf(false) }
    var encodeError by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            encodeError = null
        }
    }

    LaunchedEffect(selectedUri) {
        val uri = selectedUri
        previewBitmap = if (uri != null) {
            ImageFilterEngine.loadPreviewBitmap(context, uri, maxDim = 960)
        } else null
    }

    val liveColorFilter = remember(selectedFilter) {
        ImageFilterEngine.composeColorFilter(selectedFilter)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.create_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }

            // Live Filtered Preview Canvas
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3.2f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val bmp = previewBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = stringResource(R.string.cd_selected_photo),
                            contentScale = ContentScale.Crop,
                            colorFilter = liveColorFilter,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = ImageFilterEngine.bundledDrawableRes(selectedBundledKey)),
                            contentDescription = stringResource(R.string.cd_selected_photo),
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                            colorFilter = liveColorFilter,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    FilterTagPill(
                        filter = selectedFilter,
                        onDarkScrim = true,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .clickable {
                                picker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("pick_photo_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddPhotoAlternate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (selectedUri == null) R.string.create_pick_photo
                                    else R.string.create_change_photo
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (encodeError != null) {
                Text(
                    text = encodeError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Studio preset picker (when user hasn't picked a device photo yet)
            if (selectedUri == null) {
                Text(
                    text = "Or start from a studio print",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(studioPresets, key = { it.first }) { (key, label) ->
                        val active = selectedBundledKey == key
                        FilterChip(
                            selected = active,
                            onClick = { selectedBundledKey = key },
                            label = { Text(label) }
                        )
                    }
                }
            }

            // Live Color Filter Strip
            Text(
                text = stringResource(R.string.create_filter_label),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(ImageFilter.entries, key = { it.name }) { filter ->
                    val isSelected = selectedFilter == filter
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedFilter = filter }
                            .testTag("filter_option_${filter.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(12.dp)
                                )
                        ) {
                            val bmp = previewBitmap
                            val cf = ImageFilterEngine.composeColorFilter(filter)
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = filter.label,
                                    contentScale = ContentScale.Crop,
                                    colorFilter = cf,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Image(
                                    painter = painterResource(
                                        id = ImageFilterEngine.bundledDrawableRes(selectedBundledKey)
                                    ),
                                    contentDescription = filter.label,
                                    contentScale = ContentScale.Crop,
                                    alignment = Alignment.TopCenter,
                                    colorFilter = cf,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(80) },
                label = { Text(stringResource(R.string.create_title_hint)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_title_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it.take(600) },
                label = { Text(stringResource(R.string.create_desc_hint)) },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_description_input")
            )

            Text(
                text = "Collection",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PostCategory.entries, key = { it.name }) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            Text(
                text = "Viewer Access & Audit Mode",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PostVisibility.entries.forEach { vis ->
                    val active = selectedVisibility == vis
                    val icon = when (vis) {
                        PostVisibility.PUBLIC -> Icons.Outlined.Public
                        PostVisibility.RESTRICTED -> Icons.Outlined.VerifiedUser
                        PostVisibility.PRIVATE -> Icons.Outlined.Lock
                    }
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (active) 1.5.dp else 1.dp,
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedVisibility = vis }
                            .testTag("visibility_${vis.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = vis.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = vis.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (selectedVisibility == PostVisibility.RESTRICTED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = allowInput,
                        onValueChange = { allowInput = it.take(128) },
                        label = { Text(stringResource(R.string.audit_add_viewer_hint)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            val clean = allowInput.trim()
                            if (clean.isNotEmpty() && clean !in allowedIds && allowedIds.size < 50) {
                                allowedIds = allowedIds + clean
                                allowInput = ""
                            }
                        },
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
                if (allowedIds.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(allowedIds, key = { it }) { uid ->
                            InputChip(
                                selected = true,
                                onClick = { allowedIds = allowedIds - uid },
                                label = { Text(uid.take(14)) },
                                trailingIcon = {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp))
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Button(
                enabled = !isBusy && !isEncoding && title.isNotBlank(),
                onClick = {
                    val uri = selectedUri
                    if (uri != null) {
                        scope.launch {
                            isEncoding = true
                            encodeError = null
                            val encoded = ImageFilterEngine.encodeFilteredPhoto(context, uri, selectedFilter)
                            isEncoding = false
                            encoded.onSuccess { photo ->
                                onPublish(
                                    title,
                                    description,
                                    selectedCategory,
                                    selectedFilter,
                                    selectedVisibility,
                                    allowedIds,
                                    photo.base64,
                                    null,
                                    photo.aspectRatio
                                )
                            }.onFailure { err ->
                                encodeError = err.localizedMessage ?: "Couldn't process photo."
                            }
                        }
                    } else {
                        val defaultAspect = when (selectedBundledKey) {
                            "mara_serene" -> 0.89
                            "mara_puffs" -> 0.75
                            "mara_soft_glow" -> 0.73
                            else -> 0.60
                        }
                        onPublish(
                            title,
                            description,
                            selectedCategory,
                            selectedFilter,
                            selectedVisibility,
                            allowedIds,
                            null,
                            selectedBundledKey,
                            defaultAspect
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("publish_frame_button")
            ) {
                if (isBusy || isEncoding) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(if (isEncoding) "Applying filter…" else "Publishing…")
                } else {
                    Text(stringResource(R.string.create_publish_button))
                }
            }
        }
    }
}
