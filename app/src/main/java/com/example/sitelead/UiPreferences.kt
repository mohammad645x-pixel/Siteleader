package com.example.sitelead

import android.content.Context

/**
 * Stores presentation preferences separately from Room project data.
 * Changing language or appearance must never mutate site, task, attendance,
 * worker-assignment, or migration state.
 */
internal class UiPreferences(context: Context) {
    private val store = context.getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE)

    var arabic: Boolean
        get() = store.getBoolean(KEY_ARABIC, false)
        set(value) {
            store.edit().putBoolean(KEY_ARABIC, value).apply()
        }

    var darkTheme: Boolean
        get() = store.getBoolean(KEY_DARK_THEME, false)
        set(value) {
            store.edit().putBoolean(KEY_DARK_THEME, value).apply()
        }

    private companion object {
        const val PREFERENCES_FILE = "sitelead_ui_preferences"
        const val KEY_ARABIC = "language_arabic"
        const val KEY_DARK_THEME = "dark_theme"
    }
}
