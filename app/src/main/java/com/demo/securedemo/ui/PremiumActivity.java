package com.demo.securedemo.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.demo.securedemo.R;
import com.demo.securedemo.net.PremiumChecker;

public class PremiumActivity extends AppCompatActivity {

    private static final String TAG = "PremiumActivity";

    private final PremiumChecker premiumChecker = new PremiumChecker();

    private ProgressBar progress;
    private TextView statusBadge;
    private LinearLayout lockedGroup;
    private LinearLayout unlockedGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_premium);

        progress = findViewById(R.id.premiumProgress);
        statusBadge = findViewById(R.id.statusBadge);
        lockedGroup = findViewById(R.id.lockedGroup);
        unlockedGroup = findViewById(R.id.unlockedGroup);
        Button upgradeButton = findViewById(R.id.upgradeButton);
        upgradeButton.setOnClickListener(v -> { /* demo only: no real purchase flow */ });

        checkAccess();
    }

    /**
     * Calls PremiumChecker.isPremiumUser() on a background thread (it's a
     * plain blocking function - call it off the main thread) and renders
     * the matching state.
     */
    private void checkAccess() {
        progress.setVisibility(View.VISIBLE);
        new Thread(() -> {
            boolean isPremium;
            try {
                isPremium = premiumChecker.isPremiumUser();
            } catch (Exception e) {
                Log.e(TAG, "Premium check failed", e);
                isPremium = false;
            }
            boolean result = isPremium;
            runOnUiThread(() -> renderResult(result));
        }).start();
    }

    private void renderResult(boolean isPremium) {
        progress.setVisibility(View.GONE);
        lockedGroup.setVisibility(isPremium ? View.GONE : View.VISIBLE);
        unlockedGroup.setVisibility(isPremium ? View.VISIBLE : View.GONE);

        if (isPremium) {
            statusBadge.setText(R.string.premium_unlocked_badge);
            statusBadge.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_pill_success));
            statusBadge.setTextColor(ContextCompat.getColor(this, R.color.success_text));
        } else {
            statusBadge.setText(R.string.premium_locked_badge);
            statusBadge.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_pill_warning));
            statusBadge.setTextColor(ContextCompat.getColor(this, R.color.warning_text));
        }
    }
}
