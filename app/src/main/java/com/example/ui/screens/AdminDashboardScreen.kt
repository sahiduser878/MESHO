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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.example.core.FormatUtils
import com.example.data.AppSettings
import com.example.data.UserProfile
import com.example.ui.theme.DangerRose
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GradientHeaderBar
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.StatusPill
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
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
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = null)
                                        Text(" Adjust Pts")
                                    }
                                    Button(
                                        onClick = { adminViewModel.setUserSuspended(u.id, !u.suspended) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (u.suspended) SuccessEmerald else DangerRose
                                        ),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(if (u.suspended) Icons.Filled.CheckCircle else Icons.Filled.Block, contentDescription = null)
                                        Text(if (u.suspended) " Reactivate" else " Suspend")
                                    }
                                }
                            }
                        }
                    }
                }
                "TASKS" -> AdminTasksTab(tasks, busy, adminViewModel)
                "PROOFS" -> AdminProofsTab(submissions, settings, busy, adminViewModel)
                "WITHDRAWALS" -> AdminWithdrawalsTab(withdrawals, busy, adminViewModel)
                "BANNERS" -> AdminBannersAndReferralsTab(referrals, commissions, tickets, adminViewModel)
                "SETTINGS" -> AdminSettingsAndLogsTab(settings, logs, busy, adminViewModel)
            }
        }
    }

    val target = adjustTarget
    if (target != null) {
        var deltaText by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { adjustTarget = null },
            containerColor = SurfaceWhite,
            title = { Text("Adjust Balance (${target.displayCode})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Current: ${FormatUtils.formatPoints(target.balancePoints)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    OutlinedTextField(
                        value = deltaText,
                        onValueChange = { deltaText = it },
                        label = { Text("Delta points (e.g. 60 or -60)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Audit Reason") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val delta = deltaText.trim().toLongOrNull()
                    if (delta != null && delta != 0L) {
                        adminViewModel.adjustUserBalance(target.id, delta, note)
                        adjustTarget = null
                    }
                }) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { adjustTarget = null }) { Text("Cancel") }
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
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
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
    }
}
