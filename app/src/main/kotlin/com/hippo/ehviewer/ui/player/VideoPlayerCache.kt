package com.hippo.ehviewer.ui.player

import android.content.Context
import android.net.Uri
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import com.hippo.ehviewer.provider.StreamDocumentRegistry
import java.io.File
import java.security.MessageDigest

/**
 * Disk LRU cache (capped at 512 MiB) for network video streams (SMB/WebDAV).
 *
 * Writes only segments actually read during playback/seek and persists across player
 * restarts until evicted by [LeastRecentlyUsedCacheEvictor] or cleared via app cache.
 */
@UnstableApi
internal object VideoPlayerCache {
    private const val CACHE_DIR_NAME = "video_stream_cache"
    private const val MAX_CACHE_BYTES = 512L * 1024L * 1024L

    @Volatile
    private var instance: SimpleCache? = null

    fun get(context: Context): SimpleCache {
        instance?.let { return it }
        return synchronized(this) {
            instance ?: run {
                val appContext = context.applicationContext
                val dir = File(appContext.cacheDir, CACHE_DIR_NAME)
                SimpleCache(
                    dir,
                    LeastRecentlyUsedCacheEvictor(MAX_CACHE_BYTES),
                    StandaloneDatabaseProvider(appContext),
                ).also { instance = it }
            }
        }
    }

    fun dataSourceFactory(
        context: Context,
        upstream: DataSource.Factory = StreamDocDataSource.Factory(),
    ): DataSource.Factory = CacheDataSource.Factory()
        .setCache(get(context))
        .setUpstreamDataSourceFactory(upstream)
        .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

    /** Release the active [SimpleCache] instance before clearing cache folders from disk. */
    fun releaseIfOpen() {
        synchronized(this) {
            runCatching { instance?.release() }
            instance = null
        }
    }

    /**
     * Build a deterministic cache key for network stream tokens (which use per-session UUIDs)
     * so reopening or seeking the same remote video hits the persisted [SimpleCache].
     */
    fun cacheKeyForNetworkMedia(
        uri: Uri,
        boostFolder: String?,
        title: String?,
    ): String? {
        val token = uri.lastPathSegment?.takeIf { uri.scheme == StreamDocDataSource.URI_SCHEME } ?: return null
        val entry = StreamDocumentRegistry.get(token)
        val raw = "${boostFolder.orEmpty()}|${title ?: entry?.displayName.orEmpty()}|${entry?.sizeBytes ?: -1L}"
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return buildString(digest.size * 2) {
            for (b in digest) append("%02x".format(b.toInt() and 0xFF))
        }
    }
}
