package com.finfree.app.di

import com.finfree.app.data.notifications.FcmNotificationSender
import com.finfree.app.data.repository.ChallengeRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFunctions(): FirebaseFunctions =
        FirebaseFunctions.getInstance("asia-south1") // Mumbai region

    @Provides
    @Singleton
    fun provideFcmNotificationSender(
        functions: FirebaseFunctions
    ): FcmNotificationSender = FcmNotificationSender(functions)

    @Provides
    @Singleton
    fun provideChallengeRepository(
        firestore: FirebaseFirestore
    ): ChallengeRepository = ChallengeRepository(firestore)
}
