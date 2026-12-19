package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.FormatUtils
import com.example.core.LocalMesgoStrings
import com.example.data.AppSettings
import com.example.data.SupportTicket
import com.example.ui.theme.CyanSoft
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GradientHeaderBar
import com.example.ui.theme.GradientPrimaryButton
import com.example.ui.theme.IconBadge
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SapphirePrimary
import com.example.ui.theme.SkyMist
import com.example.ui.theme.StatusPill
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningSoft

@Composable
fun SupportScreen(
    settings: AppSettings,
    tickets: List<SupportTicket>,
    isBusy: Boolean,
    isAdmin: Boolean = false,
    onSubmitTicket: (subject: String, message: String, onDone: () -> Unit) -> Unit,
    onNotice: (String) -> Unit,
    onBlockedByMaintenance: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val s = LocalMesgoStrings.current
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val faqs = listOf(
        "What is the points conversion rate?" to "60 Points = ₹1 INR. For example, 600 points = ₹10 and 12,000 points = ₹200.",
        "How long does task verification take?" to "Submitted screenshots are manually verified by our admin team to prevent duplicate or fraudulent claims.",
        "When can I withdraw my earnings?" to "Minimum withdrawal is 12,000 points (₹200) via Bank Transfer (India) with a clearly displayed 200-point processing fee.",
        "How does referral commission work?" to "You earn a transparent 10% single-level commission on approved tasks earned by your directly invited friends."
    )

    Column(modifier = Modifier.fillMaxSize()) {
        GradientHeaderBar(
            title = s.customerSupport,
            subtitle = "Official channels, FAQ & support tickets",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SupportChannelCard(
                    icon = Icons.AutoMirrored.Filled.Send,
                    title = "Telegram Official Channel",
                    subtitle = "Latest announcements & task alerts",
                    onJoin = {
                        if (settings.maintenanceMode && !isAdmin) {
                            onBlockedByMaintenance()
                        } else if (!FormatUtils.openSafeUrl(context, settings.telegramChannelUrl)) {
                            onNotice("Channel link is being configured by admin.")
                        }
                    }
                )
            }
            item {
                SupportChannelCard(
                    icon = Icons.Filled.Groups,
                    title = "Official Community Group",
                    subtitle = "Connect with verified LinkGo Task members",
                    onJoin = {
                        if (settings.maintenanceMode && !isAdmin) {
                            onBlockedByMaintenance()
                        } else if (!FormatUtils.openSafeUrl(context, settings.communityGroupUrl)) {
                            onNotice("Group link is being configured by admin.")
                        }
                    }
                )
            }
            item {
                SupportChannelCard(
                    icon = Icons.Filled.SupportAgent,
                    title = "Official Customer Service",
                    subtitle = "Direct help for payouts & verification",
                    onJoin = {
                        if (settings.maintenanceMode && !isAdmin) {
                            onBlockedByMaintenance()
                        } else if (!FormatUtils.openSafeUrl(context, settings.customerServiceUrl)) {
                            onNotice("Support link is being configured by admin.")
                        }
                    }
                )
            }

            // Submit Support Ticket
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Submit Support Ticket", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { if (it.length <= 100) subject = it },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("ticket_subject_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = message,
                        onValueChange = { if (it.length <= 900) message = it },
                        label = { Text("Describe your question or issue") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("ticket_message_input")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GradientPrimaryButton(
                        text = "Send Ticket",
                        loading = isBusy,
                        enabled = subject.isNotBlank() && message.length >= 4,
                        onClick = {
                            onSubmitTicket(subject, message) {
                                subject = ""
                                message = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("ticket_send_button")
                    )
                }
            }

            if (tickets.isNotEmpty()) {
                item {
                    Text("My Tickets (${tickets.size})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                items(tickets, key = { it.id }) { t ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(t.subject, style = MaterialTheme.typography.titleSmall, color = TextPrimary, modifier = Modifier.weight(1f))
                            StatusPill(
                                label = t.status,
                                backgroundColor = if (t.status == "REPLIED" || t.status == "CLOSED") SuccessSoft else WarningSoft,
                                contentColor = if (t.status == "REPLIED" || t.status == "CLOSED") SuccessEmerald else WarningAmber
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(t.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        if (t.adminReply.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Admin Reply: ${t.adminReply}", style = MaterialTheme.typography.bodySmall, color = OceanBlue)
                        }
                    }
                }
            }

            item {
                Text("Frequently Asked Questions", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            items(faqs) { (q, a) ->
                var expanded by remember { mutableStateOf(false) }
                GlassCard(
                    modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(q, style = MaterialTheme.typography.titleSmall, color = TextPrimary, modifier = Modifier.weight(1f))
                        Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = OceanBlue)
                    }
                    if (expanded) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(a, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportChannelCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onJoin: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon = icon, tint = SapphirePrimary, backgroundColor = CyanSoft, size = 46.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Button(
                onClick = onJoin,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OceanBlue),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Join Now")
            }
        }
    }
}
