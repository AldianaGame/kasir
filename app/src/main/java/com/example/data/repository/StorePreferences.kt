package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.StoreProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StorePreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("store_settings", Context.MODE_PRIVATE)

    private val _storeProfile = MutableStateFlow(loadProfile())
    val storeProfile: StateFlow<StoreProfile> = _storeProfile.asStateFlow()

    private fun loadProfile(): StoreProfile {
        return StoreProfile(
            name = prefs.getString(KEY_NAME, "Toko Berkah POS") ?: "Toko Berkah POS",
            tagline = prefs.getString(KEY_TAGLINE, "Solusi Kasir & Pembukuan") ?: "Solusi Kasir & Pembukuan",
            address = prefs.getString(KEY_ADDRESS, "Jl. Sudirman No. 88") ?: "Jl. Sudirman No. 88",
            phone = prefs.getString(KEY_PHONE, "0812-3456-7890") ?: "0812-3456-7890",
            footerMessage = prefs.getString(KEY_FOOTER, "Terima Kasih Telah Berbelanja!") ?: "Terima Kasih Telah Berbelanja!"
        )
    }

    fun updateProfile(profile: StoreProfile) {
        prefs.edit()
            .putString(KEY_NAME, profile.name.trim().ifBlank { "Toko Berkah POS" })
            .putString(KEY_TAGLINE, profile.tagline.trim())
            .putString(KEY_ADDRESS, profile.address.trim())
            .putString(KEY_PHONE, profile.phone.trim())
            .putString(KEY_FOOTER, profile.footerMessage.trim().ifBlank { "Terima Kasih Telah Berbelanja!" })
            .apply()

        _storeProfile.value = loadProfile()
    }

    companion object {
        private const val KEY_NAME = "store_name"
        private const val KEY_TAGLINE = "store_tagline"
        private const val KEY_ADDRESS = "store_address"
        private const val KEY_PHONE = "store_phone"
        private const val KEY_FOOTER = "store_footer"

        @Volatile
        private var INSTANCE: StorePreferences? = null

        fun getInstance(context: Context): StorePreferences {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: StorePreferences(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
