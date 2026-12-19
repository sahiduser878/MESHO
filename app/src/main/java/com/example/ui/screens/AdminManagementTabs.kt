package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.FormatUtils
import com.example.data.AdminAuditLog
import com.example.data.AppSettings
import com.example.data.ReferralCommission
import com.example.data.ReferralRecord
import com.example.data.SupportTicket
import com.example.data.TaskItem
import com.example.data.TaskSubmission
import com.example.data.WithdrawalRequest
import com.example.ui.theme.DangerRose
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GradientPrimaryButton
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.StatusPill
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningSoft
import com.example.viewmodel.AdminViewModel

@Composable
fun AdminTasksTab(tasks: List<TaskItem>, busy: Boolean, vm: AdminViewModel) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showBulkDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GradientPrimaryButton(
                    text = "Add Task",
                    icon = Icons.Filled.Add,
                    onClick = { showAddDialog = true },
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = { showBulkDialog = true },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Bulk Import")
                }
            }
        }
        items(tasks, key = { it.id }) { t ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${t.taskCode} · ${t.category}", fontFamily = JetBrainsMono, fontSize = 11.sp, color = OceanBlue)
                        Text(t.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("${t.rewardPoints} Points · ${t.assignmentType}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Switch(
                        checked = t.active,
                        onCheckedChange = { vm.toggleTaskActive(t.id, it) }
                    )
                    IconButton(onClick = { vm.deleteTask(t.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete task", tint = DangerRose)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var code by remember { mutableStateOf(FormatUtils.generateShortId("LGT")) }
        var category by remember { mutableStateOf("WEBSITE") }
        var url by remember { mutableStateOf("https://") }
        var desc by remember { mutableStateOf("") }
        var reward by remember { mutableStateOf("15") }
        var assignUid by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Create New Task") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Task ID") }, singleLine = true)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task Title") }, singleLine = true)
                    OutlinedTextField(value = category, onValueChange = { category = it.uppercase() }, label = { Text("Category (WEBSITE / WHATSAPP / PROMO)") }, singleLine = true)
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Website URL (https://...)") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description / Instructions") }, maxLines = 2)
                    OutlinedTextField(value = reward, onValueChange = { reward = it.filter { c -> c.isDigit() } }, label = { Text("Reward Points") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(value = assignUid, onValueChange = { assignUid = it }, label = { Text("Specific User UID (blank = ALL)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(enabled = !busy && title.isNotBlank(), onClick = {
                    vm.saveTask(
                        existingId = null,
                        taskCode = code,
                        title = title,
                        category = category,
                        description = desc.ifBlank { "Complete the task and upload screenshot proof." },
                        instructions = desc,
                        url = url,
                        logoUrl = "",
                        rewardPoints = reward.toLongOrNull() ?: 15L,
                        dailyLimit = 100L,
                        assignmentType = if (assignUid.isBlank()) "ALL" else "SPECIFIC",
                        assignedUserId = assignUid,
                        active = true
                    ) { showAddDialog = false }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }

    if (showBulkDialog) {
        var rawLines by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("WEBSITE") }
        var reward by remember { mutableStateOf("15") }
        AlertDialog(
            onDismissRequest = { showBulkDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Bulk Import Tasks (Up to 100)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("One per line: Title | https://example.com", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    OutlinedTextField(value = category, onValueChange = { category = it.uppercase() }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(value = reward, onValueChange = { reward = it.filter { c -> c.isDigit() } }, label = { Text("Reward Points") }, singleLine = true)
                    OutlinedTextField(value = rawLines, onValueChange = { rawLines = it }, label = { Text("Task Lines") }, minLines = 5)
                }
            },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    vm.bulkAddTasks(rawLines, category, reward.toLongOrNull() ?: 15L) { showBulkDialog = false }
                }) { Text("Import") }
            },
            dismissButton = { TextButton(onClick = { showBulkDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminProofsTab(submissions: List<TaskSubmission>, settings: AppSettings, busy: Boolean, vm: AdminViewModel) {
    var rejectTarget by remember { mutableStateOf<TaskSubmission?>(null) }
    var rejectReason by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(submissions, key = { it.id }) { sub ->
            val bitmap = remember(sub.proofPreviewBase64) { FormatUtils.decodeBase64ToBitmap(sub.proofPreviewBase64) }
            val (bg, fg) = when (sub.status) {
                "APPROVED" -> SuccessSoft to SuccessEmerald
                "REJECTED" -> DangerSoft to DangerRose
                else -> WarningSoft to WarningAmber
            }
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${sub.taskCode} · ${sub.taskTitle}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("User: ${sub.userDisplayCode} · +${sub.rewardPoints} Points", fontFamily = JetBrainsMono, fontSize = 11.sp, color = OceanBlue)
                    }
                    StatusPill(sub.status, bg, fg)
                }
                if (bitmap != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Task proof preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(12.dp))
                    )
                }
                if (sub.proofNote.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Note: ${sub.proofNote}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                if (sub.status == "PENDING") {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { vm.approveSubmission(sub, settings) },
                            enabled = !busy,
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Approve") }
                        Button(
                            onClick = { rejectTarget = sub; rejectReason = "" },
                            enabled = !busy,
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRose),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Reject") }
                    }
                }
            }
        }
    }

    val rTarget = rejectTarget
    if (rTarget != null) {
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
            containerColor = SurfaceWhite,
            title = { Text("Reject Proof (${rTarget.taskCode})") },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = { Text("Rejection Reason") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.rejectSubmission(rTarget, rejectReason)
                    rejectTarget = null
                }) { Text("Reject", color = DangerRose) }
            },
            dismissButton = { TextButton(onClick = { rejectTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminWithdrawalsTab(withdrawals: List<WithdrawalRequest>, busy: Boolean, vm: AdminViewModel) {
    var payTarget by remember { mutableStateOf<WithdrawalRequest?>(null) }
    var refInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(withdrawals, key = { it.id }) { wd ->
            val (bg, fg) = when (wd.status) {
                "PAID", "APPROVED" -> SuccessSoft to SuccessEmerald
                "REJECTED" -> DangerSoft to DangerRose
                else -> WarningSoft to WarningAmber
            }
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${wd.withdrawalId} · ${wd.userDisplayCode}", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = TextPrimary)
                    StatusPill(wd.status, bg, fg)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Payable: ${FormatUtils.formatInrAmount(wd.inrAmount)} (${wd.requestedPoints} Points, fee ${wd.feePoints})", style = MaterialTheme.typography.bodySmall, color = OceanBlue)
                Text("Bank: ${wd.bankName} · ${wd.accountHolderName}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text("A/C: ${wd.accountNumber} · IFSC: ${wd.ifscCode} · Ph: ${wd.phoneNumber}", fontFamily = JetBrainsMono, fontSize = 11.sp, color = TextSecondary)

                if (wd.status == "PENDING" || wd.status == "APPROVED") {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (wd.status == "PENDING") {
                            Button(
                                onClick = { vm.updateWithdrawalStatus(wd, "APPROVED", "Approved by admin") },
                                enabled = !busy,
                                colors = ButtonDefaults.buttonColors(containerColor = OceanBlue),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Approve") }
                        }
                        Button(
                            onClick = { payTarget = wd; refInput = "" },
                            enabled = !busy,
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Mark Paid") }
                        Button(
                            onClick = { vm.updateWithdrawalStatus(wd, "REJECTED", "Rejected by admin") },
                            enabled = !busy,
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRose),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Reject") }
                    }
                }
            }
        }
    }

    val pTarget = payTarget
    if (pTarget != null) {
        AlertDialog(
            onDismissRequest = { payTarget = null },
            containerColor = SurfaceWhite,
            title = { Text("Mark Withdrawal Paid") },
            text = {
                OutlinedTextField(
                    value = refInput,
                    onValueChange = { refInput = it },
                    label = { Text("UTR / Bank Payment Reference") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.updateWithdrawalStatus(pTarget, "PAID", "Paid via Bank Transfer", refInput)
                    payTarget = null
                }) { Text("Confirm Paid") }
            },
            dismissButton = { TextButton(onClick = { payTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminBannersAndReferralsTab(
    referrals: List<ReferralRecord>,
    commissions: List<ReferralCommission>,
    tickets: List<SupportTicket>,
    vm: AdminViewModel
) {
    var placement by remember { mutableStateOf("HOME") }
    var bannerTitle by remember { mutableStateOf("Complete Daily Tasks") }
    var bannerSub by remember { mutableStateOf("Earn rewards with verified screenshots") }
    var bannerImageUrl by remember { mutableStateOf("") }
    var bannerLinkUrl by remember { mutableStateOf("") }
    var bannerActive by remember { mutableStateOf(true) }
    var popupHeading by remember { mutableStateOf("Welcome to LinkGo Task!") }
    var popupDesc by remember { mutableStateOf("Complete 40 approved tasks daily to unlock your attendance bonus.") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Banner Manager", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Select placement and configure image or destination link URL.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("HOME", "REFERRAL", "POPUP").forEach { key ->
                        FilterChip(
                            selected = placement == key,
                            onClick = { placement = key },
                            label = { Text(key, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OceanBlue,
                                selectedLabelColor = SurfaceWhite
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = bannerTitle, onValueChange = { bannerTitle = it }, label = { Text("Heading / Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = bannerSub, onValueChange = { bannerSub = it }, label = { Text("Subtitle") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = bannerImageUrl, onValueChange = { bannerImageUrl = it }, label = { Text("Image URL (https://..., optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = bannerLinkUrl, onValueChange = { bannerLinkUrl = it }, label = { Text("Destination Link URL (https://..., optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Banner Active", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Switch(checked = bannerActive, onCheckedChange = { bannerActive = it })
                }
                Spacer(modifier = Modifier.height(8.dp))
                GradientPrimaryButton(
                    text = "Save $placement Banner",
                    onClick = {
                        vm.saveBanner(placement, bannerTitle, bannerSub, bannerImageUrl, bannerLinkUrl, bannerActive)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("First-Login Popup Announcement", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = popupHeading, onValueChange = { popupHeading = it }, label = { Text("Heading") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = popupDesc, onValueChange = { popupDesc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                GradientPrimaryButton(
                    text = "Publish New Popup",
                    onClick = { vm.publishAnnouncement(popupHeading, popupDesc, "Official LinkGo Task Update", "", true) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item {
            Text("Referral Commissions (${commissions.size} · ${referrals.size} links)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
        items(commissions, key = { it.id }) { com ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${com.commissionId} · +${com.commissionPoints} Points", fontFamily = JetBrainsMono, fontSize = 12.sp, color = TextPrimary)
                        Text("Source: ${com.sourceTransactionId} (${com.commissionPercent}%)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    if (com.status == "CREDITED") {
                        TextButton(onClick = { vm.reverseCommission(com) }) {
                            Text("Reverse", color = DangerRose)
                        }
                    } else {
                        StatusPill("REVERSED", DangerSoft, DangerRose)
                    }
                }
            }
        }
        if (tickets.isNotEmpty()) {
            item { Text("Support Tickets (${tickets.size})", style = MaterialTheme.typography.titleMedium, color = TextPrimary) }
            items(tickets, key = { it.id }) { t ->
                var reply by remember { mutableStateOf(t.adminReply) }
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("${t.userDisplayCode}: ${t.subject}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text(t.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = reply, onValueChange = { reply = it }, label = { Text("Admin Reply") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = { vm.replyToTicket(t.id, reply, "REPLIED") },
                        colors = ButtonDefaults.buttonColors(containerColor = OceanBlue),
                        modifier = Modifier.height(48.dp)
                    ) { Text("Send Reply") }
                }
            }
        }
    }
}

@Composable
fun AdminSettingsAndLogsTab(
    settings: AppSettings,
    logs: List<AdminAuditLog>,
    busy: Boolean,
    vm: AdminViewModel
) {
    var minWd by remember(settings.minWithdrawalPoints) { mutableStateOf(settings.minWithdrawalPoints.toString()) }
    var fee by remember(settings.withdrawalFeePoints) { mutableStateOf(settings.withdrawalFeePoints.toString()) }
    var rate by remember(settings.pointsPerRupee) { mutableStateOf(settings.pointsPerRupee.toString()) }
    var refPct by remember(settings.referralCommissionPercent) { mutableStateOf(settings.referralCommissionPercent.toString()) }
    var attendanceTarget by remember(settings.dailyCheckinTarget) { mutableStateOf(settings.dailyCheckinTarget.toString()) }
    var attendanceReward by remember(settings.checkinDefaultReward) { mutableStateOf(settings.checkinDefaultReward.toString()) }
    var challengePool by remember(settings.challengeRewardPool) { mutableStateOf(settings.challengeRewardPool.toString()) }
    var challengeBannerUrl by remember(settings.challengeBannerUrl) { mutableStateOf(settings.challengeBannerUrl) }
    var tgChannel by remember(settings.telegramChannelUrl) { mutableStateOf(settings.telegramChannelUrl) }
    var groupUrl by remember(settings.communityGroupUrl) { mutableStateOf(settings.communityGroupUrl) }
    var supportUrl by remember(settings.customerServiceUrl) { mutableStateOf(settings.customerServiceUrl) }
    var maintenance by remember(settings.maintenanceMode) { mutableStateOf(settings.maintenanceMode) }
    var maintenanceMessage by remember(settings.maintenanceMessage) {
        mutableStateOf(
            settings.maintenanceMessage.ifBlank { "App is under maintenance. Please try again a few minutes later." }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("App & Reward Settings", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = minWd, onValueChange = { minWd = it.filter { c -> c.isDigit() } }, label = { Text("Min WD Points") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fee, onValueChange = { fee = it.filter { c -> c.isDigit() } }, label = { Text("Fee Points") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = rate, onValueChange = { rate = it.filter { c -> c.isDigit() } }, label = { Text("Points / ₹1") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = refPct, onValueChange = { refPct = it.filter { c -> c.isDigit() } }, label = { Text("Referral %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = attendanceTarget, onValueChange = { attendanceTarget = it.filter { c -> c.isDigit() } }, label = { Text("Daily Target") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = attendanceReward, onValueChange = { attendanceReward = it.filter { c -> c.isDigit() } }, label = { Text("Daily Sign-In Points") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = challengePool, onValueChange = { challengePool = it.filter { c -> c.isDigit() } }, label = { Text("Challenge Reward Pool (Points)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = challengeBannerUrl, onValueChange = { challengeBannerUrl = it }, label = { Text("Challenge Banner URL (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = tgChannel, onValueChange = { tgChannel = it }, label = { Text("Telegram Channel URL") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = groupUrl, onValueChange = { groupUrl = it }, label = { Text("Community Group URL") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = supportUrl, onValueChange = { supportUrl = it }, label = { Text("Customer Service URL") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Maintenance Mode", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Text("Blocks users from opening any task or external link", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Switch(checked = maintenance, onCheckedChange = { maintenance = it })
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = maintenanceMessage,
                    onValueChange = { if (it.length <= 280) maintenanceMessage = it },
                    label = { Text("Maintenance Popup Message") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                GradientPrimaryButton(
                    text = "Save Platform Settings",
                    loading = busy,
                    onClick = {
                        vm.saveSettings(
                            settings.copy(
                                minWithdrawalPoints = minWd.toLongOrNull() ?: 12000L,
                                withdrawalFeePoints = fee.toLongOrNull() ?: 200L,
                                pointsPerRupee = rate.toLongOrNull() ?: 60L,
                                referralCommissionPercent = refPct.toLongOrNull() ?: 10L,
                                dailyCheckinTarget = attendanceTarget.toLongOrNull() ?: 40L,
                                checkinDefaultReward = attendanceReward.toLongOrNull() ?: 120L,
                                challengeRewardPool = challengePool.toLongOrNull() ?: 2000L,
                                challengeBannerUrl = challengeBannerUrl.trim(),
                                telegramChannelUrl = tgChannel,
                                communityGroupUrl = groupUrl,
                                customerServiceUrl = supportUrl,
                                maintenanceMode = maintenance,
                                maintenanceMessage = maintenanceMessage.trim()
                                    .ifBlank { "App is under maintenance. Please try again a few minutes later." }
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Text("Admin Audit Logs (${logs.size})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
        items(logs.take(50), key = { it.id }) { log ->
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Text(log.action, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = OceanBlue)
                Text(log.summary, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                Text("${log.adminEmail} · ${FormatUtils.formatDisplayDate(log.createdAt)}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}
