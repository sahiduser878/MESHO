package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.FormatUtils
import com.example.data.PointTransaction
import com.example.data.ReferralCommission
import com.example.data.ReferralRecord
import com.example.data.UserProfile
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GoldReward
import com.example.ui.theme.GradientHeaderBar
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SapphirePrimary
import com.example.ui.theme.SkyMist
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurquoiseAccent

@Composable
fun PromotionDashboardScreen(
    profile: UserProfile,
    referrals: List<ReferralRecord>,
    commissions: List<ReferralCommission>,
    transactions: List<PointTransaction>,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val todayKey = FormatUtils.todayDateKey()
    val yesterdayKey = FormatUtils.yesterdayDateKey()
    val last7 = remember { FormatUtils.last7DateKeysOrdered() }

    val credited = remember(commissions) { commissions.filter { it.status == "CREDITED" } }
    val totalCommission = credited.sumOf { it.commissionPoints }
    val todayCommission = credited.filter { it.dateKey == todayKey }.sumOf { it.commissionPoints }
    val yesterdayCommission = credited.filter { it.dateKey == yesterdayKey }.sumOf { it.commissionPoints }
    val activeReferrals = referrals.count { it.active }
    val totalPromoPts = maxOf(profile.totalCommission, totalCommission)

    val dailyCommSeries = remember(credited, last7) {
        last7.map { day -> day.takeLast(2) to credited.filter { it.dateKey == day }.sumOf { it.commissionPoints } }
    }
    val dailyTaskSeries = remember(transactions, last7) {
        last7.map { day ->
            day.takeLast(2) to transactions.filter {
                it.dateKey == day && it.type == "TASK_REWARD" && it.points > 0
            }.sumOf { it.points }
        }
    }

    val taskTotal = transactions.filter { it.type == "TASK_REWARD" && it.points > 0 }.sumOf { it.points }
    val checkinTotal = transactions.filter { it.type == "CHECKIN_BONUS" && it.points > 0 }.sumOf { it.points }
    val grandTotal = (taskTotal + totalCommission + checkinTotal).coerceAtLeast(1L)

    Column(modifier = Modifier.fillMaxSize()) {
        GradientHeaderBar(
            title = "Promotion Dashboard",
            subtitle = "Live commission & referral analytics",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 6 Large Stat Cards
            item {
                val stats = listOf(
                    Triple("Total Promotion Points", FormatUtils.formatPoints(totalPromoPts), OceanBlue),
                    Triple("Total Active Referrals", "$activeReferrals", SuccessEmerald),
                    Triple("Total Commission Earned", FormatUtils.formatPoints(totalCommission), SapphirePrimary),
                    Triple("Today's Commission Earned", FormatUtils.formatPoints(todayCommission), TurquoiseAccent),
                    Triple("Yesterday's Commission Earned", FormatUtils.formatPoints(yesterdayCommission), GoldReward),
                    Triple("Total Direct Referrals", "${referrals.size}", OceanBlue)
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    stats.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { (label, value, color) ->
                                GlassCard(
                                    modifier = Modifier.weight(1f),
                                    cornerRadius = 18.dp,
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        value,
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        color = color
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Daily Commission Bar Chart (Last 7 Reward Days)
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                    Text(
                        "Daily Commission Chart (Last 7 Days)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        "Real credited commission records from Firestore",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    SimpleBarChart(
                        data = dailyCommSeries,
                        barColor = TurquoiseAccent
                    )
                }
            }

            // Daily Task Earnings Chart (Last 7 Days)
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                    Text(
                        "Daily Task Points Activity (Last 7 Days)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        "Approved task rewards credited each reward day",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    SimpleBarChart(
                        data = dailyTaskSeries,
                        barColor = OceanBlue
                    )
                }
            }

            // Earnings Breakdown Card
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                    Text(
                        "Reward Source Breakdown",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    BreakdownRow("Task Rewards", taskTotal, grandTotal, OceanBlue)
                    Spacer(modifier = Modifier.height(10.dp))
                    BreakdownRow("Referral Commission", totalCommission, grandTotal, TurquoiseAccent)
                    Spacer(modifier = Modifier.height(10.dp))
                    BreakdownRow("Attendance Bonuses", checkinTotal, grandTotal, GoldReward)
                }
            }
        }
    }
}

@Composable
fun SimpleBarChart(
    data: List<Pair<String, Long>>,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val maxVal = (data.maxOfOrNull { it.second } ?: 0L).coerceAtLeast(1L)
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val count = data.size.coerceAtLeast(1)
            val slotW = size.width / count
            val barW = slotW * 0.56f
            val baseLine = size.height - 6f

            // Background baseline
            drawLine(
                color = SkyMist,
                start = Offset(0f, baseLine),
                end = Offset(size.width, baseLine),
                strokeWidth = 3f
            )

            data.forEachIndexed { i, (_, value) ->
                val ratio = value.toFloat() / maxVal.toFloat()
                val h = (ratio * (baseLine - 16f)).coerceAtLeast(if (value > 0) 10f else 4f)
                val x = i * slotW + (slotW - barW) / 2f
                drawRoundRect(
                    color = if (value > 0) barColor else SkyMist,
                    topLeft = Offset(x, baseLine - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            data.forEach { (label, value) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        label,
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                    if (value > 0) {
                        Text(
                            "$value",
                            fontFamily = JetBrainsMono,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = barColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: Long, total: Long, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            Text(
                FormatUtils.formatPoints(value),
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (value.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = color,
            trackColor = SkyMist
        )
    }
}
