package com.example.data

import com.example.data.repository.AuthRepository
import com.example.data.repository.BusinessRepository
import com.example.data.repository.FakeAuthRepository
import com.example.data.repository.FakeBusinessRepository
import com.example.data.repository.FakeOrderRepository
import com.example.data.repository.FakePromoRepository
import com.example.data.repository.OrderRepository
import com.example.data.repository.PromoRepository
import com.example.data.supabase.SupabaseAuthRepository
import com.example.data.supabase.SupabaseBusinessRepository
import com.example.data.supabase.SupabaseConfig
import com.example.data.supabase.SupabaseOrderRepository
import com.example.data.supabase.SupabasePromoRepository

class AppContainer(
    val authRepository: AuthRepository,
    val businessRepository: BusinessRepository,
    val orderRepository: OrderRepository,
    val promoRepository: PromoRepository
) {
    val isSupabaseEnabled: Boolean
        get() = authRepository.isConfigured

    companion object {
        @Volatile
        private var instance: AppContainer? = null

        fun default(): AppContainer = instance ?: synchronized(this) {
            instance ?: createDefault().also { instance = it }
        }

        private fun createDefault(): AppContainer {
            val client = SupabaseConfig.clientOrNull()
            return if (client != null) {
                AppContainer(
                    authRepository = SupabaseAuthRepository(client),
                    businessRepository = SupabaseBusinessRepository(client),
                    orderRepository = SupabaseOrderRepository(client),
                    promoRepository = SupabasePromoRepository(client)
                )
            } else {
                AppContainer(
                    authRepository = FakeAuthRepository(isConfigured = false),
                    businessRepository = FakeBusinessRepository(),
                    orderRepository = FakeOrderRepository(),
                    promoRepository = FakePromoRepository()
                )
            }
        }

        fun fake(
            authRepository: AuthRepository = FakeAuthRepository(),
            businessRepository: BusinessRepository = FakeBusinessRepository(),
            orderRepository: OrderRepository = FakeOrderRepository(),
            promoRepository: PromoRepository = FakePromoRepository()
        ): AppContainer = AppContainer(
            authRepository = authRepository,
            businessRepository = businessRepository,
            orderRepository = orderRepository,
            promoRepository = promoRepository
        )
    }
}
