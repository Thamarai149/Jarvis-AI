package io.livekit.android.example.voiceassistant.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.livekit.android.example.voiceassistant.utils.ApiKeyStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("jarvis_prefs", 0)

    private val _apiKey = MutableStateFlow(ApiKeyStore.getApiKey(application) ?: "")
    val apiKey: StateFlow<String> = _apiKey

    private val _alwaysListen = MutableStateFlow(prefs.getBoolean("always_listen", false))
    val alwaysListen: StateFlow<Boolean> = _alwaysListen

    private val _wakeWord = MutableStateFlow(prefs.getBoolean("wake_word", true))
    val wakeWord: StateFlow<Boolean> = _wakeWord

    fun setApiKey(key: String) {
        viewModelScope.launch {
            ApiKeyStore.setApiKey(getApplication(), key)
            _apiKey.value = key
        }
    }

    fun setAlwaysListen(enabled: Boolean) {
        prefs.edit().putBoolean("always_listen", enabled).apply()
        _alwaysListen.value = enabled
    }

    fun setWakeWord(enabled: Boolean) {
        prefs.edit().putBoolean("wake_word", enabled).apply()
        _wakeWord.value = enabled
    }
}
