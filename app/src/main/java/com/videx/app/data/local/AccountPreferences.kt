package com.videx.app.data.local

import android.content.Context
import android.content.SharedPreferences
import com.videx.app.data.model.AccountState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Stores account and premium entitlement state in a dedicated SharedPreferences file
 * explicitly included in backup_rules.xml and data_extraction_rules.xml for Auto Backup.
 */
class AccountPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(readState())
    val state: StateFlow<AccountState> = _state.asStateFlow()

    private fun readState(): AccountState {
        val phoneLocal9 = prefs.getString(KEY_PHONE_LOCAL9, "").orEmpty()
        val phoneE164 = prefs.getString(KEY_PHONE_E164, "").orEmpty()
        val isPremium = prefs.getBoolean(KEY_IS_PREMIUM, false)
        return AccountState(
            isLoggedIn = phoneLocal9.length == 9,
            phoneE164 = phoneE164,
            phoneLocal9 = phoneLocal9,
            isPremium = isPremium,
            activatedCodeHash = prefs.getString(KEY_CODE_HASH, "").orEmpty(),
            activatedAtMillis = prefs.getLong(KEY_ACTIVATED_AT, 0L),
            smsScanAttempted = prefs.getBoolean(KEY_SMS_SCAN_ATTEMPTED, false),
            lastSyncStatus = prefs.getString(KEY_LAST_SYNC_STATUS, "").orEmpty()
        )
    }

    fun savePhone(local9: String, e164: String) {
        prefs.edit()
            .putString(KEY_PHONE_LOCAL9, local9)
            .putString(KEY_PHONE_E164, e164)
            .apply()
        _state.value = readState()
    }

    fun activatePremium(codeSha256: String, activatedAtMillis: Long = System.currentTimeMillis()) {
        prefs.edit()
            .putBoolean(KEY_IS_PREMIUM, true)
            .putString(KEY_CODE_HASH, codeSha256)
            .putLong(KEY_ACTIVATED_AT, activatedAtMillis)
            .apply()
        _state.value = readState()
    }

    fun markSmsScanAttempted() {
        prefs.edit().putBoolean(KEY_SMS_SCAN_ATTEMPTED, true).apply()
        _state.value = readState()
    }

    fun updateSyncStatus(status: String) {
        prefs.edit().putString(KEY_LAST_SYNC_STATUS, status).apply()
        _state.value = readState()
    }

    fun logoutPhoneOnly() {
        prefs.edit()
            .remove(KEY_PHONE_LOCAL9)
            .remove(KEY_PHONE_E164)
            .apply()
        _state.value = readState()
    }

    companion object {
        const val PREFS_NAME = "videx_account_prefs"
        private const val KEY_PHONE_LOCAL9 = "phone_local9"
        private const val KEY_PHONE_E164 = "phone_e164"
        private const val KEY_IS_PREMIUM = "is_premium"
        private const val KEY_CODE_HASH = "activated_code_hash"
        private const val KEY_ACTIVATED_AT = "activated_at_ms"
        private const val KEY_SMS_SCAN_ATTEMPTED = "sms_scan_attempted"
        private const val KEY_LAST_SYNC_STATUS = "last_sync_status"
    }
}
