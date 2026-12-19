package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AppLanguage
import com.example.core.FormatUtils
import com.example.core.LocalMesgoStrings
import com.example.core.UiState
import com.example.core.stringsFor
import com.example.data.AdminRepository
import com.example.ui.theme.GradientPrimaryButton
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SapphirePrimary
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.SkyMist
import com.example.ui.theme.SurfaceIce
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningSoft
import com.example.viewmodel.AdminViewModel
import com.example.viewmodel.MesgoViewModel
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab(val testTag: String, val icon: ImageVector) {
    HOME("nav_home", Icons.Filled.Home),
    TASKS("nav_tasks", Icons.AutoMirrored.Filled.Assignment),
    INVITE("nav_invite", Icons.Filled.GroupAdd),
    ACCOUNT("nav_account", Icons.Filled.AccountCircle)
}

private enum class SubRoute {
    NONE,
    CALENDAR,
    PROMOTION,
    SUPPORT,
    WITHDRAW,
    INCOME_DETAILS,
    WITHDRAWAL_ORDERS,
    ADMIN
}

@Composable
fun MainShellScreen(
    mesgoViewModel: MesgoViewModel,
    onLogout: () -> Unit
) {
    val profileState by mesgoViewModel.profileState.collectAsStateWithLifecycle()
    val isAdmin by mesgoViewModel.isAdmin.collectAsStateWithLifecycle()
    val settings by mesgoViewModel.settings.collectAsStateWithLifecycle()
    val tasksState by mesgoViewModel.tasksState.collectAsStateWithLifecycle()
    val submissions by mesgoViewModel.submissions.collectAsStateWithLifecycle()
    val transactions by mesgoViewModel.transactions.collectAsStateWithLifecycle()
    val withdrawals by mesgoViewModel.withdrawals.collectAsStateWithLifecycle()
    val publicWithdrawals by mesgoViewModel.publicWithdrawals.collectAsStateWithLifecycle()
    val referrals by mesgoViewModel.referrals.collectAsStateWithLifecycle()
    val commissions by mesgoViewModel.commissions.collectAsStateWithLifecycle()
    val checkins by mesgoViewModel.checkins.collectAsStateWithLifecycle()
    val banners by mesgoViewModel.banners.collectAsStateWithLifecycle()
    val announcements by mesgoViewModel.announcements.collectAsStateWithLifecycle()
    val tickets by mesgoViewModel.supportTickets.collectAsStateWithLifecycle()
    val isBusy by mesgoViewModel.isBusy.collectAsStateWithLifecycle()
    val statusMessage by mesgoViewModel.statusMessage.collectAsStateWithLifecycle()
    val errorMessage by mesgoViewModel.errorMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage, errorMessage) {
        val msg = statusMessage ?: errorMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            mesgoViewModel.clearMessages()
        }
    }

    when (val pState = profileState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = OceanBlue)
            }
        }
        is UiState.Error -> {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(pState.message, color = TextPrimary)
            }
        }
        is UiState.Success -> {
            val profile = pState.data
            if (profile == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = OceanBlue)
                }
                return
            }

            val language = AppLanguage.fromCode(profile.preferredLanguage)
            val strings = remember(language) { stringsFor(language) }

            CompositionLocalProvider(LocalMesgoStrings provides strings) {
                var selectedTab by remember { mutableStateOf(MainTab.HOME) }
                var subRoute by remember { mutableStateOf(SubRoute.NONE) }
                var tasksInitialTab by remember { mutableStateOf("WEBSITE") }
                var showMaintenanceDialog by remember { mutableStateOf(false) }
                var dismissedWarningSnapshot by remember { mutableStateOf("") }

                val maintenanceText = settings.maintenanceMessage
                    .ifBlank { "App is under maintenance. Please try again a few minutes later." }

                val showWarningBanner = profile.warningMessage.isNotBlank() &&
                    dismissedWarningSnapshot != profile.warningMessage

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isExpanded = maxWidth >= 700.dp

                    val contentBody: @Composable (Modifier) -> Unit = { mod ->
                        Column(modifier = mod.statusBarsPadding()) {
                            if (settings.maintenanceMode && !isAdmin) {
                                Surface(
                                    color = WarningSoft,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showMaintenanceDialog = true }
                                ) {
                                    Text(
                                        maintenanceText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = WarningAmber,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                            if (showWarningBanner) {
                                Surface(
                                    color = ColorWarningCardBg(),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .border(1.dp, WarningAmber.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Filled.Warning,
                                            contentDescription = "Official Warning",
                                            tint = WarningAmber,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "Admin Warning (${profile.warningCount.coerceAtLeast(1L)})",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = WarningAmber
                                            )
                                            Text(
                                                profile.warningMessage,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextPrimary
                                            )
                                        }
                                        TextButton(
                                            onClick = { dismissedWarningSnapshot = profile.warningMessage }
                                        ) {
                                            Text("OK", fontWeight = FontWeight.Bold, color = WarningAmber)
                                        }
                                    }
                                }
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                when (subRoute) {
                                    SubRoute.CALENDAR -> SignInCalendarScreen(
                                        profile = profile,
                                        settings = settings,
                                        checkins = checkins,
                                        isBusy = isBusy,
                                        onClaim = { mesgoViewModel.claimDailyCheckin(profile) },
                                        onBack = { subRoute = SubRoute.NONE }
                                    )
                                    SubRoute.PROMOTION -> PromotionDashboardScreen(
                                        profile = profile,
                                        referrals = referrals,
                                        commissions = commissions,
                                        transactions = transactions,
                                        onBack = { subRoute = SubRoute.NONE }
                                    )
                                    SubRoute.SUPPORT -> SupportScreen(
                                        settings = settings,
                                        tickets = tickets,
                                        isBusy = isBusy,
                                        isAdmin = isAdmin,
                                        onSubmitTicket = { subj, msg, done ->
                                            mesgoViewModel.submitSupportTicket(profile.displayCode, subj, msg, done)
                                        },
                                        onNotice = { mesgoViewModel.showNotice(it) },
                                        onBlockedByMaintenance = { showMaintenanceDialog = true },
                                        onBack = { subRoute = SubRoute.NONE }
                                    )
                                    SubRoute.WITHDRAW -> WithdrawalScreen(
                                        profile = profile,
                                        settings = settings,
                                        isBusy = isBusy,
                                        onSubmit = { bank, holder, acct, phone, ifsc, pts, done ->
                                            mesgoViewModel.submitWithdrawal(profile, bank, holder, acct, phone, ifsc, pts, done)
                                        },
                                        onBack = { subRoute = SubRoute.NONE }
                                    )
                                    SubRoute.INCOME_DETAILS -> IncomeDetailsScreen(
                                        transactions = transactions,
                                        onBack = { subRoute = SubRoute.NONE }
                                    )
                                    SubRoute.WITHDRAWAL_ORDERS -> WithdrawalOrdersScreen(
                                        withdrawals = withdrawals,
                                        onBack = { subRoute = SubRoute.NONE }
                                    )
                                    SubRoute.ADMIN -> {
                                        if (isAdmin) {
                                            val adminVm: AdminViewModel = viewModel(
                                                key = "admin_${mesgoViewModel.currentUserId}",
                                                factory = viewModelFactory {
                                                    initializer {
                                                        val app = checkNotNull(this[APPLICATION_KEY])
                                                        val db = FirebaseFirestore.getInstance(
                                                            app.getString(R.string.firestore_database_id)
                                                        )
                                                        AdminViewModel(AdminRepository(db))
                                                    }
                                                }
                                            )
                                            AdminDashboardScreen(
                                                adminViewModel = adminVm,
                                                settings = settings,
                                                onBack = { subRoute = SubRoute.NONE }
                                            )
                                        } else {
                                            subRoute = SubRoute.NONE
                                        }
                                    }
                                    SubRoute.NONE -> when (selectedTab) {
                                        MainTab.HOME -> HomeScreen(
                                            profile = profile,
                                            settings = settings,
                                            isAdmin = isAdmin,
                                            banners = banners,
                                            publicWithdrawals = publicWithdrawals,
                                            onOpenTasks = { tasksInitialTab = "WEBSITE"; selectedTab = MainTab.TASKS },
                                            onOpenActivity = { tasksInitialTab = "HISTORY"; selectedTab = MainTab.TASKS },
                                            onOpenInvite = { selectedTab = MainTab.INVITE },
                                            onOpenCalendar = { subRoute = SubRoute.CALENDAR },
                                            onOpenPromotion = { subRoute = SubRoute.PROMOTION },
                                            onOpenSupport = { subRoute = SubRoute.SUPPORT },
                                            onOpenLanguage = { selectedTab = MainTab.ACCOUNT },
                                            onOpenAdmin = { subRoute = SubRoute.ADMIN },
                                            onBlockedByMaintenance = { showMaintenanceDialog = true }
                                        )
                                        MainTab.TASKS -> TasksScreen(
                                            profile = profile,
                                            settings = settings,
                                            tasksState = tasksState,
                                            submissions = submissions,
                                            isBusy = isBusy,
                                            isAdmin = isAdmin,
                                            initialTab = tasksInitialTab,
                                            onSubmitProof = { task, base64, note, done ->
                                                mesgoViewModel.submitTaskProof(task, profile.displayCode, base64, note, done)
                                            },
                                            onShowNotice = { mesgoViewModel.showNotice(it) },
                                            onBlockedByMaintenance = { showMaintenanceDialog = true }
                                        )
                                        MainTab.INVITE -> InviteScreen(
                                            profile = profile,
                                            settings = settings,
                                            referrals = referrals,
                                            commissions = commissions,
                                            onNotice = { mesgoViewModel.showNotice(it) }
                                        )
                                        MainTab.ACCOUNT -> AccountScreen(
                                            profile = profile,
                                            settings = settings,
                                            isAdmin = isAdmin,
                                            onOpenWithdraw = { subRoute = SubRoute.WITHDRAW },
                                            onOpenIncomeDetails = { subRoute = SubRoute.INCOME_DETAILS },
                                            onOpenWithdrawalOrders = { subRoute = SubRoute.WITHDRAWAL_ORDERS },
                                            onOpenAdmin = { subRoute = SubRoute.ADMIN },
                                            onChangeLanguage = { mesgoViewModel.changeLanguage(it) },
                                            onLogout = onLogout,
                                            onNotice = { mesgoViewModel.showNotice(it) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val tabLabel: (MainTab) -> String = { tab ->
                        when (tab) {
                            MainTab.HOME -> strings.navHome
                            MainTab.TASKS -> strings.navTasks
                            MainTab.INVITE -> strings.navInvite
                            MainTab.ACCOUNT -> strings.navAccount
                        }
                    }

                    Scaffold(
                        containerColor = SurfaceIce,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            if (!isExpanded && subRoute == SubRoute.NONE) {
                                // Floating Curved Pill Bottom Navigation Bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .navigationBarsPadding()
                                        .padding(horizontal = 20.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(32.dp),
                                        color = SurfaceWhite,
                                        shadowElevation = 14.dp,
                                        tonalElevation = 4.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(
                                                1.dp,
                                                OutlineMist.copy(alpha = 0.85f),
                                                RoundedCornerShape(32.dp)
                                            )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 8.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            MainTab.entries.forEach { tab ->
                                                val selected = selectedTab == tab
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(26.dp))
                                                        .background(if (selected) SkyMist else SurfaceWhite)
                                                        .clickable { selectedTab = tab }
                                                        .padding(vertical = 8.dp, horizontal = 4.dp)
                                                        .testTag(tab.testTag),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = tab.icon,
                                                            contentDescription = tabLabel(tab),
                                                            tint = if (selected) SapphirePrimary else TextSecondary,
                                                            modifier = Modifier.size(22.dp)
                                                        )
                                                        Spacer(modifier = Modifier.height(2.dp))
                                                        Text(
                                                            text = tabLabel(tab),
                                                            fontSize = 10.sp,
                                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                            color = if (selected) OceanBlue else TextSecondary,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        if (isExpanded && subRoute == SubRoute.NONE) {
                            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                                NavigationRail(
                                    containerColor = SurfaceWhite,
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    MainTab.entries.forEach { tab ->
                                        NavigationRailItem(
                                            selected = selectedTab == tab,
                                            onClick = { selectedTab = tab },
                                            icon = { Icon(tab.icon, contentDescription = tabLabel(tab)) },
                                            label = { Text(tabLabel(tab)) }
                                        )
                                    }
                                }
                                contentBody(Modifier.weight(1f).fillMaxHeight())
                            }
                        } else {
                            contentBody(Modifier.fillMaxSize().padding(innerPadding))
                        }
                    }
                }

                // Maintenance Mode Error Popup when a user taps any external link
                if (showMaintenanceDialog) {
                    AlertDialog(
                        onDismissRequest = { showMaintenanceDialog = false },
                        containerColor = SurfaceWhite,
                        icon = {
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = null,
                                tint = WarningAmber,
                                modifier = Modifier.size(32.dp)
                            )
                        },
                        title = {
                            Text(
                                "App Under Maintenance",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                        },
                        text = {
                            Text(
                                maintenanceText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        },
                        confirmButton = {
                            GradientPrimaryButton(
                                text = "OK",
                                onClick = { showMaintenanceDialog = false },
                                modifier = Modifier.testTag("maintenance_ok_button")
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorWarningCardBg() = WarningSoft
