package com.yogeshpaliyal.deepr.ui.screens.addlink

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yogeshpaliyal.deepr.R
import compose.icons.TablerIcons
import compose.icons.tablericons.Click

private val ActionHeight = 56.dp
private val OuterCorner = 28.dp
private val InnerCorner = 8.dp

/**
 * Save actions pinned to the bottom of the add/edit screen, above the keyboard, so Save never
 * scrolls out of view. A new link gets Try it plus a connected Save and open / Save pair; an
 * existing link gets a single Save.
 */
@Composable
fun AddLinkActionBar(
    isCreate: Boolean,
    canSave: Boolean,
    onTryIt: () -> Unit,
    onSave: () -> Unit,
    onSaveAndOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (isCreate) {
                FilledTonalIconButton(
                    onClick = onTryIt,
                    modifier = Modifier.size(ActionHeight),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(
                        imageVector = TablerIcons.Click,
                        contentDescription = stringResource(R.string.execute),
                    )
                }
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                ) {
                    FilledTonalButton(
                        onClick = onSaveAndOpen,
                        enabled = canSave,
                        modifier =
                            Modifier
                                .weight(1f)
                                .heightIn(min = ActionHeight),
                        shape =
                            RoundedCornerShape(
                                topStart = OuterCorner,
                                bottomStart = OuterCorner,
                                topEnd = InnerCorner,
                                bottomEnd = InnerCorner,
                            ),
                    ) {
                        Text(
                            text = stringResource(R.string.save_and_execute),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Button(
                        onClick = onSave,
                        enabled = canSave,
                        modifier =
                            Modifier
                                .weight(1f)
                                .heightIn(min = ActionHeight),
                        shape =
                            RoundedCornerShape(
                                topStart = InnerCorner,
                                bottomStart = InnerCorner,
                                topEnd = OuterCorner,
                                bottomEnd = OuterCorner,
                            ),
                    ) {
                        Text(
                            text = stringResource(R.string.save),
                            maxLines = 1,
                        )
                    }
                }
            } else {
                Button(
                    onClick = onSave,
                    enabled = canSave,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = ActionHeight),
                    shape = RoundedCornerShape(OuterCorner),
                ) {
                    Text(stringResource(R.string.save))
                }
            }
        }
    }
}
