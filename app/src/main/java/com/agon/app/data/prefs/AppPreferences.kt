package com.agon.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appDataStore by preferencesDataStore("agon_prefs")

class AppPreferences(private val context: Context) {
    private val disclaimerKey = booleanPreferencesKey("disclaimer_accepted")

    val disclaimerAccepted: Flow<Boolean> = context.appDataStore.data.map { p: Preferences ->
        p[disclaimerKey] ?: false
    }

    suspend fun setDisclaimerAccepted(accepted: Boolean) {
        context.appDataStore.edit { it[disclaimerKey] = accepted }
    }
}
