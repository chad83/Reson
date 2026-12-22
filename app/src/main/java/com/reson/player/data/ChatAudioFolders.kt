package com.reson.player.data

private val chatAudioFolders = listOf(
    "Android/media/com.whatsapp/",
    "Android/media/com.whatsapp.w4b/",
    "Android/media/org.telegram.messenger/",
    "Android/media/org.telegram.messenger.web/",
    "Android/media/com.Slack/",
    "Android/media/com.facebook.orca/",
    "Android/media/com.instagram.android/",
    "WhatsApp/Media/",
    "WhatsApp Business/Media/",
    "Telegram/",
    "Download/Telegram/",
)

internal fun isChatAudioFolder(relativePath: String?): Boolean {
    val folder = relativePath?.trim('/') ?: return false
    val path = "$folder/"
    return chatAudioFolders.any { path.startsWith(it, ignoreCase = true) }
}
