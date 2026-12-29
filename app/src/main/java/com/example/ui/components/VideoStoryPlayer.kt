package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.data.VideoStoryItem
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.theme.*

/**
 * Safe dual-mode video story theater:
 * 1) Plays verified 11-char YouTube videos inline using youtube-nocookie.com privacy-enhanced embed
 *    with safe lifecycle disposal.
 * 2) Always provides a reliable one-tap "Watch on YouTube" launcher (direct video or curated search)
 *    plus an in-app narrated story summary so children are NEVER blocked by offline mode or embed limits.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VideoStoryTheaterBox(
    story: VideoStoryItem,
    language: AppLanguage,
    onVideoInteracted: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showInlinePlayer by remember(story.id) { mutableStateOf(false) }
    var webViewFailed by remember(story.id) { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(story.id) {
        onDispose {
            try {
                webViewRef?.apply {
                    stopLoading()
                    loadUrl("about:blank")
                    clearHistory()
                    (parent as? android.view.ViewGroup)?.removeView(this)
                    removeAllViews()
                    destroy()
                }
            } catch (_: Throwable) {
                // Safely ignore teardown errors on emulators without GPU render nodes
            } finally {
                webViewRef = null
            }
        }
    }

    val openExternally: () -> Unit = {
        onVideoInteracted()
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(story.watchUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Throwable) {
            onSpeak(
                language.pick("لم يتم العثور على مشغل يوتيوب، استمع لملخص القصة بالأسفل!", "No video app found — listen to the story summary below!"),
                language.isArabic
            )
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BouncyCard(
            containerColor = Color(0xFF0F172A),
            lipColor = story.accent,
            cornerRadius = 28.dp,
            lipHeight = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(28.dp))
            ) {
                if (showInlinePlayer && story.hasDirectVideoId && !webViewFailed) {
                    val html = remember(story.youtubeVideoId) { story.embedHtml().orEmpty() }
                    AndroidView(
                        factory = { ctx ->
                            try {
                                WebView(ctx).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    settings.loadWithOverviewMode = true
                                    settings.useWideViewPort = true
                                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                                    if (!isHardwareAccelerated) {
                                        setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null)
                                    }
                                    webChromeClient = WebChromeClient()
                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): Boolean {
                                            val host = request?.url?.host?.lowercase().orEmpty()
                                            val isAllowedYouTube = host == "youtube-nocookie.com" ||
                                                host == "www.youtube-nocookie.com" ||
                                                host == "youtube.com" ||
                                                host == "www.youtube.com" ||
                                                host == "m.youtube.com" ||
                                                host == "youtu.be"
                                            if (isAllowedYouTube) return false
                                            request?.url?.let { uri ->
                                                if (uri.scheme == "https" || uri.scheme == "http") {
                                                    try {
                                                        context.startActivity(
                                                            Intent(Intent.ACTION_VIEW, uri).apply {
                                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                            }
                                                        )
                                                    } catch (_: Throwable) {
                                                        // No handler available
                                                    }
                                                }
                                            }
                                            return true
                                        }

                                        override fun onReceivedError(
                                            view: WebView?,
                                            request: WebResourceRequest?,
                                            error: android.webkit.WebResourceError?
                                        ) {
                                            if (request?.isForMainFrame == true) {
                                                view?.post {
                                                    webViewFailed = true
                                                    showInlinePlayer = false
                                                }
                                            }
                                        }

                                        override fun onRenderProcessGone(
                                            view: WebView?,
                                            detail: android.webkit.RenderProcessGoneDetail?
                                        ): Boolean {
                                            // Prevent app crash if Chromium renderer dies (e.g. missing GPU rendernode)
                                            webViewRef = null
                                            view?.post {
                                                webViewFailed = true
                                                showInlinePlayer = false
                                            }
                                            return true
                                        }
                                    }
                                    loadDataWithBaseURL(
                                        "https://www.youtube-nocookie.com",
                                        html,
                                        "text/html",
                                        "utf-8",
                                        null
                                    )
                                    webViewRef = this
                                }
                            } catch (_: Throwable) {
                                webViewFailed = true
                                showInlinePlayer = false
                                android.view.View(ctx)
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("video_inline_webview")
                    )
                } else {
                    // Rich poster preview: real YouTube thumbnail for direct IDs, watercolor scene otherwise
                    Box(modifier = Modifier.fillMaxSize()) {
                        MultiSceneStoryStage(
                            storyId = story.id,
                            pageIndex = 0,
                            explicitSceneKey = story.sceneKey,
                            isNarrating = false,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (story.thumbnailUrl != null) {
                            AsyncImage(
                                model = story.thumbnailUrl,
                                contentDescription = language.pick(story.titleAr, story.titleEn),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Black.copy(alpha = 0.20f),
                                            Color.Black.copy(alpha = 0.58f)
                                        )
                                    )
                                )
                        )

                        // Center Play Trigger
                        Surface(
                            onClick = {
                                onVideoInteracted()
                                if (story.hasDirectVideoId) {
                                    showInlinePlayer = true
                                } else {
                                    openExternally()
                                }
                            },
                            color = Color(0xFFFF0000).copy(alpha = 0.92f),
                            shape = CircleShape,
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(72.dp)
                                .testTag("video_play_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = language.pick("تشغيل الفيديو", "Play Video"),
                                    tint = Color.White,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                        }

                        // Top-left status chip
                        Surface(
                            color = if (story.hasDirectVideoId) NoorMeadow else story.accent,
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (story.hasDirectVideoId) Icons.Rounded.PlayCircle else Icons.Rounded.VideoLibrary,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (story.hasDirectVideoId) {
                                        language.pick("تشغيل مباشر داخل التطبيق", "Direct In-App Video")
                                    } else {
                                        language.pick("فيديو كرتون على يوتيوب", "YouTube Cartoon Video")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        // Bottom channel & title
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Text(
                                text = language.pick(story.titleAr, story.titleEn),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = story.channelName,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }
        }

        // Action row: Watch on YouTube fallback + Listen to Summary
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ChunkyButton(
                text = if (story.hasDirectVideoId) {
                    language.pick("فتح في يوتيوب", "Open YouTube")
                } else {
                    language.pick("مشاهدة الفيديو الآن", "Watch Video Now")
                },
                onClick = openExternally,
                containerColor = Color(0xFFDC2626),
                lipColor = Color(0xFF991B1B),
                leadingIcon = { Icon(Icons.Rounded.SmartDisplay, contentDescription = null, tint = Color.White) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .testTag("video_open_youtube_button")
            )
            ChunkyButton(
                text = language.pick("اسمع الملخص", "Listen Summary"),
                onClick = {
                    onVideoInteracted()
                    onSpeak(
                        language.pick(
                            "${story.titleAr}. ${story.summaryAr}. العبرة: ${story.lessonAr}",
                            "${story.titleEn}. ${story.summaryEn}. Lesson: ${story.lessonEn}"
                        ),
                        language.isArabic
                    )
                },
                containerColor = story.accent,
                lipColor = story.accent.copy(alpha = 0.72f),
                leadingIcon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .testTag("video_listen_summary_button")
            )
        }

        // Narrated Story Summary Card (verified real plot + moral lesson)
        BouncyCard(
            containerColor = NoorWarmSurface,
            lipColor = story.accent.copy(alpha = 0.42f),
            cornerRadius = 24.dp,
            lipHeight = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = story.accent, modifier = Modifier.size(22.dp))
                    Text(
                        text = language.pick("ملخص القصة الكامل", "Full Story Summary"),
                        style = MaterialTheme.typography.titleMedium,
                        color = story.accent,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(
                    text = language.pick(story.summaryAr, story.summaryEn),
                    style = MaterialTheme.typography.bodyLarge,
                    color = NoorInk,
                    lineHeight = 28.sp
                )
                Surface(
                    color = NoorSoftLemon,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NoorGoldDark.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = NoorGoldDark, modifier = Modifier.size(22.dp))
                        Text(
                            text = language.pick("العبرة: ${story.lessonAr}", "Lesson: ${story.lessonEn}"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF7C2D12),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
