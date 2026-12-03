package com.example.accurancymobileapp.notifications;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.accurancymobileapp.network.client.RetrofitClient;
import com.example.accurancymobileapp.network.service.ApiService;
import com.example.accurancymobileapp.utils.SessionManager;
import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Registers the FCM token against the current authenticated API session. */
public final class FcmTokenManager {
    private static final String TAG = "ACCURANCY_FCM";
    private FcmTokenManager() { }

    public static void syncCurrentToken(@NonNull Context context) {
        Context app = context.getApplicationContext();
        SessionManager session = new SessionManager(app);
        if (!session.isLoggedIn() || session.getToken() == null || session.getToken().trim().isEmpty()) {
            return;
        }
        if (!PhoneNotifications.canPost(app)) return;

        // The Google Services plugin creates the default FirebaseApp from app/google-services.json.
        if (FirebaseApp.getApps(app).isEmpty()) {
            Log.w(TAG, "Firebase ainda não foi configurado. Adicione app/google-services.json.");
            return;
        }

        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (!task.isSuccessful() || task.getResult() == null || task.getResult().trim().isEmpty()) {
                Log.w(TAG, "Não foi possível obter o token FCM.", task.getException());
                return;
            }
            registerToken(app, task.getResult());
        });
    }

    /** Called both after login and whenever Firebase rotates the registration token. */
    public static void registerToken(@NonNull Context context, String token) {
        Context app = context.getApplicationContext();
        if (token == null || token.trim().isEmpty()) return;

        SessionManager session = new SessionManager(app);
        if (!session.isLoggedIn() || session.getToken() == null || session.getToken().trim().isEmpty()) {
            // syncCurrentToken() fetches the current token again after the next successful login.
            return;
        }
        if (!PhoneNotifications.canPost(app)) return;

        Map<String, String> body = new HashMap<>();
        body.put("token", token.trim());

        ApiService api = RetrofitClient.getApiService(app);
        api.registerFcmToken(body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call,
                                   @NonNull Response<ResponseBody> response) {
                if (!response.isSuccessful()) {
                    Log.w(TAG, "A API recusou o registro do token FCM (HTTP " + response.code() + ").");
                } else {
                    Log.d(TAG, "Token FCM vinculado à sessão atual.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable error) {
                Log.w(TAG, "Falha ao registrar o token FCM na API.", error);
            }
        });
    }
}
