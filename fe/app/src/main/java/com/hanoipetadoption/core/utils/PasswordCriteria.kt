package com.hanoipetadoption.core.utils

data class PasswordCriteria(
    val hasMinLength: Boolean,
    val hasUpperAndLower: Boolean,
    val hasDigit: Boolean,
    val hasSpecialChar: Boolean,
) {
    val score: Int
        get() = (if (hasMinLength) 1 else 0) +
            (if (hasUpperAndLower) 1 else 0) +
            (if (hasDigit) 1 else 0) +
            (if (hasSpecialChar) 1 else 0)
}

/** Shared criteria used by sign-up, reset-password and change-password forms. */
fun evaluatePassword(password: String): PasswordCriteria {
    var hasUpper = false
    var hasLower = false
    var hasDigit = false
    var hasSpecial = false
    for (character in password) {
        hasUpper = hasUpper || character.isUpperCase()
        hasLower = hasLower || character.isLowerCase()
        hasDigit = hasDigit || character.isDigit()
        hasSpecial = hasSpecial || !character.isLetterOrDigit()
    }
    return PasswordCriteria(password.length >= 8, hasUpper && hasLower, hasDigit, hasSpecial)
}
