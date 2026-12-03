package com.example.accurancymobileapp.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.SoundPool;

import androidx.annotation.NonNull;

import com.example.accurancymobileapp.R;

public final class AppSounds {

    public enum Sound { ROULETTE_TICK, ROULETTE_WIN, ROULETTE_LOSE, NOTIFICATION }

    private static final String PREFS = "app_sounds";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_VOLUME = "volume";
    private static final String KEY_ROULETTE = "roulette";
    private static final String KEY_NOTIFICATIONS = "notifications";
    private static final String KEY_LAST_UNREAD = "last_unread";
    public static final int DEFAULT_VOLUME = 70;

    private static SoundPool pool;
    private static final int[] ids = new int[Sound.values().length];

    private AppSounds() { }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context c) { return prefs(c).getBoolean(KEY_ENABLED, true); }
    public static int getVolume(Context c) { return prefs(c).getInt(KEY_VOLUME, DEFAULT_VOLUME); }
    public static boolean isRouletteOn(Context c) { return prefs(c).getBoolean(KEY_ROULETTE, true); }
    public static boolean isNotificationsOn(Context c) { return prefs(c).getBoolean(KEY_NOTIFICATIONS, true); }

    public static void setEnabled(Context c, boolean on) { prefs(c).edit().putBoolean(KEY_ENABLED, on).apply(); }
    public static void setVolume(Context c, int volume) {
        prefs(c).edit().putInt(KEY_VOLUME, Math.max(0, Math.min(100, volume))).apply();
    }
    public static void setRouletteOn(Context c, boolean on) { prefs(c).edit().putBoolean(KEY_ROULETTE, on).apply(); }
    public static void setNotificationsOn(Context c, boolean on) { prefs(c).edit().putBoolean(KEY_NOTIFICATIONS, on).apply(); }

    public static synchronized void preload(@NonNull Context context) {
        if (pool != null) return;
        Context app = context.getApplicationContext();
        pool = new SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .build();
        ids[Sound.ROULETTE_TICK.ordinal()] = pool.load(app, R.raw.roulette_tick, 1);
        ids[Sound.ROULETTE_WIN.ordinal()] = pool.load(app, R.raw.roulette_win, 1);
        ids[Sound.ROULETTE_LOSE.ordinal()] = pool.load(app, R.raw.roulette_lose, 1);
        ids[Sound.NOTIFICATION.ordinal()] = pool.load(app, R.raw.notification_chime, 1);
    }

    public static void play(@NonNull Context context, @NonNull Sound sound) {
        if (!isEnabled(context)) return;
        boolean group = sound == Sound.NOTIFICATION ? isNotificationsOn(context) : isRouletteOn(context);
        if (!group) return;
        playPreview(context, sound);
    }

    public static void playPreview(@NonNull Context context, @NonNull Sound sound) {
        preload(context);
        float volume = getVolume(context) / 100f;
        if (sound == Sound.ROULETTE_TICK) volume *= 0.6f;
        if (volume <= 0f) return;
        pool.play(ids[sound.ordinal()], volume, volume, 1, 0, 1f);
    }

    public static void onUnreadCount(@NonNull Context context, int unread) {
        SharedPreferences p = prefs(context);
        int last = p.getInt(KEY_LAST_UNREAD, -1);
        p.edit().putInt(KEY_LAST_UNREAD, unread).apply();
        if (last >= 0 && unread > last) play(context, Sound.NOTIFICATION);
    }
}
