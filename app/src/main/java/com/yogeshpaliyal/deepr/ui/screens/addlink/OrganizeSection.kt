package com.yogeshpaliyal.deepr.ui.screens.addlink

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.yogeshpaliyal.deepr.Profile
import com.yogeshpaliyal.deepr.R
import com.yogeshpaliyal.deepr.Tags
import compose.icons.TablerIcons
import compose.icons.tablericons.Check
import compose.icons.tablericons.Plus

// Up to this many profiles show as chips; more fall back to a dropdown.
private const val MAX_PROFILE_CHIPS = 4

// How many frequently used tags to suggest as chips.
private const val MAX_TAG_SUGGESTIONS = 8

/** Profile and tags for the link. */
@Composable
fun OrganizeSection(
    profiles: List<Profile>,
    selectedProfileId: Long,
    onProfileSelect: (Long) -> Unit,
    onCreateProfile: () -> Unit,
    selectedTags: List<Tags>,
    suggestedTags: List<Tags>,
    allTags: List<Tags>,
    onTagToggle: (Tags) -> Unit,
    onTagAdd: (Tags) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionLabel(text = stringResource(R.string.organize))
        Text(
            text = stringResource(R.string.profile),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (profiles.size <= MAX_PROFILE_CHIPS) {
            ProfileChips(
                profiles = profiles,
                selectedProfileId = selectedProfileId,
                onProfileSelect = onProfileSelect,
                onCreateProfile = onCreateProfile,
            )
        } else {
            ProfileDropdown(
                profiles = profiles,
                selectedProfileId = selectedProfileId,
                onProfileSelect = onProfileSelect,
                onCreateProfile = onCreateProfile,
            )
        }
        Text(
            text = stringResource(R.string.tags),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TagChips(
            selectedTags = selectedTags,
            suggestedTags = suggestedTags,
            onTagToggle = onTagToggle,
        )
        TagInput(
            selectedTags = selectedTags,
            allTags = allTags,
            onTagAdd = onTagAdd,
        )
    }
}

@Composable
private fun ProfileChips(
    profiles: List<Profile>,
    selectedProfileId: Long,
    onProfileSelect: (Long) -> Unit,
    onCreateProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        profiles.forEach { profile ->
            val selected = profile.id == selectedProfileId
            FilterChip(
                selected = selected,
                onClick = { onProfileSelect(profile.id) },
                label = { Text(profile.name) },
                leadingIcon =
                    if (selected) {
                        { Icon(TablerIcons.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else {
                        null
                    },
            )
        }
        AssistChip(
            onClick = onCreateProfile,
            label = { Text(stringResource(R.string.create_profile)) },
            leadingIcon = {
                Icon(TablerIcons.Plus, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize))
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileDropdown(
    profiles: List<Profile>,
    selectedProfileId: Long,
    onProfileSelect: (Long) -> Unit,
    onCreateProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedProfile = profiles.firstOrNull { it.id == selectedProfileId }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier.fillMaxWidth(),
    ) {
        TextField(
            value = selectedProfile?.name.orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.select_profile)) },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = formFieldShape,
            colors = formFieldColors(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            profiles.forEach { profile ->
                DropdownMenuItem(
                    text = { Text(profile.name) },
                    leadingIcon =
                        if (profile.id == selectedProfileId) {
                            { Icon(TablerIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        } else {
                            null
                        },
                    onClick = {
                        onProfileSelect(profile.id)
                        expanded = false
                    },
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(stringResource(R.string.create_profile)) },
                leadingIcon = { Icon(TablerIcons.Plus, contentDescription = null, modifier = Modifier.size(18.dp)) },
                onClick = {
                    expanded = false
                    onCreateProfile()
                },
            )
        }
    }
}

/** Selected tags first, then frequently used ones, all toggled with a tap. */
@Composable
private fun TagChips(
    selectedTags: List<Tags>,
    suggestedTags: List<Tags>,
    onTagToggle: (Tags) -> Unit,
    modifier: Modifier = Modifier,
) {
    val unselectedSuggestions =
        suggestedTags
            .filter { suggestion -> selectedTags.none { it.name.equals(suggestion.name, ignoreCase = true) } }
            .take(MAX_TAG_SUGGESTIONS)
    if (selectedTags.isEmpty() && unselectedSuggestions.isEmpty()) return
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        selectedTags.forEach { tag ->
            FilterChip(
                selected = true,
                onClick = { onTagToggle(tag) },
                label = { Text(tag.name) },
                leadingIcon = {
                    Icon(TablerIcons.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize))
                },
            )
        }
        unselectedSuggestions.forEach { tag ->
            FilterChip(
                selected = false,
                onClick = { onTagToggle(tag) },
                label = { Text(tag.name) },
            )
        }
    }
}

/** Type to find any tag, or create a new one. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TagInput(
    selectedTags: List<Tags>,
    allTags: List<Tags>,
    onTagAdd: (Tags) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val trimmed = query.trim()
    val matches =
        if (trimmed.isEmpty()) {
            emptyList()
        } else {
            allTags.filter { tag ->
                tag.name.contains(trimmed, ignoreCase = true) &&
                    selectedTags.none { it.name.equals(tag.name, ignoreCase = true) }
            }
        }
    val exists =
        allTags.any { it.name.equals(trimmed, ignoreCase = true) } ||
            selectedTags.any { it.name.equals(trimmed, ignoreCase = true) }
    val showCreate = trimmed.isNotEmpty() && !exists
    val addTag: (Tags) -> Unit = {
        onTagAdd(it)
        query = ""
        expanded = false
    }

    ExposedDropdownMenuBox(
        expanded = expanded && (showCreate || matches.isNotEmpty()),
        onExpandedChange = { expanded = it },
        modifier = modifier.fillMaxWidth(),
    ) {
        TextField(
            value = query,
            onValueChange = {
                query = it
                expanded = true
            },
            label = { Text(stringResource(R.string.add_tag)) },
            leadingIcon = { Icon(TablerIcons.Plus, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions =
                KeyboardActions(
                    onDone = {
                        val exact = allTags.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
                        when {
                            exact != null -> addTag(exact)
                            showCreate -> addTag(Tags(0, trimmed))
                        }
                    },
                ),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true),
            shape = formFieldShape,
            colors = formFieldColors(),
        )
        ExposedDropdownMenu(
            expanded = expanded && (showCreate || matches.isNotEmpty()),
            onDismissRequest = { expanded = false },
        ) {
            if (showCreate) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.create_tag) + ": \"$trimmed\"",
                            color = MaterialTheme.colorScheme.primary,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            TablerIcons.Plus,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    onClick = { addTag(Tags(0, trimmed)) },
                )
            }
            matches.forEach { tag ->
                DropdownMenuItem(
                    text = { Text(tag.name) },
                    onClick = { addTag(tag) },
                )
            }
        }
    }
}
