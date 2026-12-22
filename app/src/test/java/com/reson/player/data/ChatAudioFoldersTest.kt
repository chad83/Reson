package com.reson.player.data

import com.reson.player.data.library.SavedTrackResolver
import com.reson.player.domain.Track
import com.reson.player.domain.visibleInLibrary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatAudioFoldersTest {
    @Test
    fun matchesMessagingAppMediaFoldersAndTheirSubfolders() {
        val folders = listOf(
            "Android/media/com.whatsapp/WhatsApp/Media/WhatsApp Voice Notes/202648/",
            "Android/media/com.whatsapp.w4b/WhatsApp Business/Media/WhatsApp Business Audio/",
            "Android/media/org.telegram.messenger/Telegram/Telegram Audio/",
            "Android/media/org.telegram.messenger.web/Telegram/",
            "Android/media/com.Slack/",
            "android/MEDIA/com.facebook.orca/Messenger",
            "Android/media/com.instagram.android/",
            "WhatsApp/Media/WhatsApp Voice Notes/",
            "WhatsApp Business/Media/WhatsApp Business Voice Notes/",
            "Telegram/Telegram Audio/",
            "Download/Telegram/",
        )
        for (folder in folders) {
            assertTrue(folder, isChatAudioFolder(folder))
        }
    }

    @Test
    fun preservesOrdinaryFoldersAndSimilarNames() {
        val folders = listOf(
            null,
            "",
            "Music/Telegram/",
            "Recordings/",
            "Download/",
            "Download/Telegram Archives/",
            "Android/media/com.whatsapp.backup/",
            "Android/media/com.instagram.androidmusic/",
            "WhatsApp/Media Backup/",
            "Telegram Archive/",
        )
        for (folder in folders) {
            assertFalse(folder, isChatAudioFolder(folder))
        }
    }

    @Test
    fun hiddenTracksKeepTheirIndexMetadataAndRemainResolvableInSavedCollections() {
        val chat = Track("content://media/audio/1", "Voice note", null, null, 1000,
            artworkRevision = "art", addedAt = 1234L, chatAudio = true)
        val song = Track("content://media/audio/2", "Song", null, null, 1000)
        val indexed = listOf(chat, song)
        val saved = chat.copy(artworkRevision = null, addedAt = 0, chatAudio = false)

        assertEquals(listOf(song), indexed.visibleInLibrary(includeChatAudio = false))
        assertEquals(chat, SavedTrackResolver(indexed, emptyMap()).resolve(saved))
        assertEquals(indexed, indexed.visibleInLibrary(includeChatAudio = true))
    }
}
