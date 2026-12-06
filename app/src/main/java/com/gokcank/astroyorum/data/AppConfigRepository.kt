package com.gokcank.astroyorum.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.gokcank.astroyorum.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonPrimitive

data class AppConfig(
    val maintenanceMode: Boolean = false,
    val welcomeMessage: String = ""
)

@Serializable
data class AppConfigRow(
    val key: String,
    val value: JsonElement,
    val description: String? = null
)

class AppConfigRepository(private val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_config_prefs", Context.MODE_PRIVATE)

    private val hasSupabaseConfig: Boolean
        get() = BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    private val supabase by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY
        ) {
            install(Postgrest)
        }
    }

    fun getCachedConfig(): AppConfig = AppConfig(
        maintenanceMode = prefs.getBoolean("maintenance_mode", false),
        welcomeMessage = prefs.getString("welcome_message", "") ?: ""
    )

    suspend fun fetchRemoteConfig(forceRefresh: Boolean = false): AppConfig {
        val cached = getCachedConfig()
        if (!hasSupabaseConfig) return cached

        val lastFetchTime = prefs.getLong("last_fetch_time", 0L)
        val currentTime = System.currentTimeMillis()
        val cacheDurationMs = 60 * 60 * 1000L // 1 saat

        // Bakım modundayken önbelleğe takılmamak için daima sunucudan taze kontrol et
        if (!forceRefresh && !cached.maintenanceMode && currentTime - lastFetchTime < cacheDurationMs) {
            if (BuildConfig.DEBUG) {
                Log.d("AppConfigRepository", "Cache geçerli, lokalden okunuyor.")
            }
            return cached
        }

        // Cache yoksa, süresi dolmuşsa veya zorunlu yenileme istendiyse Supabase'den çek
        return try {
            val rows = supabase.from("app_config")
                .select()
                .decodeList<AppConfigRow>()

            var maintenanceMode = false
            var welcomeMessage = ""
            rows.forEach { row ->
                val primitive = row.value.jsonPrimitive
                when (row.key) {
                    "maintenance_mode" -> {
                        maintenanceMode = primitive.booleanOrNull
                            ?: primitive.content.equals("true", ignoreCase = true)
                    }
                    "welcome_message" -> {
                        if (primitive.isString) {
                            welcomeMessage = primitive.content
                        }
                    }
                }
            }

            // Cache'e yaz
            prefs.edit().apply {
                putLong("last_fetch_time", currentTime)
                putBoolean("maintenance_mode", maintenanceMode)
                putString("welcome_message", welcomeMessage)
                apply()
            }

            val result = AppConfig(maintenanceMode = maintenanceMode, welcomeMessage = welcomeMessage)
            if (BuildConfig.DEBUG) {
                Log.d("AppConfigRepository", "Remote Config Supabase'den çekildi: $result")
            }
            result
        } catch (e: Exception) {
            Log.e("AppConfigRepository", "Remote Config çekilirken hata oluştu", e)
            cached
        }
    }
}
