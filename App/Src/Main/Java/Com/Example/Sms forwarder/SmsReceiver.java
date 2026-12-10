package com.example.smsforwarder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class SmsReceiver extends BroadcastReceiver {
    private static final String PREFS = "sms_forwarder_prefs";
    private static final String CONSENT_KEY = "user_explicit_consent";

    @Override
    public void onReceive(Context context, Intent intent) {
        boolean consent = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(CONSENT_KEY, false);
        if (!consent || !"android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) return;
        // Fail closed: this build does not read, store, or transmit SMS content.
    }
}
