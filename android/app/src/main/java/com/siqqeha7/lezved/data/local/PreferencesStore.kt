package com.siqqeha7.lezved.data.local

import android.content.Context
import android.content.SharedPreferences

class PreferencesStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = prefs.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun readBoolean(key: String, fallback: Boolean): Boolean = prefs.getBoolean(key, fallback)

    fun writeBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    companion object {
        private const val STORE_NAME = "jester_jewels_store"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_BEST_CHAIN = "best_chain"
        const val KEY_LANTERNS_LIT = "total_lanterns_lit"
        const val KEY_UNLOCKED_ROOMS = "unlocked_rooms"
        const val KEY_TEMPO_ASSIST = "tempo_assist"
        const val KEY_BEAT_RING = "beat_ring"
    }
}
