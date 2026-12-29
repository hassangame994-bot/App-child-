package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.RealWordMediaCatalog
import com.example.ui.theme.NoorSoftSky
import com.example.ui.theme.NoorTeal

/**
 * Displays a verified real photograph (via Coil + disk/memory cache) for words/letters/animals,
 * gracefully falling back to crisp VectorPictogram artwork if offline & not yet cached.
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
    val pair = RealWordMediaCatalog.resolvePhotoPair(keyOrCode, fallbackCode)
    val imageUrl = if (useAlternate) pair.alternateUrl else pair.primaryUrl
    val context = LocalContext.current

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(NoorSoftSky),
        contentAlignment = Alignment.Center
    ) {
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
