package com.demo.securedemo.net;

/**
 * Deliberately bad practice, for the reverse-engineering demo only: the
 * production database connection details, hardcoded straight into the
 * compiled class file. Nothing in the app ever reads this class or
 * displays its values - it exists purely to be found by decompiling the
 * APK (jadx/apktool), alongside DebugSecrets, as a second "hardcoded
 * secrets in the binary" finding.
 *
 * Real apps leak exactly this kind of thing: a database connection
 * string left in a debug build that never got stripped before release.
 */
public final class DatabaseConfig {

    public static final String DB_HOST = "prod-db-01.securedemo.internal";
    public static final int DB_PORT = 5432;
    public static final String DB_NAME = "securedemo_prod";
    public static final String DB_USERNAME = "svc_securedemo_app";
    public static final String DB_PASSWORD = "Db#Pr0d_Pass2025!";
    public static final String DB_CONNECTION_STRING =
            "postgresql://" + DB_USERNAME + ":" + DB_PASSWORD + "@" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME;

    private DatabaseConfig() {
    }
}
