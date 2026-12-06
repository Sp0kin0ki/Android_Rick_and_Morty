package com.example.mobilelabs

enum class RegistrationError {
    USERNAME_TOO_SHORT,
    PASSWORD_TOO_SHORT,
    PASSWORDS_DO_NOT_MATCH
}

object RegistrationValidator {
    fun validate(username: String, password: String, confirmation: String): RegistrationError? = when {
        username.trim().length < 3 -> RegistrationError.USERNAME_TOO_SHORT
        password.length < 6 -> RegistrationError.PASSWORD_TOO_SHORT
        password != confirmation -> RegistrationError.PASSWORDS_DO_NOT_MATCH
        else -> null
    }
}
