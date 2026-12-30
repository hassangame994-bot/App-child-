package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import okhttp3.OkHttpClient
import java.io.File
import java.util.concurrent.TimeUnit

object NoorImageConfig {
    /**
     * Descriptive Wikimedia-compliant User-Agent preventing HTTP 403 Forbidden
     * errors on `thumb.wikimedia.org` when Coil loads real educational photos.
     */
    const val COIL_USER_AGENT: String =
        "NoorKids/1.0 (https://aistudio.google.com; contact@noorkids.app) OkHttp/4.10"

    fun buildCoilOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", COIL_USER_AGENT)
                .header("Accept", "image/webp,image/avif,image/jpeg,image/png,image/*;q=0.8,*/*;q=0.5")
                .build()
            chain.proceed(request)
        }
        .build()
}

class NoorApplication : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient { NoorImageConfig.buildCoilOkHttpClient() }
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(cacheDir, "noor_word_images"))
                    .maxSizeBytes(64L * 1024L * 1024L)
                    .build()
            }
            .respectCacheHeaders(false)
            .crossfade(true)
            .build()
    }
}
