java
package com.example.smsforwarder;
‌
import android.content.Context;
import android.telephony.SmsManager;
import android.util.Log;
‌
public class ForwarderUtils {
public static void sendSMS(Context context, String phoneNumber, String message) {
try {
SmsManager smsManager = SmsManager.getDefault();
smsManager.sendTextMessage(phoneNumber, null, message, null, null);
Log.d("SMS_FORWARD", "Message successfully forwarded!");
} catch (Exception e) {
Log.e("SMS_FORWARD", "Error sending SMS: " + e.getMessage());
}
}
}
