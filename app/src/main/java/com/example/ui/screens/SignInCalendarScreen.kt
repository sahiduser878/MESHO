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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.FormatUtils
import com.example.core.LocalMesgoStrings
import com.example.data.AppSettings
import com.example.data.DailyCheckin
import com.example.data.UserProfile
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmptyStatePanel
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GoldReward
import com.example.ui.theme.GradientHeaderBar
import com.example.ui.theme.GradientPrimaryButton
import com.example.ui.theme.IconBadge
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.SapphirePrimary
import com.example.ui.theme.SkyMist
import com.example.ui.theme.StatusPill
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.theme.TurquoiseSoft
import com.example.ui.theme.WarningSoft
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private data class AttendanceMilestone(
    val days: Int,
    val rewardPoints: Long
)

private val AttendanceMilestones = listOf(
    AttendanceMilestone(1, 500L),
    AttendanceMilestone(3, 1_000L),
    AttendanceMilestone(7, 2_500L),
    AttendanceMilestone(14, 3_000L),
    AttendanceMilestone(21, 4_000L),
    AttendanceMilestone(28, 5_000L)
)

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
    val istTz = remember { TimeZone.getTimeZone("Asia/Kolkata") }
    val todayKey = FormatUtils.todayDateKey()
    val claimedDates = remember(checkins) { checkins.map { it.dateKey }.toSet() }
    val claimedToday = claimedDates.contains(todayKey)
    val completedToday = if (profile.lastApprovedDate == todayKey) profile.approvedTasksToday else 0L
    val target = settings.dailyCheckinTarget.coerceAtLeast(1L)
    val remaining = (target - completedToday).coerceAtLeast(0L)
    val dailyReward = settings.checkinDefaultReward.coerceAtLeast(120L)
    val eligible = completedToday >= target && !claimedToday

    var monthOffset by remember { mutableIntStateOf(0) }
    val displayCal = remember(monthOffset) {
        Calendar.getInstance(istTz).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val monthLabel = remember(monthOffset) {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).apply { timeZone = istTz }.format(displayCal.time)
    }
    val monthPrefix = remember(monthOffset) {
        SimpleDateFormat("yyyy-MM", Locale.US).apply { timeZone = istTz }.format(displayCal.time)
    }
    val signedInThisMonth = remember(claimedDates, monthPrefix) {
        claimedDates.count { it.startsWith(monthPrefix) }
    }
    val firstDayOffset = displayCal.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Sun
    val daysInMonth = displayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val totalCheckinDays = checkins.size.coerceAtLeast(profile.streakDays.toInt())

    Column(modifier = Modifier.fillMaxSize()) {
        GradientHeaderBar(
            title = s.signCalendar,
            subtitle = "Resets daily at 4:00 AM IST · Reward: $dailyReward Points",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Summary Header
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(
                            icon = Icons.Filled.CalendarMonth,
                            tint = OceanBlue,
                            backgroundColor = SkyMist,
                            size = 54.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daily Attendance",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Signed in for $signedInThisMonth days this month",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        StatusPill(
                            label = if (claimedToday) "Signed In" else if (eligible) "Eligible" else "Locked",
                            backgroundColor = if (claimedToday || eligible) SuccessSoft else SkyMist,
                            contentColor = if (claimedToday || eligible) SuccessEmerald else SapphirePrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Approved tasks: $completedToday / $target",
                            fontFamily = JetBrainsMono,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = OceanBlue
                        )
                        Text(
                            text = if (remaining == 0L) "Target reached!" else "Remaining: $remaining",
                            fontFamily = JetBrainsMono,
                            fontSize = 12.sp,
                            color = if (remaining == 0L) SuccessEmerald else TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (completedToday.toFloat() / target.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = if (completedToday >= target) SuccessEmerald else OceanBlue,
                        trackColor = SkyMist
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    GradientPrimaryButton(
                        text = if (claimedToday) "Signed In Today (+$dailyReward Points)"
                        else "Sign In Now (+$dailyReward Points)",
                        icon = Icons.Filled.CheckCircle,
                        enabled = eligible,
                        loading = isBusy,
                        onClick = onClaim,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("claim_checkin_button")
                    )
                }
            }

            // Full Monthly Calendar Grid
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { monthOffset -= 1 }) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous month",
                                tint = SapphirePrimary
                            )
                        }
                        Text(
                            text = monthLabel,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        IconButton(onClick = { monthOffset += 1 }) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next month",
                                tint = SapphirePrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    val weekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekdays.forEach { day ->
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    val totalCells = firstDayOffset + daysInMonth
                    val rows = (totalCells + 6) / 7
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (c in 0..6) {
                                    val cellIndex = r * 7 + c
                                    val dayNum = cellIndex - firstDayOffset + 1
                                    if (dayNum < 1 || dayNum > daysInMonth) {
                                        Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                    } else {
                                        val dateKey = String.format(Locale.US, "%s-%02d", monthPrefix, dayNum)
                                        val isCompleted = claimedDates.contains(dateKey)
                                        val isToday = dateKey == todayKey
                                        val isFuture = dateKey > todayKey
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    when {
                                                        isCompleted -> OceanBlue
                                                        isFuture -> SkyMist.copy(alpha = 0.45f)
                                                        else -> SurfaceWhite
                                                    }
                                                )
                                                .border(
                                                    width = if (isToday) 2.dp else 1.dp,
                                                    color = when {
                                                        isToday -> SapphirePrimary
                                                        isCompleted -> OceanBlue
                                                        isFuture -> OutlineMist.copy(alpha = 0.5f)
                                                        else -> CyanAccent.copy(alpha = 0.7f)
                                                    },
                                                    shape = RoundedCornerShape(10.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = "$dayNum",
                                                    fontFamily = JetBrainsMono,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isToday || isCompleted) FontWeight.Bold else FontWeight.Medium,
                                                    color = when {
                                                        isCompleted -> SurfaceWhite
                                                        isFuture -> TextMuted
                                                        else -> TextPrimary
                                                    }
                                                )
                                                if (isCompleted) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Check,
                                                        contentDescription = "Completed",
                                                        tint = SurfaceWhite,
                                                        modifier = Modifier.size(10.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(OceanBlue, "Completed")
                        LegendDot(CyanAccent, "Incomplete")
                        LegendDot(OutlineMist, "Future")
                    }
                }
            }

            // 28-Day Milestone Rewards (6 Separate Milestone Cards)
            item {
                Text(
                    text = "28-Day Milestone Rewards",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = "Separate milestone bonuses earned in addition to your daily 120 Points attendance reward.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            items(AttendanceMilestones) { milestone ->
                val reached = totalCheckinDays >= milestone.days
                val progress = (totalCheckinDays.toFloat() / milestone.days.toFloat()).coerceIn(0f, 1f)
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconBadge(
                            icon = Icons.Filled.EmojiEvents,
                            tint = if (reached) GoldReward else OceanBlue,
                            backgroundColor = if (reached) WarningSoft else SkyMist,
                            size = 44.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${milestone.days} ${if (milestone.days == 1) "Day" else "Days"} Milestone",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                StatusPill(
                                    label = if (reached) "Reached" else "Not Reached",
                                    backgroundColor = if (reached) SuccessSoft else TurquoiseSoft,
                                    contentColor = if (reached) SuccessEmerald else TurquoiseAccent
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Bonus: ${FormatUtils.formatPoints(milestone.rewardPoints)} · Progress: ${minOf(totalCheckinDays, milestone.days)}/${milestone.days} days",
                                style = MaterialTheme.typography.bodySmall,
                                color = OceanBlue
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = if (reached) SuccessEmerald else TurquoiseAccent,
                                trackColor = SkyMist
                            )
                        }
                    }
                }
            }

            // Recent Attendance History
            item {
                Text(
                    text = "Attendance History",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
            if (checkins.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Filled.CalendarMonth,
                        title = "No Attendance Claims Yet",
                        message = "Complete $target approved tasks in a reward day (resets 4:00 AM IST) to unlock $dailyReward Points."
                    )
                }
            } else {
                items(checkins, key = { it.id }) { c ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Day ${c.dayNumber} · ${c.dateKey}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    "${c.approvedTasksCount} approved tasks",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Text(
                                "+${FormatUtils.formatPoints(c.rewardPoints)}",
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                color = SuccessEmerald
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
