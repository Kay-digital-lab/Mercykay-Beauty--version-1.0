package com.example.ui.components

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.memory.MemoryCache
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Precision
import com.example.data.availableImageKeys
import com.example.data.resolveProductImage

object ProductImageLoaderHolder {
    private const val TARGET_WIDTH = 480
    private const val TARGET_HEIGHT = 360

    @Volatile
    private var instance: ImageLoader? = null

    @Volatile
    private var preloaded: Boolean = false

    fun get(context: Context): ImageLoader {
        return instance ?: synchronized(this) {
            instance ?: ImageLoader.Builder(context.applicationContext)
                .memoryCache {
                    MemoryCache.Builder(context.applicationContext)
                        .maxSizePercent(0.25)
                        .build()
                }
                .diskCache(null)
                .crossfade(false)
                .allowRgb565(true)
                .allowHardware(true)
                .build()
                .also { instance = it }
        }
    }

    fun buildRequest(context: Context, resId: Int): ImageRequest {
        val key = "prod_$resId"
        return ImageRequest.Builder(context.applicationContext)
            .data(resId)
            .memoryCacheKey(key)
            .placeholderMemoryCacheKey(key)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.DISABLED)
            .size(TARGET_WIDTH, TARGET_HEIGHT)
            .precision(Precision.INEXACT)
            .allowRgb565(true)
            .allowHardware(true)
            .crossfade(false)
            .build()
    }

    fun preloadAll(context: Context) {
        if (preloaded) return
        preloaded = true
        val appContext = context.applicationContext
        val loader = get(appContext)
        availableImageKeys().forEach { (key, _) ->
            val resId = resolveProductImage(key)
            loader.enqueue(buildRequest(appContext, resId))
        }
    }
}

@Composable
fun ProductImage(
    imageKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    val resId = remember(imageKey) { resolveProductImage(imageKey) }

    if (LocalInspectionMode.current) {
        val previewPainter = painterResource(resId)
        AsyncImage(
            model = resId,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            modifier = modifier,
            contentScale = contentScale,
        )
        return
    }

    val imageLoader = remember(context) { ProductImageLoaderHolder.get(context) }
    val request = remember(context, resId) { ProductImageLoaderHolder.buildRequest(context, resId) }

    AsyncImage(
        model = request,
        imageLoader = imageLoader,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
    )
}
