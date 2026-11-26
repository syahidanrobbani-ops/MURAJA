package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AvatarShopCatalog
import com.example.model.Gender
import com.example.model.LeaderboardEntry
import com.example.model.UserProfile
import com.example.ui.components.IslamicAvatarView
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessLight
import com.example.viewmodel.UiState

@Composable
fun LeaderboardScreen(
    profile: UserProfile,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    isCloudMode: Boolean,
    onClaimRankReward: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Peringkat Top 10, 1 = Pencapaian
    val unlockedAchievementCount = AvatarShopCatalog.achievements.count {
        profile.unlockedAchievementIds.contains(it.id)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Top 10 Penghafal") },
                    modifier = Modifier.testTag("tab_leaderboard")
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("Pencapaian ($unlockedAchievementCount/${AvatarShopCatalog.achievements.size})") },
                    modifier = Modifier.testTag("tab_achievements")
                )
            }
        }

        if (selectedTab == 0) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Penghafal Terhebat (Rank #10 - #1)",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = if (isCloudMode) {
                                    "Peringkat Cloud Online • Makin tinggi peringkatmu, makin besar hadiah XP & Koin!"
                                } else {
                                    "Peringkat Lokal Perangkat • Rank #1 mendapat hadiah terbesar hingga Rank #10!"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFD9EDE5)
                            )
                        }
                    }
                }
            }

            when (leaderboardState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Text(
                            text = leaderboardState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                is UiState.Success -> {
                    val top10Descending = leaderboardState.data.take(10)
                    val myIdx = top10Descending.indexOfFirst { it.userId == profile.userId }
                    val myRank = if (myIdx >= 0) myIdx + 1 else null

                    if (myRank != null) {
                        val reward = AvatarShopCatalog.rewardForRank(myRank)
                        if (reward != null) {
                            val isClaimed = profile.unlockedAchievementIds.contains(AvatarShopCatalog.rankRewardId(myRank))
                            item {
                                RankRewardBannerCard(
                                    rank = myRank,
                                    rewardXp = reward.rewardXp,
                                    rewardCoins = reward.rewardCoins,
                                    hasMemorizedAnyVerse = profile.totalAyatMemorized >= 1L,
                                    isClaimed = isClaimed,
                                    onClaim = { onClaimRankReward(myRank) }
                                )
                            }
                        }
                    }

                    // Show Rank #10 up to Rank #1 with tiered rewards visible on each card
                    val rankedList = top10Descending.asReversed()
                    val totalShown = rankedList.size
                    itemsIndexed(rankedList, key = { _, entry -> entry.userId }) { idx, entry ->
                        val rankNumber = totalShown - idx
                        val isMe = entry.userId == profile.userId
                        LeaderboardRowCard(rank = rankNumber, entry = entry, isMe = isMe)
                    }
                }
            }
        } else {
            itemsIndexed(AvatarShopCatalog.achievements, key = { _, a -> a.id }) { _, ach ->
                val isUnlocked = profile.unlockedAchievementIds.contains(ach.id)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isUnlocked) SuccessLight else MaterialTheme.colorScheme.surface
                    ),
                    border = if (isUnlocked) BorderStroke(1.5.dp, SuccessGreen) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isUnlocked) SuccessGreen else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isUnlocked) Icons.Filled.MilitaryTech else Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = if (isUnlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ach.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                ach.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            Surface(shape = RoundedCornerShape(50), color = GoldLight) {
                                Text(
                                    text = "+${ach.rewardXp} XP • +${ach.rewardCoins} Koin",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = GoldDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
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
private fun RankRewardBannerCard(
    rank: Int,
    rewardXp: Long,
    rewardCoins: Long,
    hasMemorizedAnyVerse: Boolean,
    isClaimed: Boolean,
    onClaim: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isClaimed) SuccessLight else GoldLight
        ),
        border = BorderStroke(1.5.dp, if (isClaimed) SuccessGreen else GoldPrimary),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isClaimed) Icons.Filled.CheckCircle else Icons.Filled.CardGiftcard,
                    contentDescription = null,
                    tint = if (isClaimed) SuccessGreen else GoldDark
                )
                Text(
                    text = "Hadiah Peringkat Kamu Saat Ini: Rank #$rank",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isClaimed) SuccessGreen else GoldDark
                )
            }
            Text(
                text = when {
                    isClaimed -> "Hadiah Rank #$rank (+$rewardXp XP & +$rewardCoins Koin) sudah kamu klaim. Naik peringkat lebih tinggi untuk hadiah lebih besar!"
                    !hasMemorizedAnyVerse -> "Hafal minimal 1 ayat terlebih dahulu untuk mengklaim hadiah Rank #$rank (+$rewardXp XP • +$rewardCoins Koin)."
                    else -> "Selamat! Kamu berhak menerima hadiah Rank #$rank sebesar +$rewardXp XP dan +$rewardCoins Koin."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!isClaimed) {
                Button(
                    onClick = onClaim,
                    enabled = hasMemorizedAnyVerse,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldDark,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("claim_rank_reward_button")
                ) {
                    Text("Klaim Hadiah Rank #$rank (+$rewardXp XP • +$rewardCoins Koin)")
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRowCard(
    rank: Int,
    entry: LeaderboardEntry,
    isMe: Boolean
) {
    val rankColor = when (rank) {
        1 -> Color(0xFFD4A843)
        2 -> Color(0xFF8C9BA5)
        3 -> Color(0xFFB87333)
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val rankTextColor = if (rank <= 3) Color.White else MaterialTheme.colorScheme.primary
    val rankReward = AvatarShopCatalog.rewardForRank(rank)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        border = if (rank == 1 || isMe) BorderStroke(1.5.dp, if (rank == 1) GoldPrimary else MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier.fillMaxWidth().testTag("leaderboard_rank_$rank")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = rankColor,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (rank == 1) {
                        Icon(Icons.Filled.Star, contentDescription = "Peringkat 1", tint = Color.White, modifier = Modifier.size(22.dp))
                    } else {
                        Text(
                            text = "#$rank",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = rankTextColor
                        )
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            IslamicAvatarView(
                skinToneId = entry.skinToneId,
                outfitId = entry.equippedOutfitId,
                headwearId = entry.equippedHeadwearId,
                accessoryId = entry.equippedAccessoryId,
                gender = Gender.fromRaw(entry.gender),
                size = 48.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isMe) "${entry.displayName} (Kamu)" else entry.displayName,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Rank #$rank • Level ${entry.level} • ${entry.xp} XP",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (rankReward != null) {
                    Spacer(Modifier.height(4.dp))
                    Surface(shape = RoundedCornerShape(50), color = GoldLight) {
                        Text(
                            text = "Hadiah: +${rankReward.rewardXp} XP • +${rankReward.rewardCoins} Koin",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = GoldDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${entry.totalAyatMemorized} Ayat",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${entry.totalSurahCompleted} Surah",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
