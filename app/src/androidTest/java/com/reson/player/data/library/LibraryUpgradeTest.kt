package com.reson.player.data.library

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.UUID
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryUpgradeTest {
    @Test
    fun upgradePreservesCollectionsNasFoldersAndOfflineCopies() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val databaseName = "library-upgrade-${UUID.randomUUID()}.db"
        val downloads = File(context.cacheDir, databaseName)
        val audio = byteArrayOf(1, 2, 3, 4)
        val fileName = "${"a".repeat(64)}_${"b".repeat(64)}.audio"
        val profile = "393c11d1-ecb7-415d-8fe1-7f6c965b31f5"
        val source = "$profile:legacy-source"
        val folder = "reson-nas://$profile/music/Albums"
        val secondFolder = "reson-nas://$profile/music/Singles"
        val track = "$folder/First.flac"
        val secondTrack = "$secondFolder/Second.flac"

        try {
            assertTrue(downloads.mkdir())
            File(downloads, fileName).writeBytes(audio)
            context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null).use { legacy ->
                createVersion6Schema(legacy)
                legacy.execSQL("INSERT INTO player_playlists VALUES ('mix', 'Road mix'), ('favourites', 'Favourites')")
                legacy.execSQL("""
                    INSERT INTO player_playlist_tracks (playlistId, position, uri, source, title, durationMs)
                    VALUES ('mix', 1, ?, ?, 'Second', 2000), ('mix', 0, ?, ?, 'First', 1000),
                           ('favourites', 0, ?, ?, 'First', 1000)
                """.trimIndent(), arrayOf(secondTrack, source, track, source, track, source))
                legacy.execSQL("INSERT INTO library_nas_folders VALUES (?, ?, ?), (?, ?, ?)",
                    arrayOf(profile, source, folder, profile, source, secondFolder))
                legacy.execSQL("""
                    INSERT INTO library_tracks (staged, uri, source, revision, title, durationMs)
                    VALUES (0, ?, ?, 'revision', 'First', 1000), (1, ?, ?, 'revision', 'Unfinished', 1000)
                """.trimIndent(), arrayOf(track, source, track, source))
                legacy.execSQL("""
                    INSERT INTO offline_copies (id, fileName, sizeBytes, uri, source, revision, title, durationMs)
                    VALUES ('download', ?, ?, ?, ?, 'revision', 'First', 1000)
                """.trimIndent(), arrayOf<Any>(fileName, audio.size, track, source))
                legacy.execSQL("""
                    INSERT INTO offline_tasks (id, uri, source, title, folder, lastSynced)
                    VALUES ('individual', ?, ?, 'Second', 0, 0), ('sync', ?, ?, 'Albums', 1, 0)
                """.trimIndent(), arrayOf(secondTrack, source, folder, source))
                legacy.version = 6
            }

            val upgraded = openLibraryDatabase(context, databaseName)
            try {
                val collections = upgraded.collections()
                assertEquals("Road mix", collections.playlists().single { it.id == "mix" }.title)
                assertEquals(listOf(track, secondTrack), collections.entries("mix").map { it.track.uri })
                assertEquals(track, collections.entries("favourites").single().track.uri)
                assertEquals(setOf(folder, secondFolder), upgraded.index().nasFolders(profile).map { it.uri }.toSet())
                assertEquals("First", upgraded.index().tracks().single().track.title)

                val copy = checkNotNull(upgraded.offline().copyFor(track, source))
                assertTrue(copy.manualDownload)
                assertArrayEquals(audio, offlineFile(downloads, copy.fileName, copy.sizeBytes)?.readBytes())
                val tasks = upgraded.offline().tasks().associateBy { it.id }
                assertTrue(tasks.getValue("individual").manualDownload)
                assertFalse(tasks.getValue("sync").manualDownload)
            } finally {
                upgraded.close()
            }
        } finally {
            context.deleteDatabase(databaseName)
            downloads.deleteRecursively()
        }
    }

    @Test
    fun version7UpgradePreservesDeviceTrackAgeAndArtwork() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "library-upgrade-${UUID.randomUUID()}.db"
        val uri = "content://media/external/audio/media/17"
        try {
            context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null).use { legacy ->
                createVersion6Schema(legacy)
                legacy.execSQL("ALTER TABLE library_tracks ADD COLUMN addedAt INTEGER NOT NULL DEFAULT 0")
                legacy.execSQL("ALTER TABLE offline_copies ADD COLUMN addedAt INTEGER NOT NULL DEFAULT 0")
                legacy.execSQL("ALTER TABLE offline_copies ADD COLUMN manualDownload INTEGER NOT NULL DEFAULT 0")
                legacy.execSQL("ALTER TABLE offline_tasks ADD COLUMN manualDownload INTEGER NOT NULL DEFAULT 0")
                legacy.execSQL("INSERT INTO artwork VALUES ('art', X'0102')")
                legacy.execSQL("""
                    INSERT INTO library_tracks (staged, uri, source, revision, title, durationMs, addedAt, artworkHash)
                    VALUES (0, ?, 'device', 'revision', 'Voice note', 1000, 1234, 'art')
                """.trimIndent(), arrayOf(uri))
                legacy.version = 7
            }

            val upgraded = openLibraryDatabase(context, databaseName)
            try {
                val index = upgraded.index()
                val row = index.tracks().single()
                assertFalse(row.chatAudio)
                assertEquals(1234L, row.track.addedAt)
                assertArrayEquals(byteArrayOf(1, 2), index.artwork(uri, "revision"))
            } finally {
                upgraded.close()
            }
        } finally {
            context.deleteDatabase(databaseName)
        }
    }

    private fun createVersion6Schema(database: SQLiteDatabase) {
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        assets.open("library-v6.sql").bufferedReader().useLines { lines ->
            lines.filter(String::isNotBlank).forEach { database.execSQL(it) }
        }
    }
}
