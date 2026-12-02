package com.yogeshpaliyal.deepr.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Material 3 Expressive corner scale: rounder than the baseline M3 defaults.
val DeeprShapes =
    Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(32.dp),
    )

// Corner radii for items in a grouped (segmented) list: the outer corners of a group are
// large, the corners between items are small, so the group reads as one rounded block.
private val GroupOuterCorner = 24.dp
private val GroupInnerCorner = 6.dp

/** Shape for the item at [index] in a group of [count] items. */
fun groupedItemShape(
    index: Int,
    count: Int,
): RoundedCornerShape {
    val top = if (index == 0) GroupOuterCorner else GroupInnerCorner
    val bottom = if (index == count - 1) GroupOuterCorner else GroupInnerCorner
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}
