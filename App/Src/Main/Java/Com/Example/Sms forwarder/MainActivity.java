package com.example.smsforwarder;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/** User-controlled SMS composition. The app never reads incoming SMS or sends in the background. */
public class MainActivity extends AppCompatActivity {
    private static final String PREFS = "sms_forwarder_prefs";
    private static final String CONSENT_KEY = "user_explicit_consent";
    private CheckBox consentCheckBox;
    private EditText recipientInput;
    private EditText messageInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showComposer();
    }

    private void showComposer() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        layout.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("ارسال پیام با تأیید شما");
        title.setTextSize(22);
        title.setPadding(0, 0, 0, dp(12));
        layout.addView(title);

        TextView explanation = new TextView(this);
        explanation.setText("این برنامه پیامک‌های دریافتی را نمی‌خواند و در پس‌زمینه چیزی ارسال نمی‌کند. شماره و متن را خودتان وارد کنید؛ سپس برنامه پیامک گوشی باز می‌شود تا قبل از ارسال، پیام را بررسی و شخصاً تأیید کنید.");
        explanation.setTextSize(16);
        layout.addView(explanation);

        recipientInput = new EditText(this);
        recipientInput.setHint("شماره گیرنده");
        recipientInput.setInputType(InputType.TYPE_CLASS_PHONE);
        recipientInput.setSingleLine(true);
        layout.addView(recipientInput, matchWrap());

        messageInput = new EditText(this);
        messageInput.setHint("متن پیام موردنظر");
        messageInput.setMinLines(3);
        messageInput.setGravity(android.view.Gravity.TOP);
        layout.addView(messageInput, matchWrap());

        consentCheckBox = new CheckBox(this);
        consentCheckBox.setText("متن بالا را خواندم و برای بازکردن پیام‌رسان با این شماره و متن موافقم.");
        consentCheckBox.setChecked(getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(CONSENT_KEY, false));
        layout.addView(consentCheckBox);

        Button composeButton = new Button(this);
        composeButton.setText("بررسی پیام در پیام‌رسان گوشی");
        layout.addView(composeButton);
        composeButton.setOnClickListener(v -> openSmsComposer());

        Button revokeButton = new Button(this);
        revokeButton.setText("لغو رضایت و پاک‌کردن اطلاعات فرم");
        layout.addView(revokeButton);
        revokeButton.setOnClickListener(v -> {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(CONSENT_KEY, false).apply();
            consentCheckBox.setChecked(false);
            recipientInput.setText("");
            messageInput.setText("");
            Toast.makeText(this, "رضایت لغو شد و اطلاعات فرم پاک شد.", Toast.LENGTH_LONG).show();
        });

        setContentView(layout);
    }

    private void openSmsComposer() {
        if (!consentCheckBox.isChecked()) {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(CONSENT_KEY, false).apply();
            Toast.makeText(this, "برای ادامه، ابتدا رضایت خود را فعال کنید.", Toast.LENGTH_LONG).show();
            return;
        }
        String phone = recipientInput.getText().toString().trim();
        String message = messageInput.getText().toString().trim();
        if (phone.isEmpty() || message.isEmpty()) {
            Toast.makeText(this, "شماره گیرنده و متن پیام را وارد کنید.", Toast.LENGTH_LONG).show();
            return;
        }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(CONSENT_KEY, true).apply();
        try {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("smsto:" + Uri.encode(phone)));
            intent.putExtra("sms_body", message);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "برنامه پیامک قابل اجرا نیست؛ ارسال انجام نشد.", Toast.LENGTH_LONG).show();
        }
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}