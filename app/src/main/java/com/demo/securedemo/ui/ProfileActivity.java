package com.demo.securedemo.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.demo.securedemo.AppPrefs;
import com.demo.securedemo.R;
import com.demo.securedemo.net.ApiClient;

import org.json.JSONObject;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";

    private final ApiClient apiClient = new ApiClient();

    private TextView avatarInitial;
    private TextView nameText;
    private TextView memberSinceText;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        avatarInitial = findViewById(R.id.avatarInitial);
        nameText = findViewById(R.id.nameText);
        memberSinceText = findViewById(R.id.memberSinceText);
        progress = findViewById(R.id.profileProgress);
        Button premiumButton = findViewById(R.id.premiumButton);
        TextView logoutText = findViewById(R.id.logoutText);

        premiumButton.setOnClickListener(v ->
                startActivity(new Intent(this, PremiumActivity.class)));

        logoutText.setOnClickListener(v -> logOut());

        loadProfile();
    }

    private void loadProfile() {
        progress.setVisibility(View.VISIBLE);
        new Thread(() -> {
            try {
                JSONObject json = apiClient.getProfile();
                String name = json.optString("name", "");
                String memberSince = json.optString("memberSince", "");
                runOnUiThread(() -> {
                    progress.setVisibility(View.GONE);
                    nameText.setText(name);
                    memberSinceText.setText(memberSince);
                    avatarInitial.setText(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
                });
            } catch (Exception e) {
                Log.e(TAG, "Failed to load profile", e);
                runOnUiThread(() -> {
                    progress.setVisibility(View.GONE);
                    // Session likely expired or server URL is wrong - send back to login.
                    AppPrefs.clearToken();
                    startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
                    finish();
                });
            }
        }).start();
    }

    private void logOut() {
        AppPrefs.clearToken();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
