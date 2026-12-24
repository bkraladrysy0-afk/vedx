package com.videx.app

import com.videx.app.security.PremiumVerifier
import com.videx.app.util.PhoneNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VidexSecurityUnitTest {

    @Test
    fun normalizesArabicAndPersianDigitsToYemeniLocal9() {
        assertEquals("717183824", PhoneNormalizer.normalizeYemeniLocal9("٧١٧١٨٣٨٢٤"))
        assertEquals("717183824", PhoneNormalizer.normalizeYemeniLocal9("+967 ٧١٧ ١٨٣ ٨٢٤"))
        assertEquals("717183824", PhoneNormalizer.normalizeYemeniLocal9("967717183824"))
        assertEquals("+967717183824", PhoneNormalizer.toE164Yemen("۷۱۷۱۸۳۸۲۴"))
        assertNull(PhoneNormalizer.normalizeYemeniLocal9("12345"))
    }

    @Test
    fun verifiesDeveloperPhoneAcrossSupportedFormats() {
        assertTrue(PhoneNormalizer.isDeveloperNumber("717183824"))
        assertTrue(PhoneNormalizer.isDeveloperNumber("967717183824"))
        assertTrue(PhoneNormalizer.isDeveloperNumber("+967717183824"))
        assertTrue(PhoneNormalizer.isDeveloperNumber("+967 ٧١٧-١٨٣-٨٢٤"))
        assertFalse(PhoneNormalizer.isDeveloperNumber("777000111"))
        assertFalse(PhoneNormalizer.isDeveloperNumber(null))
    }

    @Test
    fun extractsCodePatternAndHashesUppercaseTrimmed() {
        val extracted = PremiumVerifier.extractCodes("رمز التفعيل الخاص بك هو vdx-0000-abcd شكراً")
        assertEquals(listOf("VDX-0000-ABCD"), extracted)
        assertEquals(
            PremiumVerifier.sha256Hex("  vdx-0000-abcd "),
            PremiumVerifier.sha256Hex("VDX-0000-ABCD")
        )
        assertEquals(10, GeneratedHashes.ALLOWED_SHA256.size)
    }

    @Test
    fun rejectsSmsFromUnknownSender() {
        val res = PremiumVerifier.verifyIncomingSms("777123456", "VDX-0000-ABCD")
        assertFalse(res.isValid)
    }
}
