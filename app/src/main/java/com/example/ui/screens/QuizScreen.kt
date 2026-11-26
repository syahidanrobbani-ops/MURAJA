package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriArabicFontFamily
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessLight
import com.example.ui.theme.TerracottaError
import com.example.ui.theme.TerracottaLight
import com.example.viewmodel.QuizSessionState

@Composable
fun QuizScreen(
    session: QuizSessionState,
    currentStreak: Long,
    onSelectOption: (Int) -> Unit,
    onCheckAnswer: () -> Unit,
    onNextQuestion: () -> Unit,
    onExitQuiz: () -> Unit
) {
    BackHandler(onBack = onExitQuiz)

    if (session.isCompleted) {
        QuizSummaryView(session = session, onDone = onExitQuiz)
        return
    }

    val question = session.questions[session.currentIndex]
    val progress = ((session.currentIndex + if (session.isAnswerChecked) 1 else 0).toFloat() / session.questions.size.toFloat())
        .coerceIn(0f, 1f)
    var showTranslationHint by remember(question.targetAyahNumber) { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExitQuiz, modifier = Modifier.testTag("quiz_close_button")) {
                    Icon(Icons.Filled.Close, contentDescription = "Keluar kuis")
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "${question.targetAyahNumber}/${question.totalAyahs}",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Surah ${question.surahName} • Ayat ${question.targetAyahNumber}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (currentStreak >= 2) {
                        Surface(shape = RoundedCornerShape(50), color = GoldLight) {
                            Text(
                                text = "${currentStreak}x Kombo",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Prompt card
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (question.promptPreviousAyah != null) {
                            Text(
                                text = "Setelah ayat ke-${question.promptPreviousAyah.numberInSurah} berikut, manakah lanjutan Ayat ke-${question.targetAyahNumber}?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = question.promptPreviousAyah.textArabic,
                                    fontFamily = AmiriArabicFontFamily,
                                    fontSize = 26.sp,
                                    lineHeight = 42.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (question.promptPreviousAyah.translationId.isNotBlank()) {
                                TextButton(onClick = { showTranslationHint = !showTranslationHint }) {
                                    Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (showTranslationHint) "Sembunyikan Arti" else "Lihat Arti Ayat Sebelumnya")
                                }
                                AnimatedVisibility(visible = showTranslationHint) {
                                    Text(
                                        text = "\"${question.promptPreviousAyah.translationId}\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Mulai Surah ${question.surahName}! Pilih Ayat ke-1 yang benar:",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // 4 multiple-choice Arabic options
                question.options.forEachIndexed { idx, option ->
                    val isSelected = session.selectedOptionAyahNumber == option.numberInSurah
                    val isCorrectOption = option.numberInSurah == question.correctAyah.numberInSurah

                    val containerColor = when {
                        session.isAnswerChecked && isCorrectOption -> SuccessLight
                        session.isAnswerChecked && isSelected && !isCorrectOption -> TerracottaLight
                        isSelected -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val borderColor = when {
                        session.isAnswerChecked && isCorrectOption -> SuccessGreen
                        session.isAnswerChecked && isSelected && !isCorrectOption -> TerracottaError
                        isSelected -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.outline
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = !session.isAnswerChecked) {
                                onSelectOption(option.numberInSurah)
                            }
                            .testTag("quiz_option_$idx"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = containerColor),
                        border = BorderStroke(if (isSelected || (session.isAnswerChecked && isCorrectOption)) 2.dp else 1.dp, borderColor)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = option.textArabic,
                                    fontFamily = AmiriArabicFontFamily,
                                    fontSize = 23.sp,
                                    lineHeight = 38.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (session.isAnswerChecked && isCorrectOption && option.translationId.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = option.translationId,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SuccessGreen
                                )
                            }
                        }
                    }
                }

                // Feedback banner
                AnimatedVisibility(visible = session.isAnswerChecked) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (session.isLastAnswerCorrect) SuccessLight else TerracottaLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (session.isLastAnswerCorrect) {
                                    "MasyaAllah, Benar! (+2 XP)"
                                } else {
                                    "Belum tepat — Ayat ini dicatat ke daftar Murojaah."
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (session.isLastAnswerCorrect) SuccessGreen else TerracottaError
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = {
                        if (session.isAnswerChecked) onNextQuestion() else onCheckAnswer()
                    },
                    enabled = session.selectedOptionAyahNumber != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("quiz_action_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (session.isAnswerChecked && !session.isLastAnswerCorrect) {
                            TerracottaError
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                ) {
                    Text(
                        text = if (!session.isAnswerChecked) {
                            "Periksa Jawaban"
                        } else if (session.currentIndex + 1 < session.questions.size) {
                            "Ayat Berikutnya"
                        } else {
                            "Selesaikan Surah"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun QuizSummaryView(
    session: QuizSessionState,
    onDone: () -> Unit
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = GoldDark,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Alhamdulillah! Surah ${session.surahMeta.nameLatin} Selesai",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (session.sessionMistakeCount == 0) {
                        "Hafalan lancar tanpa kesalahan! Bonus +10 Koin ditambahkan."
                    } else {
                        "Terus murojaah ${session.sessionMistakeCount} ayat yang masih perlu diperkuat."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatMini("Benar", "${session.sessionCorrectCount}/${session.questions.size}")
                        StatMini("XP", "+${session.sessionXpEarned}")
                        StatMini("Koin", "+${session.sessionCoinsEarned}")
                    }
                }
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onDone,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("quiz_summary_done_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Kembali ke Daftar Surah", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun StatMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
