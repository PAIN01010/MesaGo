package com.example.mesago.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.mesago.data.model.AppPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.appPreferences by preferencesDataStore(name = "mesago_preferences")

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext context: Context
) {
    private val store = context.appPreferences
    private val darkMode = booleanPreferencesKey("dark_mode")
    private val keepSession = booleanPreferencesKey("keep_session")
    private val notifications = booleanPreferencesKey("notifications")
    private val demoEmail = stringPreferencesKey("demo_session_email")

    private val data = store.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    val preferences = data.map { stored ->
        AppPreferences(
            modoOscuro = stored[darkMode] ?: false,
            mantenerSesion = stored[keepSession] ?: true,
            notificaciones = stored[notifications] ?: true
        )
    }

    fun readNoticeThrough(userId: Int) = data.map { it[noticeReadKey(userId)] ?: 0L }

    suspend fun markNoticesRead(userId: Int, noticeId: Long) {
        val key = noticeReadKey(userId)
        store.edit { it[key] = maxOf(it[key] ?: 0L, noticeId) }
    }

    private fun noticeReadKey(userId: Int) = longPreferencesKey("notice_read_through_" + userId)

    suspend fun setDarkMode(enabled: Boolean) {
        store.edit { it[darkMode] = enabled }
    }

    suspend fun setNotifications(enabled: Boolean) {
        store.edit { it[notifications] = enabled }
    }

    suspend fun setKeepSession(enabled: Boolean, email: String?) {
        store.edit {
            it[keepSession] = enabled
            if (enabled && email != null) it[demoEmail] = email else it.remove(demoEmail)
        }
    }

    suspend fun saveSession(email: String?) {
        store.edit {
            if (email != null && it[keepSession] != false) {
                it[demoEmail] = email
            } else {
                it.remove(demoEmail)
            }
        }
    }

    suspend fun rememberedEmail(): String? {
        val stored = data.first()
        return stored[demoEmail]?.takeIf { stored[keepSession] != false }
    }
}
