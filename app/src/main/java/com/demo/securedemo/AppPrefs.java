package com.demo.securedemo;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Local app preferences: the configurable backend base URL (so the ngrok
 * URL can be updated from the hidden server-settings screen without a
 * rebuild) and the session token.
 */
public final class AppPrefs {

    private static final String PREFS_NAME = "securedemo_prefs";
    private static final String KEY_BASE_URL = "base_url";
    private static final String KEY_TOKEN = "auth_token";

    private static final String DEFAULT_BASE_URL = "http://10.0.2.2:3000";

    private static SharedPreferences prefs;

    private AppPrefs() {
    }

    public static void init(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static String getBaseUrl() {
        String url = prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL);
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static void setBaseUrl(String url) {
        prefs.edit().putString(KEY_BASE_URL, url.trim()).apply();
    }

    public static String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public static void setToken(String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
    }

    public static void clearToken() {
        prefs.edit().remove(KEY_TOKEN).apply();
    }
}
