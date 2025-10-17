package com.example.likenotion.data.remote.connection

import android.content.Context
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.likenotion.R

object ImageLoaderProvider {

    @Volatile
    private var imageLoader: ImageLoader? = null

    fun getImageLoader(context: Context): ImageLoader {
        return imageLoader ?: synchronized(this) {
            imageLoader ?: createImageLoader(context).also { imageLoader = it }
        }
    }

    private fun createImageLoader(context: Context): ImageLoader {
        return ImageLoader.Builder(context)
            .memoryCache {
                MemoryCache.Builder(context)
                    .maxSizePercent(0.25) // usa solo 25% de la memoria disponible
                    .strongReferencesEnabled(false) // permite garbage collection mas agresivo
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve("image_cache"))
                    .maxSizeBytes(50 * 1024 * 1024) // 50MB maximo
                    .build()
            }
            .respectCacheHeaders(true) // cache en el header 14 dias
            .allowHardware(true) // Hardware acceleration
            .crossfade(300)
            .placeholder(R.drawable.loading) //cargando
            .error(R.drawable.error_loading) //error
            .build()
    }
}