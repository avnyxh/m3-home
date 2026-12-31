package com.fenyx.jtv

import android.content.Context
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache

/** Integration boundary: M3 Home owns startup, Home, updates and the application lifecycle. */
object EmbeddedHost {
    const val enabled = true
    private var initialized = false

    /** Called only on entering Live TV, never when the launcher starts or gains focus. */
    @Synchronized
    fun initialize(activity: androidx.activity.ComponentActivity) {
        if (initialized) {
            com.fenyx.jtv.sync.LanSync.bindTo(activity)
            return
        }
        val app = activity.applicationContext
        Coil.setImageLoader(
            ImageLoader.Builder(app)
                .memoryCache { MemoryCache.Builder(app).maxSizeBytes(16 * 1024 * 1024).build() }
                .diskCache { DiskCache.Builder().maxSizeBytes(64L * 1024 * 1024).directory(app.cacheDir.resolve("live_tv_logos")).build() }
                .crossfade(false).allowRgb565(true).respectCacheHeaders(false)
                .okHttpClient { com.fenyx.jtv.data.Net.client }
                .build()
        )
        com.fenyx.jtv.data.TokenRefreshScheduler.schedule(app)
        // No standalone updater, crash uploader, boot receiver or standby watcher in the host.
        com.fenyx.jtv.sync.LanSync.init(app)
        com.fenyx.jtv.sync.LanSync.bindTo(activity)
        initialized = true
    }
}
