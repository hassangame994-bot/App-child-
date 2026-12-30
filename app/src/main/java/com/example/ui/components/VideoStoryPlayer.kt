package com.example.ui.components

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Intent
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.data.VideoStoryItem
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.theme.*

/**
 * Reusable YouTube IFrame API embed box with:
 * - Official YouTube IFrame JS API (`https://www.youtube.com/iframe_api`) with `origin=https://www.youtube.com`
 * - Desktop-friendly WebView settings + MIXED_CONTENT_COMPATIBILITY_MODE
 * - Fullscreen support via WebChromeClient.onShowCustomView
 * - JS `onError` listener (catches Error 100/101/150/152/153) to seamlessly swap to direct YouTube launch instead of a dead black screen
 */
@SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
@Composable
fun YouTubeVideoEmbedBox(
    videoId: String?,
    title: String,
    subtitle: String,
    watchUrl: String,
    thumbnailUrl: String?,
    accent: Color,
    language: AppLanguage,
    sceneKey: String = "oasis",
    storyId: String = "video",
    onVideoInteracted: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hasDirectVideo = videoId != null && Regex("^[A-Za-z0-9_-]{11}$").matches(videoId)
    val resolvedThumb = thumbnailUrl ?: if (hasDirectVideo) "https://img.youtube.com/vi/$videoId/hqdefault.jpg" else null

    var showInlinePlayer by remember(videoId) { mutableStateOf(false) }
    var webViewFailed by remember(videoId) { mutableStateOf(false) }
    var embedErrorCode by remember(videoId) { mutableStateOf<Int?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var fullscreenDialog by remember { mutableStateOf<Dialog?>(null) }

    DisposableEffect(videoId) {
        onDispose {
            try {
                fullscreenDialog?.dismiss()
            } catch (_: Throwable) {
            } finally {
                fullscreenDialog = null
            }
            try {
                webViewRef?.apply {
                    stopLoading()
                    loadUrl("about:blank")
                    clearHistory()
                    (parent as? ViewGroup)?.removeView(this)
                    removeAllViews()
                    destroy()
                }
            } catch (_: Throwable) {
            } finally {
                webViewRef = null
            }
        }
    }

    val openExternally: () -> Unit = {
        onVideoInteracted()
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(watchUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Throwable) {
            onSpeak(
                language.pick("لم يتم العثور على تطبيق يوتيوب على الجهاز.", "No YouTube app found on this device."),
                language.isArabic
            )
        }
    }

    BouncyCard(
        containerColor = Color(0xFF0F172A),
        lipColor = accent,
        cornerRadius = 28.dp,
        lipHeight = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(28.dp))
        ) {
            if (showInlinePlayer && hasDirectVideo && !webViewFailed) {
                val html = remember(videoId) { buildYouTubeIFrameApiHtml(videoId!!) }
                AndroidView(
                    factory = { ctx ->
                        try {
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.allowFileAccess = false
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                settings.cacheMode = WebSettings.LOAD_DEFAULT
                                settings.userAgentString =
                                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

                                if (!isHardwareAccelerated) {
                                    setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                                }

                                addJavascriptInterface(
                                    object {
                                        @JavascriptInterface
                                        fun onPlayerError(code: Int) {
                                            post {
                                                embedErrorCode = code
                                                webViewFailed = true
                                                showInlinePlayer = false
                                            }
                                        }
                                    },
                                    "AndroidYtBridge"
                                )

                                webChromeClient = object : WebChromeClient() {
                                    private var customView: View? = null
                                    private var customCallback: CustomViewCallback? = null

                                    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                        if (view == null) return
                                        customView = view
                                        customCallback = callback
                                        try {
                                            val container = FrameLayout(ctx).apply {
                                                setBackgroundColor(android.graphics.Color.BLACK)
                                                addView(
                                                    view,
                                                    ViewGroup.LayoutParams(
                                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                                        ViewGroup.LayoutParams.MATCH_PARENT
                                                    )
                                                )
                                            }
                                            fullscreenDialog = Dialog(ctx, android.R.style.Theme_Black_NoTitleBar_Fullscreen).apply {
                                                setContentView(container)
                                                setOnDismissListener {
                                                    runCatching { customCallback?.onCustomViewHidden() }
                                                    customView = null
                                                    customCallback = null
                                                }
                                                show()
                                            }
                                        } catch (_: Throwable) {
                                            runCatching { callback?.onCustomViewHidden() }
                                        }
                                    }

                                    override fun onHideCustomView() {
                                        try {
                                            fullscreenDialog?.dismiss()
                                        } catch (_: Throwable) {
                                        } finally {
                                            fullscreenDialog = null
                                            customView = null
                                            customCallback = null
                                        }
                                    }
                                }

                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): Boolean {
                                        val host = request?.url?.host?.lowercase().orEmpty()
                                        val isAllowed = host == "youtube.com" ||
                                            host == "www.youtube.com" ||
                                            host == "m.youtube.com" ||
                                            host == "youtube-nocookie.com" ||
                                            host == "www.youtube-nocookie.com" ||
                                            host == "youtu.be" ||
                                            host.endsWith(".googlevideo.com") ||
                                            host.endsWith(".ytimg.com")
                                        if (isAllowed) return false
                                        request?.url?.let { uri ->
                                            if (uri.scheme == "https" || uri.scheme == "http") {
                                                try {
                                                    context.startActivity(
                                                        Intent(Intent.ACTION_VIEW, uri).apply {
                                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                        }
                                                    )
                                                } catch (_: Throwable) {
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
                                        webViewRef = null
                                        view?.post {
                                            webViewFailed = true
                                            showInlinePlayer = false
                                        }
                                        return true
                                    }
                                }

                                loadDataWithBaseURL(
                                    "https://www.youtube.com",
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
                            View(ctx)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("video_inline_webview")
                )
            } else {
                // Rich Poster Preview + Fallback Banner
                Box(modifier = Modifier.fillMaxSize()) {
                    MultiSceneStoryStage(
                        storyId = storyId,
                        pageIndex = 0,
                        explicitSceneKey = sceneKey,
                        isNarrating = false,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (resolvedThumb != null) {
                        AsyncImage(
                            model = resolvedThumb,
                            contentDescription = title,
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
                                        Color.Black.copy(alpha = 0.24f),
                                        Color.Black.copy(alpha = 0.68f)
                                    )
                                )
                            )
                    )

                    // Verified zero-music badge for parent reassurance
                    Surface(
                        color = Color(0xFF047857).copy(alpha = 0.92f),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .testTag("video_no_music_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicOff,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = language.pick("بدون موسيقى", "No Music"),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    if (webViewFailed) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = language.pick(
                                    "صاحب الفيديو قيّد التشغيل المضمّن${if (embedErrorCode != null) " ($embedErrorCode)" else ""}",
                                    "External playback required by video owner"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                onClick = openExternally,
                                color = Color(0xFFDC2626),
                                shape = CircleShape,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.SmartDisplay, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                    Text(
                                        text = language.pick("افتح الفيديو في يوتيوب", "Open Directly in YouTube"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            onClick = {
                                onVideoInteracted()
                                if (hasDirectVideo) {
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
                    }

                    Surface(
                        color = if (hasDirectVideo) NoorMeadow else accent,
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
                                imageVector = if (hasDirectVideo) Icons.Rounded.PlayCircle else Icons.Rounded.VideoLibrary,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (hasDirectVideo) {
                                    language.pick("تشغيل داخل التطبيق", "In-App Video")
                                } else {
                                    language.pick("فيديو كرتون على يوتيوب", "YouTube Cartoon Video")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun buildYouTubeIFrameApiHtml(videoId: String): String {
    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="utf-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
          <style>
            html, body, #player {
              margin: 0; padding: 0; width: 100%; height: 100%;
              background: #0f172a; overflow: hidden;
            }
          </style>
        </head>
        <body>
          <div id="player"></div>
          <script src="https://www.youtube.com/iframe_api"></script>
          <script>
            var player;
            function onYouTubeIframeAPIReady() {
              player = new YT.Player('player', {
                videoId: '$videoId',
                host: 'https://www.youtube.com',
                playerVars: {
                  origin: 'https://www.youtube.com',
                  autoplay: 1,
                  playsinline: 1,
                  rel: 0,
                  modestbranding: 1,
                  fs: 1,
                  enablejsapi: 1
                },
                events: {
                  onReady: function(event) {
                    try { event.target.playVideo(); } catch (e) {}
                  },
                  onError: function(event) {
                    if (window.AndroidYtBridge && window.AndroidYtBridge.onPlayerError) {
                      window.AndroidYtBridge.onPlayerError(event.data || -1);
                    }
                  }
                }
              });
            }
          </script>
        </body>
        </html>
    """.trimIndent()
}

/**
 * Splits a bilingual story summary into clean, readable sentences for Read-Along highlighting.
 */
fun splitStorySentences(text: String): List<String> {
    val cleaned = text.trim()
    if (cleaned.isEmpty()) return emptyList()
    val parts = cleaned
        .split(Regex("(?<=[.!؟،؛?!])\\s+"))
        .map { it.trim() }
        .filter { it.isNotEmpty() }
    return if (parts.isNotEmpty()) parts else listOf(cleaned)
}

@Composable
fun VideoStoryTheaterBox(
    story: VideoStoryItem,
    language: AppLanguage,
    onVideoInteracted: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val summaryText = language.pick(story.summaryAr, story.summaryEn)
    val sentences = remember(story.id, language) { splitStorySentences(summaryText) }
    var activeSentenceIndex by remember(story.id, language) { mutableIntStateOf(-1) }
    var isReadAlongPlaying by remember(story.id, language) { mutableStateOf(false) }

    LaunchedEffect(isReadAlongPlaying, sentences) {
        if (!isReadAlongPlaying || sentences.isEmpty()) return@LaunchedEffect
        for (idx in sentences.indices) {
            activeSentenceIndex = idx
            val durationMs = (sentences[idx].length * 72L).coerceIn(2400L, 6200L)
            kotlinx.coroutines.delay(durationMs)
        }
        isReadAlongPlaying = false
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
                language.pick("لم يتم العثور على مشغل يوتيوب، استمع لملخص القصة بالأسفل!", "No video app found — listen below!"),
                language.isArabic
            )
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        YouTubeVideoEmbedBox(
            videoId = story.youtubeVideoId,
            title = language.pick(story.titleAr, story.titleEn),
            subtitle = story.channelName,
            watchUrl = story.watchUrl,
            thumbnailUrl = story.thumbnailUrl,
            accent = story.accent,
            language = language,
            sceneKey = story.sceneKey,
            storyId = story.id,
            onVideoInteracted = onVideoInteracted,
            onSpeak = onSpeak
        )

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
                text = if (isReadAlongPlaying) {
                    language.pick("جارٍ القراءة...", "Reading...")
                } else {
                    language.pick("اقرأ معي", "Read Along")
                },
                onClick = {
                    onVideoInteracted()
                    isReadAlongPlaying = true
                    activeSentenceIndex = 0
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
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = story.accent, modifier = Modifier.size(22.dp))
                        Text(
                            text = language.pick("اقرأ وتابع باللمس", "Tap Any Line to Listen"),
                            style = MaterialTheme.typography.titleMedium,
                            color = story.accent,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Surface(color = NoorSoftLemon, shape = CircleShape) {
                        Text(
                            text = language.pick("تفاعلي", "Read-Along"),
                            style = MaterialTheme.typography.labelSmall,
                            color = NoorGoldDark,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sentences.forEachIndexed { idx, line ->
                        val isActive = idx == activeSentenceIndex
                        Surface(
                            onClick = {
                                onVideoInteracted()
                                isReadAlongPlaying = false
                                activeSentenceIndex = idx
                                onSpeak(line, language.isArabic)
                            },
                            color = if (isActive) NoorSoftLemon else Color.Transparent,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .border(
                                    width = if (isActive) 1.5.dp else 0.dp,
                                    color = if (isActive) NoorGold else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .testTag("story_read_along_line_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isActive) Icons.Rounded.GraphicEq else Icons.Rounded.VolumeUp,
                                    contentDescription = language.pick("استمع للجملة", "Listen to line"),
                                    tint = if (isActive) NoorGoldDark else story.accent.copy(alpha = 0.65f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isActive) Color(0xFF7C2D12) else NoorInk,
                                    fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Medium,
                                    lineHeight = 27.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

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
