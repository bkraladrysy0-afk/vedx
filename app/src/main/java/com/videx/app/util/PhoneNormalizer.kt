package com.videx.app.util

object PhoneNormalizer {
    const val DEVELOPER_PHONE_LAST_9 = "717183824"

    /**
     * Converts Arabic-Indic (٠-٩) and Extended Arabic-Indic / Persian (۰-۹) digits to ASCII (0-9).
     */
    fun toAsciiDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val mapped = when (ch) {
                in '٠'..'٩' -> ('0' + (ch - '٠'))
                in '۰'..'۹' -> ('0' + (ch - '۰'))
                else -> ch
            }
            sb.append(mapped)
        }
        return sb.toString()
    }

    /**
     * Strips everything except ASCII digits after converting localized digits.
     */
    fun digitsOnly(input: String): String {
        return toAsciiDigits(input).filter { it in '0'..'9' }
    }

    /**
     * Normalizes a Yemeni phone number to canonical 9-digit local format (7xxxxxxxx)
     * or returns null if invalid.
     * Supports: 7xxxxxxxx, 07xxxxxxxx, 9677xxxxxxxx, +9677xxxxxxxx, 009677xxxxxxxx.
     */
    fun normalizeYemeniLocal9(raw: String): String? {
        val digits = digitsOnly(raw)
        val local = when {
            digits.length == 9 && digits.startsWith("7") -> digits
            digits.length == 10 && digits.startsWith("07") -> digits.substring(1)
            digits.length == 12 && digits.startsWith("9677") -> digits.substring(3)
            digits.length == 14 && digits.startsWith("009677") -> digits.substring(5)
            else -> return null
        }
        return if (local.length == 9 && local.startsWith("7")) local else null
    }

    /**
     * Returns full international E.164 Yemen phone number (+9677xxxxxxxx).
     */
    fun toE164Yemen(raw: String): String? {
        val local9 = normalizeYemeniLocal9(raw) ?: return null
        return "+967$local9"
    }

    /**
     * Compares the last 9 digits of any incoming SMS sender address against the developer number.
     * Accepts 717183824, 967717183824, +967717183824, 00967717183824, etc.
     */
    fun isDeveloperNumber(senderAddress: String?): Boolean {
        if (senderAddress.isNullOrBlank()) return false
        val digits = digitsOnly(senderAddress)
        return digits.length >= 9 && digits.takeLast(9) == DEVELOPER_PHONE_LAST_9
    }

    /**
     * Formats local 9-digit phone cleanly for display (e.g., +967 717 183 824).
     */
    fun formatDisplay(raw: String): String {
        val local9 = normalizeYemeniLocal9(raw) ?: return toAsciiDigits(raw)
        return "+967 ${local9.substring(0, 3)} ${local9.substring(3, 6)} ${local9.substring(6, 9)}"
    }
}
