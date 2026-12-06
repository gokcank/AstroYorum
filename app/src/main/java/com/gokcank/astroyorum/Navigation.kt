package com.gokcank.astroyorum

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.gokcank.astroyorum.data.AppConfig
import com.gokcank.astroyorum.data.UserPreferencesRepository
import com.gokcank.astroyorum.data.UserProfile
import com.gokcank.astroyorum.theme.*
import com.gokcank.astroyorum.ui.birthchart.BirthChartScreen
import com.gokcank.astroyorum.ui.home.HomeScreen
import com.gokcank.astroyorum.ui.moon.MoonScreen
import com.gokcank.astroyorum.ui.onboarding.OnboardingScreen
import com.gokcank.astroyorum.ui.profile.ProfileScreen
import com.gokcank.astroyorum.ui.splash.SplashScreen
import com.gokcank.astroyorum.ui.tarot.TarotScreen
import com.gokcank.astroyorum.ui.zodiac.ZodiacScreen
import kotlinx.coroutines.launch
import androidx.compose.material3.MaterialTheme

@Composable
fun MainNavigation(
    appConfig: AppConfig = AppConfig(),
    onRefreshConfig: () -> Unit = {}
) {
    val context = LocalContext.current
    val repo = remember { UserPreferencesRepository(context) }
    val scope = rememberCoroutineScope()

    val isOnboardingDone by repo.isOnboardingDone.collectAsStateWithLifecycle(false)
    val userProfile by repo.userProfile.collectAsStateWithLifecycle(UserProfile())
    var showSplash by rememberSaveable { mutableStateOf(true) }

    if (showSplash) {
        SplashScreen(
            onSplashFinished = { showSplash = false }
        )
    } else if (appConfig.maintenanceMode) {
        MaintenanceScreen(
            message = appConfig.welcomeMessage,
            onRetry = onRefreshConfig
        )
    } else if (!isOnboardingDone) {
        OnboardingScreen(
            onComplete = { profile ->
                scope.launch { repo.saveProfile(profile) }
            }
        )
    } else {
        AstroMainApp(
            userProfile = userProfile,
            welcomeMessage = appConfig.welcomeMessage,
            onSaveProfile = { profile ->
                scope.launch { repo.saveProfile(profile) }
            }
        )
    }
}

@Composable
private fun MaintenanceScreen(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.background))
            )
            .systemBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "🔮", fontSize = 56.sp)
            Text(
                text = "Bakım Çalışması",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = message.ifBlank { "Yıldızları güncelliyoruz. Lütfen kısa süre sonra tekrar deneyin." },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            OutlinedButton(
                onClick = onRetry,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Tekrar Kontrol Et 🔄")
            }
        }
    }
}

@Composable
private fun AstroMainApp(
    userProfile: UserProfile,
    welcomeMessage: String = "",
    onSaveProfile: (UserProfile) -> Unit,
    horoscopeViewModel: com.gokcank.astroyorum.ui.main.HoroscopeViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    var currentTab by rememberSaveable { mutableIntStateOf(0) }
    val backStack = rememberNavBackStack(HomeTab)

    val navItems = listOf(
        Triple("Ana Sayfa", "🏠", 0),
        Triple("Burçlar", "⭐", 1),
        Triple("Tarot", "🃏", 2),
        Triple("Ay", "🌙", 3),
        Triple("Profil", "👤", 4)
    )

    val horoscopeUiState by horoscopeViewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        navItems.forEach { (label, emoji, tabIndex) ->
                            val isSelected = currentTab == tabIndex
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        currentTab = tabIndex
                                        val tabName = when (tabIndex) {
                                            0 -> "home"
                                            1 -> "zodiac"
                                            2 -> "tarot"
                                            3 -> "moon"
                                            4 -> "profile"
                                            else -> "unknown"
                                        }
                                        com.gokcank.astroyorum.utils.AnalyticsHelper.logScreenView(tabName)
                                    }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(GoldenStardust.copy(0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = emoji, fontSize = 18.sp)
                                    }
                                } else {
                                    Text(text = emoji, fontSize = 18.sp)
                                }
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                when (currentTab) {
                    0 -> HomeScreen(
                        userProfile = userProfile,
                        horoscopeUiState = horoscopeUiState,
                        onNavigateToZodiac = { currentTab = 1 },
                        onNavigateToTarot = { currentTab = 2 },
                        onNavigateToMoon = { currentTab = 3 },
                        onNavigateToBirthChart = { backStack.add(BirthChartScreen) },
                        welcomeMessage = welcomeMessage,
                        onRetry = { horoscopeViewModel.fetchHoroscopes() }
                    )
                    1 -> ZodiacScreen(
                        initialSignId = userProfile.zodiacSignId,
                        horoscopeUiState = horoscopeUiState,
                        onRetry = { horoscopeViewModel.fetchHoroscopes() }
                    )
                    2 -> TarotScreen()
                    3 -> MoonScreen(horoscopeUiState = horoscopeUiState)
                    4 -> ProfileScreen(
                        userProfile = userProfile,
                        horoscopeUiState = horoscopeUiState,
                        onSaveProfile = onSaveProfile
                    )
                }
            }
        }

        // Doğum haritası ekranı (backstack)
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = entryProvider {
                entry<HomeTab> { /* Ana tab navigasyonu yukarıda */ }
                entry<BirthChartScreen> {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        BirthChartScreen(
                            userProfile = userProfile,
                            onBack = { backStack.removeLastOrNull() }
                        )
                    }
                }
            }
        )
    }

    val context = LocalContext.current
    var showExitDialog by remember { mutableStateOf(false) }
    val activity = context as? android.app.Activity

    androidx.activity.compose.BackHandler(enabled = backStack.size == 1) {
        showExitDialog = true
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Çıkış", color = GoldenStardust) },
            text = { Text("Uygulamadan çıkmak istediğinize emin misiniz?", color = MaterialTheme.colorScheme.onBackground) },
            containerColor = MaterialTheme.colorScheme.surface,
            confirmButton = {
                TextButton(onClick = { activity?.finish() }) {
                    Text("Evet", color = RoseQuartz)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Hayır", color = AquaGlow)
                }
            }
        )
    }
}

