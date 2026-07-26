package com.errorxff.instaopener

import android.content.Context

object SessionStore {

    private const val PREFS = "insta_opener_sessions"

    fun loadSlot(context: Context, slot: Int): SessionAccount {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val label = prefs.getString("label_$slot", "") ?: ""
        val sessionId = prefs.getString("session_$slot", "") ?: ""
        return SessionAccount(
            label.ifBlank { "Account ${slot + 1}" },
            sessionId
        )
    }

    fun saveSlot(context: Context, slot: Int, account: SessionAccount) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("label_$slot", account.label)
            .putString("session_$slot", account.sessionId)
            .apply()
    }
}
