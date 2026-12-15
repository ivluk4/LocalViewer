package com.hippo.ehviewer.library

import kotlinx.serialization.Serializable

@Serializable
data class MusicChild(val name: String, val size: Long, val modified: Long, val hidden: Boolean)

@Serializable
data class IndexedAlbums(val files: List<MusicChild>, val nested: Boolean, val cover: String?)

internal fun musicFile(@Suppress("UNUSED_PARAMETER") name: String) = false

internal fun indexAlbums(
    @Suppress("UNUSED_PARAMETER") children: List<RemoteChild>,
    @Suppress("UNUSED_PARAMETER") parent: String,
    @Suppress("UNUSED_PARAMETER") deeper: Map<String, List<RemoteChild>>,
): IndexedAlbums = IndexedAlbums(emptyList(), nested = true, cover = null)

data class PromotedMusic(val folder: String, val cover: String?)

internal fun <T> musicRows(
    directory: T,
    @Suppress("UNUSED_PARAMETER") folder: String,
    @Suppress("UNUSED_PARAMETER") index: IndexedAlbums?,
    @Suppress("UNUSED_PARAMETER") hidden: Boolean,
    @Suppress("UNUSED_PARAMETER") promote: Boolean,
    @Suppress("UNUSED_PARAMETER") file: (MusicChild, PromotedMusic) -> T,
): List<T> = listOf(directory)
