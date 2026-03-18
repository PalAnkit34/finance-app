package com.finfree.app.data.auth

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status

/**
 * BroadcastReceiver for SMS Retriever API — auto-reads OTP from incoming SMS.
 *
 * How it works:
 * 1. OTPVerificationScreen starts SmsRetriever.getClient(context).startSmsRetriever()
 * 2. Firebase sends SMS containing the app hash (automatic for Firebase Phone Auth)
 * 3. This receiver intercepts the SMS via SMS_RETRIEVED_ACTION (no READ_SMS permission needed)
 * 4. Extracts the 6-digit OTP code and invokes [onOtpReceived]
 *
 * Registered dynamically from OTPVerificationScreen — no AndroidManifest entry needed.
 */
class SmsBroadcastReceiverOtp : BroadcastReceiver() {

    companion object {
        private const val TAG = "SmsBroadcastReceiverOtp"
    }

    /** Callback invoked when a 6-digit OTP is successfully extracted from SMS. */
    var onOtpReceived: ((String) -> Unit)? = null

    override fun onReceive(context: Context, intent: Intent) {
        if (SmsRetriever.SMS_RETRIEVED_ACTION != intent.action) return

        val extras = intent.extras ?: return
        val status = extras.get(SmsRetriever.EXTRA_STATUS) as? Status ?: return

        when (status.statusCode) {
            CommonStatusCodes.SUCCESS -> {
                val message = extras.getString(SmsRetriever.EXTRA_SMS_MESSAGE) ?: return
                Log.d(TAG, "SMS received via Retriever: $message")

                // Extract 6-digit numeric OTP from the message body
                val otp = Regex("\\d{6}").find(message)?.value
                if (otp != null) {
                    Log.d(TAG, "OTP extracted: $otp")
                    onOtpReceived?.invoke(otp)
                } else {
                    Log.w(TAG, "Could not extract 6-digit OTP from message")
                }
            }
            CommonStatusCodes.TIMEOUT -> {
                Log.w(TAG, "SMS Retriever timed out")
            }
            else -> {
                Log.w(TAG, "SMS Retriever status: ${status.statusCode}")
            }
        }
    }
}
