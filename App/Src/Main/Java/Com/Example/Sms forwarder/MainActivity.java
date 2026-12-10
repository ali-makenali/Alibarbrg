package com.example.smsforwarder;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {
    private static final int SMS_PERMISSION_REQUEST = 101;
    private static final String PREFS = "sms_forwarder_prefs";
    private static final String CONSENT_KEY = "user_explicit_consent";
    private CheckBox consentCheckBox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 48, 32, 32);
        TextView explanation = new TextView(this);
        explanation.setText("دسترسی به پیامک فقط پس از اعلام رضایت شما فعال می‌شود. بدون تأیید شما، برنامه پیامکی را پردازش نمی‌کند.");
        explanation.setTextSize(18);
        layout.addView(explanation);
        consentCheckBox = new CheckBox(this);
        consentCheckBox.setText("متن توضیح را خواندم و با فعال‌شدن دسترسی پیامک موافقم.");
        layout.addView(consentCheckBox);
        Button enableButton = new Button(this);
        enableButton.setText("ثبت رضایت و درخواست دسترسی");
        layout.addView(enableButton);
        Button disableButton = new Button(this);
        disableButton.setText("لغو رضایت و غیرفعال‌سازی");
        layout.addView(disableButton);
        setContentView(layout);
        consentCheckBox.setChecked(getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(CONSENT_KEY, false));
        enableButton.setOnClickListener(v -> requestConsentAndPermission());
        disableButton.setOnClickListener(v -> {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(CONSENT_KEY, false).apply();
            consentCheckBox.setChecked(false);
            Toast.makeText(this, "رضایت لغو شد؛ دسترسی برنامه غیرفعال است.", Toast.LENGTH_LONG).show();
        });
    }

    private void requestConsentAndPermission() {
        if (!consentCheckBox.isChecked()) {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(CONSENT_KEY, false).apply();
            Toast.makeText(this, "ابتدا باید رضایت خود را صریحاً تأیید کنید.", Toast.LENGTH_LONG).show();
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED) {
            saveConsent(true);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECEIVE_SMS}, SMS_PERMISSION_REQUEST);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_REQUEST) {
            boolean granted = grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            saveConsent(granted && consentCheckBox.isChecked());
            if (!granted) Toast.makeText(this, "بدون مجوز اندروید، دسترسی پیامک فعال نمی‌شود.", Toast.LENGTH_LONG).show();
        }
    }

    private void saveConsent(boolean enabled) {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(CONSENT_KEY, enabled).apply();
        Toast.makeText(this, enabled ? "رضایت ثبت شد و دسترسی فعال است." : "دسترسی غیرفعال است.", Toast.LENGTH_LONG).show();
    }
}
