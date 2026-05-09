/**
 * Copyright 2016 Google Inc. All Rights Reserved.
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.mobotechnology.cvmaker.fcm;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.media.RingtoneManager;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.module.resume_home.section.SectionActivity;

//import android.support.annotation.NonNull;
//import android.support.v4.app.NotificationCompat;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = MyFirebaseMessagingService.class.getSimpleName();
    private static final String NEW_TEMPLATE = "1001";
    private static final String UPDATE_APP = "1002";
    private static final String PERSONAL_PROMO = "1003";
    public static final String NOTIFICATION_CHANNEL_ID = "10001";
    private String code, link;

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        /**
         * Show Notification task
         * */
        showNotification(remoteMessage);

    }

    /**
     * Notification task with error handling
     *
     * @param remoteMessage notification message
     */
    public void showNotification(RemoteMessage remoteMessage) {
        AppUtils.showLog(TAG, "showNotification");

        try {
            Intent intent = null;
            code = remoteMessage.getData().get("code");
            String title = remoteMessage.getData().get("price");
            String message = remoteMessage.getData().get("message");
            if (remoteMessage.getData().containsKey("link"))
                link = remoteMessage.getData().get("link");

            /**
             * Check Different activity cases
             * */
            intent = getIntent();

            PendingIntent pendingIntent = PendingIntent.getActivity(this,
                    0 /* Request code */, intent,
                    PendingIntent.FLAG_ONE_SHOT);

            Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this);

//            Notification notification = notificationBuilder
//                    .setSmallIcon(R.mipmap.ic_launcher)
//                    .setContentTitle(price)
//                    .setAutoCancel(true)
//                    .setSound(defaultSoundUri)
//                    .setContentIntent(pendingIntent)
//                    .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
//                    .build();
//
//            NotificationManager notificationManager =
//                    (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
//
//            notificationManager.notify(Integer.parseInt(code) /** ID for different cases */,
//                    notification);

            notificationBuilder.setSmallIcon(R.mipmap.ic_launcher);
            notificationBuilder.setContentTitle(title)
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                    .setAutoCancel(false)
                    .setSound(defaultSoundUri)
                    .setContentIntent(pendingIntent);

            NotificationManager notificationManager =
                    (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                int importance = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel notificationChannel = new NotificationChannel(NOTIFICATION_CHANNEL_ID, "NOTIFICATION_CHANNEL_NAME", importance);
                notificationChannel.enableLights(true);
                notificationChannel.setLightColor(Color.RED);
                notificationChannel.enableVibration(true);
                notificationChannel.setSound(defaultSoundUri , null);
                notificationChannel.setVibrationPattern(new long[]{100, 200, 300, 400, 500, 400, 300, 200, 400});
                assert notificationManager != null;
                notificationBuilder.setChannelId(NOTIFICATION_CHANNEL_ID);
                notificationManager.createNotificationChannel(notificationChannel);
            }

            assert notificationManager != null;
            notificationManager.notify(Integer.parseInt(code) /* ID of different notification */, notificationBuilder.build());

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }


    /**
     * Get intent according to different activity cases
     */
    @NonNull
    private Intent getIntent() {
        Intent intent;
        if (code.equals(NEW_TEMPLATE)) { /** Show New Template*/

            intent = new Intent(this, SectionActivity.class);
            intent.putExtra("KEY", true);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        } else if (code.equals(UPDATE_APP)) { /** Update app */

            intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://play.google.com/store/apps/details?id=com.mobotechnology.cvmaker"));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        } else if (code.equals(PERSONAL_PROMO)) { /** App promo link*/

            intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(link));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        } else {

            intent = new Intent(this, SectionActivity.class);
            intent.putExtra("KEY", true);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        }
        return intent;
    }

    // [START on_new_token]
    /**
     * There are two scenarios when onNewToken is called:
     * 1) When a new token is generated on initial app startup
     * 2) Whenever an existing token is changed
     * Under #2, there are three scenarios when the existing token is changed:
     * A) App is restored to a new device
     * B) User uninstalls/reinstalls the app
     * C) User clears app data
     */
    @Override
    public void onNewToken(String token) {
        Log.d(TAG, "Refreshed token: " + token);

        // If you want to send messages to this application instance or
        // manage this apps subscriptions on the server side, send the
        // FCM registration token to your app server.
        sendRegistrationToServer(token);
    }
    // [END on_new_token]

    /**
     * Persist token to third-party servers.
     *
     * Modify this method to associate the user's FCM InstanceID token with any server-side account
     * maintained by your application.
     *
     * @param token The new token.
     */
    private void sendRegistrationToServer(String token) {
        // Add custom implementation, as needed.
        AppUtils.showLog(TAG, "sendRegistrationToServer");
        AppUtils.showLog(TAG , token);
    }
}
