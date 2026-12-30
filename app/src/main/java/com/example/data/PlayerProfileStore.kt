package com.example.data

import android.content.Context

/**
 * Persists the player's chosen display name entered during the "CHOOSE YOUR NAME"
 * onboarding step so it appears on the access-key gate, welcome splash, and homepage.
 */
object PlayerProfileStore {
    private const val PREFS_NAME = "predictor_player_profile"
    private const val KEY_PLAYER_NAME = "player_display_name"

    fun getSavedName(context: Context): String? {
        val raw = context
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PLAYER_NAME, null)
            ?.trim()
        return raw?.takeIf { it.isNotEmpty() }
    }

    fun saveName(context: Context, name: String) {
        val cleaned = name.trim()
        if (cleaned.isNotEmpty()) {
            context
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_PLAYER_NAME, cleaned)
                .apply()
        }
    }
}
