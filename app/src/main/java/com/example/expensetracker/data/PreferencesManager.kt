package com.example.expensetracker.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.spendWiseDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "spendwise_prefs"
)

data class SessionPreferences(
    val hasCompletedOnboarding: Boolean = false,
    val isLoggedIn: Boolean = false,
    val rememberMe: Boolean = true,
    val activeUserEmail: String = "",
    val isDarkTheme: Boolean = true,
    val currencyCode: String = "USD",
    val notificationsEnabled: Boolean = true
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
        val ACTIVE_USER_EMAIL = stringPreferencesKey("active_user_email")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    }

    val sessionFlow: Flow<SessionPreferences> = context.spendWiseDataStore.data.map { prefs ->
        SessionPreferences(
            hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false,
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            rememberMe = prefs[Keys.REMEMBER_ME] ?: true,
            activeUserEmail = prefs[Keys.ACTIVE_USER_EMAIL] ?: "",
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            currencyCode = prefs[Keys.CURRENCY_CODE] ?: "USD",
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true
        )
    }

    suspend fun getSessionSnapshot(): SessionPreferences = sessionFlow.first()

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.spendWiseDataStore.edit { it[Keys.HAS_COMPLETED_ONBOARDING] = completed }
    }

    suspend fun saveLoginSession(email: String, rememberMe: Boolean) {
        context.spendWiseDataStore.edit {
            it[Keys.IS_LOGGED_IN] = true
            it[Keys.REMEMBER_ME] = rememberMe
            it[Keys.ACTIVE_USER_EMAIL] = email
        }
    }

    suspend fun clearSession() {
        context.spendWiseDataStore.edit {
            it[Keys.IS_LOGGED_IN] = false
            it[Keys.REMEMBER_ME] = false
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.spendWiseDataStore.edit { it[Keys.IS_DARK_THEME] = isDark }
    }

    suspend fun setCurrencyCode(code: String) {
        context.spendWiseDataStore.edit { it[Keys.CURRENCY_CODE] = code }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.spendWiseDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun updateActiveEmail(email: String) {
        context.spendWiseDataStore.edit { it[Keys.ACTIVE_USER_EMAIL] = email }
    }
}
