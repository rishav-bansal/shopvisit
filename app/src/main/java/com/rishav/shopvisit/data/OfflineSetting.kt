package com.rishav.shopvisit.data

import android.content.Context
import com.rishav.shopvisit.domain.repository.OfflineMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.core.content.edit

class OfflineSetting(context: Context) : OfflineMode {
    private val preferences = context.applicationContext.getSharedPreferences("visit_settings", Context.MODE_PRIVATE)
    private val mutableOffline = MutableStateFlow(preferences.getBoolean(KEY_OFFLINE, false))
    override val isOffline: StateFlow<Boolean> = mutableOffline

    override fun setOffline(value: Boolean) {
        preferences.edit { putBoolean(KEY_OFFLINE, value) }
        mutableOffline.value = value
    }

    private companion object {
        const val KEY_OFFLINE = "simulate_offline"
    }
}
