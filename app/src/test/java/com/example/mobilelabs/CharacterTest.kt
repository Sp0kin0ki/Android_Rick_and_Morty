package com.example.mobilelabs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CharacterTest {
    @Test
    fun characterHasExpectedDomainValuesAndDefaultImage() {
        val character = Character(
            id = 1,
            name = "Rick Sanchez",
            species = "Human",
            status = "Alive",
            location = "Earth"
        )

        assertEquals(1, character.id)
        assertEquals("", character.image)
    }

    @Test
    fun copyChangesStateWithoutChangingOriginal() {
        val original = Character(1, "Rick", "Human", "Alive", "Earth")
        val updated = original.copy(status = "Unknown")

        assertEquals("Alive", original.status)
        assertEquals("Unknown", updated.status)
        assertNotEquals(original, updated)
    }
}
