package com.cuevas.favoritemoviesapp.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences",
    produceMigrations = { context ->
        // Lab 7: Migración explícita de SharedPreferences tradicionales a DataStore Preferences
        listOf(SharedPreferencesMigration(context, "preferencias_usuario_legacy"))
    }
)

class PreferenciasDataStore private constructor(private val context: Context) {

    private object Keys {
        val MODO_OSCURO = booleanPreferencesKey("modo_oscuro_activo")
    }

    val modoOscuroFlow: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[Keys.MODO_OSCURO] ?: false
        }

    suspend fun guardarModoOscuro(activo: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[Keys.MODO_OSCURO] = activo
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: PreferenciasDataStore? = null

        fun getInstance(context: Context): PreferenciasDataStore {
            return INSTANCE ?: synchronized(this) {
                val instance = PreferenciasDataStore(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
