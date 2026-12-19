package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.AuthHelper
import com.example.core.AppLanguage
import com.example.core.FormatUtils
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DangerRose
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GradientPrimaryButton
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MesgoHeroGradient
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.SapphirePrimary
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyMist
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SurfaceWhite
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun SplashScreen(onContinue: () -> Unit) {
    data class OnboardingPage(
        val title: String,
        val subtitle: String,
        val description: String,
        val imageRes: Int,
        val badge: String,
        val isLogo: Boolean = false
    )

    val pages = remember {
        listOf(
            OnboardingPage(
                title = "Welcome to LINKGO",
                subtitle = "Complete Tasks. Earn Points. Grow Together.",
                description = "Your daily task and rewards platform with transparent verification, real-time tracking, and secure payouts.",
                imageRes = R.drawable.linkgo_icon_fg,
                badge = "SCREEN 1 OF 5",
                isLogo = true
            ),
            OnboardingPage(
                title = "Complete Tasks",
                subtitle = "Daily Assigned Links & Proof Review",
                description = "Open up to 100 assigned links daily, complete legitimate activities, upload screenshot proof, and earn approved rewards.",
                imageRes = R.drawable.linkgo_onboard_tasks,
                badge = "TASK CENTER"
            ),
            OnboardingPage(
                title = "Earn Rewards",
                subtitle = "60 Points = ₹1 INR",
                description = "Track every earned Point in your complete transaction history and withdraw securely to your bank from 12,000 Points (₹200).",
                imageRes = R.drawable.linkgo_onboard_rewards,
                badge = "TRANSPARENT WALLET"
            ),
            OnboardingPage(
                title = "Invite Friends",
                subtitle = "10% Direct Referral Commission",
                description = "Share your personal link or 6-character code and receive 10% commission on your directly invited friends' approved task earnings.",
                imageRes = R.drawable.linkgo_onboard_invite,
                badge = "SINGLE-LEVEL REFERRAL"
            ),
            OnboardingPage(
                title = "Daily Attendance",
                subtitle = "40 Approved Tasks = 120 Points",
                description = "Unlock your daily 120 Points sign-in bonus, mark the full monthly calendar, and reach 28-day milestone bonuses up to 5,000 Points.",
                imageRes = R.drawable.linkgo_onboard_calendar,
                badge = "28-DAY MILESTONES"
            )
        )
    }

    val pagerState = androidx.compose.foundation.pager.rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(SapphireDeep, SapphirePrimary, OceanBlue, Color(0xFFEAF6FF))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Brand + Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.linkgo_icon_fg),
                        contentDescription = "LINKGO logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, CyanAccent.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LINKGO",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.6.sp
                        ),
                        color = SurfaceWhite
                    )
                }
                if (pagerState.currentPage < pages.lastIndex) {
                    androidx.compose.material3.TextButton(
                        onClick = onContinue,
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text("Skip", color = SkyMist, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // 5-Screen Pager
            androidx.compose.foundation.pager.HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val page = pages[pageIndex]
                val pageOffset = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                val cardScale = lerp(0.90f, 1f, 1f - pageOffset)
                val cardAlpha = lerp(0.42f, 1f, 1f - pageOffset)
                val imageParallax = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction) * 60f

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 12.dp)
                        .graphicsLayer {
                            alpha = cardAlpha
                            scaleX = cardScale
                            scaleY = cardScale
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        shadowElevation = 20.dp,
                        color = if (page.isLogo) SapphirePrimary else SurfaceWhite,
                        modifier = Modifier
                            .size(if (page.isLogo) 190.dp else 230.dp)
                            .graphicsLayer {
                                translationX = imageParallax
                            }
                            .border(
                                2.dp,
                                CyanAccent.copy(alpha = 0.7f),
                                RoundedCornerShape(30.dp)
                            )
                    ) {
                        Image(
                            painter = painterResource(id = page.imageRes),
                            contentDescription = page.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 26.dp,
                        contentPadding = PaddingValues(22.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            SplashMetricChipDark(page.badge)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = page.title,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = page.subtitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = OceanBlue,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = page.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Smooth Animated Pill Dot Indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                repeat(pages.size) { index ->
                    val active = pagerState.currentPage == index
                    val dotWidth by animateDpAsState(
                        targetValue = if (active) 30.dp else 8.dp,
                        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
                        label = "onboarding_dot_width"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(dotWidth)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) OceanBlue else OceanBlue.copy(alpha = 0.25f))
                    )
                }
            }

            // Bottom Previous / Next / Get Started Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (pagerState.currentPage > 0) {
                    androidx.compose.material3.OutlinedButton(
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(0.42f)
                            .height(50.dp)
                            .testTag("onboarding_prev_button")
                    ) {
                        Text("Previous", fontWeight = FontWeight.Bold, color = SapphirePrimary)
                    }
                }
                GradientPrimaryButton(
                    text = if (pagerState.currentPage == pages.lastIndex) "Get Started" else "Next",
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    onClick = {
                        if (pagerState.currentPage < pages.lastIndex) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        } else {
                            onContinue()
                        }
                    },
                    modifier = Modifier
                        .weight(if (pagerState.currentPage > 0) 0.58f else 1f)
                        .testTag(if (pagerState.currentPage == pages.lastIndex) "splash_continue_button" else "onboarding_next_button")
                )
            }
        }
    }
}

@Composable
private fun SplashMetricChipDark(text: String) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = SkyMist,
        modifier = Modifier.border(1.dp, CyanAccent.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = SapphirePrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val deepMidnight = Color(0xFF051329)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(deepMidnight)
    ) {
        // Rich Top Graphic Poster with downward fade
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .align(Alignment.TopCenter)
        ) {
            Image(
                painter = painterResource(id = R.drawable.linkgo_auth_top_poster),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to deepMidnight.copy(alpha = 0.12f),
                                0.55f to deepMidnight.copy(alpha = 0.38f),
                                0.88f to deepMidnight.copy(alpha = 0.88f),
                                1.0f to deepMidnight
                            )
                        )
                    )
            )
        }

        // Rich Bottom Graphic Poster with upward fade
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .align(Alignment.BottomCenter)
        ) {
            Image(
                painter = painterResource(id = R.drawable.linkgo_auth_bottom_poster),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to deepMidnight,
                                0.18f to deepMidnight.copy(alpha = 0.86f),
                                0.55f to deepMidnight.copy(alpha = 0.32f),
                                1.0f to deepMidnight.copy(alpha = 0.15f)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Centered App Logo
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFF061E40),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .size(92.dp)
                    .border(1.5.dp, CyanAccent.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.linkgo_icon_fg),
                    contentDescription = "LinkGo Task Logo",
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "LINKGO TASK",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                ),
                color = SurfaceWhite
            )
            Text(
                text = "Complete Tasks. Earn Points. Grow Together.",
                style = MaterialTheme.typography.bodyMedium,
                color = SkyMist.copy(alpha = 0.92f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(22.dp))

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp,
                contentPadding = PaddingValues(22.dp)
            ) {
                Text(
                    text = "Quick Google Access",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "One-tap Gmail sign-in automatically creates your LinkGo Task account and opens your dashboard directly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))

                FeatureBullet(Icons.Filled.CheckCircle, "Admin-verified daily task rewards (60 Points = ₹1)")
                Spacer(modifier = Modifier.height(8.dp))
                FeatureBullet(Icons.Filled.Security, "Server-protected balances & private bank details")
                Spacer(modifier = Modifier.height(8.dp))
                FeatureBullet(Icons.Filled.VerifiedUser, "Single-level 10% direct referral commission")

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        errorText = null
                        isLoading = true
                        AuthHelper.onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorText = msg
                            },
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SapphirePrimary,
                        contentColor = SurfaceWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = SurfaceWhite,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Sign in with Google",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (!errorText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = DangerRose
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureBullet(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SuccessEmerald,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary
        )
    }
}

@Composable
fun OnboardingScreen(
    isBusy: Boolean,
    errorMessage: String?,
    onComplete: (mobile: String, inviteCode: String, privacyAccepted: Boolean, languageCode: String) -> Unit
) {
    var mobile by remember { mutableStateOf("") }
    var inviteCode by remember { mutableStateOf("") }
    var captchaTarget by remember { mutableStateOf(FormatUtils.generateCaptcha()) }
    var captchaInput by remember { mutableStateOf("") }
    var privacyAccepted by remember { mutableStateOf(false) }
    var selectedLang by remember { mutableStateOf(AppLanguage.EN) }
    var localError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MesgoHeroGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .widthIn(max = 540.dp)
                .align(Alignment.Center)
        ) {
            Text(
                text = "Complete Registration",
                style = MaterialTheme.typography.headlineMedium,
                color = SurfaceWhite
            )
            Text(
                text = "Verify your mobile number, security captcha, and optional referral code.",
                style = MaterialTheme.typography.bodyMedium,
                color = SkyMist.copy(alpha = 0.88f)
            )
            Spacer(modifier = Modifier.height(18.dp))

            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { if (it.length <= 10) mobile = it.filter { c -> c.isDigit() } },
                    label = { Text("Indian Mobile Number (+91)") },
                    leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = OceanBlue) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBlue,
                        unfocusedBorderColor = OutlineMist
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_mobile_input")
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = inviteCode,
                    onValueChange = { if (it.length <= 6) inviteCode = it.uppercase() },
                    label = { Text("Invitation Code (Optional, 6 chars)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBlue,
                        unfocusedBorderColor = OutlineMist
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_invite_input")
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(0.55f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SkyMist)
                            .border(1.dp, SkyBlue, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = captchaTarget.toCharArray().joinToString(" "),
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = SapphirePrimary
                        )
                    }
                    IconButton(onClick = {
                        captchaTarget = FormatUtils.generateCaptcha()
                        captchaInput = ""
                    }) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = "Refresh captcha",
                            tint = OceanBlue
                        )
                    }
                    OutlinedTextField(
                        value = captchaInput,
                        onValueChange = { if (it.length <= 5) captchaInput = it.uppercase() },
                        label = { Text("Captcha") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.65f)
                            .testTag("onboarding_captcha_input")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Preferred Language",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        val active = selectedLang == lang
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) OceanBlue else SkyMist,
                            modifier = Modifier
                                .clickable { selectedLang = lang }
                                .testTag("lang_${lang.code}")
                        ) {
                            Text(
                                text = lang.nativeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) SurfaceWhite else SapphirePrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { privacyAccepted = !privacyAccepted },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = privacyAccepted,
                        onCheckedChange = { privacyAccepted = it },
                        colors = CheckboxDefaults.colors(checkedColor = OceanBlue)
                    )
                    Text(
                        text = "I accept the LinkGo Task Privacy Policy and legitimate task guidelines.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                val shownError = localError ?: errorMessage
                if (!shownError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = shownError,
                        style = MaterialTheme.typography.bodySmall,
                        color = DangerRose
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                GradientPrimaryButton(
                    text = "Complete & Enter Dashboard",
                    loading = isBusy,
                    onClick = {
                        localError = when {
                            !FormatUtils.isValidIndianMobile(mobile) -> "Enter a valid 10-digit Indian mobile number."
                            captchaInput.trim().uppercase() != captchaTarget -> {
                                captchaTarget = FormatUtils.generateCaptcha()
                                captchaInput = ""
                                "Captcha mismatch. Please enter the new code."
                            }
                            inviteCode.isNotBlank() && inviteCode.trim().length != 6 -> "Invitation code must be 6 characters."
                            !privacyAccepted -> "Please accept the Privacy Policy."
                            else -> null
                        }
                        if (localError == null) {
                            onComplete(mobile, inviteCode, privacyAccepted, selectedLang.code)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_submit_button")
                )
            }
        }
    }
}
