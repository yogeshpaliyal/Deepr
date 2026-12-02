package com.yogeshpaliyal.deepr.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.dp
import compose.icons.TablerIcons
import compose.icons.tablericons.ChevronRight

@Composable
fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmallEmphasized,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp),
        )

        SegmentedGroup(content = content)
    }
}

private val SegmentGap = 2.dp
private val SegmentOuterCorner = 24.dp
private val SegmentInnerCorner = 6.dp

/**
 * Stacks its children with a small gap and draws a rounded container behind each one:
 * large corners on the outside of the group, small corners between items. Children that
 * take no height (for example a hidden AnimatedVisibility) are skipped.
 */
@Composable
private fun SegmentedGroup(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val containerColor = MaterialTheme.colorScheme.surfaceContainer
    var segments by remember { mutableStateOf(emptyList<Pair<Int, Int>>()) }
    Layout(
        content = content,
        modifier =
            modifier
                .clip(RoundedCornerShape(SegmentOuterCorner))
                .drawBehind {
                    val outer = CornerRadius(SegmentOuterCorner.toPx())
                    val inner = CornerRadius(SegmentInnerCorner.toPx())
                    segments.forEachIndexed { index, (top, height) ->
                        val first = index == 0
                        val last = index == segments.lastIndex
                        val path =
                            Path().apply {
                                addRoundRect(
                                    RoundRect(
                                        left = 0f,
                                        top = top.toFloat(),
                                        right = size.width,
                                        bottom = (top + height).toFloat(),
                                        topLeftCornerRadius = if (first) outer else inner,
                                        topRightCornerRadius = if (first) outer else inner,
                                        bottomRightCornerRadius = if (last) outer else inner,
                                        bottomLeftCornerRadius = if (last) outer else inner,
                                    ),
                                )
                            }
                        drawPath(path, containerColor)
                    }
                },
    ) { measurables, constraints ->
        val gap = SegmentGap.roundToPx()
        val placeables = measurables.map { it.measure(constraints.copy(minHeight = 0)) }
        val visible = placeables.filter { it.height > 0 }
        val width = constraints.maxWidth
        val height = visible.sumOf { it.height } + gap * (visible.size - 1).coerceAtLeast(0)
        layout(width, height) {
            val placed = ArrayList<Pair<Int, Int>>(visible.size)
            var y = 0
            visible.forEach { placeable ->
                placeable.placeRelative(0, y)
                placed.add(y to placeable.height)
                y += placeable.height + gap
            }
            if (placed != segments) segments = placed
        }
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    onClick: ((onComplete: (() -> Unit)?) -> Unit)? = null,
    isDestructive: Boolean = false,
    shouldShowLoading: Boolean = false,
) {
    var isLoading by remember { mutableStateOf(false) }

    val contentColor =
        if (isDestructive) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.onSurface
        }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .then(
                    if (onClick != null) {
                        Modifier.clickable(true, onClick = {
                            if (shouldShowLoading) {
                                isLoading = true
                            }
                            onClick { isLoading = false }
                        })
                    } else {
                        Modifier
                    },
                ).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isDestructive) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint =
                    if (isDestructive) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    },
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLargeEmphasized,
                color = contentColor,
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color =
                        if (isDestructive) {
                            MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
            }
        }

        trailing?.invoke()

        if (onClick != null && trailing == null && !isLoading) {
            Icon(imageVector = TablerIcons.ChevronRight, contentDescription = null)
        }

        if (isLoading) {
            ContainedLoadingIndicator(modifier = Modifier.size(32.dp))
        }
    }
}
