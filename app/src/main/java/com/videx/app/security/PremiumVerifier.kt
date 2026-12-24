package com.videx.app.security

import com.videx.app.GeneratedHashes
import com.videx.app.util.PhoneNormalizer
import java.security.MessageDigest
import java.util.Locale

data class VerificationResult(
    val isValid: Boolean,
    val codeSha256: String? = null
)

object PremiumVerifier {
    private val CODE_REGEX = Regex("""\bVDX-[A-Z0-9]{4}-[A-Z0-9]{4}\b""", RegexOption.IGNORE_CASE)

    /**
     * Computes lowercase hexadecimal SHA-256 hash of a trimmed uppercase code.
     */
    fun sha256Hex(rawCode: String): String {
        val normalized = rawCode.trim().uppercase(Locale.US)
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(normalized.toByteArray(Charsets.UTF_8))
        return digest.joinToString(separator = "") { byte ->
            "%02x".format(Locale.US, byte)
        }
    }

    /**
     * Extracts all candidate Videx codes from an SMS body.
     */
    fun extractCodes(messageBody: String): List<String> {
        val asciiBody = PhoneNormalizer.toAsciiDigits(messageBody)
        return CODE_REGEX.findAll(asciiBody)
            .map { it.value.trim().uppercase(Locale.US) }
            .distinct()
            .toList()
    }

    /**
     * Validates sender address (last 9 digits == developer phone) and verifies any
     * extracted code hash against GeneratedHashes.ALLOWED_SHA256.
     */
    fun verifyIncomingSms(sender: String?, body: String?): VerificationResult {
        if (body.isNullOrBlank()) return VerificationResult(false)
        if (!PhoneNormalizer.isDeveloperNumber(sender)) return VerificationResult(false)

        for (candidate in extractCodes(body)) {
            val hash = sha256Hex(candidate)
            if (hash in GeneratedHashes.ALLOWED_SHA256) {
                return VerificationResult(isValid = true, codeSha256 = hash)
            }
        }
        return VerificationResult(false)
    }

    fun isHashAllowed(hash: String): Boolean {
        return hash.trim().lowercase(Locale.US) in GeneratedHashes.ALLOWED_SHA256
    }
}
