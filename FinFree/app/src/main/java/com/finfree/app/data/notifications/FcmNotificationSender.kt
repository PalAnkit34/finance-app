package com.finfree.app.data.notifications

import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sends FCM push notifications via Firebase Cloud Functions.
 *
 * Cloud Function "sendPushNotification" must be deployed with payload:
 * { token, title, body, data }
 *
 * If you prefer to use FCM HTTP v1 directly from server, replace this
 * with a Retrofit call to your backend.
 */
@Singleton
class FcmNotificationSender @Inject constructor(
    private val functions: FirebaseFunctions
) {
    suspend fun sendPush(
        token: String,
        title: String,
        body: String,
        data: Map<String, String> = emptyMap()
    ) {
        val payload = hashMapOf(
            "token" to token,
            "title" to title,
            "body"  to body,
            "data"  to data
        )
        functions
            .getHttpsCallable("sendPushNotification")
            .call(payload)
            .await()
    }
}
