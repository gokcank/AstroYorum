package com.gokcank.astroyorum

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.gokcank.astroyorum.theme.AstroYorumTheme
import com.gokcank.astroyorum.data.UserPreferencesRepository
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // In-App Update kontrolü
    checkForAppUpdate()

    setContent {
      val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
          contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
      ) { isGranted: Boolean ->
          if (isGranted) {
              com.gokcank.astroyorum.scheduler.NotificationScheduler().scheduleDailyHoroscopeNotification(this)
          }
      }
      val repository = remember { UserPreferencesRepository(this) }
      val themePref by repository.themePreference.collectAsState(initial = 0)
      val appConfigRepository = remember { com.gokcank.astroyorum.data.AppConfigRepository(this) }
      var appConfig by remember { mutableStateOf(appConfigRepository.getCachedConfig()) }
      val scope = rememberCoroutineScope()
      val systemDark = isSystemInDarkTheme()
      val useDarkTheme = when (themePref) {
          1 -> false
          2 -> true
          else -> systemDark
      }

      androidx.compose.runtime.LaunchedEffect(useDarkTheme) {
          enableEdgeToEdge(
              statusBarStyle = SystemBarStyle.auto(
                  AndroidColor.TRANSPARENT,
                  AndroidColor.TRANSPARENT
              ) { useDarkTheme },
              navigationBarStyle = SystemBarStyle.auto(
                  AndroidColor.argb(0xE6, 0xFF, 0xFF, 0xFF),
                  AndroidColor.argb(0x80, 0x1B, 0x1B, 0x1B)
              ) { useDarkTheme }
          )
      }

      androidx.compose.runtime.LaunchedEffect(Unit) {
          appConfig = appConfigRepository.fetchRemoteConfig()
          
          if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
              if (androidx.core.content.ContextCompat.checkSelfPermission(
                      this@MainActivity,
                      android.Manifest.permission.POST_NOTIFICATIONS
                  ) != android.content.pm.PackageManager.PERMISSION_GRANTED
              ) {
                  permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
              } else {
                  com.gokcank.astroyorum.scheduler.NotificationScheduler().scheduleDailyHoroscopeNotification(this@MainActivity)
              }
          } else {
              com.gokcank.astroyorum.scheduler.NotificationScheduler().scheduleDailyHoroscopeNotification(this@MainActivity)
          }
      }

      AstroYorumTheme(themePref = themePref) { 
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { 
          MainNavigation(
              appConfig = appConfig,
              onRefreshConfig = {
                  scope.launch {
                      appConfig = appConfigRepository.fetchRemoteConfig(forceRefresh = true)
                  }
              }
          ) 
        } 
      }
    }
  }

  private fun checkForAppUpdate() {
      val appUpdateManager = com.google.android.play.core.appupdate.AppUpdateManagerFactory.create(this)
      val appUpdateInfoTask = appUpdateManager.appUpdateInfo
      appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
          if (appUpdateInfo.updateAvailability() == com.google.android.play.core.install.model.UpdateAvailability.UPDATE_AVAILABLE
              && appUpdateInfo.isUpdateTypeAllowed(com.google.android.play.core.install.model.AppUpdateType.FLEXIBLE)
          ) {
              try {
                  @Suppress("DEPRECATION")
                  appUpdateManager.startUpdateFlowForResult(
                      appUpdateInfo,
                      com.google.android.play.core.install.model.AppUpdateType.FLEXIBLE,
                      this,
                      1001
                  )
              } catch (e: Exception) {
                  // Hata yoksay
              }
          }
      }
  }
}
