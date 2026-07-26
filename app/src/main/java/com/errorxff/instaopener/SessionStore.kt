package com.errorxff.instaopener

import android.content.Context

object SessionStore {

    private const val PREFS = "insta_opener_sessions"
    private const val KEY_SESSION_ID = "session_id"

    fun load(context: Context): String {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_SESSION_ID, "") ?: ""
    }

    fun save(context: Context, sessionId: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SESSION_ID, sessionId)
            .apply()
    }
}
