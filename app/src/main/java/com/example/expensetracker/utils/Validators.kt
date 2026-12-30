package com.example.expensetracker.utils

object Validators {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email address is required"
            !EMAIL_REGEX.matches(trimmed) -> "Enter a valid email address"
            else -> null
        }
    }

    fun validatePassword(password: String): String? {
        return when {
            password.isEmpty() -> "Password is required"
            password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirm: String): String? {
        return when {
            confirm.isEmpty() -> "Please confirm your password"
            password != confirm -> "Passwords do not match"
            else -> null
        }
    }

    fun validateName(name: String): String? {
        return when {
            name.trim().isEmpty() -> "Full name is required"
            name.trim().length < 2 -> "Name must be at least 2 characters"
            else -> null
        }
    }

    fun validateTransactionTitle(title: String): String? {
        return when {
            title.trim().isEmpty() -> "Transaction title is required"
            title.trim().length > 60 -> "Title must be 60 characters or fewer"
            else -> null
        }
    }

    fun validatePositiveAmount(amountText: String): String? {
        val trimmed = amountText.trim()
        if (trimmed.isEmpty()) return "Amount is required"
        val parsed = trimmed.toDoubleOrNull()
        return when {
            parsed == null -> "Enter a valid numeric amount"
            parsed <= 0.0 -> "Amount must be greater than zero"
            parsed > 1_000_000_000.0 -> "Amount exceeds maximum limit"
            else -> null
        }
    }

    fun validateCategoryName(name: String): String? {
        return when {
            name.trim().isEmpty() -> "Category name is required"
            name.trim().length < 2 -> "Category name is too short"
            name.trim().length > 24 -> "Category name must be 24 characters or fewer"
            else -> null
        }
    }
}
