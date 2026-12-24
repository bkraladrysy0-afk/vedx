package com.videx.app.data.repository

import android.content.Context
import com.videx.app.data.local.AccountPreferences
import com.videx.app.data.model.AccountState
import com.videx.app.data.remote.PremiumSyncRequest
import com.videx.app.data.remote.VidexApiClient
import com.videx.app.security.PremiumVerifier
import com.videx.app.security.SmsInboxScanner
import com.videx.app.util.PhoneNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

sealed interface PhoneSaveResult {
    data class Success(val phoneE164: String) : PhoneSaveResult
    data object InvalidPhone : PhoneSaveResult
}

sealed interface SmsScanResult {
    data object Activated : SmsScanResult
    data object AlreadyPremium : SmsScanResult
    data object NotFound : SmsScanResult
    data object PermissionMissing : SmsScanResult
}

class AccountRepository(
    private val context: Context,
    private val preferences: AccountPreferences
) {
    val accountState: StateFlow<AccountState> = preferences.state

    suspend fun savePhoneNumber(rawInput: String): PhoneSaveResult {
        val local9 = PhoneNormalizer.normalizeYemeniLocal9(rawInput)
            ?: return PhoneSaveResult.InvalidPhone
        val e164 = "+967$local9"
        preferences.savePhone(local9 = local9, e164 = e164)
        syncPremiumFromCloudIfPossible()
        return PhoneSaveResult.Success(e164)
    }

    suspend fun activatePremiumByCodeHash(codeSha256: String): Boolean {
        if (!PremiumVerifier.isHashAllowed(codeSha256)) return false
        val current = accountState.value
        val activatedAt = if (current.activatedAtMillis > 0L) current.activatedAtMillis
        else System.currentTimeMillis()

        // If backend is configured, verify single-phone ownership before activating
        val api = VidexApiClient.service
        if (api != null && current.phoneE164.isNotBlank()) {
            val remoteAllowed = withContext(Dispatchers.IO) {
                runCatching {
                    val response = api.syncPremium(
                        PremiumSyncRequest(
                            phoneE164 = current.phoneE164,
                            codeSha256 = codeSha256,
                            isPremium = true,
                            activatedAtMillis = activatedAt
                        )
                    )
                    val body = response.body()
                    if (response.isSuccessful && body != null) {
                        if (body.alreadyBoundToOtherPhone) {
                            preferences.updateSyncStatus("الرمز مستخدم مسبقاً على رقم آخر")
                            false
                        } else {
                            preferences.updateSyncStatus("تمت المزامنة السحابية بنجاح")
                            true
                        }
                    } else {
                        preferences.updateSyncStatus("محفوظ محلياً (بانتظار المزامنة)")
                        true
                    }
                }.getOrElse {
                    preferences.updateSyncStatus("محفوظ محلياً (النسخ الاحتياطي نشط)")
                    true
                }
            }
            if (!remoteAllowed) return false
        } else {
            preferences.updateSyncStatus("محفوظ محلياً + النسخ الاحتياطي التلقائي")
        }

        preferences.activatePremium(codeSha256 = codeSha256, activatedAtMillis = activatedAt)
        return true
    }

    suspend fun syncPremiumFromCloudIfPossible() {
        val current = accountState.value
        val api = VidexApiClient.service ?: return
        if (current.phoneE164.isBlank()) return

        withContext(Dispatchers.IO) {
            runCatching {
                val response = api.checkPremiumStatus(current.phoneE164)
                val body = response.body()
                if (response.isSuccessful && body != null && body.isPremium && body.codeSha256.isNotBlank()) {
                    if (PremiumVerifier.isHashAllowed(body.codeSha256)) {
                        preferences.activatePremium(
                            codeSha256 = body.codeSha256,
                            activatedAtMillis = if (body.activatedAtMillis > 0L) body.activatedAtMillis
                            else System.currentTimeMillis()
                        )
                        preferences.updateSyncStatus("تم استعادة البريميوم من السحابة")
                    }
                }
            }
        }
    }

    suspend fun scanInboxForDeveloperActivation(force: Boolean = false): SmsScanResult {
        val current = accountState.value
        if (current.isPremium) return SmsScanResult.AlreadyPremium
        if (!force && current.smsScanAttempted) return SmsScanResult.NotFound
        if (!SmsInboxScanner.hasReadSmsPermission(context)) return SmsScanResult.PermissionMissing

        preferences.markSmsScanAttempted()
        val matchedHash = withContext(Dispatchers.IO) {
            SmsInboxScanner.findLatestValidDeveloperCodeHash(context)
        } ?: return SmsScanResult.NotFound

        return if (activatePremiumByCodeHash(matchedHash)) {
            SmsScanResult.Activated
        } else {
            SmsScanResult.NotFound
        }
    }

    fun logoutPhone() {
        preferences.logoutPhoneOnly()
    }
}
