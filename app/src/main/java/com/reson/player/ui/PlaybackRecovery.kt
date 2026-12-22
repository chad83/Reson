package com.reson.player.ui

import com.reson.player.data.library.DownloadedTrack
import com.reson.player.domain.TrackIdentity

// The queue is already in playback order, including shuffle.
internal fun nextDownloadedQueueItem(
    queue: List<QueueItem>,
    currentId: String,
    copies: List<DownloadedTrack>,
    repeatAll: Boolean,
): QueueItem? {
    val current = queue.indexOfFirst { it.id == currentId }
    if (current < 0 || copies.isEmpty()) return null

    val playable = buildSet {
        for (copy in copies) {
            add(TrackIdentity(copy.originalUri, copy.source))
            add(TrackIdentity(copy.track.uri, copy.source))
        }
    }
    val hasCopy: (QueueItem) -> Boolean = { TrackIdentity(it.track.uri, it.track.source) in playable }
    return queue.subList(current + 1, queue.size).firstOrNull(hasCopy)
        ?: if (repeatAll) queue.subList(0, current).firstOrNull(hasCopy) else null
}
