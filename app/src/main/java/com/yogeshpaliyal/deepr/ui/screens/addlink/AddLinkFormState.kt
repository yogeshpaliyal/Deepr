package com.yogeshpaliyal.deepr.ui.screens.addlink

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.yogeshpaliyal.deepr.GetLinksAndTags
import com.yogeshpaliyal.deepr.Tags
import com.yogeshpaliyal.deepr.data.LinkInfo
import com.yogeshpaliyal.deepr.util.isValidDeeplink
import com.yogeshpaliyal.deepr.util.normalizeLink

/** Why the link in the form can't be saved, shown under the link field. */
enum class LinkProblem {
    Invalid,
    Duplicate,
}

/**
 * Holds everything the add/edit link form shows and edits, so the screen composable only wires
 * it to the view model. [original] is the link the screen was opened with (id 0 for a new link).
 */
@Stable
class AddLinkFormState(
    val original: GetLinksAndTags,
) {
    val isCreate: Boolean = original.id == 0L

    var link by mutableStateOf(original.link)
        private set

    var name by mutableStateOf(original.name)
        private set

    var notes by mutableStateOf(original.notes)
        private set

    var thumbnail by mutableStateOf(original.thumbnail)
        private set

    var profileId by mutableLongStateOf(original.profileId)

    var linkProblem by mutableStateOf<LinkProblem?>(null)

    var isFetching by mutableStateOf(false)

    var fetchFailed by mutableStateOf(false)

    val selectedTags = mutableStateListOf<Tags>()

    private val initialTags: List<Tags> = parseTags(original)

    // A name or image the user typed is never replaced by fetched metadata.
    private var nameTypedByUser = original.name.isNotEmpty()
    private var thumbnailSetByUser = original.thumbnail.isNotEmpty()

    init {
        selectedTags.addAll(initialTags)
    }

    val normalizedLink: String
        get() = normalizeLink(link)

    val isLinkValid: Boolean
        get() = isValidDeeplink(link)

    /** True when the link differs from the one the screen opened with. */
    val isLinkChanged: Boolean
        get() = normalizedLink != normalizeLink(original.link)

    /** Title and image can only be fetched for web pages. */
    val canFetchMetadata: Boolean
        get() = isLinkValid && normalizedLink.startsWith("http", ignoreCase = true)

    val isDirty: Boolean
        get() =
            link != original.link ||
                name != original.name ||
                notes != original.notes ||
                thumbnail != original.thumbnail ||
                profileId != original.profileId ||
                selectedTags.map { it.id to it.name }.toSet() != initialTags.map { it.id to it.name }.toSet()

    val canSave: Boolean
        get() = link.isNotBlank() && linkProblem != LinkProblem.Duplicate && (isCreate || isDirty)

    val removedTagIds: Set<Long>
        get() = initialTags.map { it.id }.toSet() - selectedTags.map { it.id }.toSet()

    fun onLinkChange(value: String) {
        link = value
        linkProblem = null
        fetchFailed = false
    }

    fun onNameChange(value: String) {
        name = value
        nameTypedByUser = value.isNotEmpty()
    }

    fun onNotesChange(value: String) {
        notes = value
    }

    fun onThumbnailChange(value: String) {
        thumbnail = value.trim()
        thumbnailSetByUser = true
    }

    fun isTagSelected(tag: Tags): Boolean = selectedTags.any { it.matches(tag) }

    fun toggleTag(tag: Tags) {
        val existing = selectedTags.firstOrNull { it.matches(tag) }
        if (existing != null) {
            selectedTags.remove(existing)
        } else {
            selectedTags.add(tag)
        }
    }

    fun addTag(tag: Tags) {
        if (!isTagSelected(tag)) selectedTags.add(tag)
    }

    /**
     * Fills in the name and image from fetched metadata. With [force] (the user tapped Refetch),
     * it replaces what is there; otherwise it only fills fields the user hasn't set.
     */
    fun applyMetadata(
        info: LinkInfo,
        force: Boolean,
    ) {
        val title = info.title?.trim().orEmpty()
        if (title.isNotEmpty() && (force || !nameTypedByUser)) {
            name = title
            nameTypedByUser = false
        }
        val image = info.image?.trim().orEmpty()
        if (image.isNotEmpty() && (force || !thumbnailSetByUser)) {
            thumbnail = image
            thumbnailSetByUser = false
        }
        fetchFailed = false
    }

    private fun Tags.matches(other: Tags): Boolean =
        if (id > 0 && other.id > 0) id == other.id else name.equals(other.name, ignoreCase = true)

    private companion object {
        fun parseTags(link: GetLinksAndTags): List<Tags> {
            if (link.id == 0L) return emptyList()
            val ids =
                link.tagsIds
                    ?.split(",")
                    ?.map { it.trim() }
                    ?.filter { it.isNotEmpty() }
                    .orEmpty()
            val names =
                link.tagsNames
                    ?.split(",")
                    ?.map { it.trim() }
                    .orEmpty()
            return ids.mapIndexedNotNull { index, id ->
                id.toLongOrNull()?.let { Tags(it, names.getOrNull(index) ?: "") }
            }
        }
    }
}
