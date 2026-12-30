package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.RealWordMediaCatalog
import com.example.ui.theme.NoorGold
import com.example.ui.theme.NoorSoftSky
import com.example.ui.theme.NoorTeal

/**
 * Smart 3-tier kids visual renderer:
 * 1) Dedicated pre-bundled storybook drawable (`R.drawable.img_word_*` / `img_story_*`) for zero-latency, offline-safe, 100% appropriate art.
 * 2) Custom `ConceptArtLibrary` cartoon illustration for abstract values, Islamic concepts, and prophet props (never shows a random unrelated animal!).
 * 3) Verified real wildlife/fruit/object photo loaded via Coil (with Wikimedia-compliant User-Agent + disk cache), gracefully falling back to `VectorPictogram`.
 */
@Composable
fun RealWordPhoto(
    keyOrCode: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    useAlternate: Boolean = false,
    cornerRadius: Dp = 22.dp,
    fallbackCode: String = keyOrCode
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(cornerRadius)

    // Tier 1: Bundled high-craft storybook raster illustration (check fallbackCode first if explicitly specified)
    val bundledRes = RealWordMediaCatalog.bundledDrawableRes(fallbackCode)
        ?: RealWordMediaCatalog.bundledDrawableRes(keyOrCode)

    // Tier 2: Dedicated cartoon illustration for abstract/value/science/prophet concepts
    val conceptSpec = ConceptArtLibrary.specOrNull(RealWordMediaCatalog.canonicalAlias(fallbackCode))
        ?: ConceptArtLibrary.specOrNull(RealWordMediaCatalog.canonicalAlias(keyOrCode))

    // When `useAlternate` is requested for a word that ALSO has a real photo pair (like book/water/kaaba/masjid/moon/house/star),
    // show the verified real photo for the second angle so memory & quiz challenges look visibly distinct!
    val realPhotoKey = RealWordMediaCatalog.canonicalKeyOrNull(fallbackCode)
        ?: RealWordMediaCatalog.canonicalKeyOrNull(keyOrCode)

    val showBundled = bundledRes != null && (!useAlternate || realPhotoKey == null)
    val showConcept = !showBundled && conceptSpec != null

    Box(
        modifier = modifier
            .clip(shape)
            .background(NoorSoftSky)
            .then(
                if (useAlternate && (showBundled || showConcept)) {
                    Modifier.border(3.dp, NoorGold, shape)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            showBundled -> {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(bundledRes)
                } else {
                    null
                }
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(bundledRes)
                        .crossfade(true)
                        .build(),
                    contentDescription = contentDescription,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            showConcept -> {
                ConceptCartoonArt(
                    spec = conceptSpec,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                val pair = RealWordMediaCatalog.resolvePhotoPair(keyOrCode, fallbackCode)
                val imageUrl = if (useAlternate) pair.alternateUrl else pair.primaryUrl
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(imageUrl)
                        .crossfade(true)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .build(),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            VectorPictogram(code = fallbackCode, size = 54.dp)
                            Surface(
                                color = Color.White.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = NoorTeal,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.padding(4.dp)
                                )
                            }
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center
                        ) {
                            VectorPictogram(code = fallbackCode, size = 64.dp)
                        }
                    }
                )
            }
        }
    }
}
