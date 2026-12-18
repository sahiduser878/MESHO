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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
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
    GAME("nav_game", Icons.Filled.Games),
    ACCOUNT("nav_account", Icons.Filled.AccountCircle)
}

private enum class SubRoute {
    NONE,
    CALENDAR,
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
    val gameScores by mesgoViewModel.gameScores.collectAsStateWithLifecycle()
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

            if (!profile.profileCompleted && !isAdmin) {
                OnboardingScreen(
                    isBusy = isBusy,
                    errorMessage = errorMessage,
                    onComplete = { mobile, invite, privacy, lang ->
                        mesgoViewModel.completeOnboarding(mobile, invite, privacy, lang)
                    }
                )
                return
            }

            val language = AppLanguage.fromCode(profile.preferredLanguage)
            val strings = remember(language) { stringsFor(language) }

            CompositionLocalProvider(LocalMesgoStrings provides strings) {
                var selectedTab by remember { mutableStateOf(MainTab.HOME) }
                var subRoute by remember { mutableStateOf(SubRoute.NONE) }
                var tasksInitialTab by remember { mutableStateOf("WEBSITE") }

                // First-Login Popup Announcement
                val activePopup = remember(announcements, profile.dismissedAnnouncementId) {
                    announcements.firstOrNull { it.active && it.id != profile.dismissedAnnouncementId }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isExpanded = maxWidth >= 700.dp

                    val contentBody: @Composable (Modifier) -> Unit = { mod ->
                        Column(modifier = mod.statusBarsPadding()) {
                            if (settings.maintenanceMode && !isAdmin) {
                                Surface(color = WarningSoft, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        "Maintenance mode is active. Withdrawals & tasks are temporarily paused.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarningAmber,
                                        modifier = Modifier.padding(10.dp)
                                    )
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
                                    SubRoute.SUPPORT -> SupportScreen(
                                        settings = settings,
                                        tickets = tickets,
                                        isBusy = isBusy,
                                        onSubmitTicket = { subj, msg, done ->
                                            mesgoViewModel.submitSupportTicket(profile.displayCode, subj, msg, done)
                                        },
                                        onNotice = { mesgoViewModel.showNotice(it) },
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
                                            onOpenGame = { selectedTab = MainTab.GAME },
                                            onOpenSupport = { subRoute = SubRoute.SUPPORT },
                                            onOpenLanguage = { selectedTab = MainTab.ACCOUNT },
                                            onOpenAdmin = { subRoute = SubRoute.ADMIN }
                                        )
                                        MainTab.TASKS -> TasksScreen(
                                            profile = profile,
                                            settings = settings,
                                            tasksState = tasksState,
                                            submissions = submissions,
                                            isBusy = isBusy,
                                            initialTab = tasksInitialTab,
                                            onSubmitProof = { task, base64, note, done ->
                                                mesgoViewModel.submitTaskProof(task, profile.displayCode, base64, note, done)
                                            },
                                            onShowNotice = { mesgoViewModel.showNotice(it) }
                                        )
                                        MainTab.INVITE -> InviteScreen(
                                            profile = profile,
                                            settings = settings,
                                            referrals = referrals,
                                            commissions = commissions,
                                            onNotice = { mesgoViewModel.showNotice(it) }
                                        )
                                        MainTab.GAME -> MiniGameScreen(
                                            profile = profile,
                                            scores = gameScores,
                                            onScoreRecorded = { label, score, dur ->
                                                mesgoViewModel.recordGameScore(label, score, dur)
                                            }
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
                            MainTab.GAME -> strings.navGame
                            MainTab.ACCOUNT -> strings.navAccount
                        }
                    }

                    Scaffold(
                        containerColor = SurfaceIce,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            if (!isExpanded && subRoute == SubRoute.NONE) {
                                NavigationBar(
                                    containerColor = SurfaceWhite,
                                    tonalElevation = 6.dp,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    MainTab.entries.forEach { tab ->
                                        NavigationBarItem(
                                            selected = selectedTab == tab,
                                            onClick = { selectedTab = tab },
                                            icon = { Icon(tab.icon, contentDescription = tabLabel(tab)) },
                                            label = { Text(tabLabel(tab), maxLines = 1) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = SapphirePrimary,
                                                selectedTextColor = OceanBlue,
                                                indicatorColor = SkyMist
                                            ),
                                            modifier = Modifier.testTag(tab.testTag)
                                        )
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

                // First-Login Announcement Popup
                if (activePopup != null) {
                    AlertDialog(
                        onDismissRequest = { mesgoViewModel.dismissAnnouncement(activePopup.id) },
                        containerColor = SurfaceWhite,
                        title = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (activePopup.imageUrl.isNotBlank() && FormatUtils.isValidSafeHttpUrl(activePopup.imageUrl)) {
                                    AsyncImage(
                                        model = activePopup.imageUrl,
                                        contentDescription = activePopup.heading,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(14.dp))
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_popup_welcome),
                                        contentDescription = "Announcement banner",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(14.dp))
                                    )
                                }
                                Text(activePopup.heading, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            }
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(activePopup.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                if (activePopup.note.isNotBlank()) {
                                    Text(activePopup.note, style = MaterialTheme.typography.labelSmall, color = OceanBlue)
                                }
                            }
                        },
                        confirmButton = {
                            GradientPrimaryButton(
                                text = "Continue",
                                onClick = { mesgoViewModel.dismissAnnouncement(activePopup.id) }
                            )
                        },
                        dismissButton = {
                            TextButton(onClick = { mesgoViewModel.dismissAnnouncement(activePopup.id) }) {
                                Text("Close")
                            }
                        }
                    )
                }
            }
        }
    }
}
