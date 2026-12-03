package com.yogeshpaliyal.deepr.ui.screens.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.yogeshpaliyal.deepr.GetLinksAndTags
import com.yogeshpaliyal.deepr.R
import com.yogeshpaliyal.deepr.Tags
import com.yogeshpaliyal.deepr.ui.getDeeprItemBackgroundColor
import com.yogeshpaliyal.deepr.ui.getDeeprItemTextColor
import compose.icons.TablerIcons
import compose.icons.tablericons.DotsVertical
import compose.icons.tablericons.Link
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

sealed class MenuItem(
    val item: GetLinksAndTags,
) {
    class Click(
        item: GetLinksAndTags,
    ) : MenuItem(item)

    class Copy(
        item: GetLinksAndTags,
    ) : MenuItem(item)

    class Shortcut(
        item: GetLinksAndTags,
    ) : MenuItem(item)

    class ShowQrCode(
        item: GetLinksAndTags,
    ) : MenuItem(item)

    class FavouriteClick(
        item: GetLinksAndTags,
    ) : MenuItem(item)

    class OpenWith(
        item: GetLinksAndTags,
    ) : MenuItem(item)

    class Share(
        item: GetLinksAndTags,
    ) : MenuItem(item)

    class Edit(
        item: GetLinksAndTags,
    ) : MenuItem(item)

    class ResetCounter(
        item: GetLinksAndTags,
    ) : MenuItem(item)

    class Delete(
        item: GetLinksAndTags,
    ) : MenuItem(item)

    class MoreOptionsBottomSheet(
        item: GetLinksAndTags,
    ) : MenuItem(item)

    class ViewNote(
        item: GetLinksAndTags,
    ) : MenuItem(item)

    /** The entry itself was tapped; resolved to the user's configured [LinkAction]. */
    class Tap(
        item: GetLinksAndTags,
    ) : MenuItem(item)

    /** The entry itself was long pressed; resolved to the user's configured [LinkAction]. */
    class LongPress(
        item: GetLinksAndTags,
    ) : MenuItem(item)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DeeprItem(
    account: GetLinksAndTags,
    onItemClick: (MenuItem) -> Unit,
    onTagClick: (tag: String) -> Unit,
    selectedTag: List<Tags>,
    isThumbnailEnable: Boolean,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    showOpenCounter: Boolean = true,
) {
    var tagsExpanded by remember { mutableStateOf(false) }
    val selectedTags =
        remember(account.tagsNames) { account.tagsNames?.split(",")?.toMutableList() }

    DeeprItemSwipable(account, onItemClick, modifier, shape) {
        Card(
            shape = shape,
            colors =
                CardDefaults.cardColors(
                    containerColor = getDeeprItemBackgroundColor(account.isFavourite),
                ),
            modifier =
                Modifier
                    .testTag("DeeprItem")
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = { onItemClick(MenuItem.Tap(account)) },
                        onLongClick = { onItemClick(MenuItem.LongPress(account)) },
                    ),
        ) {
            if (account.thumbnail.isNotEmpty() && isThumbnailEnable) {
                AsyncImage(
                    model = account.thumbnail,
                    contentDescription = account.name,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.91f)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    placeholder = null,
                    error = null,
                    contentScale = ContentScale.Crop,
                )
            }
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 4.dp, top = 12.dp, bottom = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (account.thumbnail.isEmpty() || !isThumbnailEnable) {
                        // Expressive shape behind the link icon when there's no thumbnail.
                        Box(
                            modifier =
                                Modifier
                                    .padding(end = 12.dp)
                                    .size(44.dp)
                                    .clip(MaterialShapes.Clover4Leaf.toShape())
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = TablerIcons.Link,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        if (account.name.isNotEmpty()) {
                            Text(
                                text = account.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                color = getDeeprItemTextColor(account.isFavourite),
                            )
                        }
                        Text(
                            text = account.link,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall,
                            color = getDeeprItemTextColor(account.isFavourite),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formatDateTime(account.createdAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = getDeeprItemTextColor(account.isFavourite),
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Row {
                            IconToggleButton(
                                checked = account.isFavourite == 1L,
                                onCheckedChange = {
                                    onItemClick(MenuItem.FavouriteClick(account))
                                },
                                shapes = IconButtonDefaults.toggleableShapes(),
                                colors =
                                    IconButtonDefaults.iconToggleButtonColors(
                                        checkedContainerColor = MaterialTheme.colorScheme.primary,
                                        checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                            ) {
                                Icon(
                                    imageVector =
                                        if (account.isFavourite == 1L) {
                                            Icons.Rounded.Star
                                        } else {
                                            Icons.Rounded.StarBorder
                                        },
                                    contentDescription =
                                        if (account.isFavourite == 1L) {
                                            stringResource(R.string.remove_from_favourites)
                                        } else {
                                            stringResource(R.string.add_to_favourites)
                                        },
                                    modifier = Modifier.size(24.dp),
                                )
                            }

                            IconButton(
                                onClick = {
                                    onItemClick(
                                        MenuItem.MoreOptionsBottomSheet(
                                            account,
                                        ),
                                    )
                                },
                                shapes = IconButtonDefaults.shapes(),
                            ) {
                                Icon(
                                    TablerIcons.DotsVertical,
                                    contentDescription = stringResource(R.string.more_options),
                                )
                            }
                        }

                        if (showOpenCounter) {
                            Text(
                                text = stringResource(R.string.opened_count, account.openedCount),
                                style = MaterialTheme.typography.bodySmall,
                                color = getDeeprItemTextColor(account.isFavourite),
                            )
                        }
                    }
                }

                Column {
                    val maxTagsToShow = if (tagsExpanded) selectedTags?.size ?: 0 else 9
                    val visibleTags = selectedTags?.take(maxTagsToShow) ?: emptyList()
                    val hiddenTagsCount = (selectedTags?.size ?: 0) - visibleTags.size

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        visibleTags.forEach { tag ->
                            val isSelected = selectedTag.any { it.name == tag.trim() }
                            FilterChip(
                                modifier = Modifier.padding(0.dp),
                                elevation = null,
                                selected = isSelected,
                                onClick = { onTagClick(tag.trim()) },
                                label = { Text(tag.trim()) },
                                shape = CircleShape,
                            )
                        }
                    }

                    if ((selectedTags?.size ?: 0) > 9) {
                        androidx.compose.material3.TextButton(
                            onClick = { tagsExpanded = !tagsExpanded },
                            modifier = Modifier.padding(start = 4.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        ) {
                            Text(
                                text =
                                    if (tagsExpanded) {
                                        stringResource(R.string.show_less_tags)
                                    } else {
                                        stringResource(R.string.load_more_tags, hiddenTagsCount)
                                    },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }
        }
    }
}

fun formatDateTime(dateTimeString: String): String {
    try {
        val dbFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        dbFormatter.timeZone = TimeZone.getTimeZone("UTC")
        val date = dbFormatter.parse(dateTimeString)
        val displayFormatter =
            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
        return date?.let { displayFormatter.format(it) } ?: dateTimeString
    } catch (_: Exception) {
        return dateTimeString // fallback to raw string
    }
}

/**
 * Formats a link's information into a shareable text format.
 *
 * @param item The link item containing name, link, and notes
 * @return A formatted string containing the link's name (if not blank),
 *         the link URL, and notes (if not blank), separated by double newlines
 */
fun formatShareText(item: GetLinksAndTags): String =
    buildString {
        if (item.name.isNotBlank()) {
            append(item.name)
            append("\n")
        }
        append(item.link)
        if (item.notes.isNotBlank()) {
            append("\n\n")
            append(item.notes)
        }
    }
