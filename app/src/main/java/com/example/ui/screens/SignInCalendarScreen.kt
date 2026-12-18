package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.FormatUtils
import com.example.core.LocalMesgoStrings
import com.example.data.AppSettings
import com.example.data.DailyCheckin
import com.example.data.UserProfile
import com.example.ui.theme.EmptyStatePanel
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GradientHeaderBar
import com.example.ui.theme.GradientPrimaryButton
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.SapphirePrimary
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyMist
import com.example.ui.theme.StatusPill
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@Composable
fun SignInCalendarScreen(
    profile: UserProfile,
    settings: AppSettings,
    checkins: List<DailyCheckin>,
    isBusy: Boolean,
    onClaim: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = LocalMesgoStrings.current
    val todayKey = FormatUtils.todayDateKey()
    val claimedToday = checkins.any { it.dateKey == todayKey }
    val completedToday = if (profile.lastApprovedDate == todayKey) profile.approvedTasksToday else 0L
    val target = settings.dailyCheckinTarget.coerceAtLeast(1L)
    val eligible = completedToday >= target && !claimedToday
    val currentDaySlot = ((profile.streakDays % 7L) + 1L).toInt()

    Column(modifier = Modifier.fillMaxSize()) {
        GradientHeaderBar(
            title = s.signCalendar,
            subtitle = "Today: $todayKey · Streak: ${profile.streakDays} days",
            onBack = onBack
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = WarningAmber)
                            Text(
                                text = " ${profile.streakDays}-Day Streak",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        StatusPill(
                            label = if (claimedToday) "Claimed" else if (eligible) "Unlocked" else "Locked",
                            backgroundColor = if (claimedToday || eligible) SuccessSoft else SkyMist,
                            contentColor = if (claimedToday || eligible) SuccessEmerald else SapphirePrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Approved tasks today: $completedToday / $target",
                        fontFamily = JetBrainsMono,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = OceanBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (completedToday.toFloat() / target.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(999.dp)),
                        color = if (completedToday >= target) SuccessEmerald else OceanBlue,
                        trackColor = SkyMist
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // 7-Day Reward Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (1..7).forEach { day ->
                            val reward = when (day) {
                                1 -> settings.checkinDay1Reward
                                3 -> settings.checkinDay3Reward
                                else -> settings.checkinDefaultReward
                            }
                            val isToday = day == currentDaySlot
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        1.5.dp,
                                        if (isToday) OceanBlue else OutlineMist,
                                        RoundedCornerShape(12.dp)
                                    ),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isToday) SkyMist else SurfaceWhite
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("D$day", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "+$reward",
                                        fontFamily = JetBrainsMono,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isToday) SapphirePrimary else OceanBlue
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    GradientPrimaryButton(
                        text = if (claimedToday) "Already Claimed Today" else "${s.claimReward} (+${
                            when (currentDaySlot) {
                                1 -> settings.checkinDay1Reward
                                3 -> settings.checkinDay3Reward
                                else -> settings.checkinDefaultReward
                            }
                        } Pts)",
                        icon = Icons.Filled.CheckCircle,
                        enabled = eligible,
                        loading = isBusy,
                        onClick = onClaim,
                        modifier = Modifier.fillMaxWidth().testTag("claim_checkin_button")
                    )
                }
            }

            item {
                Text("Check-In History", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            if (checkins.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Filled.CalendarMonth,
                        title = "No Check-Ins Yet",
                        message = "Reach $target approved tasks in a day to unlock your daily sign-in reward."
                    )
                }
            } else {
                items(checkins, key = { it.id }) { c ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Day ${c.dayNumber} · ${c.dateKey}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("${c.approvedTasksCount} tasks completed", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Text("+${c.rewardPoints} Pts", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = SuccessEmerald)
                        }
                    }
                }
            }
        }
    }
}
