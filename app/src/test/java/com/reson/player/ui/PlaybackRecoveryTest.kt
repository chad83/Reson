package com.reson.player.ui

import com.reson.player.data.library.DownloadedTrack
import com.reson.player.domain.Track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackRecoveryTest {
    @Test
    fun picksTheNextPresentCopyIfTheOfferedDownloadDisappears() {
        val current = item("failed")
        val stale = item("deleted", downloaded = true)
        val previous = item("previous")
        val next = item("next")
        val later = item("later")
        val queue = listOf(previous, current, stale, next, later)
        val copies = listOf(copy(later), copy(previous), copy(next))

        assertEquals(stale, nextDownloadedQueueItem(queue, current.id, copies + copy(stale), repeatAll = false))
        assertEquals(next, nextDownloadedQueueItem(queue, current.id, copies, repeatAll = false))
        assertNull(nextDownloadedQueueItem(queue, current.id, listOf(copy(previous)), repeatAll = false))
    }

    @Test
    fun distinguishesSourcesAndRecognizesDownloadOnlyEntries() {
        val current = item("failed")
        val wrongSource = item("track", source = "different-profile")
        val download = copy(item("track"))
        val local = QueueItem("download-only", download.track)

        assertEquals(local, nextDownloadedQueueItem(
            listOf(current, wrongSource, local), current.id, listOf(download), repeatAll = false,
        ))
    }

    @Test
    fun wrapsOnlyWhenRepeatingTheQueueAndNeverSelectsTheFailedOccurrence() {
        val previous = item("previous")
        val current = item("failed")
        val queue = listOf(previous, current)

        assertNull(nextDownloadedQueueItem(queue, current.id, listOf(copy(previous)), repeatAll = false))
        assertEquals(previous, nextDownloadedQueueItem(queue, current.id, listOf(copy(previous)), repeatAll = true))
        assertNull(nextDownloadedQueueItem(queue, current.id, listOf(copy(current)), repeatAll = true))
        assertNull(nextDownloadedQueueItem(queue, "unknown", listOf(copy(previous)), repeatAll = true))
    }

    private fun item(id: String, source: String = "profile", downloaded: Boolean = false): QueueItem =
        QueueItem(id, Track("reson-nas://nas/music/$id.flac", id, null, null, 0,
            source = source, downloaded = downloaded))

    private fun copy(item: QueueItem): DownloadedTrack =
        DownloadedTrack(item.id, item.track.uri, item.track.source,
            item.track.copy(uri = "reson-offline://${"a".repeat(64)}", downloaded = true), 1)
}
