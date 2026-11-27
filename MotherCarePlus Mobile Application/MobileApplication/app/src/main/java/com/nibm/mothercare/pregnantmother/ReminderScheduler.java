package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.RetrofitClient;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Schedule local reminders using AlarmManager
public class ReminderScheduler {

    private static final String TAG = "ReminderScheduler";
    private static final long SYNC_COOLDOWN_MS = 60_000L;
    private static long lastSyncAtMs = 0L;
    private static int lastSyncedMotherId = -1;

    // Load appointments, medicines and vaccines at most once per cooldown unless forced
    public static void syncAllRemindersIfNeeded(Context context, int motherId) {
        if (context == null || motherId <= 0) return;
        long now = System.currentTimeMillis();
        if (lastSyncedMotherId == motherId && (now - lastSyncAtMs) < SYNC_COOLDOWN_MS) {
            return;
        }
        lastSyncedMotherId = motherId;
        lastSyncAtMs = now;
        syncAllReminders(context, motherId);
    }

    // Load appointments, medicines and vaccines and set reminders
    public static void syncAllReminders(Context context, int motherId) {
        if (context == null || motherId <= 0) return;
        final Context appCtx = context.getApplicationContext();

        // 1. Sync Doctor Appointments
        RetrofitClient.getApiService().getAppointments(motherId)
                .enqueue(new Callback<List<Appointment>>() {
                    @Override
                    public void onResponse(Call<List<Appointment>> call, Response<List<Appointment>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            for (Appointment appt : response.body()) {
                                scheduleAppointmentReminder(appCtx, motherId, appt);
                            }
                            Log.d(TAG, "Appointment reminders synced: " + response.body().size());
                        } else {
                            Log.w(TAG, "Appointment sync HTTP: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Appointment>> call, Throwable t) {
                        Log.w(TAG, "Appointment sync failed: " + t.getMessage());
                    }
                });

        // 2. Sync Daily Medications
        RetrofitClient.getApiService().getMedications(motherId)
                .enqueue(new Callback<List<Map<String, Object>>>() {
                    @Override
                    public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            for (Map<String, Object> med : response.body()) {
                                String status = str(med.get("status"));
                                if ("Completed".equalsIgnoreCase(status) || "Inactive".equalsIgnoreCase(status)) {
                                    continue;
                                }
                                String name = str(med.get("medicineName"));
                                String time = str(med.get("reminderTime"));
                                int remId = num(med.get("reminderId"));
                                if (remId <= 0) {
                                    remId = 20000 + Math.abs(name.hashCode() % 10000);
                                }
                                scheduleDailyMedicationReminder(appCtx, motherId, remId, name, time, false);
                            }
                            Log.d(TAG, "Medication reminders synced: " + response.body().size());
                        } else {
                            Log.w(TAG, "Medication sync HTTP: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                        Log.w(TAG, "Medication sync failed: " + t.getMessage());
                    }
                });

        // 3. Sync Vaccinations
        RetrofitClient.getApiService().getVaccinations(motherId)
                .enqueue(new Callback<List<Vaccination>>() {
                    @Override
                    public void onResponse(Call<List<Vaccination>> call, Response<List<Vaccination>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            for (Vaccination vacc : response.body()) {
                                scheduleVaccinationReminder(appCtx, motherId, vacc);
                            }
                            Log.d(TAG, "Vaccination reminders synced: " + response.body().size());
                        } else {
                            Log.w(TAG, "Vaccination sync HTTP: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Vaccination>> call, Throwable t) {
                        Log.w(TAG, "Vaccination sync failed: " + t.getMessage());
                    }
                });

        // 4. Sync Custom Reminders (from ReminderActivity)
        RetrofitClient.getApiService().getMotherReminders(motherId)
                .enqueue(new Callback<List<Reminder>>() {
                    @Override
                    public void onResponse(Call<List<Reminder>> call, Response<List<Reminder>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            for (Reminder r : response.body()) {
                                scheduleCustomReminder(appCtx, motherId, r);
                            }
                            Log.d(TAG, "Custom reminders synced: " + response.body().size());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Reminder>> call, Throwable t) {
                        Log.w(TAG, "Custom reminder sync failed: " + t.getMessage());
                    }
                });

        // 5. Check unread notifications from backend
        RetrofitClient.getApiService().getNotifications(motherId)
                .enqueue(new Callback<List<NotificationItem>>() {
                    @Override
                    public void onResponse(Call<List<NotificationItem>> call, Response<List<NotificationItem>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            SharedPreferences prefs = appCtx.getSharedPreferences("mothercare_notif_prefs", Context.MODE_PRIVATE);
                            Set<String> shownIds = new HashSet<>(prefs.getStringSet("shown_notif_ids", new HashSet<>()));
                            boolean changed = false;

                            for (NotificationItem item : response.body()) {
                                if (!item.isRead() && item.getNotificationId() > 0) {
                                    String idKey = String.valueOf(item.getNotificationId());
                                    if (!shownIds.contains(idKey)) {
                                        CareNotificationReceiver.showLocalNotificationNow(
                                                appCtx,
                                                40000 + item.getNotificationId(),
                                                motherId,
                                                item.getType(),
                                                item.getTitle(),
                                                item.getMessage()
                                        );
                                        shownIds.add(idKey);
                                        changed = true;
                                    }
                                }
                            }
                            if (changed) {
                                prefs.edit().putStringSet("shown_notif_ids", shownIds).apply();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<List<NotificationItem>> call, Throwable t) {
                        Log.w(TAG, "Backend notification sync failed: " + t.getMessage());
                    }
                });
    }

    public static void scheduleCustomReminder(Context context, int motherId, Reminder reminder) {
        if (context == null || reminder == null) return;
        if ("COMPLETED".equalsIgnoreCase(reminder.getStatus())) return;

        long triggerAt = parseDateTimeMillis(reminder.getReminderDate(), reminder.getReminderTime());
        if (triggerAt <= System.currentTimeMillis()) return;

        int notifId = 50000 + Math.max(1, reminder.getReminderId());
        String type = reminder.getType() != null ? reminder.getType() : "GENERAL";
        String title = "MotherCare+ " + type + " Reminder";
        String message = "Scheduled " + type.toLowerCase(Locale.US)
                + " reminder for " + reminder.getReminderDate()
                + " at " + reminder.getReminderTime();

        scheduleAlarm(context, notifId, triggerAt, motherId,
                type, title, message, false, null, null);
    }

    public static void scheduleAppointmentReminder(Context context, int motherId, Appointment appt) {
        if (appt == null) return;
        String status = appt.getStatus();
        if ("Cancelled".equalsIgnoreCase(status) || "Completed".equalsIgnoreCase(status)) {
            return;
        }

        long triggerAt = parseDateTimeMillis(appt.getAppointmentDate(), appt.getAppointmentTime());
        if (triggerAt <= 0) return;

        // Remind 1 hour before appointment; if already within 1 hour, remind at appointment time
        long oneHourBefore = triggerAt - (60L * 60L * 1000L);
        long now = System.currentTimeMillis();
        long finalTrigger = oneHourBefore > now ? oneHourBefore : triggerAt;
        if (finalTrigger <= now) return;

        int notifId = 10000 + Math.max(1, appt.getAppointmentId());
        String title = "Doctor Appointment Reminder";
        String message = "Upcoming appointment with " + appt.getDoctorName()
                + " on " + appt.getAppointmentDate() + " at " + appt.getAppointmentTime();

        scheduleAlarm(context, notifId, finalTrigger, motherId,
                CareNotificationReceiver.TYPE_APPOINTMENT, title, message, false, null, null);
    }

    public static void scheduleVaccinationReminder(Context context, int motherId, Vaccination vacc) {
        if (vacc == null) return;
        String status = vacc.getStatus();
        if ("Completed".equalsIgnoreCase(status)) return;

        String targetDate = (vacc.getNextDate() != null && !vacc.getNextDate().trim().isEmpty())
                ? vacc.getNextDate()
                : vacc.getVaccinationDate();
        if (targetDate == null || targetDate.trim().isEmpty()) return;

        // Schedule at 9:00 AM on the vaccination due date
        long triggerAt = parseDateTimeMillis(targetDate, "09:00");
        if (triggerAt <= System.currentTimeMillis()) return;

        int notifId = 30000 + Math.max(1, vacc.getVaccinationId());
        String title = "Vaccination Reminder";
        String message = "Scheduled vaccine: " + vacc.getVaccineName() + " on " + targetDate;

        scheduleAlarm(context, notifId, triggerAt, motherId,
                CareNotificationReceiver.TYPE_VACCINATION, title, message, false, null, null);
    }

    public static void scheduleDailyMedicationReminder(
            Context context,
            int motherId,
            int reminderId,
            String medicineName,
            String timeStr,
            boolean forceNextDay) {
        if (medicineName == null || medicineName.trim().isEmpty()) {
            medicineName = "Daily Medicine";
        }
        if (timeStr == null || timeStr.trim().isEmpty()) {
            timeStr = "09:00";
        }

        Calendar cal = Calendar.getInstance();
        int[] hm = parseHourMinute(timeStr);
        cal.set(Calendar.HOUR_OF_DAY, hm[0]);
        cal.set(Calendar.MINUTE, hm[1]);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        if (forceNextDay || cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        int notifId = reminderId > 0 ? reminderId : (20000 + Math.abs(medicineName.hashCode() % 10000));
        String title = "Daily Medication Reminder";
        String message = "Time to take your medicine: " + medicineName;

        scheduleAlarm(context, notifId, cal.getTimeInMillis(), motherId,
                CareNotificationReceiver.TYPE_MEDICATION, title, message, true, medicineName, timeStr);
    }

    private static void scheduleAlarm(
            Context context,
            int notifId,
            long triggerAtMillis,
            int motherId,
            String type,
            String title,
            String message,
            boolean dailyRepeat,
            String medicineName,
            String reminderTime) {

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        // Check exact alarm permission on Android 12+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Log.w(TAG, "Exact alarm permission not granted - using normal alarm for " + type);
                // Fallback to normal alarm if permission not granted
                scheduleInexactAlarm(context, alarmManager, notifId, triggerAtMillis,
                        motherId, type, title, message, dailyRepeat, medicineName, reminderTime);
                return;
            }
        }

        Intent intent = buildIntent(context, notifId, motherId, type, title, message,
                dailyRepeat, medicineName, reminderTime);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                notifId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Set exact alarm
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        Log.d(TAG, "Scheduled exact " + type + " #" + notifId + " at " + new Date(triggerAtMillis));
    }

    private static void scheduleInexactAlarm(
            Context context,
            AlarmManager alarmManager,
            int notifId,
            long triggerAtMillis,
            int motherId,
            String type,
            String title,
            String message,
            boolean dailyRepeat,
            String medicineName,
            String reminderTime) {

        Intent intent = buildIntent(context, notifId, motherId, type, title, message,
                dailyRepeat, medicineName, reminderTime);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                notifId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        Log.d(TAG, "Scheduled inexact " + type + " #" + notifId + " at " + new Date(triggerAtMillis));
    }

    private static Intent buildIntent(
            Context context,
            int notifId,
            int motherId,
            String type,
            String title,
            String message,
            boolean dailyRepeat,
            String medicineName,
            String reminderTime) {
        Intent intent = new Intent(context, CareNotificationReceiver.class);
        intent.putExtra("notif_id", notifId);
        intent.putExtra("mother_id", motherId);
        intent.putExtra("type", type);
        intent.putExtra("title", title);
        intent.putExtra("message", message);
        intent.putExtra("daily_repeat", dailyRepeat);
        if (medicineName != null) intent.putExtra("medicine_name", medicineName);
        if (reminderTime != null) intent.putExtra("reminder_time", reminderTime);
        return intent;
    }

    private static long parseDateTimeMillis(String dateStr, String timeStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return -1;
        String cleanDate = dateStr.trim();
        String cleanTime = (timeStr == null || timeStr.trim().isEmpty()) ? "09:00" : timeStr.trim();

        // Try combining date + time
        String[] dateTimePatterns = {
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd HH:mm",
                "yyyy-MM-dd hh:mm a"
        };
        for (String pattern : dateTimePatterns) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.US);
                Date parsed = sdf.parse(cleanDate + " " + cleanTime);
                if (parsed != null) return parsed.getTime();
            } catch (Exception ignored) {}
        }

        // Fallback: parse date only at 09:00
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date parsed = sdf.parse(cleanDate);
            if (parsed != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(parsed);
                int[] hm = parseHourMinute(cleanTime);
                cal.set(Calendar.HOUR_OF_DAY, hm[0]);
                cal.set(Calendar.MINUTE, hm[1]);
                cal.set(Calendar.SECOND, 0);
                return cal.getTimeInMillis();
            }
        } catch (Exception ignored) {}
        return -1;
    }

    private static int[] parseHourMinute(String timeStr) {
        String[] patterns = {"HH:mm:ss", "HH:mm", "hh:mm a"};
        for (String pattern : patterns) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.US);
                Date d = sdf.parse(timeStr.trim());
                if (d != null) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(d);
                    return new int[]{cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE)};
                }
            } catch (Exception ignored) {}
        }
        return new int[]{9, 0};
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o).trim();
    }

    private static int num(Object o) {
        if (o instanceof Number) return ((Number) o).intValue();
        try {
            return Integer.parseInt(String.valueOf(o));
        } catch (Exception e) {
            return 0;
        }
    }
}
