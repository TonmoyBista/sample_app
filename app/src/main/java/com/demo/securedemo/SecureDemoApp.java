package com.demo.securedemo;

import android.app.Application;
import android.util.Log;

public class SecureDemoApp extends Application {

    private static final String TAG = "SecureDemoApp";

    @Override
    public void onCreate() {
        super.onCreate();
        AppPrefs.init(this);

        // Debug-only: load the bundled Frida gadget so this build can be
        // hooked without root. The gadget starts its own listener (default
        // 127.0.0.1:27042) as soon as the library loads; attach with
        // `frida -U Gadget` (or Luma) after installing the debug APK.
        // Never present in release builds - see app/build.gradle and
        // app/src/debug/jniLibs/.
        if (BuildConfig.DEBUG) {
            try {
                System.loadLibrary("frida-gadget");
                Log.i(TAG, "Frida gadget loaded");
            } catch (UnsatisfiedLinkError e) {
                // Expected on a release-style build with no bundled gadget.
                Log.i(TAG, "Frida gadget not present, skipping");
            }
        }
    }
}
