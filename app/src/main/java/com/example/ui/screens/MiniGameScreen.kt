package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.FormatUtils
import com.example.core.LocalMesgoStrings
import com.example.data.GameScore
import com.example.data.UserProfile
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmptyStatePanel
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GoldReward
import com.example.ui.theme.GradientHeaderBar
import com.example.ui.theme.GradientPrimaryButton
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.SapphirePrimary
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyMist
import com.example.ui.theme.StatusPill
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun MiniGameScreen(
    profile: UserProfile,
    scores: List<GameScore>,
    onScoreRecorded: (playerLabel: String, score: Long, durationSec: Long) -> Unit
) {
    val s = LocalMesgoStrings.current
    var playing by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var score by remember { mutableLongStateOf(0L) }
    var combo by remember { mutableIntStateOf(0) }
    var activeCell by remember { mutableIntStateOf(5) }
    var lastResult by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(playing) {
        if (playing) {
            timeLeft = 30
            score = 0L
            combo = 0
            lastResult = null
            activeCell = Random.nextInt(16)
            while (timeLeft > 0) {
                delay(1000)
                timeLeft -= 1
            }
            playing = false
            lastResult = score
            if (score > 0L) {
                onScoreRecorded(FormatUtils.maskUserLabel(profile.displayCode), score, 30L)
            }
        }
    }

    val todayKey = FormatUtils.todayDateKey()
    val dailyTop = remember(scores, todayKey) {
        scores.filter { it.dateKey == todayKey }.sortedByDescending { it.score }.take(10)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GradientHeaderBar(
            title = s.miniGame,
            subtitle = "Free skill-based Reflex Grid · No wagering"
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Pulse Tap Grid", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Tap glowing cyan tiles fast to build streak combos.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        StatusPill(label = "FREE PLAY", backgroundColor = SuccessSoft, contentColor = SuccessEmerald)
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        GameStatBadge(Icons.Filled.Timer, "${timeLeft}s")
                        GameStatBadge(Icons.Filled.EmojiEvents, "$score Pts")
                        Surface(shape = RoundedCornerShape(10.dp), color = SkyMist) {
                            Text(
                                text = "Streak x${1 + (combo / 5)}",
                                fontFamily = JetBrainsMono,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SapphirePrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4x4 Interactive Reflex Grid
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (row in 0..3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (col in 0..3) {
                                    val idx = row * 4 + col
                                    val isActive = playing && idx == activeCell
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isActive) Brush.linearGradient(listOf(CyanAccent, OceanBlue))
                                                else Brush.linearGradient(listOf(SkyMist, SkyMist))
                                            )
                                            .border(
                                                1.5.dp,
                                                if (isActive) SapphireDeep else SkyBlue.copy(alpha = 0.4f),
                                                RoundedCornerShape(14.dp)
                                            )
                                            .clickable(enabled = playing) {
                                                if (idx == activeCell) {
                                                    combo += 1
                                                    val mult = 1 + (combo / 5)
                                                    score += 10L * mult
                                                    var next = Random.nextInt(16)
                                                    while (next == activeCell) next = Random.nextInt(16)
                                                    activeCell = next
                                                } else {
                                                    combo = 0
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isActive) {
                                            Text("TAP", fontFamily = JetBrainsMono, fontWeight = FontWeight.ExtraBold, color = SurfaceWhite, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (lastResult != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(shape = RoundedCornerShape(12.dp), color = SuccessSoft, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Round Complete! Score saved to leaderboard: $lastResult pts",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = SuccessEmerald,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    GradientPrimaryButton(
                        text = if (playing) "Playing..." else if (lastResult == null) "Start 30s Challenge" else "Play Again",
                        icon = Icons.Filled.PlayArrow,
                        enabled = !playing,
                        onClick = { playing = true },
                        modifier = Modifier.fillMaxWidth().testTag("start_game_button")
                    )
                }
            }

            item {
                Text("Daily Leaderboard ($todayKey)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            if (dailyTop.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Filled.EmojiEvents,
                        title = "No Scores Today",
                        message = "Be the first player to set a top score on today's Pulse Tap leaderboard!"
                    )
                }
            } else {
                itemsIndexed(dailyTop, key = { _, item -> item.id }) { index, entry ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (index == 0) GoldReward.copy(alpha = 0.2f) else SkyMist
                                ) {
                                    Text(
                                        text = "#${index + 1}",
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                        color = if (index == 0) GoldReward else SapphirePrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                Text(
                                    text = "  ${entry.playerLabel}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "${entry.score} pts",
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                color = OceanBlue
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameStatBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Surface(shape = RoundedCornerShape(10.dp), color = SkyMist) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = OceanBlue, modifier = Modifier.padding(end = 4.dp))
            Text(text, fontFamily = JetBrainsMono, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SapphirePrimary)
        }
    }
}
