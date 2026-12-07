package com.example.storagelab

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.SharedPreferencesMigration

val Context.dataStore by preferencesDataStore(
    name = "settings",
    produceMigrations = { context ->
        listOf(
            SharedPreferencesMigration(context, "app_prefs")
        )
    }
)

object Keys {
    val NAME = stringPreferencesKey("name")
    val AGE = intPreferencesKey("age")
    val DARK = booleanPreferencesKey("dark")
}
