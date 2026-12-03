package com.example.accurancymobileapp.notifications;

import androidx.annotation.NonNull;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ProcessLifecycleOwner;

public final class AppVisibility {

    private static volatile boolean appInForeground;
    private static boolean initialized;

    private AppVisibility() { }

    public static synchronized void initialize() {
        if (initialized) return;
        initialized = true;

        ProcessLifecycleOwner.get().getLifecycle().addObserver(new DefaultLifecycleObserver() {
            @Override
            public void onStart(@NonNull LifecycleOwner owner) {
                appInForeground = true;
            }

            @Override
            public void onStop(@NonNull LifecycleOwner owner) {
                appInForeground = false;
            }
        });
    }

    public static boolean isAppInForeground() {
        return appInForeground;
    }
}