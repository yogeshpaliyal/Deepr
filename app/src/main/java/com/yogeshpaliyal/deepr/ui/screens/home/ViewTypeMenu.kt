package com.yogeshpaliyal.deepr.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yogeshpaliyal.deepr.R
import compose.icons.TablerIcons
import compose.icons.tablericons.LayoutGrid
import compose.icons.tablericons.LayoutList
import compose.icons.tablericons.LayoutRows

private data class ViewTypeOption(
    @ViewType val type: Int,
    val icon: ImageVector,
    val label: Int,
)

private val viewTypeOptions =
    listOf(
        ViewTypeOption(ViewType.LIST, TablerIcons.LayoutList, R.string.view_type_list),
        ViewTypeOption(ViewType.GRID, TablerIcons.LayoutGrid, R.string.view_type_grid),
        ViewTypeOption(ViewType.COMPACT, TablerIcons.LayoutRows, R.string.view_type_compact),
    )

@Composable
fun ViewTypeMenu(
    currentViewType: @ViewType Int,
    setViewType: (@ViewType Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        IconButton(onClick = { expanded = true }) {
            Icon(
                when (currentViewType) {
                    ViewType.LIST -> TablerIcons.LayoutList
                    ViewType.GRID -> TablerIcons.LayoutGrid
                    ViewType.COMPACT -> TablerIcons.LayoutRows
                    else -> TablerIcons.LayoutList
                },
                contentDescription = stringResource(R.string.view_type),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            // Connected button group: one choice of list, grid or compact.
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
            ) {
                viewTypeOptions.forEachIndexed { index, option ->
                    ToggleButton(
                        checked = currentViewType == option.type,
                        onCheckedChange = {
                            setViewType(option.type)
                            expanded = false
                        },
                        shapes =
                            when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                viewTypeOptions.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                        modifier = Modifier.semantics { role = Role.RadioButton },
                    ) {
                        Icon(
                            option.icon,
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize),
                        )
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Text(stringResource(option.label))
                    }
                }
            }
        }
    }
}
