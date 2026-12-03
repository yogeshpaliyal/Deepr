package com.yogeshpaliyal.deepr.ui.screens.addlink

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.yogeshpaliyal.deepr.R
import compose.icons.TablerIcons
import compose.icons.tablericons.Edit
import compose.icons.tablericons.Link
import compose.icons.tablericons.Photo
import compose.icons.tablericons.Refresh
import compose.icons.tablericons.Trash

/**
 * Shows the link the way its card will look on Home, updating as the form changes. While the
 * title and image load, a loading indicator takes the image's place.
 */
@Composable
fun LinkPreviewCard(
    link: String,
    name: String,
    thumbnail: String,
    tagNames: List<String>,
    showThumbnail: Boolean,
    isFetching: Boolean,
    fetchFailed: Boolean,
    canFetch: Boolean,
    onRefetch: () -> Unit,
    onEditImage: () -> Unit,
    onRemoveImage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasImage = showThumbnail && thumbnail.isNotEmpty()
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
    ) {
        if (hasImage || (showThumbnail && isFetching)) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.91f)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                if (hasImage) {
                    AsyncImage(
                        model = thumbnail,
                        contentDescription = name.ifEmpty { null },
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop,
                    )
                    ImageMenu(
                        onEditImage = onEditImage,
                        onRemoveImage = onRemoveImage,
                        modifier =
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp),
                    )
                }
                if (isFetching) {
                    ContainedLoadingIndicator()
                }
            }
        }
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!hasImage) {
                Box(
                    modifier =
                        Modifier
                            .size(44.dp)
                            .clip(MaterialShapes.Clover4Leaf.toShape())
                            .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isFetching && !showThumbnail) {
                        LoadingIndicator(modifier = Modifier.size(32.dp))
                    } else {
                        Icon(
                            imageVector = TablerIcons.Link,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name.ifBlank { stringResource(R.string.untitled_link) },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color =
                        if (name.isBlank()) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                )
                Text(
                    text = link,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (isFetching) {
                    Text(
                        text = stringResource(R.string.fetching_metadata),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else if (fetchFailed) {
                    Text(
                        text = stringResource(R.string.failed_to_fetch_metadata),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            if (!hasImage) {
                IconButton(onClick = onEditImage) {
                    Icon(
                        imageVector = TablerIcons.Photo,
                        contentDescription = stringResource(R.string.edit_thumbnail_url),
                    )
                }
            }
            if (canFetch) {
                IconButton(
                    onClick = onRefetch,
                    enabled = !isFetching,
                ) {
                    Icon(
                        imageVector = TablerIcons.Refresh,
                        contentDescription = stringResource(R.string.fetch_name_from_link),
                    )
                }
            }
        }
        if (tagNames.isNotEmpty()) {
            FlowRow(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                tagNames.forEach { tag ->
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ImageMenu(
    onEditImage: () -> Unit,
    onRemoveImage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        FilledTonalIconButton(onClick = { expanded = true }) {
            Icon(
                imageVector = TablerIcons.Photo,
                contentDescription = stringResource(R.string.image_options),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.edit_thumbnail_url)) },
                leadingIcon = { Icon(TablerIcons.Edit, contentDescription = null) },
                onClick = {
                    expanded = false
                    onEditImage()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.remove_thumbnail)) },
                leadingIcon = { Icon(TablerIcons.Trash, contentDescription = null) },
                onClick = {
                    expanded = false
                    onRemoveImage()
                },
            )
        }
    }
}
