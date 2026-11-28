package com.example.kothafinder.utils

import android.util.Patterns

object Validators {
    private val fallbackEmailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val phoneRegex = Regex("^[0-9+\\-\\s()]+$")

    private fun isValidEmail(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return false
        }
        val pattern = Patterns.EMAIL_ADDRESS
        return if (pattern != null) {
            pattern.matcher(trimmed).matches()
        } else {
            fallbackEmailRegex.matches(trimmed)
        }
    }

    fun isValidHttpUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        return trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
    }

    private fun parseOptionalAmount(raw: String): Int? {
        val cleaned = raw.replace(",", "").replace(" ", "").trim()
        return if (cleaned.isEmpty()) 0 else cleaned.toIntOrNull()
    }

    fun validateLogin(email: String, password: String): String? {
        if (email.isBlank()) {
            return "Please enter your email address."
        }
        if (!isValidEmail(email)) {
            return "Please enter a valid email address."
        }
        if (password.isBlank()) {
            return "Please enter your password."
        }
        return null
    }

    fun validateRegister(
        name: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String,
        role: String,
        acceptedTerms: Boolean
    ): String? {
        val trimmedName = name.trim()
        if (trimmedName.length !in 2..100) {
            return "Full name must be between 2 and 100 characters."
        }
        if (email.isBlank()) {
            return "Please enter your email address."
        }
        if (!isValidEmail(email)) {
            return "Please enter a valid email address."
        }
        val trimmedPhone = phone.trim()
        if (trimmedPhone.isNotEmpty() && (trimmedPhone.length !in 7..20 || !phoneRegex.matches(trimmedPhone))) {
            return "Phone number must be 7 to 20 valid characters."
        }
        if (password.length !in 6..72) {
            return "Password must be between 6 and 72 characters."
        }
        if (password != confirmPassword) {
            return "Passwords do not match."
        }
        if (role !in setOf(UserRoles.SEEKER, UserRoles.OWNER)) {
            return "Please select a valid account role."
        }
        if (!acceptedTerms) {
            return "Please accept the terms and conditions to continue."
        }
        return null
    }

    fun validateEmailOnly(email: String): String? {
        if (email.isBlank()) {
            return "Please enter your email address."
        }
        if (!isValidEmail(email)) {
            return "Please enter a valid email address."
        }
        return null
    }

    fun validateRoom(
        title: String,
        area: String,
        address: String,
        roomType: String,
        monthlyRent: String,
        deposit: String,
        utilities: String,
        waterSupply: String,
        parking: String,
        description: String,
        imageUrl: String
    ): String? {
        val trimmedTitle = title.trim()
        if (trimmedTitle.length !in 4..150) {
            return "Room title must be between 4 and 150 characters."
        }
        val trimmedArea = area.trim()
        if (trimmedArea !in KATHMANDU_AREAS) {
            return "Please select a valid Kathmandu Valley area."
        }
        val trimmedAddress = address.trim()
        if (trimmedAddress.length !in 4..200) {
            return "Address must be between 4 and 200 characters."
        }
        if (roomType !in ROOM_TYPES) {
            return "Please select a valid room type."
        }
        val cleanedRent = monthlyRent.replace(",", "").replace(" ", "").trim()
        val rentValue = cleanedRent.toIntOrNull()
        if (rentValue == null || rentValue !in 1..1_000_000) {
            return "Monthly rent must be between NPR 1 and NPR 1,000,000."
        }
        val depositValue = parseOptionalAmount(deposit)
        if (depositValue == null || depositValue !in 0..5_000_000) {
            return "Security deposit must be between NPR 0 and NPR 5,000,000."
        }
        val utilitiesValue = parseOptionalAmount(utilities)
        if (utilitiesValue == null || utilitiesValue !in 0..500_000) {
            return "Estimated utilities must be between NPR 0 and NPR 500,000."
        }
        if (waterSupply !in WATER_SUPPLY_OPTIONS) {
            return "Please select a valid water supply option."
        }
        if (parking !in PARKING_OPTIONS) {
            return "Please select a valid parking option."
        }
        val trimmedDescription = description.trim()
        if (trimmedDescription.length !in 15..1500) {
            return "Description must be between 15 and 1,500 characters."
        }
        val trimmedImageUrl = imageUrl.trim()
        if (trimmedImageUrl.isNotEmpty() && !isValidHttpUrl(trimmedImageUrl)) {
            return "Image URL must start with http:// or https://."
        }
        return null
    }

    fun validateInquiry(message: String, visitDate: String): String? {
        val trimmedMessage = message.trim()
        if (trimmedMessage.length !in 5..500) {
            return "Inquiry message must be between 5 and 500 characters."
        }
        val trimmedDate = visitDate.trim()
        if (trimmedDate.length > 30) {
            return "Preferred visit date must be 30 characters or fewer."
        }
        return null
    }

    fun validateProfileEdit(name: String, phone: String): String? {
        val trimmedName = name.trim()
        if (trimmedName.length !in 2..100) {
            return "Full name must be between 2 and 100 characters."
        }
        val trimmedPhone = phone.trim()
        if (trimmedPhone.isNotEmpty() && (trimmedPhone.length !in 7..20 || !phoneRegex.matches(trimmedPhone))) {
            return "Phone number must be 7 to 20 valid characters."
        }
        return null
    }
}
