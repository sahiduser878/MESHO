package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.FormatUtils
import com.example.core.LocalMesgoStrings
import com.example.data.AppSettings
import com.example.data.ReferralCommission
import com.example.data.ReferralRecord
import com.example.data.UserProfile
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DangerRose
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.EmptyStatePanel
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GradientHeaderBar
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyMist
import com.example.ui.theme.StatusPill
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurquoiseAccent

@Composable
fun InviteScreen(
    profile: UserProfile,
    settings: AppSettings,
    referrals: List<ReferralRecord>,
    commissions: List<ReferralCommission>,
    onNotice: (String) -> Unit
) {
    val context = LocalContext.current
    val s = LocalMesgoStrings.current
    val inviteLink = "https://linkgotask.app/invite/${profile.referralCode}"
    val shareMessage = "Join LinkGo Task and earn daily rewards! Use my invitation code: ${profile.referralCode}\n$inviteLink"
    val todayKey = FormatUtils.todayDateKey()
    val yesterdayKey = FormatUtils.yesterdayDateKey()
    val credited = commissions.filter { it.status == "CREDITED" }
    val totalComm = credited.sumOf { it.commissionPoints }
    val todayComm = credited.filter { it.dateKey == todayKey }.sumOf { it.commissionPoints }
    val yesterdayComm = credited.filter { it.dateKey == yesterdayKey }.sumOf { it.commissionPoints }

    val last7 = remember { FormatUtils.last7DateKeysOrdered() }
    val dailyCommSeries = remember(credited, last7) {
        last7.map { day ->
            day.takeLast(2) to credited.filter { it.dateKey == day }.sumOf { it.commissionPoints }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GradientHeaderBar(
            title = s.inviteFriends,
            subtitle = "Single-level ${settings.referralCommissionPercent}% direct task commission"
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.linkgo_referral_banner),
                        contentDescription = "LINKGO Referral Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(SapphireDeep.copy(alpha = 0.85f), Color.Transparent)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth(0.72f)) {
                            StatusPill(
                                label = "${settings.referralCommissionPercent}% DIRECT BONUS",
                                backgroundColor = CyanAccent.copy(alpha = 0.25f),
                                contentColor = SurfaceWhite
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "INVITE FRIENDS & EARN TOGETHER",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = SurfaceWhite
                            )
                            Text(
                                text = "When your directly invited friend earns 300 eligible Points, you receive ${(300 * settings.referralCommissionPercent) / 100} Points automatically.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SkyMist
                            )
                        }
                    }
                }
            }

            // Total Commission Chart & Referral Statistics (Top)
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Total Commission Chart",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                "Last 7 reward days · direct commission",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        StatusPill(
                            label = FormatUtils.formatPoints(totalComm),
                            backgroundColor = SuccessSoft,
                            contentColor = SuccessEmerald
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SimpleBarChart(
                        data = dailyCommSeries,
                        barColor = TurquoiseAccent
                    )
                }
            }

            // Full-Text Commission & Referral Statistics
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SmallStatCard(Modifier.weight(1f), "Total Commission Earned", FormatUtils.formatPoints(totalComm))
                        SmallStatCard(Modifier.weight(1f), "Today's Commission Earned", FormatUtils.formatPoints(todayComm))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SmallStatCard(Modifier.weight(1f), "Yesterday's Commission Earned", FormatUtils.formatPoints(yesterdayComm))
                        SmallStatCard(Modifier.weight(1f), "Total Direct Referrals", "${referrals.size}")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SmallStatCard(Modifier.weight(1f), "Active Direct Referrals", "${referrals.count { it.active }}")
                        SmallStatCard(Modifier.weight(1f), "Approved Commission", FormatUtils.formatInr(totalComm, settings.pointsPerRupee))
                    }
                }
            }

            // Referral Code & Link Card (Moved Below Stats & Chart)
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Your 6-Character Invitation Code", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SkyMist)
                            .border(1.dp, SkyBlue, RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = profile.referralCode,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color = SapphireDeep,
                            letterSpacing = 3.sp
                        )
                        Button(
                            onClick = {
                                FormatUtils.copyToClipboard(context, "Referral Code", profile.referralCode)
                                onNotice(s.copiedMsg)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OceanBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("copy_referral_code_button")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.width(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy")
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            FormatUtils.copyToClipboard(context, "Referral Link", inviteLink)
                            onNotice("Referral link copied")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.width(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Link")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShareChannelButton(
                            modifier = Modifier.weight(1f),
                            label = "WhatsApp",
                            onClick = { FormatUtils.shareText(context, shareMessage, "com.whatsapp") }
                        )
                        ShareChannelButton(
                            modifier = Modifier.weight(1f),
                            label = "Telegram",
                            onClick = { FormatUtils.shareText(context, shareMessage, "org.telegram.messenger") }
                        )
                        ShareChannelButton(
                            modifier = Modifier.weight(1f),
                            label = "Facebook",
                            onClick = { FormatUtils.shareText(context, shareMessage, "com.facebook.katana") }
                        )
                    }
                }
            }

            // Promotion Rules Card
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Transparent Promotion Rules", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Single-level direct referral only (no second-level recruitment).\n" +
                            "• Commission (${settings.referralCommissionPercent}%) is calculated only on approved tasks.\n" +
                            "• Zero commission on rejected, duplicate, or unverified submissions.\n" +
                            "• Fraudulent commissions may be reversed by admin with a permanent audit log.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Referral History
            item {
                Text("Direct Referrals (${referrals.size})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            if (referrals.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Filled.GroupAdd,
                        title = "No Direct Referrals Yet",
                        message = "Share your 6-character code to invite friends and track commissions here."
                    )
                }
            } else {
                items(referrals, key = { it.id }) { ref ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(ref.referredDisplayCode.ifBlank { "Member" }, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(FormatUtils.formatDisplayDate(ref.createdAt), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            StatusPill(
                                label = if (ref.active) "Active" else "Inactive",
                                backgroundColor = if (ref.active) SuccessSoft else DangerSoft,
                                contentColor = if (ref.active) SuccessEmerald else DangerRose
                            )
                        }
                    }
                }
            }

            if (commissions.isNotEmpty()) {
                item {
                    Text("Commission Ledger", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                items(commissions, key = { it.id }) { com ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Source: ${com.sourceTransactionId}", fontFamily = JetBrainsMono, fontSize = 11.sp, color = TextPrimary)
                                Text("${com.sourcePoints} Points × ${com.commissionPercent}% · ${com.dateKey}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("+${FormatUtils.formatPoints(com.commissionPoints)}", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = SuccessEmerald)
                                StatusPill(
                                    label = com.status,
                                    backgroundColor = if (com.status == "CREDITED") SuccessSoft else DangerSoft,
                                    contentColor = if (com.status == "CREDITED") SuccessEmerald else DangerRose
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShareChannelButton(modifier: Modifier = Modifier, label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = OceanBlue),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
        modifier = modifier.height(48.dp)
    ) {
        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.width(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}

@Composable
private fun SmallStatCard(modifier: Modifier = Modifier, label: String, value: String) {
    GlassCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary, maxLines = 1)
    }
}
