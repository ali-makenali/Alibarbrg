java
public class SmsReceiver extends BroadcastReceiver {
@Override
public void onReceive(Context context, Intent intent) {
Bundle bundle = intent.getExtras();
if (bundle != null) {
Object[] pdus = (Object[]) bundle.get("pdus");
if (pdus != null) {
for (Object pdu : pdus) {
SmsMessage sms = SmsMessage.createFromPdu((byte[]) pdu);
String messageBody = sms.getMessageBody(); // متن پیامک
String senderNumber = sms.getOriginatingAddress(); // شماره فرستنده
‌
// ۱. بررسی عبارت خاص (مثلاً "کد ورود")
if (messageBody.contains("کد ورود")) {
// ۲. ارسال به پنل پیامکی
sendToSmsPanel(messageBody, senderNumber);
}
}
}
}
}
‌
private void sendToSmsPanel(String message, String sender) {
// در اینجا باید API پنل پیامکی خود را قرار دهید
// مثال ساده با استفاده از Thread برای جلوگیری از هنگ کردن برنامه
new Thread(() -> {
try {
String apiUrl = "https://your-panel-api.com/send?text=" + URLEncoder.encode(message, "UTF-8") + "&from=" + sender;
URL url = new URL(apiUrl);
HttpURLConnection conn = (HttpURLConnection) url.openConnection();
conn.setRequestMethod("GET");
int responseCode = conn.getResponseCode();
// بررسی موفقیت‌آمیز بودن ارسال (مثلاً کد ۲۰۰)
} catch (Exception e) {
e.printStackTrace();
}
}).start();
}
}
