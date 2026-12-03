package com.yogeshpaliyal.deepr.ui.screens.addlink

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yogeshpaliyal.deepr.R
import com.yogeshpaliyal.deepr.ui.components.ClearInputIconButton
import compose.icons.TablerIcons
import compose.icons.tablericons.Clipboard
import compose.icons.tablericons.Link
import compose.icons.tablericons.Qrcode

/**
 * The large link field at the top of the add/edit screen. Paste and Scan QR show while it is
 * empty; Clear shows once it has text. Problems are shown inline under the field.
 */
@Composable
fun LinkField(
    value: String,
    onValueChange: (String) -> Unit,
    problem: LinkProblem?,
    onPaste: () -> Unit,
    onScanQr: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        textStyle = MaterialTheme.typography.bodyLarge,
        placeholder = { Text(stringResource(R.string.link_placeholder)) },
        leadingIcon = {
            Icon(
                imageVector = TablerIcons.Link,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        trailingIcon = {
            if (value.isNotEmpty()) {
                ClearInputIconButton(
                    onClick = { onValueChange("") },
                    contentDescription = stringResource(R.string.clear_input),
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPaste) {
                        Icon(
                            imageVector = TablerIcons.Clipboard,
                            contentDescription = stringResource(R.string.paste_from_clipboard),
                        )
                    }
                    IconButton(onClick = onScanQr) {
                        Icon(
                            imageVector = TablerIcons.Qrcode,
                            contentDescription = stringResource(R.string.qr_scanner),
                        )
                    }
                }
            }
        },
        supportingText =
            when (problem) {
                LinkProblem.Invalid -> {
                    { Text(stringResource(R.string.invalid_empty_deeplink)) }
                }

                LinkProblem.Duplicate -> {
                    { Text(stringResource(R.string.link_already_saved)) }
                }

                null -> {
                    null
                }
            },
        isError = problem != null,
        maxLines = 3,
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Next,
            ),
        shape = RoundedCornerShape(28.dp),
        colors =
            TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
            ),
    )
}
