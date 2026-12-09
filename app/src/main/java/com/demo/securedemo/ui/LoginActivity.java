package com.demo.securedemo.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.demo.securedemo.AppPrefs;
import com.demo.securedemo.R;
import com.demo.securedemo.net.ApiClient;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private static final int TAPS_TO_UNLOCK_SETTINGS = 5;
    private static final long TAP_RESET_WINDOW_MS = 2000;

    private EditText usernameInput;
    private EditText passwordInput;
    private TextView errorText;
    private ProgressBar progress;
    private Button loginButton;

    private int logoTapCount = 0;
    private long firstTapTime = 0;

    private final ApiClient apiClient = new ApiClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);
        errorText = findViewById(R.id.errorText);
        progress = findViewById(R.id.loginProgress);
        loginButton = findViewById(R.id.loginButton);
        ImageView logo = findViewById(R.id.logo);

        logo.setOnClickListener(v -> onLogoTapped());
        loginButton.setOnClickListener(v -> attemptLogin());
    }

    /**
     * Hidden entry point: tapping the logo five times within the reset
     * window opens the server-settings screen, where the base URL can be
     * changed if the ngrok tunnel URL is updated.
     */
    private void onLogoTapped() {
        long now = System.currentTimeMillis();
        if (now - firstTapTime > TAP_RESET_WINDOW_MS) {
            logoTapCount = 0;
            firstTapTime = now;
        }
        logoTapCount++;
        if (logoTapCount >= TAPS_TO_UNLOCK_SETTINGS) {
            logoTapCount = 0;
            startActivity(new Intent(this, ServerSettingsActivity.class));
        }
    }

    private void attemptLogin() {
        String username = usernameInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            showError(getString(R.string.login_error_empty));
            return;
        }

        setLoading(true);
        new Thread(() -> {
            try {
                // Synchronous call on a background thread: login() just
                // returns the token or throws, no callback involved.
                String token = apiClient.login(username, password);
                AppPrefs.setToken(token);
                runOnUiThread(() -> {
                    setLoading(false);
                    startActivity(new Intent(LoginActivity.this, ProfileActivity.class));
                    finish();
                });
            } catch (Exception e) {
                Log.e(TAG, "Login failed", e);
                runOnUiThread(() -> {
                    setLoading(false);
                    showError(getString(R.string.login_error_network));
                });
            }
        }).start();
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        loginButton.setEnabled(!loading);
    }

    private void showError(String message) {
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
    }
}
