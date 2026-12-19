package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthHelper
import com.example.auth.AuthHelper.authStateFlow
import com.example.core.NetworkMonitor
import com.example.core.OfflineConnectionScreen
import com.example.data.MesgoRepository
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MainShellScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.MesgoTaskTheme
import com.example.viewmodel.MesgoViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MesgoTaskTheme {
                MesgoAppRoot()
            }
        }
    }
}

@Composable
private fun MesgoAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val prefs = remember(context) { context.getSharedPreferences("linkgo_prefs", Context.MODE_PRIVATE) }
    var splashDismissed by remember {
        mutableStateOf(auth.currentUser != null || prefs.getBoolean("onboarding_done", false))
    }
    val markOnboardingDone = {
        prefs.edit().putBoolean("onboarding_done", true).apply()
        splashDismissed = true
    }

    val isOnline by remember(context) { NetworkMonitor.observeConnectivity(context) }
        .collectAsStateWithLifecycle(initialValue = NetworkMonitor.isConnected(context))
    var manualOfflineRetry by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            AuthHelper.attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = { markOnboardingDone() },
                onUnauthenticated = { /* Stay on onboarding / sign-in */ }
            )
        }
    }

    if (!isOnline && manualOfflineRetry >= 0) {
        OfflineConnectionScreen(onRetry = { manualOfflineRetry += 1 })
        return
    }

    val user = currentUser
    if (user == null) {
        if (!splashDismissed) {
            SplashScreen(onContinue = { markOnboardingDone() })
        } else {
            AuthScreen(onAuthSuccess = { markOnboardingDone() })
        }
    } else {
        val uid = user.uid
        // Key composition AND ViewModel by uid so switching accounts disposes old listeners cleanly
        key(uid) {
            val mesgoViewModel: MesgoViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId).apply {
                            runCatching {
                                firestoreSettings = FirebaseFirestoreSettings.Builder()
                                    .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                                    .build()
                            }
                        }
                        MesgoViewModel(MesgoRepository(db), uid)
                    }
                }
            )
            MainShellScreen(
                mesgoViewModel = mesgoViewModel,
                onLogout = {
                    AuthHelper.signOut(credentialManager, scope) {
                        splashDismissed = true
                    }
                }
            )
        }
    }
}
