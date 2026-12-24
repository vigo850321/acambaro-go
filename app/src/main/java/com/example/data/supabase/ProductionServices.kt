package com.example.data.supabase

import com.example.data.repository.RepoResult
import com.example.location.GeoPoint
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

@Serializable
data class PaymentIntentResponseDto(
    @SerialName("payment_id") val paymentId: String,
    @SerialName("checkout_url") val checkoutUrl: String,
    val provider: String = "mercadopago",
    @SerialName("amount_mxn") val amountMxn: Double = 0.0,
    val status: String = "pending"
)

@Serializable
data class RiderLocationDto(
    @SerialName("rider_id") val riderId: String,
    @SerialName("active_order_id") val activeOrderId: String? = null,
    val lat: Double,
    val lng: Double,
    val heading: Float = 0f,
    @SerialName("is_online") val isOnline: Boolean = true
)

object ProductionServices {

    private val json = Json { ignoreUnknownKeys = true }
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    /**
     * Invokes Supabase Edge Function `create-payment-intent`.
     * All prices and payment provider secrets (Mercado Pago / Stripe) stay strictly server-side.
     */
    suspend fun createPaymentIntent(
        targetType: String,
        targetId: String
    ): RepoResult<PaymentIntentResponseDto> = withContext(Dispatchers.IO) {
        val client = SupabaseConfig.clientOrNull()
            ?: return@withContext RepoResult.Error("Supabase no está configurado.")
        val accessToken = client.auth.currentAccessTokenOrNull()
            ?: return@withContext RepoResult.Error("Inicia sesión para pagar con tarjeta.", isSessionExpired = true)

        runCatching {
            val payload = buildJsonObject {
                put("target_type", targetType)
                put("target_id", targetId)
            }.toString()
            val req = Request.Builder()
                .url("${SupabaseConfig.url}/functions/v1/create-payment-intent")
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("apikey", SupabaseConfig.anonKey)
                .post(payload.toRequestBody(jsonMedia))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("No se pudo iniciar el pago (${resp.code}): ${body.take(120)}")
                }
                json.decodeFromString<PaymentIntentResponseDto>(body)
            }
        }.fold(
            onSuccess = { RepoResult.Success(it) },
            onFailure = { it.toRepoError() }
        )
    }

    /**
     * Invokes Supabase Edge Function `delete-account` (Google Play Data Safety requirement).
     */
    suspend fun deleteAccount(): RepoResult<Unit> = withContext(Dispatchers.IO) {
        val client = SupabaseConfig.clientOrNull()
            ?: return@withContext RepoResult.Error("Supabase no está configurado.")
        val accessToken = client.auth.currentAccessTokenOrNull()
            ?: return@withContext RepoResult.Error("Tu sesión expiró. Vuelve a iniciar sesión.", isSessionExpired = true)

        runCatching {
            val req = Request.Builder()
                .url("${SupabaseConfig.url}/functions/v1/delete-account")
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("apikey", SupabaseConfig.anonKey)
                .post("{}".toRequestBody(jsonMedia))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("No se pudo eliminar la cuenta (${resp.code}).")
                }
            }
            Unit
        }.fold(
            onSuccess = { RepoResult.Success(Unit) },
            onFailure = { it.toRepoError() }
        )
    }

    /**
     * Persists FCM device token in `public.profiles.fcm_token`.
     */
    suspend fun syncFcmToken(token: String) {
        val client = SupabaseConfig.clientOrNull() ?: return
        val uid = client.auth.currentUserOrNull()?.id ?: return
        runCatching {
            client.postgrest.from("profiles").update({
                set("fcm_token", token)
            }) {
                filter { eq("id", uid) }
            }
        }
    }

    /**
     * Persists business owner notification sound preference in `public.profiles.notifications_sound_enabled`.
     */
    suspend fun syncSoundPreference(enabled: Boolean) {
        val client = SupabaseConfig.clientOrNull() ?: return
        val uid = client.auth.currentUserOrNull()?.id ?: return
        runCatching {
            client.postgrest.from("profiles").update({
                set("notifications_sound_enabled", enabled)
            }) {
                filter { eq("id", uid) }
            }
        }
    }

    /**
     * Sends periodic rider/mototaxi GPS coordinates to `public.rider_locations`.
     */
    suspend fun pushRiderLocation(point: GeoPoint, activeOrderId: String?) {
        val client = SupabaseConfig.clientOrNull() ?: return
        val uid = client.auth.currentUserOrNull()?.id ?: return
        runCatching {
            client.postgrest.from("rider_locations").upsert(
                RiderLocationDto(
                    riderId = uid,
                    activeOrderId = activeOrderId,
                    lat = point.lat,
                    lng = point.lng,
                    heading = point.heading,
                    isOnline = true
                )
            )
        }
    }

    /**
     * Observes live rider/driver GPS coordinates for active tracking & mototaxi screens.
     */
    fun observeRiderLocations(activeOrderId: String? = null): Flow<GeoPoint> = channelFlow {
        val client = SupabaseConfig.clientOrNull() ?: return@channelFlow
        if (client.auth.currentUserOrNull() == null) return@channelFlow

        val channel = client.realtime.channel("rider-locations-live")
        val changes = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "rider_locations"
        }
        val job = launch {
            changes
                .catch { /* Table may not be published yet */ }
                .collect {
                    val rows = runCatching {
                        client.postgrest.from("rider_locations")
                            .select {
                                if (!activeOrderId.isNullOrBlank()) {
                                    filter { eq("active_order_id", activeOrderId) }
                                }
                            }
                            .decodeList<RiderLocationDto>()
                    }.getOrNull().orEmpty()
                    val first = rows.firstOrNull() ?: return@collect
                    send(GeoPoint(first.lat, first.lng, first.heading))
                }
        }
        runCatching { channel.subscribe(blockUntilSubscribed = false) }
        try {
            kotlinx.coroutines.awaitCancellation()
        } finally {
            kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                job.cancel()
                runCatching { withTimeoutOrNull(1_500L) { channel.unsubscribe() } }
                runCatching { client.realtime.removeChannel(channel) }
            }
        }
    }.catch { }
}
