package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.FormatUtils
import com.example.core.LocalMesgoStrings
import com.example.core.UiState
import com.example.data.AppSettings
import com.example.data.TaskItem
import com.example.data.TaskSubmission
import com.example.data.UserProfile
import com.example.ui.theme.DangerRose
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.EmptyStatePanel
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GradientHeaderBar
import com.example.ui.theme.GradientPrimaryButton
import com.example.ui.theme.IconBadge
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SapphirePrimary
import com.example.ui.theme.SkyMist
import com.example.ui.theme.StatusPill
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningSoft

@Composable
fun TasksScreen(
    profile: UserProfile,
    settings: AppSettings,
    tasksState: UiState<List<TaskItem>>,
    submissions: List<TaskSubmission>,
    isBusy: Boolean,
    isAdmin: Boolean = false,
    initialTab: String = "WEBSITE",
    onSubmitProof: (TaskItem, String, String, () -> Unit) -> Unit,
    onShowNotice: (String) -> Unit,
    onBlockedByMaintenance: () -> Unit = {}
) {
    val context = LocalContext.current
    val s = LocalMesgoStrings.current
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var activeTaskForProof by remember { mutableStateOf<TaskItem?>(null) }

    val submissionByTaskId = remember(submissions) {
        submissions.associateBy { it.taskId }
    }
    val todayKey = FormatUtils.todayDateKey()
    val completedToday = if (profile.lastApprovedDate == todayKey) profile.approvedTasksToday else 0L
    val target = settings.dailyCheckinTarget.coerceAtLeast(1L)

    Column(modifier = Modifier.fillMaxSize()) {
        GradientHeaderBar(
            title = s.taskList,
            subtitle = "${settings.pointsPerRupee} Points = ₹1 · Up to ${settings.dailyTaskLimit} tasks daily"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Daily Progress Bar
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Daily Sign-In Progress",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "$completedToday / $target approved",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = OceanBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (completedToday.toFloat() / target.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = if (completedToday >= target) SuccessEmerald else OceanBlue,
                        trackColor = SkyMist
                    )
                }
            }

            // Category Filter Tabs
            item {
                val tabs = listOf(
                    "WEBSITE" to "Website / Link",
                    "WHATSAPP" to "WhatsApp",
                    "PROMO" to "Promo Tasks",
                    "HISTORY" to "My History (${submissions.size})"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabs) { (key, label) ->
                        FilterChip(
                            selected = selectedTab == key,
                            onClick = { selectedTab = key },
                            label = { Text(label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OceanBlue,
                                selectedLabelColor = SurfaceWhite
                            ),
                            modifier = Modifier.testTag("task_tab_$key")
                        )
                    }
                }
            }

            if (selectedTab == "HISTORY") {
                if (submissions.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Filled.TaskAlt,
                            title = "No Submissions Yet",
                            message = "Start a task and upload screenshot proof to track verification status here."
                        )
                    }
                } else {
                    items(submissions, key = { it.id }) { sub ->
                        SubmissionHistoryCard(sub, settings.pointsPerRupee)
                    }
                }
            } else {
                when (tasksState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) { CircularProgressIndicator(color = OceanBlue) }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Filled.Link,
                                title = "Could Not Load Tasks",
                                message = tasksState.message
                            )
                        }
                    }
                    is UiState.Success -> {
                        val filtered = tasksState.data.filter { task ->
                            val categoryMatch = task.category == selectedTab
                            val targetMatch = task.assignmentType == "ALL" || task.assignedUserId == profile.userId
                            categoryMatch && targetMatch
                        }
                        if (filtered.isEmpty()) {
                            item {
                                EmptyStatePanel(
                                    icon = Icons.Filled.Campaign,
                                    title = "No Tasks Available",
                                    message = "Admin has not published active tasks in this category yet. Check back soon."
                                )
                            }
                        } else {
                            items(filtered, key = { it.id }) { task ->
                                val sub = submissionByTaskId[task.id]
                                TaskItemCard(
                                    task = task,
                                    submission = sub,
                                    pointsPerRupee = settings.pointsPerRupee,
                                    onStart = {
                                        if (settings.maintenanceMode && !isAdmin) {
                                            onBlockedByMaintenance()
                                        } else if (!FormatUtils.openSafeUrl(context, task.url)) {
                                            onShowNotice("Invalid task link.")
                                        }
                                    },
                                    onUploadProof = { activeTaskForProof = task }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val proofTask = activeTaskForProof
    if (proofTask != null) {
        ProofUploadDialog(
            task = proofTask,
            isBusy = isBusy,
            onDismiss = { activeTaskForProof = null },
            onSubmit = { base64, note ->
                onSubmitProof(proofTask, base64, note) {
                    activeTaskForProof = null
                }
            }
        )
    }
}

@Composable
private fun TaskItemCard(
    task: TaskItem,
    submission: TaskSubmission?,
    pointsPerRupee: Long,
    onStart: () -> Unit,
    onUploadProof: () -> Unit
) {
    val icon = when (task.category) {
        "WHATSAPP" -> Icons.Filled.Chat
        "PROMO" -> Icons.Filled.Campaign
        else -> Icons.Filled.Link
    }
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (task.logoUrl.isNotBlank() && FormatUtils.isValidSafeHttpUrl(task.logoUrl)) {
                AsyncImage(
                    model = task.logoUrl,
                    contentDescription = task.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp))
                )
            } else {
                IconBadge(icon = icon, tint = OceanBlue, backgroundColor = SkyMist, size = 46.dp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = task.taskCode,
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                        color = OceanBlue,
                        fontWeight = FontWeight.Bold
                    )
                    when (submission?.status) {
                        "PENDING" -> StatusPill("Pending", WarningSoft, WarningAmber)
                        "APPROVED" -> StatusPill("Approved", SuccessSoft, SuccessEmerald)
                        "REJECTED" -> StatusPill("Rejected", DangerSoft, DangerRose)
                        else -> StatusPill("Available", SkyMist, SapphirePrimary)
                    }
                }
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "+${task.rewardPoints}",
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = SuccessEmerald
                )
                Text(
                    text = FormatUtils.formatInr(task.rewardPoints, pointsPerRupee),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = task.description,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        if (submission?.status == "REJECTED" && submission.rejectionReason.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(shape = RoundedCornerShape(10.dp), color = DangerSoft) {
                Text(
                    text = "Rejection reason: ${submission.rejectionReason}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DangerRose,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (submission == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onStart,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("open_task_${task.taskCode}")
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Start Task")
                }
                Button(
                    onClick = onUploadProof,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OceanBlue),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("upload_proof_${task.taskCode}")
                ) {
                    Icon(
                        Icons.Filled.CloudUpload,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Submit Proof")
                }
            }
        } else {
            val statusText = when (submission.status) {
                "APPROVED" -> "Completed & Approved"
                "REJECTED" -> "Submitted · Rejected"
                else -> "Proof Submitted · Pending Review"
            }
            Button(
                onClick = {},
                enabled = false,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submitted_task_${task.taskCode}")
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(statusText)
            }
        }
    }
}

@Composable
private fun SubmissionHistoryCard(sub: TaskSubmission, pointsPerRupee: Long) {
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
                Text(sub.taskTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(
                    text = "${sub.transactionId} · ${FormatUtils.formatDisplayDate(sub.createdAt)}",
                    fontFamily = JetBrainsMono,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
            StatusPill(sub.status, bg, fg)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Reward: ${FormatUtils.formatPoints(sub.rewardPoints)} (${FormatUtils.formatInr(sub.rewardPoints, pointsPerRupee)})",
            style = MaterialTheme.typography.bodySmall,
            color = OceanBlue,
            fontWeight = FontWeight.SemiBold
        )
        if (sub.rejectionReason.isNotBlank()) {
            Text(
                text = "Reason: ${sub.rejectionReason}",
                style = MaterialTheme.typography.bodySmall,
                color = DangerRose
            )
        }
    }
}

@Composable
private fun ProofUploadDialog(
    task: TaskItem,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (proofBase64: String, note: String) -> Unit
) {
    val context = LocalContext.current
    var note by remember { mutableStateOf("") }
    var proofBase64 by remember { mutableStateOf("") }
    var pickerError by remember { mutableStateOf<String?>(null) }
    val previewBitmap = remember(proofBase64) { FormatUtils.decodeBase64ToBitmap(proofBase64) }

    // Zero-permission Android Photo Picker per Google Play Policy
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val encoded = FormatUtils.compressImageUriToBase64(context, uri)
            if (encoded != null) {
                proofBase64 = encoded
                pickerError = null
            } else {
                pickerError = "Could not compress image. Try a smaller screenshot."
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        title = {
            Text("Submit Task Proof", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${task.taskCode} · ${task.title} (+${task.rewardPoints} Points)",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = OceanBlue
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SkyMist,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                ) {
                    if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap.asImageBitmap(),
                            contentDescription = "Selected proof screenshot",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = null, tint = OceanBlue, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Tap to select screenshot", style = MaterialTheme.typography.labelMedium, color = SapphirePrimary)
                        }
                    }
                }
                if (!pickerError.isNullOrBlank()) {
                    Text(pickerError!!, style = MaterialTheme.typography.bodySmall, color = DangerRose)
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 280) note = it },
                    label = { Text("Note / Reference (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
            }
        },
        confirmButton = {
            GradientPrimaryButton(
                text = "Submit",
                loading = isBusy,
                enabled = proofBase64.isNotBlank(),
                onClick = { onSubmit(proofBase64, note) },
                modifier = Modifier.width(120.dp)
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
