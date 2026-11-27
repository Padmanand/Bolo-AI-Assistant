package com.scaler.hackos.bolo.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.scaler.hackos.bolo.data.local.BoloDao
import com.scaler.hackos.bolo.data.local.BoloDatabaseHelper
import com.scaler.hackos.bolo.data.model.Language
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BoloRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("bolo_prefs", Context.MODE_PRIVATE)
    private val dbHelper = BoloDatabaseHelper(context)
    val dao = BoloDao(dbHelper)

    private val _currentLanguage = MutableStateFlow(getSavedLanguage())
    val currentLanguage: StateFlow<Language> = _currentLanguage.asStateFlow()

    private val _isLiveAiEnabled = MutableStateFlow(getSavedLiveAi())
    val isLiveAiEnabled: StateFlow<Boolean> = _isLiveAiEnabled.asStateFlow()

    private val _geminiApiKey = MutableStateFlow(getSavedApiKey())
    val geminiApiKey: StateFlow<String> = _geminiApiKey.asStateFlow()

    private fun getSavedLanguage(): Language {
        val code = prefs.getString("selected_language", Language.HINDI.code) ?: Language.HINDI.code
        return Language.fromCode(code)
    }

    fun setLanguage(language: Language) {
        prefs.edit().putString("selected_language", language.code).apply()
        _currentLanguage.value = language
    }

    private fun getSavedLiveAi(): Boolean {
        return prefs.getBoolean("is_live_ai", false) // Defaults to Demo Mode for instant offline reliability
    }

    fun setLiveAi(enabled: Boolean) {
        prefs.edit().putBoolean("is_live_ai", enabled).apply()
        _isLiveAiEnabled.value = enabled
    }

    private fun getSavedApiKey(): String {
        return prefs.getString("gemini_api_key", "") ?: ""
    }

    fun setApiKey(key: String) {
        prefs.edit().putString("gemini_api_key", key).apply()
        _geminiApiKey.value = key
    }
}
