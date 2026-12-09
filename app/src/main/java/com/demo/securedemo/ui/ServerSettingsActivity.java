package com.demo.securedemo.ui;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.demo.securedemo.AppPrefs;
import com.demo.securedemo.R;

/**
 * Hidden server-settings screen, reachable only by tapping the login logo
 * five times. Lets the demo presenter repoint the app at a new ngrok URL
 * without rebuilding or reinstalling.
 */
public class ServerSettingsActivity extends AppCompatActivity {

    private EditText serverUrlInput;
    private TextView message;
    private TextView accessTokenText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_server_settings);

        serverUrlInput = findViewById(R.id.serverUrlInput);
        message = findViewById(R.id.settingsMessage);
        accessTokenText = findViewById(R.id.accessTokenText);
        Button saveButton = findViewById(R.id.saveButton);

        serverUrlInput.setText(AppPrefs.getBaseUrl());

        saveButton.setOnClickListener(v -> saveUrl());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Read fresh every time this screen is shown, in case a login
        // happened (or the token was cleared) since it was last opened.
        String token = AppPrefs.getToken();
        accessTokenText.setText(token != null ? token : getString(R.string.access_token_none));
    }

    private void saveUrl() {
        String url = serverUrlInput.getText().toString().trim();
        if (url.isEmpty() || !Patterns.WEB_URL.matcher(url).matches()) {
            showMessage(getString(R.string.server_url_invalid), true);
            return;
        }
        AppPrefs.setBaseUrl(url);
        showMessage(getString(R.string.server_url_saved), false);
    }

    private void showMessage(String text, boolean isError) {
        message.setText(text);
        message.setTextColor(ContextCompat.getColor(this,
                isError ? R.color.danger_text : R.color.success_text));
        message.setVisibility(View.VISIBLE);
    }
}
