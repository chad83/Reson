package com.reson.player.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class LibrarySettings(context: Context) {
    private val preferences = context.getSharedPreferences("library_settings", Context.MODE_PRIVATE)
    private val chatAudio = MutableStateFlow(preferences.getBoolean("include_chat_audio", false))
    val includeChatAudio = chatAudio.asStateFlow()

    fun setIncludeChatAudio(enabled: Boolean) {
        preferences.edit { putBoolean("include_chat_audio", enabled) }
        chatAudio.value = enabled
    }
}
