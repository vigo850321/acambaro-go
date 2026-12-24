package com.example.data.supabase

import com.example.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import io.ktor.client.engine.okhttp.OkHttp
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.seconds

object SupabaseConfig {
    val url: String
        get() = BuildConfig.SUPABASE_URL.trim()

    val anonKey: String
        get() = BuildConfig.SUPABASE_ANON_KEY.trim()

    val googleWebClientId: String
        get() = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()

    val isConfigured: Boolean
        get() = url.startsWith("https://") &&
            !url.contains("YOUR_", ignoreCase = true) &&
            anonKey.isNotBlank() &&
            !anonKey.contains("YOUR_", ignoreCase = true)

    val isGoogleSignInConfigured: Boolean
        get() = googleWebClientId.isNotBlank() &&
            !googleWebClientId.contains("YOUR_", ignoreCase = true)

    @Volatile
    private var cachedClient: SupabaseClient? = null

    fun clientOrNull(): SupabaseClient? {
        if (!isConfigured) return null
        return cachedClient ?: synchronized(this) {
            cachedClient ?: createSupabaseClient(
                supabaseUrl = url,
                supabaseKey = anonKey
            ) {
                httpEngine = OkHttp.create {
                    config {
                        pingInterval(25, TimeUnit.SECONDS)
                        retryOnConnectionFailure(true)
                    }
                }
                install(Auth)
                install(Postgrest)
                install(Realtime) {
                    // Avoid aggressive 7s reconnect spam on background/offline networks
                    reconnectDelay = 30.seconds
                    disconnectOnNoSubscriptions = true
                }
                install(Storage)
            }.also { cachedClient = it }
        }
    }
}
