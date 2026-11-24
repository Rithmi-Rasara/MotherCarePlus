package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MedicineReminderReceiver extends BroadcastReceiver {

    private static final String TAG = "MedicineReminder";

    private static final String CHANNEL_ID =
            "mothercare_medicine_channel";

    @Override
    public void onReceive(Context context, Intent intent) {

        int reminderId = intent.getIntExtra(
                "reminder_id",
                0
        );

        int motherId = intent.getIntExtra(
                "mother_id",
                0
        );

        String medicineName = intent.getStringExtra(
                "medicine_name"
        );

        if (medicineName == null || medicineName.trim().isEmpty()) {
            medicineName = "Your medicine";
        }

        Log.d(TAG, "Reminder ID: " + reminderId);
        Log.d(TAG, "Mother ID: " + motherId);
        Log.d(TAG, "Medicine: " + medicineName);

        // Create notification channel
        createNotificationChannel(context);

        // Notification message
        String title = "MotherCare Medicine Reminder";

        String message =
                "Time to take your medicine: " + medicineName;

        // Show Android notification
        showNotification(
                context,
                reminderId,
                title,
                message
        );

        // Save notification to backend database
        saveNotificationToDatabase(
                motherId,
                title,
                message
        );
    }

    // ---------------- SHOW PHONE NOTIFICATION ----------------

    private void showNotification(
            Context context,
            int reminderId,
            String title,
            String message
    ) {

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        CHANNEL_ID
                )
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setStyle(
                                new NotificationCompat.BigTextStyle()
                                        .bigText(message)
                        )
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

        try {

            NotificationManagerCompat
                    .from(context)
                    .notify(
                            reminderId > 0
                                    ? reminderId
                                    : (int) System.currentTimeMillis(),
                            builder.build()
                    );

        } catch (SecurityException e) {

            Log.e(
                    TAG,
                    "Notification permission not granted",
                    e
            );
        }
    }

    // ---------------- SAVE TO DATABASE ----------------

    private void saveNotificationToDatabase(
            int motherId,
            String title,
            String message
    ) {

        if (motherId <= 0) {

            Log.e(
                    TAG,
                    "Invalid Mother ID. Notification not saved."
            );

            return;
        }

        RetrofitClient.getApiService()
                .saveNotification(
                        motherId,
                        title,
                        message,
                        "MEDICINE"
                )
                .enqueue(new Callback<NotificationItem>() {

                    @Override
                    public void onResponse(
                            Call<NotificationItem> call,
                            Response<NotificationItem> response
                    ) {

                        if (response.isSuccessful()) {

                            Log.d(
                                    TAG,
                                    "Notification saved successfully."
                            );

                        } else {

                            Log.e(
                                    TAG,
                                    "Database save failed. HTTP Code: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<NotificationItem> call,
                            Throwable t
                    ) {

                        Log.e(
                                TAG,
                                "Backend connection failed: "
                                        + t.getMessage(),
                                t
                        );
                    }
                });
    }

    // ---------------- CREATE NOTIFICATION CHANNEL ----------------

    private void createNotificationChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Medicine Reminders",
                            NotificationManager.IMPORTANCE_HIGH
                    );

            channel.setDescription(
                    "MotherCare medicine reminder notifications"
            );

            NotificationManager manager =
                    context.getSystemService(
                            NotificationManager.class
                    );

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
