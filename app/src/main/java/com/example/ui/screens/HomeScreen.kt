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
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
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
import com.example.ui.theme.GoldReward
import com.example.ui.theme.IconBadge
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MesgoHeroGradient
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SapphireDeep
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
    onOpenGame: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    val s = LocalMesgoStrings.current
    val homeBanner = banners.firstOrNull { it.placement == "HOME" && it.active }
    val targetTasks = settings.dailyCheckinTarget.coerceAtLeast(1L)
    val todayKey = FormatUtils.todayDateKey()
    val completedToday = if (profile.lastApprovedDate == todayKey) profile.approvedTasksToday else 0L
    val progress = (completedToday.toFloat() / targetTasks.toFloat()).coerceIn(0f, 1f)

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
        // Hero Header + Top 3 Statistics Cards
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(SapphireDeep, SapphirePrimary, OceanBlue)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.linkgo_icon_fg),
                            contentDescription = "LinkGo Task logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, CyanAccent.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.appName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                ),
                                color = SurfaceWhite
                            )
                            Text(
                                text = "ID: ${profile.displayCode} · ${profile.displayName.ifBlank { "Member" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SkyMist.copy(alpha = 0.88f),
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
                                .size(40.dp)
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

                    Spacer(modifier = Modifier.height(18.dp))

                    // 3 Top Statistics Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HeroStatCard(
                            modifier = Modifier.weight(1f),
                            label = s.accountBalance,
                            points = profile.balancePoints,
                            sub = FormatUtils.formatInr(profile.balancePoints, settings.pointsPerRupee),
                            icon = Icons.Filled.AccountBalanceWallet,
                            accent = CyanAccent
                        )
                        HeroStatCard(
                            modifier = Modifier.weight(1f),
                            label = s.todaysEarnings,
                            points = if (profile.lastApprovedDate == todayKey) profile.todayEarnings else 0L,
                            sub = "Approved",
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            accent = SuccessEmerald
                        )
                        HeroStatCard(
                            modifier = Modifier.weight(1f),
                            label = s.todaysPromotion,
                            points = if (profile.lastApprovedDate == todayKey) profile.todayPromotion else 0L,
                            sub = "${settings.referralCommissionPercent}% Ref",
                            icon = Icons.Filled.Campaign,
                            accent = GoldReward
                        )
                    }
                }
            }
        }

        // Scrolling Genuine Withdrawal Activity Board
        item {
            Spacer(modifier = Modifier.height(14.dp))
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        label = "LIVE",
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

        // Admin Promotional Banner
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(146.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onOpenTasks() }
            ) {
                if (!homeBanner?.imageUrl.isNullOrBlank() && FormatUtils.isValidSafeHttpUrl(homeBanner?.imageUrl.orEmpty())) {
                    AsyncImage(
                        model = homeBanner?.imageUrl,
                        contentDescription = homeBanner?.title ?: "Promotion Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_promo_banner),
                        contentDescription = "LinkGo Task promotion banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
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
                    Column(
                        modifier = Modifier.fillMaxWidth(0.7f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        StatusPill(
                            label = "${settings.pointsPerRupee} Pts = ₹1 INR",
                            backgroundColor = CyanAccent.copy(alpha = 0.25f),
                            contentColor = CyanSoft
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = homeBanner?.title ?: "Complete Daily Tasks",
                            style = MaterialTheme.typography.titleLarge,
                            color = SurfaceWhite,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = homeBanner?.subtitle ?: "Up to ${settings.dailyTaskLimit} verified tasks daily with screenshot review.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SkyMist.copy(alpha = 0.92f),
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // Daily Target Progress Card
        item {
            Spacer(modifier = Modifier.height(14.dp))
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onOpenCalendar() }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.dailyTargetTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "$completedToday / $targetTasks tasks",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = OceanBlue
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (progress >= 1f) SuccessEmerald else OceanBlue,
                    trackColor = SkyMist
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (completedToday >= targetTasks)
                        "Target reached! Open Sign Calendar to claim ${settings.checkinDay1Reward} bonus points."
                    else
                        "Complete ${targetTasks - completedToday} more approved tasks today to unlock the daily check-in reward.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // 2x3 Quick Actions Grid
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Quick Access",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f).testTag("home_action_tasks"),
                        title = s.taskList,
                        subtitle = "Up to ${settings.dailyTaskLimit}/day",
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        tint = OceanBlue,
                        bg = SkyMist,
                        onClick = onOpenTasks
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f).testTag("home_action_activity"),
                        title = s.activityList,
                        subtitle = "Submissions & logs",
                        icon = Icons.Filled.History,
                        tint = SuccessEmerald,
                        bg = SuccessSoft,
                        onClick = onOpenActivity
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f).testTag("home_action_invite"),
                        title = s.inviteFriends,
                        subtitle = "${settings.referralCommissionPercent}% direct bonus",
                        icon = Icons.Filled.GroupAdd,
                        tint = SapphirePrimary,
                        bg = CyanSoft,
                        onClick = onOpenInvite
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f).testTag("home_action_calendar"),
                        title = s.signCalendar,
                        subtitle = "Streak: ${profile.streakDays}d",
                        icon = Icons.Filled.CalendarMonth,
                        tint = WarningAmber,
                        bg = WarningSoft,
                        onClick = onOpenCalendar
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f).testTag("home_action_game"),
                        title = s.miniGame,
                        subtitle = "Free skill play",
                        icon = Icons.Filled.Games,
                        tint = OceanBlue,
                        bg = SkyMist,
                        onClick = onOpenGame
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f).testTag("home_action_support"),
                        title = s.customerSupport,
                        subtitle = "Help & tickets",
                        icon = Icons.Filled.SupportAgent,
                        tint = SuccessEmerald,
                        bg = SuccessSoft,
                        onClick = onOpenSupport
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatCard(
    modifier: Modifier = Modifier,
    label: String,
    points: Long,
    sub: String,
    icon: ImageVector,
    accent: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite.copy(alpha = 0.14f)
    ) {
        Column(
            modifier = Modifier
                .border(1.dp, SurfaceWhite.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = String.format("%,d", points),
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = SurfaceWhite,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SkyMist.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = CyanAccent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier.clickable { onClick() },
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon = icon, tint = tint, backgroundColor = bg, size = 40.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
