package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.components.*
import com.example.ui.theme.*

private enum class QuizMode(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
    val icon: ImageVector,
    val accent: Color,
    val accentDark: Color
) {
    AI_ADAPTIVE(
        "ai",
        "اختبار الذكاء الاصطناعي المتجدد",
        "AI Adaptive Quiz & Coach",
        "أسئلة جديدة كل مرة تتكيف مع مستواك وتشجعك!",
        "Fresh questions tailored to your progress every time!",
        Icons.Rounded.Psychology,
        Color(0xFF7C3AED),
        Color(0xFF5B21B6)
    ),
    IMAGE_WORD(
        "words",
        "صورة وكلمة (عربي / إنجليزي)",
        "Picture to Word Match",
        "شاهد الصورة واختر اسم الحيوان أو الشيء الصحيح",
        "Match animal & object pictures to the right word",
        Icons.Rounded.ImageSearch,
        NoorCoral,
        NoorCoralDark
    ),
    SPELLING(
        "spelling",
        "وصّل الحروف واصنع الكلمة",
        "Build the Word",
        "رتّب الحروف لتكوين الكلمة الصحيحة بذكاء",
        "Tap scrambled letters in order to spell each word",
        Icons.Rounded.Spellcheck,
        NoorOcean,
        NoorOceanDark
    ),
    SITUATIONS(
        "situations",
        "مواقف: نعم أم لا؟",
        "Yes or No Situations",
        "طاعة ماما، بسم الله، الصدق، والرحمة بالحيوان",
        "Everyday moral & Islamic choices",
        Icons.Rounded.ThumbsUpDown,
        NoorMeadow,
        NoorMeadowDark
    ),
    HADITH_QUIZ(
        "hadith",
        "اختبار الأحاديث والقيم",
        "Hadith & Values Quiz",
        "اختبر فهمك للأحاديث القصيرة الصحيحة والأذكار",
        "Test your understanding of authentic short Hadiths",
        Icons.Rounded.HistoryEdu,
        NoorTeal,
        NoorTealDark
    )
}

@Composable
fun SmartQuizHubScreen(
    language: AppLanguage,
    aiQuizState: AiQuizUiState,
    aiReviewState: AiReviewUiState,
    onGenerateAiQuiz: (topicKey: String) -> Unit,
    onRequestAiReview: (score: Int, total: Int, topicLabel: String, missed: List<String>) -> Unit,
    onResetAiStates: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onRecordMistake: (category: String, summary: String) -> Unit,
    onQuizReward: (stars: Int, xp: Int, msgAr: String, msgEn: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeMode by remember { mutableStateOf<QuizMode?>(null) }

    BackHandler {
        if (activeMode != null) {
            onResetAiStates()
            activeMode = null
        } else {
            onBack()
        }
    }

    when (activeMode) {
        QuizMode.AI_ADAPTIVE -> AiAdaptiveQuizView(
            language = language,
            quizState = aiQuizState,
            reviewState = aiReviewState,
            onGenerate = onGenerateAiQuiz,
            onRequestReview = onRequestAiReview,
            onSpeak = onSpeak,
            onRecordMistake = { onRecordMistake("ai", it) },
            onReward = onQuizReward,
            onSwitchToOfflineQuiz = {
                onResetAiStates()
                activeMode = QuizMode.IMAGE_WORD
            },
            onBack = {
                onResetAiStates()
                activeMode = null
            }
        )
        QuizMode.IMAGE_WORD -> ImageToWordQuizView(
            language = language,
            onSpeak = onSpeak,
            onRecordMistake = { onRecordMistake("words", it) },
            onReward = onQuizReward,
            onBack = { activeMode = null }
        )
        QuizMode.SPELLING -> SpellingBuilderQuizView(
            language = language,
            onSpeak = onSpeak,
            onRecordMistake = { onRecordMistake("spelling", it) },
            onReward = onQuizReward,
            onBack = { activeMode = null }
        )
        QuizMode.SITUATIONS -> YesNoSituationsQuizView(
            language = language,
            onSpeak = onSpeak,
            onRecordMistake = { onRecordMistake("situations", it) },
            onReward = onQuizReward,
            onBack = { activeMode = null }
        )
        QuizMode.HADITH_QUIZ -> HadithRecallQuizView(
            language = language,
            onSpeak = onSpeak,
            onRecordMistake = { onRecordMistake("hadith", it) },
            onReward = onQuizReward,
            onBack = { activeMode = null }
        )
        null -> {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    QuizTopBar(
                        title = language.pick("قسم الاختبارات الذكية", "Smart Quiz Hub"),
                        accent = NoorLavenderDark,
                        onBack = onBack
                    )
                }
                item {
                    QuizMode.entries.forEach { mode ->
                        BouncyCard(
                            containerColor = mode.accent,
                            lipColor = mode.accentDark,
                            cornerRadius = 26.dp,
                            lipHeight = 5.dp,
                            onClick = { activeMode = mode },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .testTag("quiz_mode_${mode.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color.White.copy(alpha = 0.24f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = mode.icon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = language.pick(mode.titleAr, mode.titleEn),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = language.pick(mode.descAr, mode.descEn),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizTopBar(title: String, accent: Color, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("quiz_back_button")) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NoorWarmSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = NoorInk)
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = accent,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun AiAdaptiveQuizView(
    language: AppLanguage,
    quizState: AiQuizUiState,
    reviewState: AiReviewUiState,
    onGenerate: (String) -> Unit,
    onRequestReview: (Int, Int, String, List<String>) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onRecordMistake: (String) -> Unit,
    onReward: (Int, Int, String, String) -> Unit,
    onSwitchToOfflineQuiz: () -> Unit,
    onBack: () -> Unit
) {
    val topics = listOf(
        Triple("mixed", "شامل ومتنوع", "All Topics"),
        Triple("values", "القيم وبر الوالدين", "Values & Mom"),
        Triple("adhkar", "الأذكار والآداب", "Adhkar"),
        Triple("words", "الكلمات والحيوانات", "Words"),
        Triple("logic", "التفكير المنطقي", "Logic")
    )
    var selectedTopic by remember { mutableStateOf("mixed") }
    var qIndex by remember(quizState) { mutableIntStateOf(0) }
    var score by remember(quizState) { mutableIntStateOf(0) }
    var selectedWrong by remember(quizState, qIndex) { mutableStateOf<Int?>(null) }
    var answeredRight by remember(quizState, qIndex) { mutableStateOf(false) }
    var feedback by remember(quizState, qIndex) { mutableStateOf<String?>(null) }
    var finished by remember(quizState) { mutableStateOf(false) }
    val missedPrompts = remember(quizState) { mutableStateListOf<String>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 700.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        QuizTopBar(language.pick("اختبار الذكاء الاصطناعي", "AI Adaptive Quiz"), Color(0xFF5B21B6), onBack)

        // Topic chooser
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            topics.forEach { (key, ar, en) ->
                val active = selectedTopic == key
                FilterChip(
                    selected = active,
                    onClick = { selectedTopic = key },
                    label = { Text(language.pick(ar, en)) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }
        }

        when (quizState) {
            is AiQuizUiState.Idle -> {
                BouncyCard(
                    containerColor = Color(0xFFF3E8FF),
                    lipColor = Color(0xFFC4B5FD),
                    cornerRadius = 28.dp,
                    lipHeight = 5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        NoorMascot(size = 82.dp)
                        Text(
                            text = language.pick("اختبار ذكي جديد لك وحدك!", "A Fresh Smart Quiz Just for You!"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = NoorInk,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = language.pick(
                                "أقوم بصناعة أسئلة متجددة تناسب عمرك وتساعدك تتعلّم وتراجع أخطاءك بلطف.",
                                "I create brand-new questions matched to your age and gently coach you as you learn!"
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = NoorInkMuted,
                            textAlign = TextAlign.Center
                        )
                        ChunkyButton(
                            text = language.pick("اصنع اختباري الآن", "Generate My Quiz"),
                            onClick = { onGenerate(selectedTopic) },
                            containerColor = Color(0xFF7C3AED),
                            lipColor = Color(0xFF5B21B6),
                            leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generate_ai_quiz_button")
                        )
                    }
                }
            }

            is AiQuizUiState.Loading -> {
                BouncyCard(
                    containerColor = NoorWarmSurface,
                    lipColor = NoorLavender.copy(alpha = 0.4f),
                    cornerRadius = 26.dp,
                    lipHeight = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(color = Color(0xFF7C3AED), strokeWidth = 4.dp)
                        Text(
                            text = language.pick("نور يجهّز لك أسئلة ذكية وممتعة...", "Noor is crafting fresh smart questions..."),
                            style = MaterialTheme.typography.titleMedium,
                            color = NoorInk,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is AiQuizUiState.Error -> {
                BouncyCard(
                    containerColor = Color(0xFFFFF1F2),
                    lipColor = NoorRose.copy(alpha = 0.45f),
                    cornerRadius = 24.dp,
                    lipHeight = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = NoorRose, modifier = Modifier.size(36.dp))
                        Text(
                            text = quizState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFF9F1239),
                            textAlign = TextAlign.Center
                        )
                        ChunkyButton(
                            text = language.pick("حاول مجدداً", "Try Again"),
                            onClick = { onGenerate(selectedTopic) },
                            containerColor = NoorRose,
                            lipColor = Color(0xFFBE123C),
                            modifier = Modifier.fillMaxWidth()
                        )
                        TextButton(
                            onClick = onSwitchToOfflineQuiz,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = language.pick("جرّب اختبارات الصور والكلمات بدون إنترنت", "Try Offline Picture & Word Quiz"),
                                color = NoorTealDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            is AiQuizUiState.Ready -> {
                val quiz = quizState.quiz
                if (!finished) {
                    val q = quiz.questions[qIndex.coerceIn(0, quiz.questions.lastIndex)]

                    Surface(color = Color(0xFFF3E8FF), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "${quiz.topicLabel} • ${quiz.coachGreeting}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF5B21B6),
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    LinearProgressIndicator(
                        progress = { (qIndex + 1) / quiz.questions.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape),
                        color = Color(0xFF7C3AED),
                        trackColor = Color(0xFFEDE9FE)
                    )

                    BouncyCard(
                        containerColor = NoorWarmSurface,
                        lipColor = Color(0xFFC4B5FD),
                        cornerRadius = 26.dp,
                        lipHeight = 5.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = q.prompt,
                                style = MaterialTheme.typography.headlineMedium,
                                color = NoorInk,
                                textAlign = TextAlign.Center
                            )
                            AssistChip(
                                onClick = { onSpeak(q.prompt, language.isArabic) },
                                label = { Text(language.pick("اقرأ السؤال", "Read aloud")) },
                                leadingIcon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }

                    q.options.forEachIndexed { idx, opt ->
                        val isCorrectPicked = answeredRight && idx == q.correctIndex
                        val isWrong = !answeredRight && selectedWrong == idx
                        BouncyCard(
                            containerColor = when {
                                isCorrectPicked -> NoorMeadow
                                isWrong -> Color(0xFFFFE4E6)
                                else -> NoorWarmSurface
                            },
                            lipColor = when {
                                isCorrectPicked -> NoorMeadowDark
                                isWrong -> NoorRose
                                else -> NoorOutline
                            },
                            cornerRadius = 22.dp,
                            lipHeight = 4.dp,
                            onClick = {
                                if (answeredRight) return@BouncyCard
                                if (idx == q.correctIndex) {
                                    if (selectedWrong == null) score += 1
                                    answeredRight = true
                                    feedback = q.praiseIfCorrect
                                    onSpeak(q.praiseIfCorrect, language.isArabic)
                                } else {
                                    if (selectedWrong == null) {
                                        missedPrompts.add(q.prompt)
                                        onRecordMistake(q.prompt)
                                    }
                                    selectedWrong = idx
                                    feedback = q.hintIfWrong
                                    onSpeak(q.hintIfWrong, language.isArabic)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_quiz_option_$idx")
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isCorrectPicked) Color.White else NoorInk,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp)
                            )
                        }
                    }

                    if (!feedback.isNullOrBlank()) {
                        Surface(
                            color = if (answeredRight) NoorSoftMint else NoorSoftLemon,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = feedback!!,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (answeredRight) NoorMeadowDark else Color(0xFF78350F),
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    if (answeredRight) {
                        ChunkyButton(
                            text = if (qIndex < quiz.questions.lastIndex) {
                                language.pick("السؤال التالي", "Next Question")
                            } else {
                                language.pick("عرض النتيجة والمراجعة", "See Result & Review")
                            },
                            onClick = {
                                if (qIndex < quiz.questions.lastIndex) {
                                    qIndex++
                                } else {
                                    finished = true
                                    onReward(
                                        12,
                                        35,
                                        "ما شاء الله! أنهيت الاختبار الذكي!",
                                        "Awesome! You completed the AI smart quiz!"
                                    )
                                    onRequestReview(score, quiz.questions.size, quiz.topicLabel, missedPrompts.toList())
                                }
                            },
                            containerColor = NoorMeadow,
                            lipColor = NoorMeadowDark,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_quiz_next_button")
                        )
                    }
                } else {
                    // Completion + AI Coach Review card
                    BouncyCard(
                        containerColor = NoorSoftMint,
                        lipColor = NoorMeadow,
                        cornerRadius = 28.dp,
                        lipHeight = 5.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            NoorMascot(size = 78.dp)
                            Text(
                                text = "\u200E$score / ${quiz.questions.size}\u200E",
                                style = MaterialTheme.typography.displaySmall,
                                color = NoorMeadowDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                            when (reviewState) {
                                is AiReviewUiState.Loading -> {
                                    CircularProgressIndicator(modifier = Modifier.size(26.dp), color = NoorTeal)
                                    Text(
                                        text = language.pick("المساعد الذكي يراجع إجاباتك...", "AI Coach is reviewing your answers..."),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = NoorInkMuted
                                    )
                                }
                                is AiReviewUiState.Ready -> {
                                    Text(
                                        text = reviewState.review.headline,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = NoorInk,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = reviewState.review.encouragement,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = NoorInk,
                                        textAlign = TextAlign.Center
                                    )
                                    Surface(color = NoorWarmSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = reviewState.review.nextTip,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = NoorTealDark,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                                is AiReviewUiState.Error -> {
                                    Text(
                                        text = reviewState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NoorRose,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                AiReviewUiState.Idle -> Unit
                            }

                            ChunkyButton(
                                text = language.pick("اختبار جديد متجدد", "Generate Another Quiz"),
                                onClick = { onGenerate(selectedTopic) },
                                containerColor = Color(0xFF7C3AED),
                                lipColor = Color(0xFF5B21B6),
                                leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ImageToWordQuizView(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onRecordMistake: (String) -> Unit,
    onReward: (Int, Int, String, String) -> Unit,
    onBack: () -> Unit
) {
    val questions = remember { IslamicContent.wordQuizBank.shuffled().take(5) }
    var idx by remember { mutableIntStateOf(0) }
    var wrongWord by remember(idx) { mutableStateOf<String?>(null) }
    var finished by remember { mutableStateOf(false) }

    val item = questions[idx.coerceIn(0, questions.lastIndex)]
    val options = remember(item, language) {
        val correct = language.pick(item.wordAr, item.wordEn)
        val dist = if (language.isArabic) item.distractorsAr else item.distractorsEn
        (listOf(correct) + dist.take(2)).shuffled()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 700.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        QuizTopBar(language.pick("صورة وكلمة", "Picture to Word"), NoorCoralDark, onBack)

        if (finished) {
            QuizDoneCard(
                language = language,
                onReplay = { idx = 0; finished = false },
                onBack = onBack
            )
        } else {
            LinearProgressIndicator(
                progress = { (idx + 1) / questions.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape),
                color = NoorCoral,
                trackColor = NoorSoftPeach
            )
            BouncyCard(
                containerColor = NoorSoftPeach,
                lipColor = NoorCoral.copy(alpha = 0.45f),
                cornerRadius = 28.dp,
                lipHeight = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = language.pick("ما اسم هذه الصورة؟", "What word matches this picture?"),
                        style = MaterialTheme.typography.titleLarge,
                        color = NoorInk
                    )
                    VectorPictogram(code = item.artCode, size = 112.dp)
                }
            }

            options.forEach { opt ->
                val correct = language.pick(item.wordAr, item.wordEn)
                val isWrong = wrongWord == opt
                BouncyCard(
                    containerColor = if (isWrong) Color(0xFFFFE4E6) else NoorWarmSurface,
                    lipColor = if (isWrong) NoorRose else NoorOutline,
                    cornerRadius = 22.dp,
                    lipHeight = 4.dp,
                    onClick = {
                        if (opt == correct) {
                            onSpeak(correct, language.isArabic)
                            if (idx < questions.lastIndex) {
                                idx++
                            } else {
                                finished = true
                                onReward(10, 25, "بطل الكلمات والصور!", "Word & picture hero!")
                            }
                        } else {
                            wrongWord = opt
                            onRecordMistake(correct)
                            onSpeak(language.pick("حاول مجدداً!", "Try again!"), language.isArabic)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.headlineMedium,
                        color = NoorInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun SpellingBuilderQuizView(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onRecordMistake: (String) -> Unit,
    onReward: (Int, Int, String, String) -> Unit,
    onBack: () -> Unit
) {
    val items = remember { IslamicContent.spellingWords.shuffled() }
    var idx by remember { mutableIntStateOf(0) }
    val item = items[idx.coerceIn(0, items.lastIndex)]
    val targetLetters = if (language.isArabic) item.lettersAr else item.lettersEn
    val pool = remember(item, language) { targetLetters.mapIndexed { i, ch -> i to ch }.shuffled() }
    var pickedIds by remember(item, language) { mutableStateOf<List<Int>>(emptyList()) }
    var wrongTileId by remember(item, pickedIds) { mutableStateOf<Int?>(null) }
    var finished by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 700.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        QuizTopBar(language.pick("وصّل الحروف", "Build the Word"), NoorOceanDark, onBack)

        if (finished) {
            QuizDoneCard(language, onReplay = { idx = 0; pickedIds = emptyList(); finished = false }, onBack = onBack)
        } else {
            BouncyCard(
                containerColor = NoorSoftSky,
                lipColor = NoorOcean.copy(alpha = 0.4f),
                cornerRadius = 26.dp,
                lipHeight = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VectorPictogram(code = item.artCode, size = 86.dp)
                    Text(
                        text = language.pick(item.hintAr, item.hintEn),
                        style = MaterialTheme.typography.titleMedium,
                        color = NoorOceanDark,
                        textAlign = TextAlign.Center
                    )
                    // Assembled slots
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        targetLetters.indices.forEach { slot ->
                            val pickedId = pickedIds.getOrNull(slot)
                            val ch = pickedId?.let { id -> pool.find { it.first == id }?.second } ?: "_"
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (pickedId != null) NoorOcean else NoorWarmSurface)
                                    .border(2.dp, NoorOcean.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ch,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = if (pickedId != null) Color.White else NoorInkMuted,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            // Scrambled letter tiles
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                pool.forEach { (id, ch) ->
                    val used = id in pickedIds
                    val isWrong = wrongTileId == id
                    BouncyCard(
                        containerColor = when {
                            used -> NoorOutline.copy(alpha = 0.4f)
                            isWrong -> Color(0xFFFFE4E6)
                            else -> NoorWarmSurface
                        },
                        lipColor = when {
                            used -> Color.Transparent
                            isWrong -> NoorRose
                            else -> NoorOcean.copy(alpha = 0.45f)
                        },
                        cornerRadius = 18.dp,
                        lipHeight = 4.dp,
                        onClick = {
                            if (!used && pickedIds.size < targetLetters.size) {
                                val nextLetter = targetLetters[pickedIds.size]
                                if (ch == nextLetter) {
                                    wrongTileId = null
                                    onSpeak(ch, language.isArabic)
                                    val updated = pickedIds + id
                                    pickedIds = updated
                                    if (updated.size == targetLetters.size) {
                                        onSpeak(language.pick(item.wordAr, item.wordEn), language.isArabic)
                                        if (idx < items.lastIndex) {
                                            idx++
                                        } else {
                                            finished = true
                                            onReward(10, 30, "ممتاز! ركّبت كل الكلمات!", "Amazing spelling champion!")
                                        }
                                    }
                                } else {
                                    wrongTileId = id
                                    onRecordMistake(language.pick(item.wordAr, item.wordEn))
                                    onSpeak(language.pick("جرب حرفاً آخر", "Try another letter"), language.isArabic)
                                }
                            }
                        },
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = ch,
                                style = MaterialTheme.typography.headlineLarge,
                                color = if (used) NoorInkMuted else NoorInk,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            if (wrongTileId != null) {
                Text(
                    text = language.pick("اختر الحرف التالي بالترتيب!", "Tap the next letter in order!"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NoorRose,
                    fontWeight = FontWeight.Bold
                )
            }

            TextButton(
                onClick = {
                    wrongTileId = null
                    pickedIds = emptyList()
                },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(language.pick("إعادة ترتيب الحروف", "Reset letters"))
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun YesNoSituationsQuizView(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onRecordMistake: (String) -> Unit,
    onReward: (Int, Int, String, String) -> Unit,
    onBack: () -> Unit
) {
    val items = IslamicContent.yesNoSituations
    var idx by remember { mutableIntStateOf(0) }
    var feedback by remember(idx) { mutableStateOf<String?>(null) }
    var answeredRight by remember(idx) { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    val item = items[idx.coerceIn(0, items.lastIndex)]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 700.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        QuizTopBar(language.pick("مواقف: نعم أم لا؟", "Yes or No Situations"), NoorMeadowDark, onBack)

        if (finished) {
            QuizDoneCard(language, onReplay = { idx = 0; finished = false }, onBack = onBack)
        } else {
            LinearProgressIndicator(
                progress = { (idx + 1) / items.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape),
                color = NoorMeadow,
                trackColor = NoorSoftMint
            )
            BouncyCard(
                containerColor = NoorSoftMint,
                lipColor = NoorMeadow.copy(alpha = 0.45f),
                cornerRadius = 28.dp,
                lipHeight = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VectorPictogram(code = item.artCode, size = 84.dp)
                    Text(
                        text = language.pick(item.situationAr, item.situationEn),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NoorInk,
                        textAlign = TextAlign.Center,
                        lineHeight = 36.sp
                    )
                    AssistChip(
                        onClick = { onSpeak(language.pick(item.situationAr, item.situationEn), language.isArabic) },
                        label = { Text(language.pick("استمع للموقف", "Read aloud")) },
                        leadingIcon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                ChunkyButton(
                    text = language.pick("نعم", "YES"),
                    onClick = {
                        val fb = language.pick(item.feedbackAr, item.feedbackEn)
                        if (item.correctAnswerIsYes) {
                            answeredRight = true
                            feedback = fb
                            onSpeak(fb, language.isArabic)
                        } else {
                            feedback = fb
                            onRecordMistake(language.pick(item.situationAr, item.situationEn))
                            onSpeak(language.pick("فكر جيداً يا بطل! ", "Think again! ") + fb, language.isArabic)
                        }
                    },
                    containerColor = NoorMeadow,
                    lipColor = NoorMeadowDark,
                    leadingIcon = { Icon(Icons.Rounded.ThumbUp, contentDescription = null, tint = Color.White) },
                    modifier = Modifier.weight(1f)
                )
                ChunkyButton(
                    text = language.pick("لا", "NO"),
                    onClick = {
                        val fb = language.pick(item.feedbackAr, item.feedbackEn)
                        if (!item.correctAnswerIsYes) {
                            answeredRight = true
                            feedback = fb
                            onSpeak(fb, language.isArabic)
                        } else {
                            feedback = fb
                            onRecordMistake(language.pick(item.situationAr, item.situationEn))
                            onSpeak(language.pick("فكر جيداً يا بطل! ", "Think again! ") + fb, language.isArabic)
                        }
                    },
                    containerColor = NoorCoral,
                    lipColor = NoorCoralDark,
                    leadingIcon = { Icon(Icons.Rounded.ThumbDown, contentDescription = null, tint = Color.White) },
                    modifier = Modifier.weight(1f)
                )
            }

            if (feedback != null) {
                Surface(color = NoorSoftLemon, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = feedback!!,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF78350F),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            if (answeredRight) {
                ChunkyButton(
                    text = language.pick("الموقف التالي", "Next Situation"),
                    onClick = {
                        if (idx < items.lastIndex) {
                            idx++
                        } else {
                            finished = true
                            onReward(10, 30, "ما شاء الله! أخلاقك رائعة!", "Wonderful moral choices!")
                        }
                    },
                    containerColor = NoorTeal,
                    lipColor = NoorTealDark,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun HadithRecallQuizView(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onRecordMistake: (String) -> Unit,
    onReward: (Int, Int, String, String) -> Unit,
    onBack: () -> Unit
) {
    val items = remember { IslamicContent.sahihHadiths.shuffled().take(4) }
    var idx by remember { mutableIntStateOf(0) }
    var wrongIdx by remember(idx) { mutableStateOf<Int?>(null) }
    var finished by remember { mutableStateOf(false) }
    val item = items[idx.coerceIn(0, items.lastIndex)]
    val options = if (language.isArabic) item.optionsAr else item.optionsEn

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 700.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        QuizTopBar(language.pick("اختبار الأحاديث", "Hadith Quiz"), NoorTealDark, onBack)

        if (finished) {
            QuizDoneCard(language, onReplay = { idx = 0; finished = false }, onBack = onBack)
        } else {
            BouncyCard(
                containerColor = NoorSoftMint,
                lipColor = NoorTeal.copy(alpha = 0.45f),
                cornerRadius = 26.dp,
                lipHeight = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.verbatimArabic,
                        style = MaterialTheme.typography.titleLarge,
                        color = NoorInk,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = language.pick(item.sourceAr, item.sourceEn),
                        style = MaterialTheme.typography.labelSmall,
                        color = NoorTealDark
                    )
                    HorizontalDivider()
                    Text(
                        text = language.pick(item.quizQuestionAr, item.quizQuestionEn),
                        style = MaterialTheme.typography.headlineSmall,
                        color = NoorInk,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            options.forEachIndexed { oIdx, opt ->
                val isWrong = wrongIdx == oIdx
                BouncyCard(
                    containerColor = if (isWrong) Color(0xFFFFE4E6) else NoorWarmSurface,
                    lipColor = if (isWrong) NoorRose else NoorOutline,
                    cornerRadius = 20.dp,
                    lipHeight = 4.dp,
                    onClick = {
                        if (oIdx == item.correctIndex) {
                            onSpeak(language.pick("بارك الله فيك!", "MashaAllah, correct!"), language.isArabic)
                            if (idx < items.lastIndex) {
                                idx++
                            } else {
                                finished = true
                                onReward(12, 35, "ممتاز! أتقنت اختبارات الأحاديث!", "Hadith quiz champion!")
                            }
                        } else {
                            wrongIdx = oIdx
                            onRecordMistake(language.pick(item.quizQuestionAr, item.quizQuestionEn))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.titleMedium,
                        color = NoorInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun QuizDoneCard(
    language: AppLanguage,
    onReplay: () -> Unit,
    onBack: () -> Unit
) {
    BouncyCard(
        containerColor = NoorSoftLemon,
        lipColor = NoorGoldDark.copy(alpha = 0.45f),
        cornerRadius = 28.dp,
        lipHeight = 5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NoorMascot(size = 86.dp)
            Text(
                text = language.pick("ما شاء الله يا بطل!", "MashaAllah, Superstar!"),
                style = MaterialTheme.typography.headlineLarge,
                color = NoorInk
            )
            Text(
                text = language.pick("أنهيت الاختبار بنجاح وحصلت على نجوم جديدة!", "You finished the quiz and earned shiny new stars!"),
                style = MaterialTheme.typography.bodyLarge,
                color = NoorInkMuted,
                textAlign = TextAlign.Center
            )
            ChunkyButton(
                text = language.pick("العب مجدداً", "Play Again"),
                onClick = onReplay,
                containerColor = NoorMeadow,
                lipColor = NoorMeadowDark,
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text(language.pick("العودة للاختبارات", "Back to Quizzes"))
            }
        }
    }
}
