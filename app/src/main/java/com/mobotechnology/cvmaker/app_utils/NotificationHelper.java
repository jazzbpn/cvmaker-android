package com.mobotechnology.cvmaker.app_utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.provider.Settings;

import androidx.core.app.NotificationCompat;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.module.other.exported_resume.ExportedResumeActivity;

//import android.support.v4.app.NotificationCompat;

/**
 * Created by Beepen on 1/6/2016.
 */
public class NotificationHelper {

    public static final String NOTIFICATION_CHANNEL_ID = "10001";
    private Context mContext;
    private NotificationManager mNotificationManager;
    private NotificationCompat.Builder mBuilder;

    public NotificationHelper(Context context) {
        mContext = context;
    }

    /**
     * Put the notification into the status bar
     */
    public void createSuccessNotification(String fileName) {

        mNotificationManager =
                (NotificationManager) mContext.getSystemService(Context.NOTIFICATION_SERVICE);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel notificationChannel = new NotificationChannel(NOTIFICATION_CHANNEL_ID, "CV Generator Notifications", importance);
            notificationChannel.enableLights(true);
            notificationChannel.setLightColor(Color.RED);
            notificationChannel.enableVibration(true);
            notificationChannel.setVibrationPattern(new long[]{100, 200, 300, 400, 500, 400, 300, 200, 400});
            if (mNotificationManager != null) {
                mNotificationManager.createNotificationChannel(notificationChannel);
            }
        }

        /**Creates an explicit intent for an Activity in your app**/
        Intent resultIntent = new Intent(mContext, ExportedResumeActivity.class);
        resultIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        PendingIntent resultPendingIntent = PendingIntent.getActivity(mContext,
                0 /* Request code */, resultIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);


        mBuilder = new NotificationCompat.Builder(mContext, NOTIFICATION_CHANNEL_ID);
        mBuilder.setSmallIcon(R.mipmap.ic_launcher);
        mBuilder.setContentTitle("Resume Builder")
                .setContentText("Creating " + fileName + ".pdf in progress...")
                .setAutoCancel(false)
                .setSound(Settings.System.DEFAULT_NOTIFICATION_URI)
                .setContentIntent(resultPendingIntent);

        if (mNotificationManager != null) {
            mNotificationManager.notify(0 /* USER_ID of different notification */, mBuilder.build());
        }

    }


    /**
     * called when the background task is complete, this removes or update the notification from the status bar.     * We could also use this to add a new ‘task complete’ notification
     */
    public void completed(String filename) {
        if (mBuilder != null && mNotificationManager != null) {
            mBuilder.setContentTitle(filename);
            mBuilder.setContentText("Your CV/Resume file created successfully.");
            mNotificationManager.notify(0, mBuilder.build());
        }
    }

    /**
     * called when the background task is failed, this removes or update the notification from the status bar.     * We could also use this to add a new ‘task complete’ notification
     */
    public void failed(String message) {
        if (mBuilder != null && mNotificationManager != null) {
            mBuilder.setContentTitle("Sorry, failed to create CV!!");
            mBuilder.setContentText(message);
            mNotificationManager.notify(0, mBuilder.build());
        }
    }
}