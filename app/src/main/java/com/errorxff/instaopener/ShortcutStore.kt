package com.errorxff.instaopener

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Handles saving / loading the user's custom Name+URL shortcuts.
 * Stored as a JSON array inside SharedPreferences so it survives app restarts.
 */
object ShortcutStore {

    private const val PREFS = "insta_opener_prefs"
    private const val KEY_SHORTCUTS = "shortcuts_json"

    private val defaultShortcuts = listOf(
        ShortcutModel("Home", "https://www.instagram.com/"),
        ShortcutModel("Explore", "https://www.instagram.com/explore/"),
        ShortcutModel("Reels", "https://www.instagram.com/reels/"),
        ShortcutModel("Direct", "https://www.instagram.com/direct/inbox/")
    )

    fun load(context: Context): MutableList<ShortcutModel> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_SHORTCUTS, null) ?: return defaultShortcuts.toMutableList()

        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<ShortcutModel>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(ShortcutModel(obj.getString("name"), obj.getString("url")))
            }
            if (list.isEmpty()) defaultShortcuts.toMutableList() else list
        } catch (e: Exception) {
            defaultShortcuts.toMutableList()
        }
    }

    fun save(context: Context, shortcuts: List<ShortcutModel>) {
        val arr = JSONArray()
        shortcuts.forEach {
            val obj = JSONObject()
            obj.put("name", it.name)
            obj.put("url", it.url)
            arr.put(obj)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SHORTCUTS, arr.toString())
            .apply()
    }
}
