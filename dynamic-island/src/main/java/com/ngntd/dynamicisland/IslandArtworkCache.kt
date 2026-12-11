package com.ngntd.dynamicisland

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.scale

object IslandArtworkCache {
    private const val MaxEntries = 8
    private const val MaxScaledEntries = 6

    private data class ScaledBitmapKey(
        val identity: Int,
        val width: Int,
        val height: Int,
        val generationId: Int,
        val targetPixelSize: Int
    )

    private val cachedImages = object : LinkedHashMap<Int, ImageBitmap>(MaxEntries, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, ImageBitmap>?): Boolean =
            size > MaxEntries
    }

    private val scaledBitmaps =
        object : LinkedHashMap<ScaledBitmapKey, Bitmap>(MaxScaledEntries, 0.75f, true) {
            override fun removeEldestEntry(
                eldest: MutableMap.MutableEntry<ScaledBitmapKey, Bitmap>?
            ): Boolean = size > MaxScaledEntries
        }

    @Synchronized
    fun imageBitmapFor(bitmap: Bitmap): ImageBitmap {
        val key = cacheKey(
            width = bitmap.width,
            height = bitmap.height,
            generationId = bitmap.generationId
        )
        return cachedImages.getOrPut(key) { bitmap.asImageBitmap() }
    }

    fun cacheKey(width: Int, height: Int, generationId: Int): Int {
        var result = width
        result = 31 * result + height
        result = 31 * result + generationId
        return result
    }

    fun scaledBitmapFor(bitmap: Bitmap, targetPixelSize: Int): Bitmap {
        val safeTargetSize = targetPixelSize.coerceAtLeast(1)
        if (bitmap.width <= safeTargetSize && bitmap.height <= safeTargetSize) return bitmap

        val key = ScaledBitmapKey(
            identity = System.identityHashCode(bitmap),
            width = bitmap.width,
            height = bitmap.height,
            generationId = bitmap.generationId,
            targetPixelSize = safeTargetSize
        )
        synchronized(scaledBitmaps) {
            scaledBitmaps[key]?.let { return it }
        }

        val scaled = bitmap.scale(safeTargetSize, safeTargetSize)
        synchronized(scaledBitmaps) {
            return scaledBitmaps[key] ?: scaled.also { scaledBitmaps[key] = it }
        }
    }

    @Synchronized
    fun clear() {
        cachedImages.clear()
        synchronized(scaledBitmaps) {
            scaledBitmaps.clear()
        }
    }
}
