package com.finfree.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SupabaseModule {

    @Provides
    @Singleton
    fun provideSupabaseClient(): SupabaseClient {
        return createSupabaseClient(
            supabaseUrl = "https://gbrvevntgfwkoztuilfi.supabase.co",
            supabaseKey = "sb_publishable_C0SIXdTGvv8Kam7aZJWTZw_90Ne0e2o"
        ) {
            install(Postgrest)
            install(Auth)
        }
    }
}
