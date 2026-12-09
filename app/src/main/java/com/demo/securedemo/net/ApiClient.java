package com.demo.securedemo.net;

import com.demo.securedemo.AppPrefs;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Thin synchronous HTTP client around the demo backend.
 *
 * Every method blocks the calling thread and returns a plain value (or
 * throws). Callers must invoke these off the main thread. Kept
 * callback-free on purpose: a single function with a direct return value
 * (e.g. isPremiumUser() -> boolean) is far easier to find in jadx and to
 * hook with Frida/Xposed than a callback chain.
 */
public class ApiClient {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient client;

    public ApiClient() {
        client = new OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build();
    }

    private String baseUrl() {
        return AppPrefs.getBaseUrl();
    }

    /** Logs in and returns the JWT access token. */
    public String login(String username, String password) throws IOException, JSONException {
        String json = "{\"username\":\"" + escape(username) + "\",\"password\":\"" + escape(password) + "\"}";
        Request request = new Request.Builder()
                .url(baseUrl() + "/login")
                .post(RequestBody.create(json, JSON))
                .build();
        return new JSONObject(execute(request)).getString("token");
    }

    /** Fetches the signed-in user's profile. */
    public JSONObject getProfile() throws IOException, JSONException {
        Request request = authedRequestBuilder("/me").get().build();
        return new JSONObject(execute(request));
    }

    /**
     * Returns whether the signed-in user has premium access by asking the
     * backend. This is the single function to hook to bypass the check.
     */
    public boolean isPremiumUser() throws IOException, JSONException {
        Request request = authedRequestBuilder("/premium/check").get().build();
        return new JSONObject(execute(request)).optBoolean("premium", false);
    }

    private Request.Builder authedRequestBuilder(String path) {
        String token = AppPrefs.getToken();
        Request.Builder builder = new Request.Builder().url(baseUrl() + path);
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return builder;
    }

    private String execute(Request request) throws IOException {
        try (Response response = client.newCall(request).execute()) {
            String body = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                throw new IOException("HTTP " + response.code() + ": " + body);
            }
            return body;
        }
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
