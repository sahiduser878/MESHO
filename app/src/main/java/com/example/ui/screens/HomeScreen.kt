package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.util.Locale
import com.example.R
import com.example.core.FormatUtils
import com.example.core.LocalMesgoStrings
import com.example.data.AppSettings
import com.example.data.BannerItem
import com.example.data.PublicWithdrawal
import com.example.data.UserProfile
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanSoft
import com.example.ui.theme.GlassCard
import com.example.ui.theme.IconBadge
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.SapphirePrimary
import com.example.ui.theme.SkyMist
import com.example.ui.theme.StatusPill
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.theme.TurquoiseSoft
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningSoft
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    profile: UserProfile,
    settings: AppSettings,
    isAdmin: Boolean,
    banners: List<BannerItem>,
    publicWithdrawals: List<PublicWithdrawal>,
    onOpenTasks: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenInvite: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenPromotion: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenAdmin: () -> Unit,
    onBlockedByMaintenance: () -> Unit = {}
) {
    val context = LocalContext.current
    val s = LocalMesgoStrings.current
    val homeBanner = banners.firstOrNull { it.placement == "HOME" && it.active }
    val targetTasks = settings.dailyCheckinTarget.coerceAtLeast(1L)
    val todayKey = FormatUtils.todayDateKey()
    val completedToday = if (profile.lastApprovedDate == todayKey) profile.approvedTasksToday else 0L
    val progress = (completedToday.toFloat() / targetTasks.toFloat()).coerceIn(0f, 1f)
    val todayEarnings = if (profile.lastApprovedDate == todayKey) profile.todayEarnings else 0L
    val todayPromo = if (profile.lastApprovedDate == todayKey) profile.todayPromotion else 0L

    var tickerIndex by remember(publicWithdrawals.size) { mutableIntStateOf(0) }

    LaunchedEffect(publicWithdrawals.size) {
        if (publicWithdrawals.size > 1) {
            while (true) {
                delay(3200)
                tickerIndex = (tickerIndex + 1) % publicWithdrawals.size
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Branded Header Bar + Unified White 3-Column Statistics Panel
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(SapphireDeep, SapphirePrimary, OceanBlue)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.linkgo_icon_fg),
                            contentDescription = "LINKGO logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.5.dp, CyanAccent.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "LINKGO TASK",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.4.sp
                                ),
                                color = SurfaceWhite
                            )
                            Text(
                                text = "ID: ${profile.displayCode} · Complete Tasks. Grow Together.",
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyMist.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isAdmin) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = CyanAccent,
                                modifier = Modifier
                                    .clickable { onOpenAdmin() }
                                    .testTag("home_admin_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.AdminPanelSettings,
                                        contentDescription = "Admin Panel",
                                        tint = SapphireDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Admin",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SapphireDeep
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Surface(
                            shape = CircleShape,
                            color = SurfaceWhite.copy(alpha = 0.16f),
                            modifier = Modifier
                                .size(42.dp)
                                .clickable { onOpenLanguage() }
                                .testTag("home_language_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.Translate,
                                    contentDescription = "Change language",
                                    tint = SurfaceWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // A. Unified Full-Width White Statistics Panel with Vertical Dividers
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = SurfaceWhite,
                        shadowElevation = 10.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UnifiedStatColumn(
                                modifier = Modifier.weight(1f),
                                accent = OceanBlue,
                                label = s.accountBalance,
                                value = profile.balancePoints,
                                sub = FormatUtils.formatInr(profile.balancePoints, settings.pointsPerRupee)
                            )
                            VerticalDivider(
                                modifier = Modifier.height(52.dp),
                                thickness = 1.dp,
                                color = OutlineMist
                            )
                            UnifiedStatColumn(
                                modifier = Modifier.weight(1f),
                                accent = SuccessEmerald,
                                label = s.todaysEarnings,
                                value = todayEarnings,
                                sub = "Points"
                            )
                            VerticalDivider(
                                modifier = Modifier.height(52.dp),
                                thickness = 1.dp,
                                color = OutlineMist
                            )
                            UnifiedStatColumn(
                                modifier = Modifier.weight(1f),
                                accent = TurquoiseAccent,
                                label = s.todaysPromotion,
                                value = todayPromo,
                                sub = "Points"
                            )
                        }
                    }
                }
            }
        }

        // B. Live Withdrawal Activity Ticker directly underneath statistics panel
        item {
            Spacer(modifier = Modifier.height(12.dp))
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                cornerRadius = 16.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        label = "LIVE PAYOUTS",
                        backgroundColor = SuccessSoft,
                        contentColor = SuccessEmerald
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    if (publicWithdrawals.isEmpty()) {
                        Text(
                            text = s.noWithdrawalsYet,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        val current = publicWithdrawals[tickerIndex.coerceIn(0, publicWithdrawals.lastIndex)]
                        AnimatedContent(
                            targetState = current,
                            label = "withdrawal_ticker",
                            modifier = Modifier.weight(1f)
                        ) { item ->
                            Text(
                                text = "${item.maskedUser} withdrew ${FormatUtils.formatInrAmount(item.inrAmount)} on ${item.dateLabel}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // C. Redesigned Landscape 3D LINKGO Promotional Banner
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .aspectRatio(16f / 8.6f)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable {
                        val dest = homeBanner?.linkUrl.orEmpty()
                        if (dest.isNotBlank() && FormatUtils.isValidSafeHttpUrl(dest)) {
                            if (settings.maintenanceMode && !isAdmin) {
                                onBlockedByMaintenance()
                            } else {
                                FormatUtils.openSafeUrl(context, dest)
                            }
                        } else {
                            onOpenTasks()
                        }
                    }
            ) {
                if (!homeBanner?.imageUrl.isNullOrBlank() && FormatUtils.isValidSafeHttpUrl(homeBanner?.imageUrl.orEmpty())) {
                    AsyncImage(
                        model = homeBanner?.imageUrl,
                        contentDescription = homeBanner?.title ?: "LINKGO Promotion Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.linkgo_home_banner),
                        contentDescription = "LINKGO promotional banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(SapphireDeep.copy(alpha = 0.72f), Color.Transparent)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(0.64f).align(Alignment.CenterStart),
                        verticalArrangement = Arrangement.Center
                    ) {
                        StatusPill(
                            label = "${settings.pointsPerRupee} Points = ₹1 INR",
                            backgroundColor = CyanAccent.copy(alpha = 0.25f),
                            contentColor = CyanSoft
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = homeBanner?.title?.ifBlank { null } ?: "Complete Daily Tasks",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = SurfaceWhite,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = homeBanner?.subtitle?.ifBlank { null } ?: "Earn verified Points every day with screenshot review.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SkyMist.copy(alpha = 0.94f),
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // D. 6 Vertically Organized Section Cards
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Platform Sections",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section 1: Task Center
                HomeSectionCard(
                    modifier = Modifier.testTag("home_action_tasks"),
                    title = "Task Center",
                    description = "Complete daily assigned links and submit proof for fast approval.",
                    statLabel = "Up to ${settings.dailyTaskLimit} tasks daily · $completedToday completed today",
                    icon = Icons.AutoMirrored.Filled.Assignment,
                    iconTint = OceanBlue,
                    iconBg = SkyMist,
                    buttonLabel = "Open",
                    onClick = onOpenTasks
                )

                // Section 2: Daily Attendance (with inline progress bar)
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenCalendar() }
                        .testTag("home_action_calendar"),
                    cornerRadius = 20.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Filled.CalendarMonth, WarningAmber, WarningSoft, size = 46.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily Attendance", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "Reach $targetTasks approved tasks to claim ${settings.checkinDefaultReward} Points + 28-day milestones.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        OpenPillButton("Open")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = OutlineMist.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Approved tasks: $completedToday / $targetTasks",
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = OceanBlue
                        )
                        Text(
                            "Streak: ${profile.streakDays} days",
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = if (progress >= 1f) SuccessEmerald else OceanBlue,
                        trackColor = SkyMist
                    )
                }

                // Section 3: Invite Friends
                HomeSectionCard(
                    modifier = Modifier.testTag("home_action_invite"),
                    title = "Invite Friends",
                    description = "Share your referral link and earn single-level direct commission.",
                    statLabel = "${settings.referralCommissionPercent}% direct commission · Code: ${profile.referralCode}",
                    icon = Icons.Filled.GroupAdd,
                    iconTint = SapphirePrimary,
                    iconBg = CyanSoft,
                    buttonLabel = "Open",
                    onClick = onOpenInvite
                )

                // Section 4: Promotion Dashboard
                HomeSectionCard(
                    modifier = Modifier.testTag("home_action_promotion"),
                    title = "Promotion Dashboard",
                    description = "View commission charts, growth analytics, and referral metrics.",
                    statLabel = "Total commission: ${FormatUtils.formatPoints(profile.totalCommission)}",
                    icon = Icons.Filled.Insights,
                    iconTint = TurquoiseAccent,
                    iconBg = TurquoiseSoft,
                    buttonLabel = "Open",
                    onClick = onOpenPromotion
                )

                // Section 6: Customer Support
                HomeSectionCard(
                    modifier = Modifier.testTag("home_action_support"),
                    title = "Customer Support",
                    description = "Telegram channel, community group, FAQs, and support tickets.",
                    statLabel = "Activity history & live ticket replies",
                    icon = Icons.Filled.SupportAgent,
                    iconTint = SuccessEmerald,
                    iconBg = SuccessSoft,
                    buttonLabel = "Open",
                    onClick = onOpenSupport
                )
            }
        }
    }
}

@Composable
private fun UnifiedStatColumn(
    modifier: Modifier = Modifier,
    accent: Color,
    label: String,
    value: Long,
    sub: String
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = String.format(Locale.US, "%,d", value),
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = TextPrimary,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = TextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            ),
            color = accent,
            maxLines = 1
        )
    }
}

@Composable
private fun HomeSectionCard(
    modifier: Modifier = Modifier,
    title: String,
    description: String,
    statLabel: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    buttonLabel: String,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(icon = icon, tint = iconTint, backgroundColor = iconBg, size = 50.dp)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = statLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = OceanBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            OpenPillButton(buttonLabel)
        }
    }
}

@Composable
private fun OpenPillButton(label: String) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = SkyMist
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = SapphirePrimary
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = SapphirePrimary,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}
