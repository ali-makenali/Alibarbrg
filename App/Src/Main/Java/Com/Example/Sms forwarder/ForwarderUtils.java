package com.example.smsforwarder;

import android.content.Context;
import android.telephony.SmsManager;
import android.util.Log;

/** Sends a message only when explicitly invoked by a user-approved action. */
public class ForwarderUtils {
    public static boolean sendSMS(Context context, String phoneNumber, String message) {
        try {
            SmsManager.getDefault().sendTextMessage(phoneNumber, null, message, null, null);
            Log.d("SMS_FORWARD", "SMS send request completed.");
            return true;
        } catch (Exception e) {
            Log.e("SMS_FORWARD", "SMS send failed.", e);
            return false;
        }
    }
}
