package com.example.constraintlayout

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extensão DataStore
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_preferences")

class AppPreferences(private val context: Context) {
    companion object {
        private val CONTA_KEY = floatPreferencesKey("conta_value")
        private val PESSOAS_KEY = intPreferencesKey("pessoas_value")
        private val RESULTADO_KEY = floatPreferencesKey("resultado_value") // Nova chave para o resultado
    }

    val contaValue: Flow<Float> = context.dataStore.data
        .map { preferences ->
            preferences[CONTA_KEY] ?: 0f
        }

    val pessoasValue: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[PESSOAS_KEY] ?: 0
        }

    val resultadoValue: Flow<Float> = context.dataStore.data
        .map { preferences ->
            preferences[RESULTADO_KEY] ?: 0f // Nova Flow para o resultado
        }

    suspend fun saveValues(conta: Float, pessoas: Int, resultado: Float) {
        context.dataStore.edit { preferences ->
            preferences[CONTA_KEY] = conta
            preferences[PESSOAS_KEY] = pessoas
            preferences[RESULTADO_KEY] = resultado // Salva o resultado
        }
    }
}
