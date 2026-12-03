package com.yogeshpaliyal.deepr.ui.screens.addlink

import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.journeyapps.barcodescanner.ScanOptions
import com.yogeshpaliyal.deepr.GetLinksAndTags
import com.yogeshpaliyal.deepr.R
import com.yogeshpaliyal.deepr.Tags
import com.yogeshpaliyal.deepr.ui.LocalNavigator
import com.yogeshpaliyal.deepr.util.QRScanner
import com.yogeshpaliyal.deepr.util.normalizeLink
import com.yogeshpaliyal.deepr.util.openDeeplink
import com.yogeshpaliyal.deepr.viewmodel.AccountViewModel
import compose.icons.TablerIcons
import compose.icons.tablericons.ArrowLeft
import compose.icons.tablericons.ExternalLink
import compose.icons.tablericons.Trash
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

// Wait this long after the link stops changing before checking it and fetching its title.
private const val LINK_SETTLE_DELAY_MS = 600L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLinkScreen(
    selectedLink: GetLinksAndTags,
    modifier: Modifier = Modifier,
    viewModel: AccountViewModel = koinInject(),
) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val state = remember(selectedLink) { AddLinkFormState(selectedLink) }

    val allTags by viewModel.allTags.collectAsStateWithLifecycle()
    val tagsWithCount by viewModel.allTagsWithCount.collectAsStateWithLifecycle()
    val allProfiles by viewModel.allProfiles.collectAsStateWithLifecycle()
    val currentProfile by viewModel.currentProfile.collectAsStateWithLifecycle()
    val isThumbnailEnable by viewModel.isThumbnailEnable.collectAsStateWithLifecycle()

    var showCreateProfileDialog by remember { mutableStateOf(false) }
    var pendingProfileName by remember { mutableStateOf<String?>(null) }
    var showThumbnailDialog by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val suggestedTags =
        remember(tagsWithCount) {
            tagsWithCount
                .filter { it.linkCount > 0 }
                .sortedByDescending { it.linkCount }
                .map { Tags(it.id, it.name) }
        }

    // A new link starts in the profile the user is looking at.
    LaunchedEffect(currentProfile) {
        val profile = currentProfile
        if (state.isCreate && state.profileId == 1L && profile != null) {
            state.profileId = profile.id
        }
    }

    // Select a profile created from this screen once it shows up in the list.
    LaunchedEffect(allProfiles, pendingProfileName) {
        val name = pendingProfileName ?: return@LaunchedEffect
        allProfiles.firstOrNull { it.name.equals(name, ignoreCase = true) }?.let {
            state.profileId = it.id
            pendingProfileName = null
        }
    }

    // Fetches the title and image, ignoring the answer if the link changed meanwhile.
    val fetchMetadata: suspend (Boolean) -> Unit = { force ->
        val requested = state.link
        state.isFetching = true
        try {
            val info = viewModel.getLinkInfo(normalizeLink(requested))
            if (state.link == requested) {
                if (info != null) {
                    state.applyMetadata(info, force)
                } else {
                    state.fetchFailed = true
                }
            }
        } finally {
            if (state.link == requested) state.isFetching = false
        }
    }

    // Once the link settles: flag duplicates and fetch the title and image.
    LaunchedEffect(state, state.link) {
        state.isFetching = false
        if (!state.isCreate && !state.isLinkChanged) return@LaunchedEffect
        if (!state.isLinkValid) return@LaunchedEffect
        // A link handed in from the add menu or a share is checked right away.
        if (state.link != selectedLink.link) delay(LINK_SETTLE_DELAY_MS)
        if (viewModel.isLinkDuplicate(state.normalizedLink)) {
            state.linkProblem = LinkProblem.Duplicate
        }
        if (state.canFetchMetadata) fetchMetadata(false)
    }

    val qrScanner =
        rememberLauncherForActivityResult(QRScanner()) { result ->
            result.contents?.let { state.onLinkChange(normalizeLink(it)) }
        }

    val pasteFromClipboard: () -> Unit = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text =
            clipboard.primaryClip
                ?.getItemAt(0)
                ?.coerceToText(context)
                ?.toString()
                ?.trim()
        if (text.isNullOrEmpty()) {
            Toast.makeText(context, context.getString(R.string.clipboard_empty), Toast.LENGTH_SHORT).show()
        } else {
            state.onLinkChange(text)
        }
    }

    var isSaving by remember { mutableStateOf(false) }

    val save: (Boolean) -> Unit = save@{ openAfterSave ->
        if (isSaving) return@save
        if (!state.isLinkValid) {
            state.linkProblem = LinkProblem.Invalid
            return@save
        }
        val normalizedLink = state.normalizedLink
        val checkDuplicate = state.isCreate || state.isLinkChanged
        isSaving = true
        scope.launch {
            try {
                if (checkDuplicate && viewModel.isLinkDuplicate(normalizedLink)) {
                    if (state.normalizedLink == normalizedLink) state.linkProblem = LinkProblem.Duplicate
                    return@launch
                }
                // The link changed while it was being checked: stay here so the new one gets checked.
                if (state.normalizedLink != normalizedLink) return@launch
                // Nothing suspends from here until the screen closes, so these match what's on screen.
                val name = state.name
                val notes = state.notes
                val thumbnail = state.thumbnail
                val profileId = state.profileId
                val tags = state.selectedTags.toList()
                val removedTagIds = state.removedTagIds
                if (state.isCreate) {
                    viewModel.insertAccount(normalizedLink, name, openAfterSave, tags, notes, thumbnail, profileId)
                } else {
                    removedTagIds.forEach { viewModel.removeTagFromLink(selectedLink.id, it) }
                    viewModel.updateDeeplink(selectedLink.id, normalizedLink, name, tags, notes, thumbnail, profileId)
                }
                if (openAfterSave) openDeeplink(context, normalizedLink)
                navigator.removeLast()
            } finally {
                isSaving = false
            }
        }
    }

    val goBack: () -> Unit = {
        if (!state.isCreate && state.isDirty) {
            showDiscardDialog = true
        } else {
            navigator.removeLast()
        }
    }

    BackHandler(enabled = !state.isCreate && state.isDirty) { showDiscardDialog = true }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MediumFlexibleTopAppBar(
                title = {
                    Text(stringResource(if (state.isCreate) R.string.new_link else R.string.edit_link))
                },
                navigationIcon = {
                    IconButton(onClick = goBack) {
                        Icon(TablerIcons.ArrowLeft, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (!state.isCreate) {
                        IconButton(
                            onClick = {
                                if (openDeeplink(context, state.link)) {
                                    viewModel.incrementOpenedCount(selectedLink.id)
                                } else {
                                    state.linkProblem = LinkProblem.Invalid
                                }
                            },
                        ) {
                            Icon(TablerIcons.ExternalLink, contentDescription = stringResource(R.string.open_link))
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(TablerIcons.Trash, contentDescription = stringResource(R.string.delete))
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            AddLinkActionBar(
                isCreate = state.isCreate,
                canSave = state.canSave && !isSaving,
                onTryIt = {
                    if (!openDeeplink(context, state.link)) state.linkProblem = LinkProblem.Invalid
                },
                onSave = { save(false) },
                onSaveAndOpen = { save(true) },
            )
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LinkField(
                value = state.link,
                onValueChange = state::onLinkChange,
                problem = state.linkProblem,
                onPaste = pasteFromClipboard,
                onScanQr = { qrScanner.launch(ScanOptions()) },
            )

            if (state.isLinkValid) {
                LinkPreviewCard(
                    link = state.normalizedLink,
                    name = state.name,
                    thumbnail = state.thumbnail,
                    tagNames = state.selectedTags.map { it.name },
                    showThumbnail = isThumbnailEnable,
                    isFetching = state.isFetching,
                    fetchFailed = state.fetchFailed,
                    canFetch = state.canFetchMetadata,
                    onRefetch = { scope.launch { fetchMetadata(true) } },
                    onEditImage = { showThumbnailDialog = true },
                    onRemoveImage = { state.onThumbnailChange("") },
                )
            }

            DetailsSection(
                name = state.name,
                onNameChange = state::onNameChange,
                notes = state.notes,
                onNotesChange = state::onNotesChange,
            )

            OrganizeSection(
                profiles = allProfiles,
                selectedProfileId = state.profileId,
                onProfileSelect = { state.profileId = it },
                onCreateProfile = { showCreateProfileDialog = true },
                selectedTags = state.selectedTags,
                suggestedTags = suggestedTags,
                allTags = allTags,
                onTagToggle = state::toggleTag,
                onTagAdd = state::addTag,
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showCreateProfileDialog) {
        CreateProfileDialog(
            existingNames = allProfiles.map { it.name },
            onCreate = { name ->
                viewModel.insertProfile(name)
                pendingProfileName = name
                showCreateProfileDialog = false
                Toast.makeText(context, context.getString(R.string.profile_created_successfully), Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showCreateProfileDialog = false },
        )
    }

    if (showThumbnailDialog) {
        ThumbnailUrlDialog(
            initialUrl = state.thumbnail,
            onConfirm = {
                state.onThumbnailChange(it)
                showThumbnailDialog = false
            },
            onDismiss = { showThumbnailDialog = false },
        )
    }

    if (showDiscardDialog) {
        DiscardChangesDialog(
            onDiscard = {
                showDiscardDialog = false
                navigator.removeLast()
            },
            onDismiss = { showDiscardDialog = false },
        )
    }

    if (showDeleteDialog) {
        DeleteLinkDialog(
            linkName = selectedLink.name,
            onDelete = {
                showDeleteDialog = false
                viewModel.deleteAccount(selectedLink.id)
                navigator.removeLast()
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}
