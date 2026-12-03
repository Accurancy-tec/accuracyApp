package com.example.accurancymobileapp.notifications;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.accurancymobileapp.R;
import com.example.accurancymobileapp.activities.NotificacoesActivity;
import com.example.accurancymobileapp.model.Notificacao;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Turns the account notifications of the API (operations, recurring contributions, goals reached,
 * support replies) into phone notifications, also when the app is closed. Android runs the check
 * about every 15 minutes (the shortest interval it allows) and may delay it to save battery.
 */
public final class PhoneNotifications {

    public static final String CHANNEL_ID = "account_alerts";
    private static final String PERIODIC_WORK = "accuracy-notification-check";
    private static final String NOW_WORK = "accuracy-notification-check-now";
    private static final String PREFS = "phone_notifications";
    private static final String KEY_LAST_ID = "last_notified_id";
    private static final String KEY_SHOWN_IDS = "shown_notification_ids";
    private static final String KEY_ASKED = "permission_asked";
    private static final int SUMMARY_ID = 1;
    private static final String GROUP = "accuracy_account";
    private static final int MAX_SHOWN = 4;

    private PhoneNotifications() { }

    public static void createChannel(@NonNull Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Avisos da conta",
                NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription("Compras, vendas, aportes recorrentes, metas alcançadas e respostas do suporte.");
        context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    /** Starts the periodic check (kept across app restarts and reboots) and runs one now. */
    public static void start(@NonNull Context context) {
        createChannel(context);
        Constraints online = new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build();
        WorkManager work = WorkManager.getInstance(context);
        work.enqueueUniquePeriodicWork(PERIODIC_WORK, ExistingPeriodicWorkPolicy.KEEP,
                new PeriodicWorkRequest.Builder(NotificationCheckWorker.class, 15, TimeUnit.MINUTES)
                        .setConstraints(online).build());
        checkNow(context);
    }

    public static void checkNow(@NonNull Context context) {
        Constraints online = new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build();
        WorkManager.getInstance(context).enqueueUniqueWork(NOW_WORK, ExistingWorkPolicy.REPLACE,
                new OneTimeWorkRequest.Builder(NotificationCheckWorker.class).setConstraints(online).build());
    }

    /** On logout: no more checks and the next account starts from its own newest notification. */
    public static void stop(@NonNull Context context) {
        WorkManager.getInstance(context).cancelUniqueWork(PERIODIC_WORK);
        WorkManager.getInstance(context).cancelUniqueWork(NOW_WORK);
        prefs(context).edit().remove(KEY_LAST_ID).remove(KEY_SHOWN_IDS).apply();
        NotificationManagerCompat.from(context).cancelAll();
    }

    public static boolean canPost(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    /** True only the first time, so the permission is asked once. */
    public static boolean shouldAskPermission(@NonNull Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || canPost(context)) return false;
        SharedPreferences p = prefs(context);
        if (p.getBoolean(KEY_ASKED, false)) return false;
        p.edit().putBoolean(KEY_ASKED, true).apply();
        return true;
    }

    static int lastNotifiedId(Context context) {
        return prefs(context).getInt(KEY_LAST_ID, -1);
    }

    static void setLastNotifiedId(Context context, int id) {
        prefs(context).edit().putInt(KEY_LAST_ID, id).apply();
    }

    /** Shows the new notifications, newest first; more than a few become one summary. */
    static void show(@NonNull Context context, @NonNull List<Notificacao> fresh) {
        if (fresh.isEmpty() || !canPost(context) || AppVisibility.isAppInForeground()) return;
        createChannel(context);
        NotificationManagerCompat manager = NotificationManagerCompat.from(context);
        PendingIntent open = PendingIntent.getActivity(context, 0,
                new Intent(context, NotificacoesActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        int color = ContextCompat.getColor(context, R.color.primary_blue);

        int shown = 0;
        for (Notificacao n : fresh) {
            if (shown == MAX_SHOWN) break;
            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_stat_accuracy)
                    .setColor(color)
                    .setContentTitle(n.getTitulo())
                    .setContentText(n.getMensagem())
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(n.getMensagem()))
                    .setCategory(NotificationCompat.CATEGORY_STATUS)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setGroup(GROUP)
                    .setAutoCancel(true)
                    .setContentIntent(open);
            try {
                manager.notify(1000 + n.getId(), builder.build());
                markAsShown(context, n.getId());
            } catch (SecurityException semPermissao) {
                return;
            }
            shown++;
        }
        if (fresh.size() > 1) {
            String text = fresh.size() + " avisos novos na sua conta";
            NotificationCompat.Builder summary = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_stat_accuracy)
                    .setColor(color)
                    .setContentTitle("Accuracy")
                    .setContentText(text)
                    .setStyle(new NotificationCompat.InboxStyle().setSummaryText(text))
                    .setGroup(GROUP)
                    .setGroupSummary(true)
                    .setAutoCancel(true)
                    .setContentIntent(open);
            try {
                manager.notify(SUMMARY_ID, summary.build());
            } catch (SecurityException ignored) {
                // Permission removed between the two calls.
            }
        }
    }

    /** Displays a push received through FCM and records its ID to avoid a later WorkManager duplicate. */
    public static void showPush(@NonNull Context context, String title, String message, String notificationId) {
        if (!canPost(context)) return;
        int id;
        try {
            id = Integer.parseInt(notificationId == null ? "" : notificationId);
        } catch (NumberFormatException ignored) {
            id = (int) (System.currentTimeMillis() & 0x7fffffff);
        }
        if (id <= 0) id = (int) (System.currentTimeMillis() & 0x7fffffff);
        if (wasShown(context, id)) return;

        createChannel(context);
        Intent intent = new Intent(context, NotificacoesActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent open = PendingIntent.getActivity(context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        int color = ContextCompat.getColor(context, R.color.primary_blue);
        String safeMessage = message == null ? "" : message;
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_accuracy)
                .setColor(color)
                .setContentTitle(title == null || title.trim().isEmpty() ? "Aviso do Accurancy" : title)
                .setContentText(safeMessage)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(safeMessage))
                .setCategory(NotificationCompat.CATEGORY_STATUS)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setGroup(GROUP)
                .setAutoCancel(true)
                .setContentIntent(open);
        try {
            NotificationManagerCompat.from(context).notify(1000 + id, builder.build());
            markAsShown(context, id);
        } catch (SecurityException ignored) {
            // The user may revoke notification permission while a message is being delivered.
        }
    }

    static boolean wasShown(Context context, int id) {
        if (id <= 0) return false;
        return prefs(context).getStringSet(KEY_SHOWN_IDS, java.util.Collections.emptySet())
                .contains(String.valueOf(id));
    }

    private static void markAsShown(Context context, int id) {
        if (id <= 0) return;
        java.util.Set<String> shown = new java.util.HashSet<>(
                prefs(context).getStringSet(KEY_SHOWN_IDS, java.util.Collections.emptySet()));
        shown.add(String.valueOf(id));
        while (shown.size() > 256) {
            java.util.Iterator<String> iterator = shown.iterator();
            if (iterator.hasNext()) {
                iterator.next();
                iterator.remove();
            }
        }
        prefs(context).edit().putStringSet(KEY_SHOWN_IDS, shown).apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
