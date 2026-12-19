package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.ChallengePhase
import com.example.core.FormatUtils
import com.example.data.AppSettings
import com.example.data.GameScore
import com.example.data.UserProfile
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanSoft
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
import com.example.ui.theme.WarningSoft
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun MiniGameScreen(
    profile: UserProfile,
    settings: AppSettings = AppSettings(),
    scores: List<GameScore>,
    onScoreRecorded: (playerLabel: String, score: Long, durationSec: Long) -> Unit
) {
    var playing by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var score by remember { mutableLongStateOf(0L) }
    var combo by remember { mutableIntStateOf(0) }
    var activeCell by remember { mutableIntStateOf(5) }
    var lastResult by remember { mutableStateOf<Long?>(null) }
    var showRules by remember { mutableStateOf(false) }
    var countdown by remember { mutableStateOf(FormatUtils.challengeCountdown()) }

    LaunchedEffect(Unit) {
        while (true) {
            countdown = FormatUtils.challengeCountdown()
            delay(1000)
        }
    }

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
        scores.filter { it.dateKey == todayKey }.sortedByDescending { it.score }.take(15)
    }
    val participantCount = remember(dailyTop) { dailyTop.map { it.userId }.toSet().size }

    Column(modifier = Modifier.fillMaxSize()) {
        GradientHeaderBar(
            title = "LINKGO Challenge",
            subtitle = "Free-entry skill challenge · 4:00 AM – 4:00 PM IST"
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Gaming Banner with Live Countdown
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 8.8f)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    if (settings.challengeBannerUrl.isNotBlank() && FormatUtils.isValidSafeHttpUrl(settings.challengeBannerUrl)) {
                        AsyncImage(
                            model = settings.challengeBannerUrl,
                            contentDescription = "LINKGO Challenge Banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.linkgo_challenge_banner),
                            contentDescription = "LINKGO Challenge Arena Banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(SapphireDeep.copy(alpha = 0.85f), Color.Transparent)
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth(0.68f).align(Alignment.CenterStart)) {
                            StatusPill(
                                label = when (countdown.phase) {
                                    ChallengePhase.LIVE -> "LIVE NOW"
                                    ChallengePhase.BEFORE_OPEN -> "OPENING SOON"
                                    ChallengePhase.RESULT_PROCESSING -> "RESULT PROCESSING"
                                },
                                backgroundColor = if (countdown.phase == ChallengePhase.LIVE) SuccessEmerald else CyanAccent.copy(alpha = 0.3f),
                                contentColor = SurfaceWhite
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = countdown.remainingText,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp,
                                color = SurfaceWhite
                            )
                            Text(
                                text = countdown.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyMist
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Fixed Pool: ${FormatUtils.formatPoints(settings.challengeRewardPool)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = CyanSoft
                            )
                        }
                    }
                }
            }

            // Info Row: Participants + Free Entry + Rules
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Groups, contentDescription = null, tint = OceanBlue, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text("$participantCount", fontFamily = JetBrainsMono, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                                Text("Participants", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("FREE", fontFamily = JetBrainsMono, fontWeight = FontWeight.ExtraBold, color = SuccessEmerald)
                            Text("No Point Entry Fee", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        OutlinedButton(
                            onClick = { showRules = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("challenge_rules_button")
                        ) {
                            Icon(Icons.Filled.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Rules", maxLines = 1)
                        }
                    }
                }
            }

            // Skill-Based Reflex Grid
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Skill Reflex Grid", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                            Text("Tap glowing cyan tiles fast to build streak multipliers.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        StatusPill(label = "SKILL BASED", backgroundColor = SuccessSoft, contentColor = SuccessEmerald)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        GameStatBadge(Icons.Filled.Timer, "${timeLeft}s")
                        GameStatBadge(Icons.Filled.EmojiEvents, "$score Score")
                        Surface(shape = RoundedCornerShape(10.dp), color = SkyMist) {
                            Text(
                                text = "Combo x${1 + (combo / 5)}",
                                fontFamily = JetBrainsMono,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SapphirePrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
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
                                                if (isActive) SapphireDeep else SkyBlue.copy(alpha = 0.45f),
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
                                text = "Round complete! Recorded skill score: $lastResult Points",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = SuccessEmerald,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    GradientPrimaryButton(
                        text = if (playing) "Playing..." else if (lastResult == null) "Start Free 30s Challenge" else "Play Again",
                        icon = Icons.Filled.PlayArrow,
                        enabled = !playing,
                        onClick = { playing = true },
                        modifier = Modifier.fillMaxWidth().testTag("start_game_button")
                    )
                }
            }

            // Challenge Leaderboard / History
            item {
                Text(
                    "Challenge History & Rankings ($todayKey)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
            if (dailyTop.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Filled.EmojiEvents,
                        title = "No Participants",
                        message = "No scores recorded for today's challenge yet. The fixed promotional reward budget carries over to the next eligible cycle."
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
                                    color = if (index == 0) WarningSoft else SkyMist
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
                                text = "${entry.score} score",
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

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            containerColor = SurfaceWhite,
            title = { Text("LINKGO Challenge Rules & Policy") },
            text = {
                Text(
                    text = "• Entry Eligibility: 100% free entry for active LINKGO members. No Points are deducted to join.\n" +
                        "• Schedule: Opens 4:00 AM IST, closes 4:00 PM IST daily. Results are verified and published at 4:00 PM IST.\n" +
                        "• Reward Source: Sponsor/admin-funded fixed promotional pool (${FormatUtils.formatPoints(settings.challengeRewardPool)}). Never funded by user entry fees.\n" +
                        "• Scoring: Purely skill-based Reflex Grid scoring with streak multipliers.\n" +
                        "• No Participants: If zero users participate, the budget carries over with no fictitious winners.\n" +
                        "• Disqualification: Automated tapping, tampering, or duplicate accounts lead to removal and audit review.\n" +
                        "• Disputes: Submit a ticket via Customer Support within 24 hours of result publication.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showRules = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun GameStatBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Surface(shape = RoundedCornerShape(10.dp), color = SkyMist) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = OceanBlue, modifier = Modifier.padding(end = 4.dp).size(16.dp))
            Text(text, fontFamily = JetBrainsMono, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SapphirePrimary)
        }
    }
}
