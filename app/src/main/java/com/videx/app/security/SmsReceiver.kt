package com.videx.app.security

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.videx.app.VidexApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Listens for incoming SMS messages across Android 12/13/14/15/16.
 * Automatically activates Premium when a message arrives from the developer number
 * (last 9 digits == 717183824) containing a valid VDX-XXXX-XXXX code whose SHA-256
 * digest matches GeneratedHashes.ALLOWED_SHA256.
 */
class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return

        // Group multipart SMS bodies by sender address
        val groupedBySender = linkedMapOf<String, StringBuilder>()
        for (sms in messages) {
            val sender = sms.displayOriginatingAddress ?: sms.originatingAddress ?: continue
            val body = sms.displayMessageBody ?: sms.messageBody ?: continue
            groupedBySender.getOrPut(sender) { StringBuilder() }.append(body)
        }

        var matchedHash: String? = null
        for ((sender, bodyBuilder) in groupedBySender) {
            val verification = PremiumVerifier.verifyIncomingSms(sender, bodyBuilder.toString())
            if (verification.isValid && verification.codeSha256 != null) {
                matchedHash = verification.codeSha256
                break
            }
        }

        val validHash = matchedHash ?: return
        val pendingResult = goAsync()
        val app = context.applicationContext as? VidexApplication
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                app?.container?.accountRepository?.activatePremiumByCodeHash(validHash)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
