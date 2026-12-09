package com.demo.securedemo.net;

import org.json.JSONException;

import java.io.IOException;

/**
 * Isolated premium-access check, kept in its own small class with one
 * simple synchronous method so it's easy to find after decompiling (jadx)
 * and easy to hook at runtime: a Frida script can replace isPremiumUser()
 * with a function that always returns true, regardless of what the server
 * says.
 */
public class PremiumChecker {

    private final ApiClient apiClient = new ApiClient();

    /** Calls the backend and returns whether this account has premium access. */
    public boolean isPremiumUser() throws IOException, JSONException {
        return apiClient.isPremiumUser();
    }
}
