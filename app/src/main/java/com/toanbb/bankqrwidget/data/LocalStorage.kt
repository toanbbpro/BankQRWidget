package com.toanbb.bankqrwidget.data

import android.content.Context

interface LocalStorage {
    fun readSnapshot(): String?
    fun writeSnapshot(json: String)
}

class SharedPreferencesLocalStorage(context: Context) : LocalStorage {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun readSnapshot(): String? = prefs.getString(KEY_SNAPSHOT, null)

    override fun writeSnapshot(json: String) {
        prefs.edit().putString(KEY_SNAPSHOT, json).apply()
    }

    companion object {
        private const val PREFS_NAME = "bank_qr_widget_prefs"
        private const val KEY_SNAPSHOT = "app_data_snapshot_v1"
    }
}
