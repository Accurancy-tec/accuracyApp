package com.example.accurancymobileapp.notifications;

import androidx.annotation.NonNull;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ProcessLifecycleOwner;

/** Shared foreground state for local notifications and the Firebase Messaging receiver. */
public final class AppVisibility {

    private static volatile boolean appInForeground;
    private static boolean initialized;

    private AppVisibility() { }

    /** Register once from Application.onCreate(), on the main thread. */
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

    /** Thread-safe snapshot for WorkManager and Firebase background callbacks. */
    public static boolean isAppInForeground() {
        return appInForeground;
    }
}