package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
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

// Receiver to show reminder notifications
public class CareNotificationReceiver extends BroadcastReceiver {

    private static final String TAG = "CareNotification";

    public static final String TYPE_APPOINTMENT = "APPOINTMENT";
    public static final String TYPE_MEDICATION = "MEDICATION";
    public static final String TYPE_VACCINATION = "VACCINATION";

    private static final String CHANNEL_APPOINTMENTS = "mothercare_appointments_channel";
    private static final String CHANNEL_MEDICINE = "mothercare_medicine_channel";
    private static final String CHANNEL_VACCINATIONS = "mothercare_vaccinations_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        String type = intent.getStringExtra("type");
        if (type == null) type = TYPE_MEDICATION;

        int motherId = intent.getIntExtra("mother_id", 0);
        int notifId = intent.getIntExtra("notif_id", (int) System.currentTimeMillis());
        String title = intent.getStringExtra("title");
        String message = intent.getStringExtra("message");

        if (title == null || title.isEmpty()) {
            title = "MotherCare+ Reminder";
        }
        if (message == null || message.isEmpty()) {
            message = "You have an upcoming care reminder.";
        }

        String channelId = getChannelForType(type);
        createNotificationChannel(context, type, channelId);

        showLocalNotificationNow(context, notifId, motherId, type, title, message);

        // Save notification to backend
        boolean skipSave = intent.getBooleanExtra("skip_save", false);
        if (!skipSave) {
            saveToBackend(motherId, title, message, type);
        }

        // Reschedule daily medicine reminder for next day
        boolean dailyRepeat = intent.getBooleanExtra("daily_repeat", false);
        if (dailyRepeat && TYPE_MEDICATION.equals(type)) {
            String medName = intent.getStringExtra("medicine_name");
            String timeStr = intent.getStringExtra("reminder_time");
            ReminderScheduler.scheduleDailyMedicationReminder(
                    context,
                    motherId,
                    notifId,
                    medName != null ? medName : "Medicine",
                    timeStr,
                    true
            );
        }
    }

    public static void showLocalNotificationNow(
            Context context,
            int notifId,
            int motherId,
            String type,
            String title,
            String message) {
        if (context == null) return;
        if (type == null) type = TYPE_MEDICATION;
        String channelId = getChannelForType(type);
        createNotificationChannel(context, type, channelId);

        Intent tapIntent = getTargetActivityIntent(context, type, motherId);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                notifId,
                tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title != null ? title : "MotherCare+ Notification")
                .setContentText(message != null ? message : "")
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message != null ? message : ""))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setContentIntent(contentIntent)
                .setAutoCancel(true);

        try {
            NotificationManagerCompat.from(context).notify(notifId, builder.build());
        } catch (SecurityException e) {
            Log.e(TAG, "POST_NOTIFICATIONS permission not granted", e);
        }
    }

    private static String getChannelForType(String type) {
        if (type == null) return CHANNEL_MEDICINE;
        switch (type.toUpperCase()) {
            case TYPE_APPOINTMENT:
                return CHANNEL_APPOINTMENTS;
            case TYPE_VACCINATION:
                return CHANNEL_VACCINATIONS;
            default:
                return CHANNEL_MEDICINE;
        }
    }

    private static Intent getTargetActivityIntent(Context context, String type, int motherId) {
        Class<?> target;
        String upper = type != null ? type.toUpperCase() : "";
        switch (upper) {
            case TYPE_APPOINTMENT:
                target = AppointmentsActivity.class;
                break;
            case TYPE_VACCINATION:
                target = VaccinationsActivity.class;
                break;
            case TYPE_MEDICATION:
                target = MedicationActivity.class;
                break;
            default:
                target = NotificationsActivity.class;
                break;
        }
        Intent intent = new Intent(context, target);
        intent.putExtra("mother_id", motherId);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return intent;
    }

    private static void createNotificationChannel(Context context, String type, String channelId) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;

        String name;
        String desc;
        switch (type) {
            case TYPE_APPOINTMENT:
                name = "Doctor Appointments";
                desc = "Reminders for upcoming doctor appointments";
                break;
            case TYPE_VACCINATION:
                name = "Vaccination Reminders";
                desc = "Reminders for scheduled maternal vaccinations";
                break;
            default:
                name = "Daily Medication Reminders";
                desc = "Daily reminders for prescribed medicines";
                break;
        }

        NotificationChannel channel = new NotificationChannel(
                channelId,
                name,
                NotificationManager.IMPORTANCE_HIGH
        );
        channel.setDescription(desc);

        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(channel);
        }
    }

    private void saveToBackend(int motherId, String title, String message, String type) {
        if (motherId <= 0) return;

        RetrofitClient.getApiService()
                .saveNotification(motherId, title, message, type)
                .enqueue(new Callback<NotificationItem>() {
                    @Override
                    public void onResponse(Call<NotificationItem> call, Response<NotificationItem> response) {
                        if (!response.isSuccessful()) {
                            Log.w(TAG, "Failed to save notification: HTTP " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<NotificationItem> call, Throwable t) {
                        Log.w(TAG, "Failed to save notification: " + t.getMessage());
                    }
                });
    }
}
