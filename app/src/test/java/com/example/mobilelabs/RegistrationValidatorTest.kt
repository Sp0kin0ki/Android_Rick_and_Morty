package com.example.mobilelabs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RegistrationValidatorTest {
    @Test
    fun rejectsBlankOrShortUsername() {
        assertEquals(
            RegistrationError.USERNAME_TOO_SHORT,
            RegistrationValidator.validate("", "secret1", "secret1")
        )
        assertEquals(
            RegistrationError.USERNAME_TOO_SHORT,
            RegistrationValidator.validate(" ab ", "secret1", "secret1")
        )
    }

    @Test
    fun rejectsShortPasswordAndMismatchedConfirmation() {
        assertEquals(
            RegistrationError.PASSWORD_TOO_SHORT,
            RegistrationValidator.validate("morty", "12345", "12345")
        )
        assertEquals(
            RegistrationError.PASSWORDS_DO_NOT_MATCH,
            RegistrationValidator.validate("morty", "secret1", "secret2")
        )
    }

    @Test
    fun acceptsValidRegistration() {
        assertNull(RegistrationValidator.validate("morty", "secret1", "secret1"))
    }
}
