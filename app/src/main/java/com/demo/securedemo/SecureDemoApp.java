package com.demo.securedemo;

import android.app.Application;

public class SecureDemoApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        AppPrefs.init(this);
    }
}
