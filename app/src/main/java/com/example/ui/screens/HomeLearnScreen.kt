package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AvatarShopCatalog
import com.example.data.QuranCatalog
import com.example.model.SurahMeta
import com.example.model.SurahProgress
import com.example.model.UserProfile
import com.example.ui.theme.AmiriArabicFontFamily
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessLight

@Composable
fun HomeLearnScreen(
    profile: UserProfile,
    progressList: List<SurahProgress>,
    onStartSurah: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedJuz by remember { mutableIntStateOf(30) }
    val progressMap = remember(progressList) {
        progressList.associateBy { it.surahNumber.toInt() }
    }
    val surahs = remember(selectedJuz) {
        QuranCatalog.allSurahs.filter { it.juz == selectedJuz }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HeroWelcomeBanner(profile = profile)
        }

        item {
            DailyStreakCard(profile = profile)
        }

        item {
            ComboMilestoneStrip(currentStreak = profile.currentStreak)
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = selectedJuz == 30,
                    onClick = { selectedJuz = 30 },
                    label = { Text("Juz 30 (37 Surah)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("filter_juz_30")
                )
                FilterChip(
                    selected = selectedJuz == 29,
                    onClick = { selectedJuz = 29 },
                    label = { Text("Juz 29 (11 Surah)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("filter_juz_29")
                )
            }
        }

        items(surahs, key = { it.number }) { surah ->
            val progress = progressMap[surah.number]
            val isCompleted = profile.completedSurahIds.contains(surah.number.toString())
            SurahPathCard(
                surah = surah,
                progress = progress,
                isCompleted = isCompleted,
                onClick = { onStartSurah(surah.number) }
            )
        }
    }
}

@Composable
private fun HeroWelcomeBanner(profile: UserProfile) {
    val nextMilestone = when {
        profile.level < 3L -> "Level 3 membuka Abjad Hijaiyah Syaikh Aiman"
        profile.level < 5L -> "Level 5 membuka Kursus Murojaah Ayat Salah"
        else -> "Semua fasilitas terbuka! Terus kejar Khatam Juz 29 & 30"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(22.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_mosque_hero),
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
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = RoundedCornerShape(50), color = GoldPrimary) {
                    Text(
                        text = "${profile.totalAyatMemorized} Ayat • ${profile.totalSurahCompleted} Surah",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF17231E),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Column {
                Text(
                    text = "Lanjutkan Hafalanmu!",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = nextMilestone,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD9EDE5)
                )
            }
        }
    }
}

@Composable
private fun DailyStreakCard(profile: UserProfile) {
    val effectiveStreak = AvatarShopCatalog.effectiveDailyStreak(profile)
    val practicedToday = AvatarShopCatalog.hasPracticedToday(profile)
    val nextRewardXp = AvatarShopCatalog.nextDailyRewardPreviewXp(profile)
    val todayBonusXp = if (practicedToday) AvatarShopCatalog.dailyStreakBonusXp(effectiveStreak) else 0L
    val cycleFilledCount = if (effectiveStreak <= 0L) 0 else ((effectiveStreak - 1L) % 7L + 1L).toInt()

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (practicedToday) SuccessLight else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_streak_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (practicedToday) SuccessGreen else Color(0xFFFFEFE6),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (practicedToday) Icons.Filled.CalendarToday else Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = if (practicedToday) Color.White else Color(0xFFD9531E),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Streak Harian: $effectiveStreak Hari",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (practicedToday) SuccessGreen else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Rekor terbaik: ${profile.bestDailyStreak} Hari",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (practicedToday) SuccessGreen else GoldLight
                ) {
                    Text(
                        text = if (practicedToday) "+$todayBonusXp XP Hari Ini" else "+$nextRewardXp XP Hari Ini",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (practicedToday) Color.White else GoldDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = if (practicedToday) {
                    "Alhamdulillah, latihan hari ini selesai! Besok lanjutkan untuk meraih +$nextRewardXp XP."
                } else {
                    "Hafal minimal 1 ayat hari ini untuk menambah streak harian dan meraih +$nextRewardXp XP (maks +50 XP/hari)."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (day in 1..7) {
                    val isFilled = day <= cycleFilledCount
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = when {
                                isFilled -> SuccessGreen
                                day == 7 -> GoldLight
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isFilled) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Hari $day selesai",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        text = "$day",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (day == 7) GoldDark else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (day == 7) "H7+" else "H$day",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComboMilestoneStrip(currentStreak: Long) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GoldLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = GoldDark,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Kombo Koin Hafalan (${currentStreak}x benar beruntun)",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldDark
                )
                Text(
                    text = "+2 XP/ayat • 5 beruntun = +5 Koin • 10 beruntun = +15 Koin • 20 beruntun = +30 Koin",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF6B4E0C)
                )
            }
        }
    }
}

@Composable
private fun SurahPathCard(
    surah: SurahMeta,
    progress: SurahProgress?,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    val passed = if (isCompleted) surah.totalAyahs else (progress?.highestAyahPassed?.toInt() ?: 0)
    val fraction = (passed.toFloat() / surah.totalAyahs.toFloat()).coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("surah_card_${surah.number}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (isCompleted) SuccessLight else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Surah selesai",
                            tint = SuccessGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    } else {
                        Text(
                            text = "${surah.number}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = surah.nameLatin,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = surah.nameArabic,
                        fontFamily = AmiriArabicFontFamily,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "${surah.meaningId} • ${surah.totalAyahs} Ayat (Juz ${surah.juz})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (isCompleted) SuccessGreen else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            Spacer(Modifier.width(12.dp))

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Mulai hafalan ${surah.nameLatin}",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}
