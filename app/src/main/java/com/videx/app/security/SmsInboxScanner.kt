package com.videx.app.security

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Telephony
import androidx.core.content.ContextCompat

/**
 * Fallback recovery scanner that checks previously received SMS messages from the
 * developer reference number (717183824) when READ_SMS is granted, restoring Premium
 * automatically after reinstall.
 */
object SmsInboxScanner {
    fun hasReadSmsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasReceiveSmsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECEIVE_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun findLatestValidDeveloperCodeHash(context: Context): String? {
        if (!hasReadSmsPermission(context)) return null
        val projection = arrayOf(
            Telephony.Sms.Inbox.ADDRESS,
            Telephony.Sms.Inbox.BODY,
            Telephony.Sms.Inbox.DATE
        )
        return runCatching {
            context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                projection,
                null,
                null,
                "${Telephony.Sms.Inbox.DATE} DESC"
            )?.use { cursor ->
                val addressIdx = cursor.getColumnIndex(Telephony.Sms.Inbox.ADDRESS)
                val bodyIdx = cursor.getColumnIndex(Telephony.Sms.Inbox.BODY)
                var checked = 0
                while (cursor.moveToNext() && checked < 250) {
                    checked++
                    val sender = if (addressIdx >= 0) cursor.getString(addressIdx) else null
                    val body = if (bodyIdx >= 0) cursor.getString(bodyIdx) else null
                    val result = PremiumVerifier.verifyIncomingSms(sender, body)
                    if (result.isValid && result.codeSha256 != null) {
                        return@use result.codeSha256
                    }
                }
                null
            }
        }.getOrNull()
    }
}
