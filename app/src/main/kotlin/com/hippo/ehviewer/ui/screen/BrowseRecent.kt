package com.hippo.ehviewer.ui.screen

import com.hippo.ehviewer.library.BrowseEntry
import com.hippo.ehviewer.library.BrowseEntryRemote

data class LocalBrowseRecentContext(
    val rootId: Long,
    val relativePath: String,
    val zipInnerRel: String?,
    val zipAsDir: Boolean,
)

fun <T> recentBrowseEntries(
    @Suppress("UNUSED_PARAMETER") entries: List<T>,
    @Suppress("UNUSED_PARAMETER") historyTimeByGid: Map<Long, Long>,
    @Suppress("UNUSED_PARAMETER") gidsOf: (T) -> List<Long>,
    @Suppress("UNUSED_PARAMETER") nameOf: (T) -> String,
): List<T> = emptyList()

fun localBrowseHistoryGids(
    @Suppress("UNUSED_PARAMETER") entry: BrowseEntry,
    @Suppress("UNUSED_PARAMETER") ctx: LocalBrowseRecentContext,
): List<Long> = emptyList()

fun remoteBrowseHistoryGids(
    @Suppress("UNUSED_PARAMETER") entry: BrowseEntryRemote,
    @Suppress("UNUSED_PARAMETER") sourceId: Long,
    @Suppress("UNUSED_PARAMETER") relativeDir: String,
    @Suppress("UNUSED_PARAMETER") smb: Boolean,
): List<Long> = emptyList()

@androidx.compose.runtime.Composable
fun rememberHistoryTimeByGid(): Map<Long, Long> = emptyMap()

fun remoteFolderVideoUsesMedia3(
    media3: Boolean = com.hippo.ehviewer.Settings.useMedia3Player.value,
    longPress: Boolean = false,
    skipUnsupported: Boolean = false,
): Boolean = (if (longPress) !media3 else media3) && !skipUnsupported

fun shouldSkipMedia3UnsupportedVideo(name: String): Boolean =
    com.hippo.ehviewer.Settings.media3SkipUnsupportedFormats.value &&
        com.hippo.ehviewer.library.isMedia3UnsupportedVideoFileName(name)
