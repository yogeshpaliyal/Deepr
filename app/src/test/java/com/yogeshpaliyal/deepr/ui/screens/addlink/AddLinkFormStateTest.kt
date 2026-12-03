package com.yogeshpaliyal.deepr.ui.screens.addlink

import com.yogeshpaliyal.deepr.Tags
import com.yogeshpaliyal.deepr.data.LinkInfo
import com.yogeshpaliyal.deepr.ui.screens.home.createDeeprObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AddLinkFormStateTest {
    private val fetched = LinkInfo(title = "Fetched title", description = null, image = "https://example.com/image.png")

    @Test
    fun applyMetadata_fillsEmptyNameAndImage() {
        val state = AddLinkFormState(createDeeprObject(link = "https://example.com"))

        state.applyMetadata(fetched, force = false)

        assertEquals("Fetched title", state.name)
        assertEquals("https://example.com/image.png", state.thumbnail)
    }

    @Test
    fun applyMetadata_keepsNameTheUserTyped() {
        val state = AddLinkFormState(createDeeprObject(link = "https://example.com"))
        state.onNameChange("My name")

        state.applyMetadata(fetched, force = false)

        assertEquals("My name", state.name)
        assertEquals("https://example.com/image.png", state.thumbnail)
    }

    @Test
    fun applyMetadata_withForceReplacesTypedName() {
        val state = AddLinkFormState(createDeeprObject(link = "https://example.com"))
        state.onNameChange("My name")

        state.applyMetadata(fetched, force = true)

        assertEquals("Fetched title", state.name)
    }

    @Test
    fun editedLink_canSaveOnlyAfterAChange() {
        val saved =
            createDeeprObject(link = "https://example.com", name = "Example")
                .copy(id = 7, tagsIds = "1, 2", tagsNames = "Work, Read")
        val state = AddLinkFormState(saved)

        assertFalse(state.isCreate)
        assertFalse(state.canSave)
        assertEquals(listOf("Work", "Read"), state.selectedTags.map { it.name })

        state.toggleTag(Tags(2, "Read"))

        assertTrue(state.canSave)
        assertEquals(setOf(2L), state.removedTagIds)
    }

    @Test
    fun changingLink_clearsProblem() {
        val state = AddLinkFormState(createDeeprObject(link = "https://example.com"))
        state.linkProblem = LinkProblem.Duplicate
        assertFalse(state.canSave)

        state.onLinkChange("https://example.org")

        assertNull(state.linkProblem)
        assertTrue(state.canSave)
    }
}
