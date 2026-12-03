package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "hunarghar_prefs")

class UserPreferencesRepository(private val context: Context) {
  private object Keys {
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val LANGUAGE = stringPreferencesKey("app_language")
    val REMEMBER_ME = booleanPreferencesKey("remember_me")
    val PREFERRED_ROLE = stringPreferencesKey("preferred_role")
  }

  val onboardingCompleted: Flow<Boolean> =
    context.dataStore.data.map { prefs -> prefs[Keys.ONBOARDING_COMPLETED] ?: false }

  val language: Flow<AppLanguage> =
    context.dataStore.data.map { prefs -> AppLanguage.fromCode(prefs[Keys.LANGUAGE]) }

  val rememberMe: Flow<Boolean> =
    context.dataStore.data.map { prefs -> prefs[Keys.REMEMBER_ME] ?: true }

  val preferredRole: Flow<String> =
    context.dataStore.data.map { prefs -> prefs[Keys.PREFERRED_ROLE] ?: "customer" }

  suspend fun setOnboardingCompleted(completed: Boolean) {
    context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
  }

  suspend fun setLanguage(lang: AppLanguage) {
    context.dataStore.edit { it[Keys.LANGUAGE] = lang.code }
  }

  suspend fun setRememberMe(remember: Boolean) {
    context.dataStore.edit { it[Keys.REMEMBER_ME] = remember }
  }

  suspend fun setPreferredRole(role: String) {
    context.dataStore.edit { it[Keys.PREFERRED_ROLE] = role }
  }
}
