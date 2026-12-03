package com.yogeshpaliyal.deepr.ui.screens.home

import android.content.ClipboardManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.journeyapps.barcodescanner.ScanOptions
import com.yogeshpaliyal.deepr.R
import com.yogeshpaliyal.deepr.util.QRScanner
import com.yogeshpaliyal.deepr.util.normalizeLink
import compose.icons.TablerIcons
import compose.icons.tablericons.Clipboard
import compose.icons.tablericons.Link
import compose.icons.tablericons.Plus
import compose.icons.tablericons.Qrcode
import compose.icons.tablericons.X

/**
 * Add button that opens a menu: enter a link, paste one from the clipboard (shown only when
 * the clipboard has something in it) or scan a QR code. Each choice opens the add link screen,
 * pre-filled where there is a link.
 */
@Composable
fun AddLinkFabMenu(
    onAddLink: (link: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = remember(context) { context.getSystemService(ClipboardManager::class.java) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    // Checked when the menu opens. hasPrimaryClip() doesn't read the clipboard, so it doesn't
    // trigger the system "pasted from your clipboard" notice; the text is read only on tap.
    var clipboardHasContent by rememberSaveable { mutableStateOf(false) }

    val qrScanner =
        rememberLauncherForActivityResult(QRScanner()) { result ->
            result.contents?.let { onAddLink(normalizeLink(it)) }
        }

    BackHandler(enabled = expanded) { expanded = false }

    FloatingActionButtonMenu(
        expanded = expanded,
        modifier = modifier,
        button = {
            ToggleFloatingActionButton(
                checked = expanded,
                onCheckedChange = { checked ->
                    if (checked) {
                        clipboardHasContent = clipboard?.hasPrimaryClip() == true
                    }
                    expanded = checked
                },
            ) {
                Icon(
                    imageVector = if (expanded) TablerIcons.X else TablerIcons.Plus,
                    contentDescription =
                        if (expanded) {
                            stringResource(R.string.close)
                        } else {
                            stringResource(R.string.add_link)
                        },
                )
            }
        },
    ) {
        FloatingActionButtonMenuItem(
            onClick = {
                expanded = false
                onAddLink(null)
            },
            text = { Text(stringResource(R.string.enter_link)) },
            icon = { Icon(TablerIcons.Link, contentDescription = null) },
        )
        if (clipboardHasContent) {
            FloatingActionButtonMenuItem(
                onClick = {
                    expanded = false
                    val text =
                        clipboard
                            ?.primaryClip
                            ?.takeIf { it.itemCount > 0 }
                            ?.getItemAt(0)
                            ?.coerceToText(context)
                            ?.toString()
                            ?.trim()
                    onAddLink(text?.takeIf { it.isNotEmpty() }?.let { normalizeLink(it) })
                },
                text = { Text(stringResource(R.string.paste_from_clipboard)) },
                icon = { Icon(TablerIcons.Clipboard, contentDescription = null) },
            )
        }
        FloatingActionButtonMenuItem(
            onClick = {
                expanded = false
                qrScanner.launch(ScanOptions())
            },
            text = { Text(stringResource(R.string.qr_scanner)) },
            icon = { Icon(TablerIcons.Qrcode, contentDescription = null) },
        )
    }
}
