package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.UserProfile
import com.example.model.VerseMistake
import com.example.ui.theme.AmiriArabicFontFamily
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessLight
import com.example.ui.theme.TerracottaError
import com.example.ui.theme.TerracottaLight
import com.example.viewmodel.MurojaahSessionState

@Composable
fun MurojaahScreen(
    profile: UserProfile,
    mistakes: List<VerseMistake>,
    activeSession: MurojaahSessionState?,
    onStartReview: (VerseMistake) -> Unit,
    onSelectOption: (Int) -> Unit,
    onCheckAnswer: () -> Unit,
    onCloseSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeSession != null) {
        MurojaahQuizCard(
            session = activeSession,
            onSelectOption = onSelectOption,
            onCheckAnswer = onCheckAnswer,
            onClose = onCloseSession
        )
        return
    }

    val isUnlocked = profile.level >= 5L
    val activeMistakes = mistakes.filter { !it.resolved }
    val resolvedMistakes = mistakes.filter { it.resolved }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_study_banner),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xE60E4D3B), Color(0x880E4D3B))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = "Kursus Murojaah Ayat",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Perkuat kembali ayat-ayat yang pernah keliru saat setoran",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE7F4EE)
                    )
                }
            }
        }

        if (!isUnlocked) {
            item {
                val progress = (profile.xp.toFloat() / 140f).coerceIn(0f, 1f)
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Terkunci sampai Level 5",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Terbuka di Level 5",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Saat ini Anda berada di Level ${profile.level} (${profile.xp}/140 XP). Hafalkan terus ayat Al-Qur'an untuk membuka fasilitas khusus Murojaah!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = GoldPrimary
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Tercatat ${activeMistakes.size} ayat menunggu dimurojaah saat Level 5 terbuka.",
                            style = MaterialTheme.typography.labelLarge,
                            color = TerracottaError
                        )
                    }
                }
            }
        } else {
            if (activeMistakes.isEmpty() && resolvedMistakes.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Belum Ada Catatan Kesalahan!",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Hafalanmu sangat rapi. Jika ada kekeliruan saat kuis, ayatnya otomatis muncul di sini untuk dimurojaah.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                if (activeMistakes.isNotEmpty()) {
                    item {
                        Text(
                            text = "Perlu Dimurojaah (${activeMistakes.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = TerracottaError
                        )
                    }
                    items(activeMistakes, key = { it.id }) { mistake ->
                        MistakeItemCard(
                            mistake = mistake,
                            onReviewClick = { onStartReview(mistake) }
                        )
                    }
                }
                if (resolvedMistakes.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Sudah Lancar (${resolvedMistakes.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = SuccessGreen
                        )
                    }
                    items(resolvedMistakes, key = { it.id }) { mistake ->
                        MistakeItemCard(
                            mistake = mistake,
                            onReviewClick = { onStartReview(mistake) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MistakeItemCard(
    mistake: VerseMistake,
    onReviewClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${mistake.surahName} • Ayat ${mistake.ayahNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (mistake.resolved) SuccessLight else TerracottaLight
                ) {
                    Text(
                        text = if (mistake.resolved) "Sudah Lancar" else "Salah ${mistake.wrongCount}x",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (mistake.resolved) SuccessGreen else TerracottaError,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = mistake.correctAyahArabic,
                    fontFamily = AmiriArabicFontFamily,
                    fontSize = 21.sp,
                    lineHeight = 36.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onReviewClick,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("review_mistake_${mistake.id}")
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (mistake.resolved) "Latih Ulang" else "Mulai Murojaah (+2 XP)")
            }
        }
    }
}

@Composable
private fun MurojaahQuizCard(
    session: MurojaahSessionState,
    onSelectOption: (Int) -> Unit,
    onCheckAnswer: () -> Unit,
    onClose: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Murojaah: ${session.question.surahName} Ayat ${session.question.targetAyahNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Tutup murojaah")
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (session.question.promptPreviousAyah != null) {
                        Text("Lanjutkan setelah ayat berikut:", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = session.question.promptPreviousAyah.textArabic,
                                fontFamily = AmiriArabicFontFamily,
                                fontSize = 24.sp,
                                lineHeight = 40.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Text(
                            text = "Pilih bacaan Ayat ke-${session.question.targetAyahNumber} Surah ${session.question.surahName} yang tepat:",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            session.question.options.forEach { option ->
                val isSelected = session.selectedOptionAyahNumber == option.numberInSurah
                val isCorrect = option.numberInSurah == session.question.correctAyah.numberInSurah
                val bg = when {
                    session.isAnswerChecked && isCorrect -> SuccessLight
                    session.isAnswerChecked && isSelected && !isCorrect -> TerracottaLight
                    isSelected -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                val border = when {
                    session.isAnswerChecked && isCorrect -> SuccessGreen
                    session.isAnswerChecked && isSelected && !isCorrect -> TerracottaError
                    isSelected -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outline
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !session.isAnswerChecked) { onSelectOption(option.numberInSurah) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = bg),
                    border = BorderStroke(if (isSelected || (session.isAnswerChecked && isCorrect)) 2.dp else 1.dp, border)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = option.textArabic,
                            fontFamily = AmiriArabicFontFamily,
                            fontSize = 22.sp,
                            lineHeight = 36.sp,
                            modifier = Modifier.fillMaxWidth().padding(14.dp)
                        )
                    }
                }
            }

            if (session.isAnswerChecked) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (session.isLastAnswerCorrect) SuccessLight else TerracottaLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (session.isLastAnswerCorrect) {
                            "Alhamdulillah! Ayat ini sudah ditandai lancar (+2 XP)."
                        } else {
                            "Masih keliru. Perhatikan ayat yang berwarna hijau lalu ulangi."
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = if (session.isLastAnswerCorrect) SuccessGreen else TerracottaError,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Button(
                onClick = { if (session.isAnswerChecked) onClose() else onCheckAnswer() },
                enabled = session.selectedOptionAyahNumber != null,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (session.isAnswerChecked) "Selesai Murojaah" else "Periksa Jawaban")
            }
        }
    }
}
