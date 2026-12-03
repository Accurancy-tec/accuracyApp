package com.example.accurancymobileapp.notifications;

import androidx.annotation.NonNull;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

/** Receives high-priority data messages and displays them through the app's notification channel. */
public class AccuracyFirebaseMessagingService extends FirebaseMessagingService {

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        FcmTokenManager.registerToken(getApplicationContext(), token);
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        Map<String, String> data = remoteMessage.getData();
        String title = data.get("title");
        String body = data.get("body");
        String notificationId = data.get("notification_id");

        if (remoteMessage.getNotification() != null) {
            if (title == null || title.trim().isEmpty()) {
                title = remoteMessage.getNotification().getTitle();
            }
            if (body == null || body.trim().isEmpty()) {
                body = remoteMessage.getNotification().getBody();
            }
        }

        if (title == null || title.trim().isEmpty()) title = "Aviso do Accurancy";
        if (body == null || body.trim().isEmpty()) body = "Você tem uma nova notificação na sua conta.";

        PhoneNotifications.showPush(this, title, body, notificationId);
    }
}
