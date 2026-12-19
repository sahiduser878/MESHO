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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.FormatUtils
import com.example.core.LocalMesgoStrings
import com.example.data.AppSettings
import com.example.data.PointTransaction
import com.example.data.UserProfile
import com.example.data.WithdrawalRequest
import com.example.ui.theme.DangerRose
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.EmptyStatePanel
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GradientHeaderBar
import com.example.ui.theme.GradientPrimaryButton
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.OceanBlue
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
fun WithdrawalScreen(
    profile: UserProfile,
    settings: AppSettings,
    isBusy: Boolean,
    onSubmit: (
        bankName: String,
        holderName: String,
        accountNumber: String,
        phone: String,
        ifsc: String,
        requestedPoints: Long,
        onDone: () -> Unit
    ) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = LocalMesgoStrings.current
    var bankName by remember { mutableStateOf("") }
    var holderName by remember { mutableStateOf(profile.displayName) }
    var accountNumber by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf(profile.mobileNumber) }
    var ifsc by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf(settings.minWithdrawalPoints.toString()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showConfirm by remember { mutableStateOf(false) }

    val requestedPts = amountText.toLongOrNull() ?: 0L
    val feePts = settings.withdrawalFeePoints
    val payablePts = (requestedPts - feePts).coerceAtLeast(0L)
    val payableInr = FormatUtils.pointsToInr(payablePts, settings.pointsPerRupee)

    Column(modifier = Modifier.fillMaxSize()) {
        GradientHeaderBar(
            title = s.withdraw,
            subtitle = "India · Bank Transfer",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Available Balance", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text(
                                FormatUtils.formatPoints(profile.balancePoints),
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = OceanBlue
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Minimum", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text(
                                "${settings.minWithdrawalPoints} Points",
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Bank details are stored privately and visible only to you and authorized admins.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = bankName,
                        onValueChange = { bankName = it },
                        label = { Text("Bank Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("wd_bank_name")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = holderName,
                        onValueChange = { holderName = it },
                        label = { Text("Account Holder Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("wd_holder_name")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = accountNumber,
                        onValueChange = { accountNumber = it.filter { c -> c.isDigit() } },
                        label = { Text("Account Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("wd_account_number")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { if (it.length <= 10) phone = it.filter { c -> c.isDigit() } },
                        label = { Text("Phone Number (10 digits)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("wd_phone")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = ifsc,
                        onValueChange = { if (it.length <= 11) ifsc = it.uppercase() },
                        label = { Text("IFSC Code (e.g. SBIN0001234)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("wd_ifsc")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                        label = { Text("Withdrawal Points (min ${settings.minWithdrawalPoints})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("wd_amount")
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(shape = RoundedCornerShape(12.dp), color = SkyMist, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Requested", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(FormatUtils.formatPoints(requestedPts), fontFamily = JetBrainsMono, fontSize = 12.sp)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Processing Fee", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text("-${FormatUtils.formatPoints(feePts)}", fontFamily = JetBrainsMono, fontSize = 12.sp, color = DangerRose)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Final Payable", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(FormatUtils.formatInrAmount(payableInr), fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = SuccessEmerald)
                            }
                        }
                    }

                    if (!errorMsg.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = DangerRose)
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    GradientPrimaryButton(
                        text = "Submit Withdrawal Request",
                        icon = Icons.Filled.AccountBalance,
                        loading = isBusy,
                        onClick = {
                            errorMsg = when {
                                bankName.trim().length < 2 -> "Enter bank name."
                                holderName.trim().length < 2 -> "Enter account holder name."
                                accountNumber.length < 6 -> "Enter valid account number."
                                !FormatUtils.isValidIndianMobile(phone) -> "Enter valid 10-digit phone number."
                                !FormatUtils.isValidIfsc(ifsc) -> "Enter valid 11-character IFSC code."
                                requestedPts < settings.minWithdrawalPoints -> "Minimum withdrawal is ${settings.minWithdrawalPoints} Points."
                                requestedPts > profile.balancePoints -> "Insufficient available points."
                                else -> null
                            }
                            if (errorMsg == null) showConfirm = true
                        },
                        modifier = Modifier.fillMaxWidth().testTag("wd_submit_button")
                    )
                }
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            containerColor = SurfaceWhite,
            title = { Text("Confirm Withdrawal") },
            text = {
                Text(
                    "Request ${FormatUtils.formatPoints(requestedPts)} to $bankName (IFSC: $ifsc).\n" +
                        "Fee: ${FormatUtils.formatPoints(feePts)}\n" +
                        "Final Payable: ${FormatUtils.formatInrAmount(payableInr)}"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirm = false
                    onSubmit(bankName, holderName, accountNumber, phone, ifsc, requestedPts, onBack)
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun IncomeDetailsScreen(
    transactions: List<PointTransaction>,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = LocalMesgoStrings.current
    var filter by remember { mutableStateOf("ALL") }
    val today = FormatUtils.todayDateKey()
    val yesterday = FormatUtils.yesterdayDateKey()
    val last7 = remember { FormatUtils.last7DateKeys() }

    val filtered = remember(transactions, filter) {
        when (filter) {
            "TODAY" -> transactions.filter { it.dateKey == today }
            "YESTERDAY" -> transactions.filter { it.dateKey == yesterday }
            "LAST7" -> transactions.filter { it.dateKey in last7 }
            else -> transactions
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GradientHeaderBar(
            title = s.incomeDetails,
            subtitle = "Permanent points ledger",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                val options = listOf("TODAY" to "Today", "YESTERDAY" to "Yesterday", "LAST7" to "Last 7 Days", "ALL" to "All")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(options) { (k, label) ->
                        FilterChip(
                            selected = filter == k,
                            onClick = { filter = k },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OceanBlue, selectedLabelColor = SurfaceWhite)
                        )
                    }
                }
            }
            if (filtered.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Filled.ReceiptLong,
                        title = "No Transactions",
                        message = "Approved task rewards, commissions, and withdrawals will appear here."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { tx ->
                    val isPositive = tx.points >= 0L
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.taskTitle.ifBlank { tx.type }, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    "${tx.transactionId} · ${tx.dateKey}",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                                Text(tx.type.replace('_', ' '), style = MaterialTheme.typography.labelSmall, color = OceanBlue)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${if (isPositive) "+" else ""}${tx.points} Points",
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPositive) SuccessEmerald else DangerRose
                                )
                                StatusPill(
                                    label = tx.status,
                                    backgroundColor = if (tx.status == "APPROVED") SuccessSoft else DangerSoft,
                                    contentColor = if (tx.status == "APPROVED") SuccessEmerald else DangerRose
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
fun WithdrawalOrdersScreen(
    withdrawals: List<WithdrawalRequest>,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = LocalMesgoStrings.current
    Column(modifier = Modifier.fillMaxSize()) {
        GradientHeaderBar(
            title = s.withdrawalOrders,
            subtitle = "History & payout status",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (withdrawals.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Filled.Wallet,
                        title = "No Withdrawal Orders",
                        message = "Once you request a payout, track Pending, Approved, Rejected, or Paid status here."
                    )
                }
            } else {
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
                            Column {
                                Text(wd.withdrawalId, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text("${wd.method} · ${wd.dateKey}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            StatusPill(wd.status, bg, fg)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Requested: ${FormatUtils.formatPoints(wd.requestedPoints)} · Fee: ${wd.feePoints} Points · Payable: ${FormatUtils.formatInrAmount(wd.inrAmount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OceanBlue
                        )
                        if (wd.paymentReference.isNotBlank()) {
                            Text("Ref: ${wd.paymentReference}", fontFamily = JetBrainsMono, fontSize = 11.sp, color = SuccessEmerald)
                        }
                        if (wd.adminRemarks.isNotBlank()) {
                            Text("Remarks: ${wd.adminRemarks}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
