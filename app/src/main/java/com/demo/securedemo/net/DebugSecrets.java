package com.demo.securedemo.net;

/**
 * Deliberately bad practice, for the reverse-engineering demo only: a
 * hardcoded "internal" credential baked straight into the compiled class
 * file. Nothing in the app ever reads this class or displays its values -
 * it exists purely to be found by decompiling the APK (jadx/apktool) and
 * shown as a classic "hardcoded secrets in the binary" finding.
 *
 * Real apps leak exactly this kind of thing in API keys, backend admin
 * passwords, signing keys, etc. left in source that ships to every device.
 */
public final class DebugSecrets {

    public static final String INTERNAL_ADMIN_USERNAME = "backoffice_admin";
    public static final String INTERNAL_ADMIN_PASSWORD = "Sup3rSecret!2025";
    public static final String INTERNAL_API_KEY = "sk_live_demo_4f8a9c2e1b7d6053";

    private DebugSecrets() {
    }
}
