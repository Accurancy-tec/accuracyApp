package com.example.accurancymobileapp.notifications;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.accurancymobileapp.model.Notificacao;
import com.example.accurancymobileapp.network.client.RetrofitClient;
import com.example.accurancymobileapp.response.NotificacoesResponse;
import com.example.accurancymobileapp.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Response;

/**
 * Background check: reads the latest account notifications and shows on the phone the unread
 * ones it has not shown before. The first run only remembers the newest one, so old notifications
 * do not pop up after installing or signing in.
 */
public class NotificationCheckWorker extends Worker {

    private static final int FETCH = 20;

    public NotificationCheckWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        if (!new SessionManager(context).isLoggedIn()) return Result.success();
        try {
            Response<NotificacoesResponse> response = RetrofitClient.getApiService(context)
                    .listarNotificacoes(FETCH).execute();
            NotificacoesResponse body = response.body();
            if (!response.isSuccessful() || body == null || !body.ok()) {
                // 401 is handled by the session; anything else is worth another try later.
                return response.code() == 401 ? Result.success() : Result.retry();
            }

            List<Notificacao> all = body.getNotificacoes();
            int newest = -1;
            for (Notificacao n : all) newest = Math.max(newest, n.getId());

            int last = PhoneNotifications.lastNotifiedId(context);
            if (last < 0) {
                PhoneNotifications.setLastNotifiedId(context, Math.max(newest, 0));
                return Result.success();
            }

            List<Notificacao> fresh = new ArrayList<>();
            for (Notificacao n : all) {
                if (n.getId() > last && !n.isLida() && !PhoneNotifications.wasShown(context, n.getId())) fresh.add(n);
            }
            fresh.sort((a, b) -> Integer.compare(b.getId(), a.getId()));
            PhoneNotifications.show(context, fresh);
            if (newest > last) PhoneNotifications.setLastNotifiedId(context, newest);
            return Result.success();
        } catch (Exception error) {
            Log.w("NOTIFICATIONS", "Background check failed: " + error.getMessage());
            return Result.retry();
        }
    }
}
