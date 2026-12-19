package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.core.FormatUtils
import com.example.data.AppSettings
import com.example.data.UserProfile
import com.example.ui.theme.DangerRose
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GoldReward
import com.example.ui.theme.GradientHeaderBar
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.StatusPill
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.AdminViewModel

@Composable
fun AdminDashboardScreen(
    adminViewModel: AdminViewModel,
    settings: AppSettings,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val users by adminViewModel.users.collectAsStateWithLifecycle()
    val tasks by adminViewModel.tasks.collectAsStateWithLifecycle()
    val submissions by adminViewModel.submissions.collectAsStateWithLifecycle()
    val withdrawals by adminViewModel.withdrawals.collectAsStateWithLifecycle()
    val referrals by adminViewModel.referrals.collectAsStateWithLifecycle()
    val commissions by adminViewModel.commissions.collectAsStateWithLifecycle()
    val tickets by adminViewModel.tickets.collectAsStateWithLifecycle()
    val logs by adminViewModel.auditLogs.collectAsStateWithLifecycle()
    val feedback by adminViewModel.feedback.collectAsStateWithLifecycle()
    val busy by adminViewModel.busy.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("OVERVIEW") }
    var userSearch by remember { mutableStateOf("") }
    var adjustTarget by remember { mutableStateOf<UserProfile?>(null) }
    var warningTarget by remember { mutableStateOf<UserProfile?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        if (!feedback.isNullOrBlank()) {
            snackbarHostState.showSnackbar(feedback!!)
            adminViewModel.clearFeedback()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            GradientHeaderBar(
                title = "Admin Dashboard",
                subtitle = "Role-verified platform management",
                onBack = onBack
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    "OVERVIEW" to "Overview",
                    "PROOFS" to "Proofs (${submissions.count { it.status == "PENDING" }})",
                    "TASKS" to "Tasks (${tasks.size})",
                    "WITHDRAWALS" to "Withdrawals (${withdrawals.count { it.status == "PENDING" }})",
                    "USERS" to "Users (${users.size})",
                    "BANNERS" to "Banners & Ref",
                    "SETTINGS" to "Settings & Logs"
                )
                items(tabs) { (key, label) ->
                    FilterChip(
                        selected = activeTab == key,
                        onClick = { activeTab = key },
                        label = { Text(label, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OceanBlue,
                            selectedLabelColor = SurfaceWhite
                        ),
                        modifier = Modifier.testTag("admin_tab_$key")
                    )
                }
            }

            when (activeTab) {
                "OVERVIEW" -> AdminOverviewContent(users, submissions, withdrawals, commissions)
                "USERS" -> {
                    val filtered = users.filter {
                        userSearch.isBlank() ||
                            it.displayCode.contains(userSearch, ignoreCase = true) ||
                            it.mobileNumber.contains(userSearch) ||
                            it.email.contains(userSearch, ignoreCase = true)
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            OutlinedTextField(
                                value = userSearch,
                                onValueChange = { userSearch = it },
                                label = { Text("Search User ID, Mobile, or Email") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        items(filtered, key = { it.id }) { u ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${u.displayCode} · ${u.displayName}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text("Mobile: ${u.mobileNumber.ifBlank { "Pending" }} · Ref: ${u.referralCode}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Text(
                                            "Balance: ${FormatUtils.formatPoints(u.balancePoints)} · Tasks today: ${u.approvedTasksToday}",
                                            fontFamily = JetBrainsMono,
                                            fontSize = 11.sp,
                                            color = OceanBlue
                                        )
                                        if (u.warningCount > 0 || u.warningMessage.isNotBlank()) {
                                            Text(
                                                "Warnings: ${u.warningCount}${if (u.warningMessage.isNotBlank()) " · Active: ${u.warningMessage}" else ""}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = WarningAmber
                                            )
                                        }
                                    }
                                    StatusPill(
                                        label = if (u.suspended) "Suspended" else "Active",
                                        backgroundColor = if (u.suspended) DangerSoft else SuccessSoft,
                                        contentColor = if (u.suspended) DangerRose else SuccessEmerald
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { adjustTarget = u },
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = null)
                                        Text(" Points", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { warningTarget = u },
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("warn_user_${u.displayCode}")
                                    ) {
                                        Icon(Icons.Filled.Warning, contentDescription = null, tint = WarningAmber)
                                        Text(" Warn", color = WarningAmber, maxLines = 1)
                                    }
                                    Button(
                                        onClick = { adminViewModel.setUserSuspended(u.id, !u.suspended) },
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (u.suspended) SuccessEmerald else DangerRose
                                        ),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(if (u.suspended) Icons.Filled.CheckCircle else Icons.Filled.Block, contentDescription = null)
                                        Text(if (u.suspended) " Unban" else " Ban", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
                "TASKS" -> AdminTasksTab(tasks, users, busy, adminViewModel)
                "PROOFS" -> AdminProofsTab(submissions, settings, busy, adminViewModel)
                "WITHDRAWALS" -> AdminWithdrawalsTab(withdrawals, busy, adminViewModel)
                "BANNERS" -> AdminBannersAndReferralsTab(referrals, commissions, tickets, adminViewModel)
                "SETTINGS" -> AdminSettingsAndLogsTab(settings, logs, busy, adminViewModel)
            }
        }
    }

    val target = adjustTarget
    if (target != null) {
        var mode by remember(target.id) { mutableStateOf("ADD") }
        var amountText by remember(target.id) { mutableStateOf("") }
        var note by remember(target.id) { mutableStateOf("") }
        val amount = amountText.trim().toLongOrNull() ?: 0L
        val signedDelta = if (mode == "ADD") amount else -amount
        val exceedsBalance = mode == "DEDUCT" && amount > target.balancePoints
        val projectedBalance = target.balancePoints + signedDelta
        val isValid = amount > 0L && note.trim().isNotEmpty() && !exceedsBalance

        AlertDialog(
            onDismissRequest = { adjustTarget = null },
            containerColor = SurfaceWhite,
            title = { Text("Adjust Points (${target.displayCode})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Current Balance: ${FormatUtils.formatPoints(target.balancePoints)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = mode == "ADD",
                            onClick = { mode = "ADD" },
                            label = { Text("+ Add Points") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SuccessEmerald,
                                selectedLabelColor = SurfaceWhite
                            ),
                            modifier = Modifier.weight(1f).testTag("adjust_mode_add")
                        )
                        FilterChip(
                            selected = mode == "DEDUCT",
                            onClick = { mode = "DEDUCT" },
                            label = { Text("- Deduct Points") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DangerRose,
                                selectedLabelColor = SurfaceWhite
                            ),
                            modifier = Modifier.weight(1f).testTag("adjust_mode_deduct")
                        )
                    }
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                        label = { Text("Points Amount (positive)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("adjust_amount_input")
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { if (it.length <= 250) note = it },
                        label = { Text("Reason (Required for Audit)") },
                        isError = note.isBlank(),
                        supportingText = {
                            if (note.isBlank()) {
                                Text("Please enter a mandatory reason.", color = DangerRose)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("adjust_reason_input")
                    )
                    if (exceedsBalance) {
                        Text(
                            "Deduction cannot exceed ${FormatUtils.formatPoints(target.balancePoints)}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = DangerRose
                        )
                    } else if (amount > 0L) {
                        Text(
                            "New Balance Preview: ${FormatUtils.formatPoints(projectedBalance)}",
                            fontFamily = JetBrainsMono,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (mode == "ADD") SuccessEmerald else DangerRose
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = isValid,
                    onClick = {
                        adminViewModel.adjustUserBalance(target.id, signedDelta, note.trim())
                        adjustTarget = null
                    },
                    modifier = Modifier.testTag("adjust_apply_button")
                ) {
                    Text(
                        if (mode == "ADD") "Add Points" else "Deduct Points",
                        color = if (isValid) (if (mode == "ADD") SuccessEmerald else DangerRose) else TextSecondary
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { adjustTarget = null }) { Text("Cancel") }
            }
        )
    }

    val wTarget = warningTarget
    if (wTarget != null) {
        var warnMsg by remember(wTarget.id) { mutableStateOf(wTarget.warningMessage) }
        val presets = listOf(
            "Fake proof screenshot uploaded",
            "Multiple account policy violation",
            "Repeated invalid submissions"
        )
        AlertDialog(
            onDismissRequest = { warningTarget = null },
            containerColor = SurfaceWhite,
            icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = WarningAmber) },
            title = { Text("Send Warning (${wTarget.displayCode})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Warnings sent: ${wTarget.warningCount} · Warn user before suspending.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    presets.forEach { preset ->
                        FilterChip(
                            selected = warnMsg == preset,
                            onClick = { warnMsg = preset },
                            label = { Text(preset, maxLines = 1) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = warnMsg,
                        onValueChange = { if (it.length <= 350) warnMsg = it },
                        label = { Text("Warning Message to User") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("warning_message_input")
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (wTarget.warningMessage.isNotBlank()) {
                        TextButton(
                            onClick = {
                                adminViewModel.clearUserWarning(wTarget.id)
                                warningTarget = null
                            }
                        ) { Text("Clear", color = OceanBlue) }
                    }
                    Button(
                        enabled = warnMsg.trim().length >= 3,
                        onClick = {
                            adminViewModel.sendUserWarning(wTarget.id, warnMsg.trim())
                            warningTarget = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WarningAmber),
                        modifier = Modifier.testTag("send_warning_button")
                    ) { Text("Send Warning", color = SurfaceWhite) }
                }
            },
            dismissButton = {
                TextButton(onClick = { warningTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AdminOverviewContent(
    users: List<UserProfile>,
    submissions: List<com.example.data.TaskSubmission>,
    withdrawals: List<com.example.data.WithdrawalRequest>,
    commissions: List<com.example.data.ReferralCommission>
) {
    val today = FormatUtils.todayDateKey()
    val last7 = remember { FormatUtils.last7DateKeysOrdered() }
    val stats = listOf(
        "Registered Users" to users.size.toString(),
        "Active Users" to users.count { !it.suspended }.toString(),
        "Total Points Issued" to FormatUtils.formatPoints(users.sumOf { it.totalEarned }),
        "Total Submissions" to submissions.size.toString(),
        "Pending Proofs" to submissions.count { it.status == "PENDING" }.toString(),
        "Approved Tasks" to submissions.count { it.status == "APPROVED" }.toString(),
        "Rejected Tasks" to submissions.count { it.status == "REJECTED" }.toString(),
        "Pending Withdrawals" to withdrawals.count { it.status == "PENDING" }.toString(),
        "Completed Withdrawals" to withdrawals.count { it.status == "PAID" }.toString(),
        "Referral Commission" to FormatUtils.formatPoints(commissions.filter { it.status == "CREDITED" }.sumOf { it.commissionPoints }),
        "Today Active" to users.count { it.lastApprovedDate == today }.toString()
    )

    val dailyCommSeries = remember(commissions, last7) {
        val credited = commissions.filter { it.status == "CREDITED" }
        last7.map { day -> day.takeLast(2) to credited.filter { it.dateKey == day }.sumOf { it.commissionPoints } }
    }
    val submissionStatusSeries = remember(submissions) {
        listOf(
            "Pending" to submissions.count { it.status == "PENDING" }.toLong(),
            "Approved" to submissions.count { it.status == "APPROVED" }.toLong(),
            "Rejected" to submissions.count { it.status == "REJECTED" }.toLong()
        )
    }
    val withdrawalStatusSeries = remember(withdrawals) {
        listOf(
            "Pending" to withdrawals.count { it.status == "PENDING" }.toLong(),
            "Approved" to withdrawals.count { it.status == "APPROVED" }.toLong(),
            "Paid" to withdrawals.count { it.status == "PAID" }.toLong(),
            "Rejected" to withdrawals.count { it.status == "REJECTED" }.toLong()
        )
    }
    val dailyWithdrawalSeries = remember(withdrawals, last7) {
        last7.map { day -> day.takeLast(2) to withdrawals.filter { it.dateKey == day }.sumOf { it.requestedPoints } }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(stats.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { (label, value) ->
                    GlassCard(modifier = Modifier.weight(1f)) {
                        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            value,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = if (label.contains("Pending")) WarningAmber else OceanBlue
                        )
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        // Compact 2x2 Trading-Style Charts Grid
        item {
            Text(
                "Live Trading Analytics",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CompactTradingChartCard(
                    modifier = Modifier.weight(1f),
                    title = "Commissions",
                    subtitle = "7d IST",
                    metric = "${dailyCommSeries.sumOf { it.second }}",
                    data = dailyCommSeries,
                    lineColor = TurquoiseAccent
                )
                CompactTradingChartCard(
                    modifier = Modifier.weight(1f),
                    title = "Withdraw Vol.",
                    subtitle = "7d Points",
                    metric = "${dailyWithdrawalSeries.sumOf { it.second }}",
                    data = dailyWithdrawalSeries,
                    lineColor = GoldReward
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CompactTradingChartCard(
                    modifier = Modifier.weight(1f),
                    title = "Task Proofs",
                    subtitle = "Status",
                    metric = "${submissions.size}",
                    data = submissionStatusSeries,
                    lineColor = OceanBlue
                )
                CompactTradingChartCard(
                    modifier = Modifier.weight(1f),
                    title = "Payouts",
                    subtitle = "Status",
                    metric = "${withdrawals.size}",
                    data = withdrawalStatusSeries,
                    lineColor = SuccessEmerald
                )
            }
        }
    }
}

@Composable
private fun CompactTradingChartCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    metric: String,
    data: List<Pair<String, Long>>,
    lineColor: Color
) {
    GlassCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, color = TextPrimary, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
            }
            Text(
                metric,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = lineColor,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        TradingAreaChart(data = data, lineColor = lineColor)
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(data.firstOrNull()?.first.orEmpty(), fontFamily = JetBrainsMono, fontSize = 9.sp, color = TextSecondary)
            Text(data.lastOrNull()?.first.orEmpty(), fontFamily = JetBrainsMono, fontSize = 9.sp, color = TextSecondary)
        }
    }
}

@Composable
private fun TradingAreaChart(
    data: List<Pair<String, Long>>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val maxVal = (data.maxOfOrNull { it.second } ?: 0L).coerceAtLeast(1L)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(74.dp)
    ) {
        val w = size.width
        val h = size.height
        val padY = 8f
        val usableH = (h - padY * 2f).coerceAtLeast(10f)

        // Subtle horizontal trading grid lines
        for (i in 0..2) {
            val gy = padY + usableH * (i / 2f)
            drawLine(
                color = lineColor.copy(alpha = 0.14f),
                start = Offset(0f, gy),
                end = Offset(w, gy),
                strokeWidth = 1.5f
            )
        }

        if (data.isEmpty()) return@Canvas
        val stepX = if (data.size > 1) w / (data.size - 1) else w
        val points = data.mapIndexed { idx, (_, value) ->
            val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
            Offset(x = idx * stepX, y = h - padY - ratio * usableH)
        }

        if (points.size >= 2) {
            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val prev = points[i - 1]
                    val curr = points[i]
                    val midX = (prev.x + curr.x) / 2f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, h)
                lineTo(points.first().x, h)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.32f), lineColor.copy(alpha = 0.02f)),
                    startY = 0f,
                    endY = h
                )
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // Glow dot markers
        points.forEachIndexed { idx, pt ->
            if (idx == points.lastIndex || data[idx].second == maxVal) {
                drawCircle(color = lineColor.copy(alpha = 0.25f), radius = 10f, center = pt)
                drawCircle(color = lineColor, radius = 5f, center = pt)
            } else {
                drawCircle(color = lineColor, radius = 3.5f, center = pt)
            }
        }
    }
}
