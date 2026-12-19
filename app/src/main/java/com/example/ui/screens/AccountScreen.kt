package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.AppLanguage
import com.example.core.FormatUtils
import com.example.core.LocalMesgoStrings
import com.example.data.AppSettings
import com.example.data.UserProfile
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DangerRose
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.GlassCard
import com.example.ui.theme.IconBadge
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MesgoHeroGradient
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.SkyMist
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AccountScreen(
    profile: UserProfile,
    settings: AppSettings,
    isAdmin: Boolean,
    onOpenWithdraw: () -> Unit,
    onOpenIncomeDetails: () -> Unit,
    onOpenWithdrawalOrders: () -> Unit,
    onOpenAdmin: () -> Unit,
    onChangeLanguage: (String) -> Unit,
    onLogout: () -> Unit,
    onNotice: (String) -> Unit
) {
    val context = LocalContext.current
    val s = LocalMesgoStrings.current
    var showBalance by remember { mutableStateOf(true) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showSecurityDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Top Profile Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MesgoHeroGradient)
                    .padding(18.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.linkgo_icon_fg),
                            contentDescription = "LinkGo Task logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.5.dp, CyanAccent, RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.displayName.ifBlank { "LinkGo Member" },
                                style = MaterialTheme.typography.titleLarge,
                                color = SurfaceWhite
                            )
                            Text(
                                text = "User ID: ${profile.displayCode}",
                                fontFamily = JetBrainsMono,
                                fontSize = 12.sp,
                                color = SkyMist
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Invite Code: ${profile.referralCode}",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyanAccent
                                )
                                IconButton(
                                    onClick = {
                                        FormatUtils.copyToClipboard(context, "Invitation Code", profile.referralCode)
                                        onNotice(s.copiedMsg)
                                    }
                                ) {
                                    Icon(
                                        Icons.Filled.ContentCopy,
                                        contentDescription = s.copyCode,
                                        tint = CyanAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Account Balance Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = SurfaceWhite.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier
                                .border(1.dp, CyanAccent.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(s.accountBalance, style = MaterialTheme.typography.bodySmall, color = SkyMist)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (showBalance) FormatUtils.formatPoints(profile.balancePoints) else "•••••• Points",
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 24.sp,
                                    color = SurfaceWhite
                                )
                                Text(
                                    text = if (showBalance) "≈ ${FormatUtils.formatInr(profile.balancePoints, settings.pointsPerRupee)} (${settings.pointsPerRupee} Points = ₹1)"
                                    else "Balance hidden",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyanAccent
                                )
                            }
                            IconButton(
                                onClick = { showBalance = !showBalance },
                                modifier = Modifier.testTag("toggle_balance_visibility")
                            ) {
                                Icon(
                                    if (showBalance) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = if (showBalance) "Hide balance" else "Show balance",
                                    tint = SurfaceWhite
                                )
                            }
                        }
                    }
                }
            }
        }

        // Menu Items
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AccountMenuItem(Icons.Filled.AccountBalance, s.withdraw, "Min ${settings.minWithdrawalPoints} Points (₹${settings.minWithdrawalPoints / settings.pointsPerRupee})", OceanBlue, SkyMist, onOpenWithdraw, "menu_withdraw")
                AccountMenuItem(Icons.Filled.ReceiptLong, s.incomeDetails, "Complete points ledger", SuccessEmerald, SuccessSoft, onOpenIncomeDetails, "menu_income_details")
                AccountMenuItem(Icons.Filled.Wallet, s.withdrawalOrders, "Track payout requests", OceanBlue, SkyMist, onOpenWithdrawalOrders, "menu_withdrawal_orders")
                AccountMenuItem(Icons.Filled.LockReset, "Password Change", profile.email.ifBlank { "Manage Google account password" }, OceanBlue, SkyMist, { showPasswordDialog = true }, "menu_password_change")
                AccountMenuItem(Icons.Filled.Security, s.accountSecurity, "Managed securely via Google Sign-In", OceanBlue, SkyMist, { showSecurityDialog = true }, "menu_security")
                AccountMenuItem(Icons.Filled.Translate, s.languageSetting, AppLanguage.fromCode(profile.preferredLanguage).nativeLabel, OceanBlue, SkyMist, { showLanguageDialog = true }, "menu_language")
                if (isAdmin) {
                    AccountMenuItem(Icons.Filled.AdminPanelSettings, s.adminPanel, "Users, tasks, proofs & payouts", SapphireDeep, CyanAccent.copy(alpha = 0.25f), onOpenAdmin, "menu_admin_panel")
                }
                AccountMenuItem(Icons.AutoMirrored.Filled.Logout, s.logout, "End current session safely", DangerRose, DangerSoft, { showLogoutDialog = true }, "menu_logout")
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = SurfaceWhite,
            title = { Text(s.logoutConfirmTitle) },
            text = { Text(s.logoutConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRose),
                    modifier = Modifier.testTag("confirm_logout_button")
                ) { Text(s.logout) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text(s.cancel) }
            }
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = SurfaceWhite,
            title = { Text(s.languageSetting) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        val active = profile.preferredLanguage == lang.code
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) OceanBlue else SkyMist,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onChangeLanguage(lang.code)
                                    showLanguageDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(lang.nativeLabel, color = if (active) SurfaceWhite else TextPrimary, fontWeight = FontWeight.SemiBold)
                                Text(lang.englishLabel, color = if (active) SkyMist else TextSecondary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text(s.cancel) }
            }
        )
    }

    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Password Change") },
            text = {
                Text(
                    "Your account (${profile.email.ifBlank { "Google Account" }}) uses Google Sign-In, so LinkGo Task does not store your password or send custom password-reset emails.\n\nTap below to safely change your password directly in Google Account Security.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPasswordDialog = false
                        if (!FormatUtils.openSafeUrl(context, "https://myaccount.google.com/security")) {
                            onNotice("Could not open Google Account settings.")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OceanBlue),
                    modifier = Modifier.testTag("open_google_password_button")
                ) { Text("Open Google Security") }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }) { Text(s.cancel) }
            }
        )
    }

    if (showSecurityDialog) {
        AlertDialog(
            onDismissRequest = { showSecurityDialog = false },
            containerColor = SurfaceWhite,
            title = { Text(s.accountSecurity) },
            text = {
                Text(
                    "LinkGo Task uses Google Sign-In with Firebase Authentication. Your password is never stored inside LinkGo Task or visible to admins. To change or recover your password, update it directly in your Google Account security settings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showSecurityDialog = false }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun AccountMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    testTag: String
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag),
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon = icon, tint = tint, backgroundColor = bg, size = 42.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextSecondary)
        }
    }
}
